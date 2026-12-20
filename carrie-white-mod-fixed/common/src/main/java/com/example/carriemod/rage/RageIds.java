package com.example.carriemod.rage;

import net.minecraft.resources.Identifier;

public final class RageIds {
    public static final String MOD_ID = "carriemod";

    private RageIds() {}

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
