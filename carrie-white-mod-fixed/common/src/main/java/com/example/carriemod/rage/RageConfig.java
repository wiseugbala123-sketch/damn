package com.example.carriemod.rage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Rage Mode settings, stored as carriemod-rage.json in the loader's config folder.
 * Plain JSON so the same code works on Fabric and NeoForge. The server's values are
 * the ones that count; the client reads its own copy only for visual effects.
 */
public final class RageConfig {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static RageConfig instance = new RageConfig();

    // --- Activation -------------------------------------------------------
    public boolean enabled = true;
    public boolean manualActivationEnabled = true;
    public boolean autoActivationEnabled = false;
    /** Auto-activate when health / max health falls to this fraction or below. */
    public float autoActivationHealthFraction = 0.25f;
    /** After an auto-activation, health must recover to this fraction before auto can trigger again. */
    public float autoRearmHealthFraction = 0.6f;
    /** If false, automatic activation is free (the player may have no energy left at critical health). */
    public boolean autoActivationConsumesEnergy = false;

    // --- Management -------------------------------------------------------
    public int durationSeconds = 30;
    public int cooldownSeconds = 90;
    public float activationEnergyCost = 25f;

    // --- Ability multipliers while enraged ---------------------------------
    public float rangeMultiplier = 1.5f;
    public float durationMultiplier = 1.5f;
    public float capacityMultiplier = 2.0f;
    /** Higher is cheaper: energy costs are divided by this while enraged. */
    public float energyEfficiencyMultiplier = 1.5f;

    // --- Effects ----------------------------------------------------------
    public float particleMultiplier = 2.0f;
    public boolean glowingEyes = true;
    /** While enraged, show the Carrie skin (with glowing eyes) even if the player is not otherwise in Carrie mode. */
    public boolean skinOnRage = true;
    public boolean floatDecorations = true;
    public float floatRadius = 8f;
    public int floatMaxEntities = 24;

    public static RageConfig get() {
        return instance;
    }

    public int durationTicks() {
        return durationSeconds * 20;
    }

    public int cooldownTicks() {
        return cooldownSeconds * 20;
    }

    public static void load(Path configDir) {
        Path file = configDir.resolve("carriemod-rage.json");
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                RageConfig loaded = GSON.fromJson(reader, RageConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (Exception e) {
                LOGGER.error("Could not read {}, using defaults", file, e);
            }
        }
        instance.sanitize();
        // Write back so new options appear in the file after updates.
        try (Writer writer = Files.newBufferedWriter(file)) {
            GSON.toJson(instance, writer);
        } catch (IOException e) {
            LOGGER.error("Could not write {}", file, e);
        }
    }

    private void sanitize() {
        durationSeconds = Math.max(1, durationSeconds);
        cooldownSeconds = Math.max(0, cooldownSeconds);
        activationEnergyCost = Math.max(0f, activationEnergyCost);
        autoActivationHealthFraction = clamp(autoActivationHealthFraction, 0.01f, 1f);
        autoRearmHealthFraction = clamp(autoRearmHealthFraction, autoActivationHealthFraction, 1f);
        rangeMultiplier = Math.max(0.1f, rangeMultiplier);
        durationMultiplier = Math.max(0.1f, durationMultiplier);
        capacityMultiplier = Math.max(0.1f, capacityMultiplier);
        energyEfficiencyMultiplier = Math.max(0.1f, energyEfficiencyMultiplier);
        particleMultiplier = clamp(particleMultiplier, 0f, 8f);
        floatRadius = clamp(floatRadius, 1f, 32f);
        floatMaxEntities = Math.max(0, floatMaxEntities);
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
