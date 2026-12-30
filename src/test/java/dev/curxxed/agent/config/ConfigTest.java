package dev.curxxed.agent.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigTest {

    @Test
    void invalidEntriesAreSkippedAndTheRestLoad(@TempDir Path dir) throws Exception {
        final List<ModEntry> mods = parse(dir, "{\"mods\":[{\"jar\":\"first.jar\"},{\"asm\":\"no.Jar\"},"
                + "\"text\",{\"jar\":\"typed.jar\",\"asm\":5},{\"jar\":\"last.jar\"}]}");
        assertEquals(2, mods.size());
        assertEquals(dir.resolve("first.jar").toString(), mods.get(0).getJar());
        assertEquals(dir.resolve("last.jar").toString(), mods.get(1).getJar());
    }

    /// Outdated configs have no remap entry, and turning it off for one entry must not affect the others.
    @Test
    void remapIsPerModAndOnByDefault(@TempDir Path dir) throws Exception {
        final List<ModEntry> mods = parse(dir, "{\"mods\":[{\"jar\":\"old.jar\"},{\"jar\":\"text.jar\",\"remap\":\"false\"},"
                + "{\"jar\":\"literal.jar\",\"remap\":false},{\"jar\":\"typo.jar\",\"remap\":\"nope\"},{\"jar\":\"on.jar\",\"remap\":\"true\"}]}");
        assertEquals(4, mods.size());
        assertTrue(mods.get(0).isRemap());
        assertFalse(mods.get(1).isRemap());
        assertFalse(mods.get(2).isRemap());
        assertTrue(mods.get(3).isRemap());
    }

    @Test
    void malformedFileLoadsNothing(@TempDir Path dir) throws Exception {
        assertTrue(parse(dir, "{\"mods\":[{\"jar\":\"first.jar\"}").isEmpty());
    }

    private static List<ModEntry> parse(Path dir, String json) throws Exception {
        final Path config = dir.resolve("agent-mods.json");
        Files.write(config, json.getBytes(StandardCharsets.UTF_8));
        return Config.parseConfig(config.toString());
    }
}
