package dev.curxxed.agent;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Writes to console as well as its own log file, which will be created in the current directory the agent jar exists in.
 */
public final class AgentLog {

    private static final String STARTED_PROPERTY = "modagent.log.started";
    private static final boolean DEBUG = Boolean.getBoolean("modagent.log.debug");
    private static final Path LOG_FILE;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    static {
        Path selected = null;
        final String override = System.getProperty("modagent.log.file", "");
        try {
            final Path jarDir = Paths.get(AgentLog.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getParent();
            Path besideJar = jarDir.resolve("mod-agent.log");
            selected = !override.isEmpty() ? Paths.get(override).toAbsolutePath()
                    : jarDir.toFile().canWrite() && (!Files.exists(besideJar) || besideJar.toFile().canWrite())
                    ? besideJar : Paths.get(System.getProperty("user.home"), ".mod-agent", "mod-agent.log");
        } catch (Exception e) {
            System.err.println("[Mod-Agent] Cannot select log file; console logging remains available: " + e);
        }
        LOG_FILE = selected;
        // Only reset our own default log, once per launch: the game's loader can hold a second copy of
        // this class, which has to keep appending to the same file.
        if (LOG_FILE != null && override.isEmpty() && !Boolean.getBoolean(STARTED_PROPERTY)) {
            System.setProperty(STARTED_PROPERTY, "true");
            try { keepPreviousLog(LOG_FILE); }
            catch (IOException failure) {
                System.err.println("[Mod-Agent] Cannot reset log file; will attempt append: " + failure);
            }
        }
    }

    /// Relaunching after a crash must not destroy the log of the crash.
    static void keepPreviousLog(Path log) throws IOException {
        if (!Files.exists(log)) return;
        Files.move(log, log.resolveSibling("mod-agent.previous.log"), StandardCopyOption.REPLACE_EXISTING);
    }

    public static boolean isDebug() {
        return DEBUG;
    }

    /// Per-class detail that is only useful when debugging the agent itself (-Dmodagent.log.debug=true).
    public static void debug(String message) {
        if (DEBUG) log(message);
    }

    public static synchronized void log(String message) {
        final String line = String.format(
                "[%s] [%s] [Mod-Agent] %s",
                LocalTime.now().format(TIME_FORMAT),
                Thread.currentThread().getName(),
                message
        );

        try {
            System.out.println(line);
            System.out.flush();
        } catch (Throwable ignored) {}

        // File
        if (LOG_FILE == null) return;
        try {
            if (LOG_FILE.getParent() != null) Files.createDirectories(LOG_FILE.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(
                    LOG_FILE,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND,
                    StandardOpenOption.WRITE
            )) {
                writer.write(line);
                writer.newLine();
                writer.flush();
            }
        } catch (IOException e) {
            try {
                System.err.println("[Mod-Agent] Failed to write log file: " + e);
                System.err.flush();
            } catch (Throwable ignored) {}
        }
    }

    public static synchronized void log(String message, Throwable t) {
        log(message);
        log(stackTraceToString(t));
    }

    private static String stackTraceToString(Throwable t) {
        final StringWriter stringWriter = new StringWriter();
        final PrintWriter printWriter = new PrintWriter(stringWriter);
        t.printStackTrace(printWriter);
        printWriter.flush();
        return stringWriter.toString();
    }
}
