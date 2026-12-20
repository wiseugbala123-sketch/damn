package com.example.carriemod.rage;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Server-side authority for Rage Mode. This is the only place that knows whether a
 * player is enraged, when it ends, and when it can be used again. Abilities never touch
 * this directly; they go through {@link RageApi}.
 *
 * All methods run on the server thread.
 */
public final class RageManager {
    private static final Map<UUID, Data> DATA = new HashMap<>();
    private static RagePlatform platform;

    private static final class Data {
        boolean active;
        int activeUntil;     // server tick when Rage ends
        int totalTicks;
        int cooldownUntil;   // server tick when Rage can be used again
        boolean autoArmed = true;
    }

    public enum Cause { MANUAL, AUTO }

    public enum End { EXPIRED, CANCELLED, LOGOUT }

    private RageManager() {}

    // --- Setup ---------------------------------------------------------------

    public static void init(Path configDir, RagePlatform loaderPlatform) {
        RageConfig.load(configDir);
        platform = loaderPlatform;
    }

    public static RagePlatform platform() {
        return platform;
    }

    /** Call when a server starts or stops, so state from one world never leaks into the next. */
    public static void clear() {
        DATA.clear();
    }

    // --- Queries -------------------------------------------------------------

    public static boolean isActive(UUID player) {
        Data d = DATA.get(player);
        return d != null && d.active;
    }

    // --- Activation ----------------------------------------------------------

    public static boolean tryActivate(ServerPlayer player, Cause cause) {
        RageConfig cfg = RageConfig.get();
        if (!cfg.enabled || !player.isAlive() || player.isSpectator()) {
            return false;
        }
        if (cause == Cause.MANUAL && !cfg.manualActivationEnabled) {
            return false;
        }
        if (cause == Cause.AUTO && !cfg.autoActivationEnabled) {
            return false;
        }

        Data d = data(player);
        if (d.active) {
            return false;
        }

        int now = now(player);
        if (now < d.cooldownUntil) {
            if (cause == Cause.MANUAL) {
                player.sendOverlayMessage(Component.translatable(
                        "message.carriemod.rage.cooldown", ceilSeconds(d.cooldownUntil - now)));
            }
            return false;
        }

        boolean pays = cause == Cause.MANUAL || cfg.autoActivationConsumesEnergy;
        if (pays && !PsychicEnergy.tryConsume(player, cfg.activationEnergyCost)) {
            if (cause == Cause.MANUAL) {
                player.sendOverlayMessage(Component.translatable("message.carriemod.rage.no_energy"));
            }
            return false;
        }

        d.active = true;
        d.totalTicks = cfg.durationTicks();
        d.activeUntil = now + d.totalTicks;
        // Any activation at critical health uses up the auto trigger for this low-health episode.
        if (cause == Cause.AUTO || healthRatio(player) <= cfg.autoActivationHealthFraction) {
            d.autoArmed = false;
        }

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                RageSounds.TRANSFORM, SoundSource.PLAYERS, 1.4f, 1.0f);
        broadcast(player, d);
        return true;
    }

    public static void deactivate(ServerPlayer player, End reason) {
        Data d = DATA.get(player.getUUID());
        if (d == null || !d.active) {
            return;
        }
        d.active = false;
        d.cooldownUntil = now(player) + RageConfig.get().cooldownTicks();
        broadcast(player, d);
    }

    /** Key press or wheel selection: cancel if enraged, otherwise try to start. */
    public static void toggle(ServerPlayer player) {
        if (isActive(player.getUUID())) {
            deactivate(player, End.CANCELLED);
        } else {
            tryActivate(player, Cause.MANUAL);
        }
    }

    // --- Per-tick ------------------------------------------------------------

    /** Call once per server tick for each player. */
    public static void tick(ServerPlayer player) {
        RageConfig cfg = RageConfig.get();
        Data d = DATA.get(player.getUUID());
        int now = now(player);

        if (d != null && d.active && now >= d.activeUntil) {
            deactivate(player, End.EXPIRED);
        }

        if (cfg.enabled && cfg.autoActivationEnabled && player.isAlive()) {
            d = data(player);
            float ratio = healthRatio(player);
            if (!d.autoArmed && ratio >= cfg.autoRearmHealthFraction) {
                d.autoArmed = true;
            } else if (d.autoArmed && !d.active && ratio <= cfg.autoActivationHealthFraction) {
                tryActivate(player, Cause.AUTO);
            }
        }

        if (d != null && d.active && cfg.floatDecorations) {
            RageFloatEffect.tick(player, now);
        }
    }

    // --- Lifecycle -----------------------------------------------------------

    /** Death ends Rage and gives a fresh start (no cooldown). */
    public static void onDeath(ServerPlayer player) {
        Data d = DATA.get(player.getUUID());
        if (d == null) {
            return;
        }
        d.active = false;
        d.cooldownUntil = 0;
        d.autoArmed = true;
        broadcast(player, d);
    }

    /** Logging out ends Rage but keeps the cooldown, so relogging can't skip it. */
    public static void onLogout(ServerPlayer player) {
        deactivate(player, End.LOGOUT);
    }

    /** Joiner learns who is enraged; everyone learns about the joiner. */
    public static void onLogin(ServerPlayer joiner) {
        Data own = DATA.get(joiner.getUUID());
        if (own != null) {
            broadcast(joiner, own);
        }
        for (ServerPlayer other : joiner.level().getServer().getPlayerList().getPlayers()) {
            if (other == joiner) {
                continue;
            }
            Data d = DATA.get(other.getUUID());
            if (d != null && d.active) {
                platform.sendToPlayer(joiner, snapshot(other, d));
            }
        }
    }

    // --- Internals -----------------------------------------------------------

    private static Data data(ServerPlayer player) {
        return DATA.computeIfAbsent(player.getUUID(), id -> new Data());
    }

    private static int now(ServerPlayer player) {
        return player.level().getServer().getTickCount();
    }

    private static float healthRatio(ServerPlayer player) {
        return player.getHealth() / Math.max(1f, player.getMaxHealth());
    }

    private static int ceilSeconds(int ticks) {
        return (ticks + 19) / 20;
    }

    private static RagePackets.Sync snapshot(ServerPlayer player, Data d) {
        int now = now(player);
        return new RagePackets.Sync(
                player.getUUID(),
                d.active,
                d.active ? Math.max(0, d.activeUntil - now) : 0,
                d.totalTicks,
                Math.max(0, d.cooldownUntil - now));
    }

    private static void broadcast(ServerPlayer subject, Data d) {
        RagePackets.Sync payload = snapshot(subject, d);
        for (ServerPlayer target : subject.level().getServer().getPlayerList().getPlayers()) {
            if (!target.hasDisconnected()) {
                platform.sendToPlayer(target, payload);
            }
        }
    }
}
