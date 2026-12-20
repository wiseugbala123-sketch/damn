package com.example.carriemod.client;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-side record of which players currently show the Carrie skin.
 * The server tells every nearby client when someone's state changes
 * (send a small packet from the server when the dress is equipped,
 * rage starts or ends, etc.) and the packet handler calls set().
 */
public final class CarrieSkinState {
    private static final Set<UUID> ACTIVE = ConcurrentHashMap.newKeySet();

    private CarrieSkinState() {}

    public static void set(UUID player, boolean active) {
        if (active) {
            ACTIVE.add(player);
        } else {
            ACTIVE.remove(player);
        }
    }

    public static boolean isActive(UUID player) {
        return ACTIVE.contains(player);
    }

    /** Clear on disconnect so stale entries don't carry between worlds. */
    public static void clear() {
        ACTIVE.clear();
    }
}
