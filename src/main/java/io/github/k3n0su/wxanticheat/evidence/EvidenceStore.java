package io.github.k3n0su.wxanticheat.evidence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Stream;

public final class EvidenceStore {

    private static final int RECENT_CACHE = 32;

    private final Path directory;
    private final Logger logger;

    private final java.util.Map<String, EvidenceBundle> recent =
            java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<>(RECENT_CACHE + 1, 1.0f, true) {
                @Override
                protected boolean removeEldestEntry(java.util.Map.Entry<String, EvidenceBundle> e) {
                    return size() > RECENT_CACHE;
                }
            });

    public EvidenceStore(Path dataFolder, Logger logger) {
        this.directory = dataFolder.resolve("evidence");
        this.logger = logger;
        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            logger.warning("Could not create evidence directory: " + e.getMessage());
        }
    }

    public String save(EvidenceBundle bundle) {
        String fileName = bundle.captureTime() + "_" + sanitize(bundle.playerName()) + "_"
                + sanitize(bundle.triggerCheck()) + ".json";
        Path target = directory.resolve(fileName);
        try {
            Files.writeString(target, bundle.toJson(), StandardCharsets.UTF_8);
            recent.put(fileName, bundle);
            return fileName;
        } catch (IOException e) {
            logger.warning("Failed to write evidence " + fileName + ": " + e.getMessage());
            return null;
        }
    }

    public List<String> list(int limit) {
        List<String> names = new ArrayList<>();
        try (Stream<Path> stream = Files.list(directory)) {
            stream.filter(p -> p.getFileName().toString().endsWith(".json"))
                    .sorted(Comparator.comparing((Path p) -> p.getFileName().toString()).reversed())
                    .limit(limit)
                    .forEach(p -> names.add(p.getFileName().toString()));
        } catch (IOException e) {
            logger.warning("Failed to list evidence: " + e.getMessage());
        }
        return names;
    }

    public String loadRaw(String id) {
        Path target = directory.resolve(sanitizePathComponent(id));
        try {
            if (Files.exists(target)) {
                return Files.readString(target, StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            logger.warning("Failed to read evidence " + id + ": " + e.getMessage());
        }
        return null;
    }

    public EvidenceBundle recent(String id) {
        return recent.get(id);
    }

    public EvidenceBundle loadBundle(String id) {
        EvidenceBundle cached = recent.get(id);
        if (cached != null) return cached;

        String raw = loadRaw(id);
        if (raw == null) return null;
        try {
            com.google.gson.JsonObject root =
                    com.google.gson.JsonParser.parseString(raw).getAsJsonObject();
            String player = optString(root, "player", "unknown");
            String trigger = optString(root, "triggerCheck", "unknown");
            String tier = optString(root, "tier", "");
            double conf = root.has("overallConfidence") ? root.get("overallConfidence").getAsDouble() : 0;
            long capture = root.has("captureTime") ? root.get("captureTime").getAsLong() : 0;
            java.util.UUID uuid;
            try {
                uuid = java.util.UUID.fromString(optString(root, "uuid", ""));
            } catch (IllegalArgumentException ex) {
                uuid = new java.util.UUID(0, 0);
            }

            List<StateSnapshot> frames = new ArrayList<>();
            if (root.has("frames")) {
                for (com.google.gson.JsonElement el : root.getAsJsonArray("frames")) {
                    com.google.gson.JsonObject f = el.getAsJsonObject();
                    frames.add(new StateSnapshot(
                            f.get("t").getAsLong(),
                            f.get("x").getAsDouble(), f.get("y").getAsDouble(), f.get("z").getAsDouble(),
                            f.get("yaw").getAsFloat(), f.get("pitch").getAsFloat(),
                            f.get("hSpeed").getAsDouble(), f.get("dY").getAsDouble(),
                            f.get("ground").getAsBoolean(), f.get("sprint").getAsBoolean(),
                            f.get("ping").getAsInt(),
                            f.has("flag") ? f.get("flag").getAsString() : null,
                            f.has("sev") ? f.get("sev").getAsDouble() : 0.0));
                }
            }
            return new EvidenceBundle(id, uuid, player, trigger, conf, tier, capture,
                    frames, new ArrayList<>());
        } catch (RuntimeException e) {
            logger.warning("Failed to parse evidence " + id + ": " + e.getMessage());
            return null;
        }
    }

    private static String optString(com.google.gson.JsonObject o, String key, String def) {
        return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString() : def;
    }

    public Path directory() {
        return directory;
    }

    private static String sanitize(String s) {
        return s == null ? "unknown" : s.replaceAll("[^A-Za-z0-9_-]", "_");
    }

    private static String sanitizePathComponent(String s) {
        return s.replace("\\", "").replace("/", "").replace("..", "");
    }
}
