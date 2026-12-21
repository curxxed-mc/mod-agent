package dev.curxxed.agent;

import dev.curxxed.agent.mappings.MappingRegistry;
import org.junit.jupiter.api.Test;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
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
}
