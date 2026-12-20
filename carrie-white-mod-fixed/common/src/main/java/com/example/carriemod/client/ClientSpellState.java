package com.example.carriemod.client;

import com.example.carriemod.power.Spell;

/**
 * The spell picked on the wheel. Client-only for now; when the powers exist this is where
 * the selection gets sent to the server.
 */
public final class ClientSpellState {
    private static Spell selected = Spell.TELEKINESIS;

    private ClientSpellState() {}

    public static Spell selected() {
        return selected;
    }

    public static void setSelected(Spell spell) {
        selected = spell;
    }
}
