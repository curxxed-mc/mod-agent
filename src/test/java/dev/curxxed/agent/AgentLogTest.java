package dev.curxxed.agent;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class AgentLogTest {

    @Test
    void previousLogIsKeptAndReplaced(@TempDir Path dir) throws Exception {
        final Path log = dir.resolve("mod-agent.log");
        final Path previous = dir.resolve("mod-agent.previous.log");

        AgentLog.keepPreviousLog(log);
        assertFalse(Files.exists(previous));

        for (byte launch = 1; launch <= 2; launch++) {
            Files.write(log, new byte[]{launch});
            AgentLog.keepPreviousLog(log);
            assertFalse(Files.exists(log));
            assertArrayEquals(new byte[]{launch}, Files.readAllBytes(previous));
        }
    }
}
