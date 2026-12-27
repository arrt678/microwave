package dev.microwave;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import com.mojang.blaze3d.platform.GlUtil;
import net.minecraft.client.*;
import net.minecraftforge.fml.loading.FMLPaths;

final class Settings {
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("microwave.properties");
    static final Properties DATA = new Properties();

    static boolean cull() { return Boolean.parseBoolean(DATA.getProperty("cull", "true")); }

    /** Render distance that auto-adjustment may climb back to. */
    static int target() {
        return Integer.parseInt(DATA.getProperty("target", String.valueOf(current().view)));
    }

    static void load() {
        if (!Files.exists(FILE)) return;
        try (InputStream in = Files.newInputStream(FILE)) { DATA.load(in); }
        catch (IOException e) { e.printStackTrace(); }
    }

    static void save() {
        try (OutputStream out = Files.newOutputStream(FILE)) { DATA.store(out, "Microwave"); }
        catch (IOException e) { e.printStackTrace(); }
    }

    static Profile current() {
        try { return Profile.valueOf(DATA.getProperty("profile", "MICROWAVE")); }
        catch (IllegalArgumentException e) { return Profile.MICROWAVE; }
    }

    static boolean dynamic() { return Boolean.parseBoolean(DATA.getProperty("dynamic", "true")); }

    /** Remembers the player's own settings before the mod takes control. */
    private static void backup(Options o) {
        if (DATA.containsKey("old.view") && "true".equals(DATA.getProperty("active"))) return;
        put("view", o.renderDistance().get());
        put("chunkUpdates", o.prioritizeChunkUpdates().get().name());
        put("sim", o.simulationDistance().get());
        put("entity", o.entityDistanceScaling().get());
        put("graphics", o.graphicsMode().get().name());
        put("clouds", o.cloudStatus().get().name());
        put("particles", o.particles().get().name());
        put("smooth", o.ambientOcclusion().get());
        put("shadows", o.entityShadows().get());
        put("mipmap", o.mipmapLevels().get());
        put("blend", o.biomeBlendRadius().get());
        put("maxFps", o.framerateLimit().get());
        put("vsync", o.enableVsync().get());
    }

    private static void put(String key, Object value) { DATA.setProperty("old." + key, String.valueOf(value)); }
    private static String old(String key) { return DATA.getProperty("old." + key); }

    static void apply(Profile p) {
        Minecraft mc = Minecraft.getInstance();
        Options o = mc.options;
        backup(o);
        o.renderDistance().set(p.view);
        o.simulationDistance().set(p.sim);
        o.entityDistanceScaling().set(p.entity);
        o.graphicsMode().set(p.graphics());
        o.cloudStatus().set(p.cloudStatus());
        o.particles().set(p.particles);
        o.ambientOcclusion().set(p.smooth);
        o.entityShadows().set(p.shadows);
        o.biomeBlendRadius().set(p.blend);
        o.framerateLimit().set(p.maxFps);
        o.enableVsync().set(false);
        o.prioritizeChunkUpdates().set(p.ordinal() <= Profile.LOW.ordinal()
                ? PrioritizeChunkUpdates.NONE : PrioritizeChunkUpdates.PLAYER_AFFECTED);
        DATA.setProperty("target", String.valueOf(p.view));
        mipmap(mc, p.mipmap);
        o.save();
        DATA.setProperty("profile", p.name());
        DATA.setProperty("active", "true");
        save();
    }

    static void restore() {
        if (old("view") == null) return;
        Minecraft mc = Minecraft.getInstance();
        Options o = mc.options;
        o.renderDistance().set(Integer.parseInt(old("view")));
        o.simulationDistance().set(Integer.parseInt(old("sim")));
        o.entityDistanceScaling().set(Double.parseDouble(old("entity")));
        o.graphicsMode().set(GraphicsStatus.valueOf(old("graphics")));
        o.cloudStatus().set(CloudStatus.valueOf(old("clouds")));
        o.particles().set(ParticleStatus.valueOf(old("particles")));
        o.ambientOcclusion().set(Boolean.parseBoolean(old("smooth")));
        o.entityShadows().set(Boolean.parseBoolean(old("shadows")));
        o.biomeBlendRadius().set(Integer.parseInt(old("blend")));
        o.framerateLimit().set(Integer.parseInt(old("maxFps")));
        o.enableVsync().set(Boolean.parseBoolean(old("vsync")));
        if (old("chunkUpdates") != null)
            o.prioritizeChunkUpdates().set(PrioritizeChunkUpdates.valueOf(old("chunkUpdates")));
        mipmap(mc, Integer.parseInt(old("mipmap")));
        o.save();
        DATA.setProperty("active", "false");
        save();
    }

    private static void mipmap(Minecraft mc, int level) {
        if (mc.options.mipmapLevels().get() == level) return;
        mc.options.mipmapLevels().set(level);
        mc.updateMaxMipLevel(level);
        mc.delayTextureReload();
    }

    static Profile detect() {
        int threads = Runtime.getRuntime().availableProcessors();
        String gpu = GlUtil.getRenderer().toLowerCase();
        if (threads <= 2 || gpu.contains("hd graphics")) return Profile.MICROWAVE;
        if (threads <= 4 || gpu.contains("intel")) return Profile.POTATO;
        return Profile.MEDIUM;
    }
}
