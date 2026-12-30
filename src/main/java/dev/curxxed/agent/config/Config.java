package dev.curxxed.agent.config;

import dev.curxxed.agent.AgentLog;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Config {

    public static List<ModEntry> parseConfig(String configPath) {
        final List<ModEntry> mods = new ArrayList<>();

        try {
            File config = new File(configPath).getAbsoluteFile();
            Object root = Json.parse(new String(Files.readAllBytes(config.toPath()), StandardCharsets.UTF_8));
            if (!(root instanceof Map)) throw new IllegalArgumentException("Config must be an object");
            Object entries = ((Map<?, ?>) root).get("mods");
            if (!(entries instanceof List)) throw new IllegalArgumentException("Config must contain a mods array");
            int number = 0;
            for (Object entry : (List<?>) entries) {
                number++;
                try {
                    mods.add(parseEntry(entry, config.getParentFile()));
                } catch (IllegalArgumentException e) {
                    AgentLog.log("WARNING: skipping mod entry " + number + " in " + config.getName() + ": " + e.getMessage());
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            AgentLog.log("Failed to read config: " + e);
        }
        return mods;
    }

    private static ModEntry parseEntry(Object entry, File configDir) {
        if (!(entry instanceof Map)) throw new IllegalArgumentException("Each mod entry must be an object");
        Map<?, ?> block = (Map<?, ?>) entry;
        String jar = extractValue(block, "jar");
        if (jar == null || jar.isEmpty()) throw new IllegalArgumentException("Each mod needs a jar path");
        File path = new File(jar);
        if (!path.isAbsolute()) path = new File(configDir, jar);
        // File.toPath throws InvalidPathException, an IllegalArgumentException, for malformed paths.
        return new ModEntry(path.toPath().normalize().toString(), extractValue(block, "mixin"),
                extractValue(block, "property"), extractValue(block, "asm"),
                extractValue(block, "exclude"), extractValue(block, "entrypoint"),
                extractValue(block, "remapLoaders"), extractRemap(block));
    }

    /// Enabled by default.
    private static boolean extractRemap(Map<?, ?> block) {
        final Object value = block.get("remap");
        if (value == null) return true;
        final String text = value.toString().trim();
        if (text.equalsIgnoreCase("true")) return true;
        if (text.equalsIgnoreCase("false")) return false;
        throw new IllegalArgumentException("remap must be true or false");
    }

    private static String extractValue(Map<?, ?> block, String key) {
        Object value = block.get(key);
        if (value != null && !(value instanceof String)) throw new IllegalArgumentException(key + " must be a string");
        return (String) value;
    }
}
