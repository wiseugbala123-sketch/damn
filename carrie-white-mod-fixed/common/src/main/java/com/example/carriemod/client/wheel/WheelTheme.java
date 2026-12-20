package com.example.carriemod.client.wheel;

import com.example.carriemod.client.rage.ClientRageState;
import net.minecraft.client.Minecraft;

/** Colors are ARGB. The wheel switches to RAGE while the local player is enraged. */
public record WheelTheme(
        int backdrop,
        int slotBorder,
        int slotBorderActive,
        int slotFill,
        int slotFillActive,
        int title,
        int description) {

    public static final WheelTheme NORMAL = new WheelTheme(
            0xA0080C10, 0xFF3A3F55, 0xFFB8A8FF, 0xFF14161F, 0xFF2A2350, 0xFFE8E4FF, 0xFF9A98B8);

    public static final WheelTheme RAGE = new WheelTheme(
            0xB0200308, 0xFF5A1018, 0xFFFF4060, 0xFF1C0508, 0xFF50101C, 0xFFFFD6DC, 0xFFD08090);

    public static WheelTheme current() {
        Minecraft mc = Minecraft.getInstance();
        boolean enraged = mc.player != null && ClientRageState.isActive(mc.player.getUUID());
        return enraged ? RAGE : NORMAL;
    }
}
