package com.example.carriemod.client.rage;

import com.example.carriemod.rage.RageConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;

import java.util.UUID;

/** Crimson aura plus the transformation sequence, for every enraged player the client can see. */
public final class RageClientEffects {
    private static final DustParticleOptions CRIMSON = new DustParticleOptions(0xD0102A, 1.3f);
    private static final DustParticleOptions BRIGHT = new DustParticleOptions(0xFF4060, 1.6f);

    private RageClientEffects() {}

    /** Call once per client tick from each loader's client tick event. */
    public static void onClientTick(Minecraft mc) {
        if (mc.isPaused()) {
            return;
        }
        ClientRageState.tick();

        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        RageConfig cfg = RageConfig.get();
        for (AbstractClientPlayer player : level.players()) {
            UUID id = player.getUUID();
            if (!ClientRageState.isActive(id)) {
                continue;
            }
            aura(level, player, cfg);
            if (ClientRageState.isTransforming(id)) {
                transformation(level, player, id);
            }
        }
    }

    private static void aura(ClientLevel level, AbstractClientPlayer p, RageConfig cfg) {
        RandomSource r = p.getRandom();
        int count = Math.round(2 * cfg.particleMultiplier);
        for (int i = 0; i < count; i++) {
            double angle = r.nextDouble() * Math.PI * 2;
            double radius = 0.5 + r.nextDouble() * 0.4;
            level.addParticle(CRIMSON,
                    p.getX() + Math.cos(angle) * radius,
                    p.getY() + r.nextDouble() * p.getBbHeight(),
                    p.getZ() + Math.sin(angle) * radius,
                    0, 0.03 + r.nextDouble() * 0.03, 0);
        }
        if (r.nextInt(6) == 0) {
            level.addParticle(ParticleTypes.CRIMSON_SPORE,
                    p.getX() + (r.nextDouble() - 0.5), p.getY() + r.nextDouble() * 2, p.getZ() + (r.nextDouble() - 0.5),
                    0, 0.02, 0);
        }
    }

    /** A double helix that climbs the body over 40 ticks, then a ring burst on the final tick. */
    private static void transformation(ClientLevel level, AbstractClientPlayer p, UUID id) {
        float t = ClientRageState.transformProgress(id);
        double y = p.getY() + t * p.getBbHeight();
        for (int strand = 0; strand < 2; strand++) {
            double angle = t * Math.PI * 6 + strand * Math.PI;
            double radius = 1.0 - 0.5 * t;
            level.addParticle(BRIGHT,
                    p.getX() + Math.cos(angle) * radius, y, p.getZ() + Math.sin(angle) * radius,
                    0, 0.05, 0);
        }
        if (ClientRageState.elapsedTicks(id) == ClientRageState.TRANSFORM_TICKS - 1) {
            for (int i = 0; i < 32; i++) {
                double angle = (Math.PI * 2 * i) / 32;
                level.addParticle(BRIGHT, p.getX(), p.getY() + 0.2, p.getZ(),
                        Math.cos(angle) * 0.35, 0.05, Math.sin(angle) * 0.35);
            }
        }
    }
}
