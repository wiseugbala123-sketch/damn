package com.example.carriemod;

import com.example.carriemod.rage.RageIds;
import com.example.carriemod.rage.RageManager;
import com.example.carriemod.rage.RagePlatform;

import java.nio.file.Path;

public final class CarrieMod {
    public static final String MOD_ID = RageIds.MOD_ID;

    private CarrieMod() {}

    /** Both loaders call this once at startup, on both sides. */
    public static void init(Path configDir, RagePlatform platform) {
        RageManager.init(configDir, platform);
    }
}
