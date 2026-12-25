package dev.curxxed.agent.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
