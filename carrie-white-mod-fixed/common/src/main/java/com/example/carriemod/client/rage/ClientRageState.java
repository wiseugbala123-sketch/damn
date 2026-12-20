package com.example.carriemod.client.rage;

import com.example.carriemod.rage.RagePackets;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client copy of every player's Rage state, fed by RagePackets.Sync. It counts down with
 * its own tick counter, so the server only sends a packet when something changes.
 * Holds no Minecraft client classes, so common code may safely reference it.
 */
public final class ClientRageState {
    /** Length of the transformation sequence. */
    public static final int TRANSFORM_TICKS = 40;

    private static final class Entry {
        boolean active;
        int startTick;
        int endTick;
        int totalTicks = 1;
        int cooldownEndTick;
    }

    private static final Map<UUID, Entry> STATE = new ConcurrentHashMap<>();
    private static int tick;

    private ClientRageState() {}

    public static void tick() {
        tick++;
    }

    public static void apply(RagePackets.Sync s) {
        Entry e = STATE.computeIfAbsent(s.player(), id -> new Entry());
        if (s.active()) {
            if (!e.active) {
                // Back-date the start so a player joining mid-Rage doesn't replay the transformation.
                e.startTick = tick - Math.max(0, s.totalTicks() - s.remainingTicks());
            }
            e.endTick = tick + s.remainingTicks();
            e.totalTicks = Math.max(1, s.totalTicks());
        }
        e.active = s.active();
        e.cooldownEndTick = tick + s.cooldownTicks();
    }

    public static boolean isActive(UUID id) {
        Entry e = STATE.get(id);
        return e != null && e.active && tick < e.endTick;
    }

    public static int elapsedTicks(UUID id) {
        Entry e = STATE.get(id);
        return e == null ? 0 : Math.max(0, tick - e.startTick);
    }

    public static boolean isTransforming(UUID id) {
        return isActive(id) && elapsedTicks(id) < TRANSFORM_TICKS;
    }

    /** 0 to 1 over the transformation; 1 afterwards. */
    public static float transformProgress(UUID id) {
        return Math.min(1f, elapsedTicks(id) / (float) TRANSFORM_TICKS);
    }

    /** 1 at the start of Rage, 0 at the end. For HUD bars. */
    public static float remainingFraction(UUID id) {
        Entry e = STATE.get(id);
        if (e == null || !isActive(id)) {
            return 0f;
        }
        return Math.max(0f, Math.min(1f, (e.endTick - tick) / (float) e.totalTicks));
    }

    public static int cooldownSeconds(UUID id) {
        Entry e = STATE.get(id);
        return e == null ? 0 : Math.max(0, (e.cooldownEndTick - tick + 19) / 20);
    }

    /** Call when leaving a world. */
    public static void clear() {
        STATE.clear();
        tick = 0;
    }
}
