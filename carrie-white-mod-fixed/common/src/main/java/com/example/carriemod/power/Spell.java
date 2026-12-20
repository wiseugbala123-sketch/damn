package com.example.carriemod.power;

import net.minecraft.resources.Identifier;

/**
 * Every entry on the spell wheel, with the progression stage that unlocks it.
 * Stage 1 Awakening, 2 Discovery, 3 Mastery, 4 Unrestrained Power.
 * Icons: assets/<modid>/textures/gui/spell/<id>.png (32x32).
 * Lives outside the client package because the server uses it too.
 */
public enum Spell {
    TELEKINESIS("telekinesis", "Telekinesis", "Lift, move, and throw blocks, mobs, and objects.", 1),
    FORCE("force", "Telekinetic Force", "Release a pulse that pushes everything away.", 2),
    IMMOBILIZE("immobilize", "Immobilize", "Hold a target in place, suspended in the air.", 2),
    AWARENESS("awareness", "Psychic Awareness", "Sense living things nearby, even through walls.", 2),
    FLIGHT("flight", "Telekinetic Flight", "Lift yourself off the ground and fly.", 3),
    SHIELD("shield", "Psychic Shield", "A barrier that absorbs damage and deflects projectiles.", 3),
    MASS("mass", "Mass Telekinesis", "Control many objects at once. Costs more energy.", 3),
    REMOTE("remote", "Remote Manipulation", "Move objects without looking directly at them.", 4),
    OVERLOAD("overload", "Psychic Overload", "Boost strength and radius. The world begins to shake.", 4),
    OUTBURST("outburst", "Psychic Outburst", "Unleash a massive wave across the whole area.", 4),
    RAGE("rage", "Rage Mode", "Give in to the rage. Power surges, but not for long.", 1);

    private final String id;
    private final String displayName;
    private final String description;
    private final int minStage;

    Spell(String id, String displayName, String description, int minStage) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.minStage = minStage;
    }

    public String id() { return id; }
    public String displayName() { return displayName; }
    public String description() { return description; }
    public int minStage() { return minStage; }

    public boolean isUnlocked(int playerStage) {
        return playerStage >= minStage;
    }

    public Identifier icon(String modId) {
        return Identifier.fromNamespaceAndPath(modId, "textures/gui/spell/" + id + ".png");
    }
}
