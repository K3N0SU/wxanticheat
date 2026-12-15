package io.github.k3n0su.wxanticheat.behavioral;

import io.github.k3n0su.wxanticheat.behavioral.feature.FeatureVector;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.logging.Logger;

public final class FeatureLogger {

    public static final List<String> COLUMNS = List.of(
            "aimEntropyLow", "aimConstantIncrement", "aimTooSmooth", "aimGcdAnomaly", "aimLinear",
            "timingTooRegular", "timingEntropyLow", "timingPeriodic", "sequenceRepeats", "timingTickAligned",
            "reactionTooFast", "reactionTooConsistent", "reactionSubHumanShare");

    private final Path file;
    private final Logger logger;
    private final Object lock = new Object();
    private volatile boolean ready;

    public FeatureLogger(Path dataFolder, Logger logger) {
        this.file = dataFolder.resolve("training").resolve("features.csv");
        this.logger = logger;
    }

    public void log(String domain, String player, FeatureVector fv, double score) {
        synchronized (lock) {
            try {
                if (!ready) {
                    Files.createDirectories(file.getParent());
                    if (!Files.exists(file)) {
                        Files.writeString(file, "time,player,domain,score,label," + String.join(",", COLUMNS) + "\n",
                                StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                    }
                    ready = true;
                }
                StringBuilder sb = new StringBuilder(256);
                sb.append(System.currentTimeMillis()).append(',')
                        .append(sanitize(player)).append(',')
                        .append(domain).append(',')
                        .append(String.format("%.4f", score)).append(',')
                        .append(',');
                for (int i = 0; i < COLUMNS.size(); i++) {
                    if (i > 0) sb.append(',');
                    sb.append(String.format("%.4f", fv.get(COLUMNS.get(i))));
                }
                sb.append('\n');
                Files.writeString(file, sb.toString(), StandardCharsets.UTF_8, StandardOpenOption.APPEND);
            } catch (IOException e) {
                logger.warning("Feature logging failed: " + e.getMessage());
            }
        }
    }

    private static String sanitize(String s) {
        return s == null ? "?" : s.replace(",", "_");
    }
}
