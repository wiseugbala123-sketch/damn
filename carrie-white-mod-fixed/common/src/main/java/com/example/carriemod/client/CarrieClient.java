package com.example.carriemod.client;

import com.example.carriemod.client.rage.ClientRageState;
import com.example.carriemod.client.rage.RageClient;
import com.example.carriemod.client.rage.RageClientEffects;
import com.example.carriemod.client.wheel.SpellWheelScreen;
import com.example.carriemod.power.Spell;
import com.example.carriemod.rage.RageIds;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Client-side glue shared by both loaders: keybinds, wheel opening, per-tick work. */
public final class CarrieClient {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(RageIds.id("main"));

    public static final KeyMapping RAGE_KEY = new KeyMapping(
            "key.carriemod.rage", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);

    public static final KeyMapping WHEEL_KEY = new KeyMapping(
            "key.carriemod.wheel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, CATEGORY);

    private CarrieClient() {}

    /** Each loader calls this every client tick. */
    public static void onClientTick(Minecraft mc) {
        RageClientEffects.onClientTick(mc);
        if (mc.player == null) {
            return;
        }

        while (RAGE_KEY.consumeClick()) {
            RageClient.requestToggle();
        }

        if (mc.gui.screen() == null && WHEEL_KEY.consumeClick()) {
            mc.gui.setScreen(new SpellWheelScreen(CarrieClient::onSpellPicked, WHEEL_KEY::isDown));
        }
    }

    private static void onSpellPicked(Spell spell) {
        // Rage goes to the server as a toggle; everything else just becomes the selected spell.
        RageClient.handleWheelSelection(spell, picked -> {
            ClientSpellState.setSelected(picked);
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                mc.player.sendOverlayMessage(Component.literal(picked.displayName()));
            }
        });
    }

    /** Each loader calls this when the client leaves a world. */
    public static void onDisconnect() {
        ClientRageState.clear();
        CarrieSkinState.clear();
    }
}
