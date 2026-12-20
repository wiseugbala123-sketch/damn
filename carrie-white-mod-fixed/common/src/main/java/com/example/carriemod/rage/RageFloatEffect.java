package com.example.carriemod.rage;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Makes dropped items and armor stands near an enraged player hover and bob gently.
 * It only nudges velocity (cancelling gravity), so nothing is saved to the entity and
 * nothing needs restoring when Rage ends: they simply settle back down.
 */
final class RageFloatEffect {
    private RageFloatEffect() {}

    static void tick(ServerPlayer player, int now) {
        RageConfig cfg = RageConfig.get();
        if (cfg.floatMaxEntities <= 0) {
            return;
        }
        List<Entity> nearby = player.level().getEntities(
                player,
                player.getBoundingBox().inflate(cfg.floatRadius),
                e -> e instanceof ItemEntity || e instanceof ArmorStand);

        int limit = Math.min(nearby.size(), cfg.floatMaxEntities);
        for (int i = 0; i < limit; i++) {
            Entity e = nearby.get(i);
            double bob = Math.sin((now + e.getId() * 7) * 0.12) * 0.01;
            boolean nearGround = !e.level().noCollision(e, e.getBoundingBox().move(0, -0.6, 0));
            // 0.04 is one tick of gravity; a bit more than that lifts, exactly that hovers.
            double vy = nearGround ? 0.06 : 0.04 + bob;
            Vec3 v = e.getDeltaMovement();
            e.setDeltaMovement(v.x * 0.9, vy, v.z * 0.9);
        }
    }
}
