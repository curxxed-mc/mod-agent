package dev.curxxed.agent.config;

import java.util.Objects;

/**
 * jar = Path to mod.
 *
 * mixin = Mixins json for that mod (if they have one).
 *
 * property = Injected property.
 *
 * asm = Transformer if they have one.
 *
 * exclude = Mapping & ASM exclusions, similar to forge's "@IFMLLoadingPlugin.TransformerExclusions".
 * Should generally be used for shaded libs and everything that shouldn't be remapped.
 * Separated with ,
 * Example: example/mod/transformers,example/mod/libs
 *
 * remap = Set to false if the mod remaps its own names, so the agent doesn't remap its classes or ASM output. Defaults to true.
 * Mixins partly bypass this: MixinAnnotationPatcher still remaps their annotations and @Shadow/@Overwrite method names.
 */
public class ModEntry {

    private final String jar;
    private final String mixin;
    private final String property;
    private final String asm;
    private final String exclude;
    private final String entrypoint;
    private final String remapLoaders;
    private final boolean remap;

    public ModEntry(String jar, String mixin, String property, String asm, String exclude) {
        this(jar, mixin, property, asm, exclude, null);
    }

    public ModEntry(String jar, String mixin, String property, String asm, String exclude, String entrypoint) {
        this(jar, mixin, property, asm, exclude, entrypoint, null);
    }

    public ModEntry(String jar, String mixin, String property, String asm, String exclude, String entrypoint, String remapLoaders) {
        this(jar, mixin, property, asm, exclude, entrypoint, remapLoaders, true);
    }

    public ModEntry(String jar, String mixin, String property, String asm, String exclude, String entrypoint, String remapLoaders, boolean remap) {
        this.jar = jar;
        this.mixin = mixin;
        this.property = property;
        this.asm = asm;
        this.exclude = exclude;
        this.entrypoint = entrypoint;
        this.remapLoaders = remapLoaders;
        this.remap = remap;
    }

    public String getEntrypoint() {
        return entrypoint;
    }

    public String getRemapLoaders() {
        return remapLoaders;
    }

    public boolean isRemap() {
        return remap;
    }

    public String getJar() {
        return jar;
    }

    public String getMixin() {
        return mixin;
    }

    public String getProperty() {
        return property;
    }

    public String getAsm() {
        return asm;
    }

    public String getExclude() {
        return exclude;
    }

    @Override
    public String toString() {
        return "ModEntry{" +
                "jar='" + jar + '\'' +
                ", mixin='" + mixin + '\'' +
                ", property='" + property + '\'' +
                ", asm='" + asm + '\"' +
                ", exclude='" + exclude + '\"' +
                ", remap=" + remap +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ModEntry)) return false;

        final ModEntry modEntry = (ModEntry) o;

        if (remap != modEntry.remap) return false;
        if (!Objects.equals(jar, modEntry.jar)) return false;
        if (!Objects.equals(mixin, modEntry.mixin)) return false;
        if (!Objects.equals(property, modEntry.property)) return false;
        if (!Objects.equals(asm, modEntry.asm)) return false;
        if (!Objects.equals(entrypoint, modEntry.entrypoint)) return false;
        if (!Objects.equals(remapLoaders, modEntry.remapLoaders)) return false;
        return Objects.equals(exclude, modEntry.exclude);
    }

    @Override
    public int hashCode() {
        return Objects.hash(jar, mixin, property, asm, exclude, entrypoint, remapLoaders, remap);
    }
}
