package io.github.k3n0su.wxanticheat.behavioral.model;

import io.github.k3n0su.wxanticheat.behavioral.feature.FeatureVector;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogisticModelTest {

    private static final Logger LOGGER = Logger.getLogger("test");

    @Test
    void scoreIsSigmoidOfWeightedSum() {
        LogisticModel model = new LogisticModel(Map.of("a", 2.0, "b", 1.0), -1.0, "test");
        FeatureVector fv = new FeatureVector().put("a", 1.0).put("b", 0.5);
        double z = -1.0 + 2.0 + 0.5;
        assertEquals(1.0 / (1.0 + Math.exp(-z)), model.score(fv), 1e-9);
    }

    @Test
    void emptyFeaturesStayBelowHalfWithNegativeBias() {
        LogisticModel model = new LogisticModel(Map.of(), -3.5, "test");
        assertTrue(model.score(new FeatureVector()) < 0.05);
    }

    @Test
    void loadsTrainedModelFile(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("model.json");
        Files.writeString(file, "{\"bias\": 0.0, \"weights\": {\"a\": 10.0}}");
        LogisticModel model = LogisticModel.load(file, Map.of(), -3.5, LOGGER);
        assertTrue(model.score(new FeatureVector().put("a", 1.0)) > 0.99);
    }

    @Test
    void fallsBackToConfigWhenFileIsBroken(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("model.json");
        Files.writeString(file, "not json");
        LogisticModel model = LogisticModel.load(file, Map.of(), -3.5, LOGGER);
        assertEquals(1.0 / (1.0 + Math.exp(3.5)), model.score(new FeatureVector()), 1e-9);
    }
}
