package com.example.carriemod.client.rage;

import com.example.carriemod.power.Spell;
import com.example.carriemod.rage.RageManager;
import com.example.carriemod.rage.RagePackets;
import com.example.carriemod.rage.RagePlatform;

import java.util.function.Consumer;

public final class RageClient {
    private RageClient() {}

    /** Call from the Rage keybind. The server decides whether it actually starts or stops. */
    public static void requestToggle() {
        RagePlatform platform = RageManager.platform();
        if (platform != null) {
            platform.sendToServer(new RagePackets.ToggleRequest());
        }
    }

    /**
     * Use as the wheel's selection callback:
     * new SpellWheelScreen(spell -> RageClient.handleWheelSelection(spell, yourSetActiveSpell))
     */
    public static void handleWheelSelection(Spell spell, Consumer<Spell> otherwise) {
        if (spell == Spell.RAGE) {
            requestToggle();
        } else {
            otherwise.accept(spell);
        }
    }
}
