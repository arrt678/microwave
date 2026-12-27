package dev.microwave;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.ParticleStatus;

public enum Profile {
    //       view, sim, entity, fancy, clouds, particles, smooth, shadows, mipmap, blend, maxFps
    MICROWAVE(4, 5, 0.5, false, false, ParticleStatus.MINIMAL, false, false, 0, 0, 60),
    POTATO(6, 5, 0.75, false, false, ParticleStatus.DECREASED, false, false, 1, 0, 60),
    OPTIFINE_LIKE(8, 6, 1.0, false, false, ParticleStatus.DECREASED, true, false, 2, 1, 60),
    LOW(8, 6, 0.75, false, false, ParticleStatus.DECREASED, false, true, 2, 1, 60),
    MEDIUM(12, 8, 1.0, true, false, ParticleStatus.ALL, true, true, 3, 2, 120),
    HIGH(16, 10, 1.0, true, true, ParticleStatus.ALL, true, true, 4, 3, 160),
    ULTRA(24, 12, 1.5, true, true, ParticleStatus.ALL, true, true, 4, 5, 260),
    EXTREME(32, 16, 2.0, true, true, ParticleStatus.ALL, true, true, 4, 7, 260);

    final int view, sim, mipmap, blend, maxFps;
    final double entity;
    final boolean fancy, clouds, smooth, shadows;
    final ParticleStatus particles;

    Profile(int view, int sim, double entity, boolean fancy, boolean clouds, ParticleStatus particles,
            boolean smooth, boolean shadows, int mipmap, int blend, int maxFps) {
        this.view = view; this.sim = sim; this.entity = entity; this.fancy = fancy;
        this.clouds = clouds; this.particles = particles; this.smooth = smooth;
        this.shadows = shadows; this.mipmap = mipmap; this.blend = blend; this.maxFps = maxFps;
    }

    GraphicsStatus graphics() { return fancy ? GraphicsStatus.FANCY : GraphicsStatus.FAST; }
    CloudStatus cloudStatus() { return clouds ? CloudStatus.FANCY : CloudStatus.OFF; }
}
