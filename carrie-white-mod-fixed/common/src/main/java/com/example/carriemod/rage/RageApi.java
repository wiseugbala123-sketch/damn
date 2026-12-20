package com.example.carriemod.rage;

import com.example.carriemod.client.rage.ClientRageState;
import com.example.carriemod.power.Spell;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;
import java.util.Set;

/**
 * What abilities call. Pass in your normal value and get back the Rage-adjusted one.
 * Works on both sides: the server reads RageManager, the client reads the synced copy.
 *
 * <pre>
 *   double radius = RageApi.range(player, Spell.FORCE, 8.0);
 *   int held      = RageApi.capacity(player, Spell.MASS, 5);
 *   int ticks     = RageApi.duration(player, Spell.SHIELD, 200);
 *   float cost    = RageApi.energyCost(player, Spell.FLIGHT, 2.0f);
 * </pre>
 *
 * When Rage is off, every method returns its input unchanged, so abilities need no
 * special cases and keep working normally after Rage expires.
 */
public final class RageApi {
    private static final Set<Spell> ENHANCED = EnumSet.of(
            Spell.TELEKINESIS, Spell.FORCE, Spell.FLIGHT,
            Spell.SHIELD, Spell.MASS, Spell.OVERLOAD);

    private RageApi() {}

    public static boolean isActive(Player player) {
        return player.level().isClientSide()
                ? ClientRageState.isActive(player.getUUID())
                : RageManager.isActive(player.getUUID());
    }

    public static boolean enhances(Player player, Spell spell) {
        return ENHANCED.contains(spell) && isActive(player);
    }

    public static double range(Player player, Spell spell, double base) {
        return enhances(player, spell) ? base * RageConfig.get().rangeMultiplier : base;
    }

    public static int duration(Player player, Spell spell, int baseTicks) {
        return enhances(player, spell) ? Math.round(baseTicks * RageConfig.get().durationMultiplier) : baseTicks;
    }

    public static int capacity(Player player, Spell spell, int base) {
        return enhances(player, spell) ? Math.max(base, Math.round(base * RageConfig.get().capacityMultiplier)) : base;
    }

    public static float energyCost(Player player, Spell spell, float base) {
        return enhances(player, spell) ? base / RageConfig.get().energyEfficiencyMultiplier : base;
    }

    /** Multiply your particle counts by this so every psychic effect intensifies during Rage. */
    public static float particleScale(Player player) {
        return isActive(player) ? RageConfig.get().particleMultiplier : 1f;
    }
}
