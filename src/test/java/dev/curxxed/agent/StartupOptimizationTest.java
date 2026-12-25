package dev.curxxed.agent;

import dev.curxxed.agent.config.ModEntry;
import dev.curxxed.agent.mappings.MappingRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StartupOptimizationTest {

    @Test
    void mappingRegistryLoadsCombinedCsvAccurately() throws Exception {
        MappingRegistry mappings;
        try (InputStream in = StartupOptimizationTest.class.getResourceAsStream("/mappings/combined.csv")) {
            mappings = MappingRegistry.load(in);
        }

        assertTrue(mappings.classCount() >= 2541, "Expected >= 2541 classes, got " + mappings.classCount());
        assertEquals(8917, mappings.fieldCount());
        assertEquals(16426, mappings.methodCount());

        assertEquals("ave", mappings.mapClass("net/minecraft/client/Minecraft", MappingRegistry.Namespace.OBF));
        assertEquals("net/minecraft/client/Minecraft", mappings.mapClass("ave", MappingRegistry.Namespace.MCP));
        assertEquals("func_71384_a", mappings.mapMethodName(
                "net/minecraft/client/Minecraft", "startGame", "()V", MappingRegistry.Namespace.SRG));
        assertEquals("am", mappings.mapMethodName(
                "net/minecraft/client/Minecraft", "startGame", "()V", MappingRegistry.Namespace.OBF));
        assertEquals("(Lavn;Ljava/lang/String;III)V", mappings.remapDescriptor(
                "(Lnet/minecraft/client/gui/FontRenderer;Ljava/lang/String;III)V", MappingRegistry.Namespace.OBF));
        assertEquals("thePlayer", mappings.mapFieldName(
                "ave", "h", null, MappingRegistry.Namespace.MCP));
    }

    @Test
    void memoizeComputesOnce() {
        AtomicInteger calls = new AtomicInteger();
        Supplier<String> supplier = AgentBootstrap.memoize(() -> "val-" + calls.incrementAndGet());

        String first = supplier.get();
        String second = supplier.get();

        assertEquals("val-1", first);
        assertSame(first, second);
        assertEquals(1, calls.get());
    }

    @Test
    void eagerAsmInitDefaultsFalseAndRespectsOverride() {
        String prev = System.getProperty("modagent.asm.eager");
        try {
            System.clearProperty("modagent.asm.eager");
            assertFalse(AgentBootstrap.eagerAsmInit());

            System.setProperty("modagent.asm.eager", "true");
            assertTrue(AgentBootstrap.eagerAsmInit());

            System.setProperty("modagent.asm.eager", "false");
            assertFalse(AgentBootstrap.eagerAsmInit());
        } finally {
            if (prev == null) System.clearProperty("modagent.asm.eager");
            else System.setProperty("modagent.asm.eager", prev);
        }
    }

    @Test
    void awaitModScanWaitsForDiscoveredMods(@TempDir Path dir) throws Exception {
        final String modList = "lunar.agent.bootstrap.mods";
        final Path jar = dir.resolve("mod.jar");
        try (JarOutputStream out = new JarOutputStream(Files.newOutputStream(jar))) {
            for (int i = 0; i < 2000; i++) writeClass(out, "example/Filler" + i, false);
            writeClass(out, "example/ExampleMod", true);
        }

        final String previous = System.getProperty(modList);
        try {
            System.clearProperty(modList);
            AgentBootstrap.startModScan(Collections.singletonList(
                    new ModEntry(jar.toString(), null, "example.injected", null, null)));
            AgentBootstrap.awaitModScan();
            assertEquals("example/ExampleMod|example.injected", System.getProperty(modList));
        } finally {
            if (previous == null) System.clearProperty(modList);
            else System.setProperty(modList, previous);
        }
    }

    @Test
    void collectModClassNamesAppliesExcludes(@TempDir Path dir) throws Exception {
        final Path jar = dir.resolve("mod.jar");
        try (JarOutputStream out = new JarOutputStream(Files.newOutputStream(jar))) {
            writeClass(out, "example/Kept", false);
            writeClass(out, "example/libs/Dropped", false);
        }
        assertEquals(Collections.singleton("example/Kept"), AgentBootstrap.collectModClassNames(
                new ModEntry(jar.toString(), null, null, null, "example/libs/")));
    }

    private static void writeClass(JarOutputStream out, String name, boolean mod) throws Exception {
        final ClassWriter writer = new ClassWriter(0);
        writer.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC, name, null, "java/lang/Object", null);
        if (mod) writer.visitAnnotation("Lnet/minecraftforge/fml/common/Mod;", true).visitEnd();
        writer.visitEnd();
        out.putNextEntry(new JarEntry(name + ".class"));
        out.write(writer.toByteArray());
        out.closeEntry();
    }
}
