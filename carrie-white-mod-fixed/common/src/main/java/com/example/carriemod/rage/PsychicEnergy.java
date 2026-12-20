package com.example.carriemod.rage;

import net.minecraft.server.level.ServerPlayer;

/**
 * Bridge to the psychic energy system. Until that exists, everything is free.
 * Once it does: PsychicEnergy.setProvider((player, amount) -> yourMeter.tryConsume(player, amount));
 */
public final class PsychicEnergy {
    public interface Provider {
        boolean tryConsume(ServerPlayer player, float amount);
    }

    private static Provider provider = (player, amount) -> true;

    private PsychicEnergy() {}

    public static void setProvider(Provider p) {
        provider = p;
    }

    public static boolean tryConsume(ServerPlayer player, float amount) {
        return amount <= 0f || provider.tryConsume(player, amount);
    }
}
