package io.github.k3n0su.wxanticheat.config;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigValidationTest {

    private static YamlConfiguration resource(String name) throws IOException, InvalidConfigurationException {
        try (InputStream in = ConfigValidationTest.class.getClassLoader().getResourceAsStream(name)) {
            assertNotNull(in, name + " is missing from resources");
            YamlConfiguration yaml = new YamlConfiguration();
            yaml.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return yaml;
        }
    }

    @Test
    void shippedConfigsAreValid() throws Exception {
        List<String> problems = ConfigManager.validate(
                resource("config.yml"), resource("checks.yml"), resource("behavioral.yml"));
        assertEquals(List.of(), problems);
    }

    @Test
    void reportsBadValues() throws Exception {
        YamlConfiguration config = resource("config.yml");
        config.set("confidence.tiers.strong", 40.0);
        config.set("enforcement.punish-at-confidence", 150.0);
        config.set("confidence.alert-tier", "LOUD");
        YamlConfiguration checks = resource("checks.yml");
        checks.set("checks.wallhack.enabled", true);
        YamlConfiguration behavioral = resource("behavioral.yml");
        behavioral.set("behavioral.max-severity-per-analysis", 2.0);

        List<String> problems = ConfigManager.validate(config, checks, behavioral);
        assertEquals(5, problems.size(), problems.toString());
        assertTrue(problems.stream().anyMatch(p -> p.contains("confidence.tiers.strong")));
        assertTrue(problems.stream().anyMatch(p -> p.contains("wallhack")));
    }

    @Test
    void enforcementWithoutCommandsIsReported() throws Exception {
        YamlConfiguration config = resource("config.yml");
        config.set("enforcement.enabled", true);
        config.set("enforcement.commands", List.of());
        List<String> problems = ConfigManager.validate(config, resource("checks.yml"), resource("behavioral.yml"));
        assertTrue(problems.stream().anyMatch(p -> p.contains("enforcement.commands")));
    }

    @Test
    void pluginYamlPointsAtMainClass() throws Exception {
        YamlConfiguration plugin = resource("plugin.yml");
        assertEquals("io.github.k3n0su.wxanticheat.WXAnticheat", plugin.getString("main"));
        assertNotNull(plugin.getConfigurationSection("commands.wx"));
        assertTrue(plugin.getBoolean("permissions.wxac.admin.children.wxac.alerts"));
    }
}
