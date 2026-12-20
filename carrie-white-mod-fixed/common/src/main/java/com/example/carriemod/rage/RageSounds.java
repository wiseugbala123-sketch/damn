package com.example.carriemod.rage;

import net.minecraft.sounds.SoundEvent;

public final class RageSounds {
    /** Register this exact instance in BuiltInRegistries.SOUND_EVENT under RageIds.id("rage.transform"). */
    public static final SoundEvent TRANSFORM = SoundEvent.createVariableRangeEvent(RageIds.id("rage.transform"));

    private RageSounds() {}
}
