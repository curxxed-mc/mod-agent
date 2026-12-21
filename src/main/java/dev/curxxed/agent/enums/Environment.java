package dev.curxxed.agent.enums;

import dev.curxxed.agent.AgentLog;
import dev.curxxed.agent.mappings.MappingRegistry;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public enum Environment {

    OBF(MappingRegistry.Namespace.OBF),
    SRG(MappingRegistry.Namespace.SRG),
    MCP(MappingRegistry.Namespace.MCP);

    private final MappingRegistry.Namespace namespace;

    Environment(MappingRegistry.Namespace namespace) {
        this.namespace = namespace;
    }

    public MappingRegistry.Namespace namespace() {
        return namespace;
    }

    public static Environment detectRuntimeEnvironment() {
        Environment environment = detectFromResources();
        if (environment == null) environment = MCP;
        AgentLog.log("Detected initial mapping environment: " + environment);
        return environment;
    }

    public static Environment detectFromMinecraftClass(String className, byte[] classfileBuffer) {
        if ("ave".equals(className)) return OBF;
        if (!"net/minecraft/client/Minecraft".equals(className)) return detectRuntimeEnvironment();

        final boolean[] hasSrgStartGame = {false};
        final boolean[] hasMcpStartGame = {false};
        try {
            final ClassReader cr = new ClassReader(classfileBuffer);
            cr.accept(new ClassVisitor(Opcodes.ASM9) {
                @Override
                public MethodVisitor visitMethod(int access, String name, String descriptor,
                                                 String signature, String[] exceptions) {
                    if ("()V".equals(descriptor)) {
                        if ("func_71384_a".equals(name)) hasSrgStartGame[0] = true;
                        if ("startGame".equals(name)) hasMcpStartGame[0] = true;
                    }
                    return null;
                }
            }, ClassReader.SKIP_CODE | ClassReader.SKIP_FRAMES);
        } catch (RuntimeException ignored) {
            return MCP;
        }

        if (hasSrgStartGame[0]) return SRG;
        return MCP;
    }

    private static Environment detectFromResources() {
        final ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
        if (hasResource(contextLoader, "ave.class")) return OBF;
        if (hasResource(contextLoader, "net/minecraft/client/Minecraft.class")) {
            boolean isLunar = hasResource(contextLoader, "com/moonsworth/lunar/genesis/Genesis.class");
            if (hasResource(contextLoader, "net/minecraftforge/common/MinecraftForge.class") && !isLunar) {
                return SRG;
            }
            return MCP;
        }
        return null;
    }

    /// Only asks whether the entry exists. Opening it would make the JDK verify the signature of
    /// its whole jar, and the vanilla client jar is signed (~1.6 s during premain on Java 8).
    private static boolean hasResource(ClassLoader loader, String name) {
        try {
            return (loader != null ? loader.getResource(name) : ClassLoader.getSystemResource(name)) != null;
        } catch (Exception ignored) {
            return false;
        }
    }

    /// Whether this is a Lunar Client launch.
    public static boolean isLunarLaunch() {
        return hasResource(Thread.currentThread().getContextClassLoader(), "com/moonsworth/lunar/genesis/Genesis.class");
    }
}
