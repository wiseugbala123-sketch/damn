package com.example.carriemod.client.wheel;

import com.example.carriemod.power.Spell;
import com.example.carriemod.rage.RageIds;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Hold-to-open radial spell wheel. Move the mouse to highlight a slot, release the key
 * (or click) to select. Switches to the crimson theme during Rage Mode.
 *
 * Written against the 26.x extractor API. Three calls are my best reading of the new names
 * and are the first things to adjust if this doesn't compile: g.blit(...), g.centeredText(...),
 * and the MouseButtonEvent signature of mouseClicked.
 */
public class SpellWheelScreen extends Screen {
    private static final int RING_RADIUS = 90;
    private static final int SLOT_SIZE = 34;
    private static final int DEADZONE = 30;

    private final Spell[] spells = Spell.values();
    private final Consumer<Spell> onSelect;
    private final BooleanSupplier keyHeld;
    private int hovered = -1;

    /** @param keyHeld true while the key that opened the wheel is still down; releasing it selects. */
    public SpellWheelScreen(Consumer<Spell> onSelect, BooleanSupplier keyHeld) {
        super(Component.literal("Spell Wheel"));
        this.onSelect = onSelect;
        this.keyHeld = keyHeld;
    }

    @Override
    public void tick() {
        if (!keyHeld.getAsBoolean()) {
            confirm();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        WheelTheme theme = WheelTheme.current();
        int cx = width / 2;
        int cy = height / 2;

        g.fill(0, 0, width, height, theme.backdrop());
        updateHover(mouseX - cx, mouseY - cy);

        for (int i = 0; i < spells.length; i++) {
            double angle = slotAngle(i);
            int sx = cx + (int) Math.round(Math.cos(angle) * RING_RADIUS) - SLOT_SIZE / 2;
            int sy = cy + (int) Math.round(Math.sin(angle) * RING_RADIUS) - SLOT_SIZE / 2;

            boolean active = i == hovered;
            int border = active ? theme.slotBorderActive() : theme.slotBorder();
            int fill = active ? theme.slotFillActive() : theme.slotFill();

            g.fill(sx - 2, sy - 2, sx + SLOT_SIZE + 2, sy + SLOT_SIZE + 2, border);
            g.fill(sx, sy, sx + SLOT_SIZE, sy + SLOT_SIZE, fill);

            Identifier icon = spells[i].icon(RageIds.MOD_ID);
            g.blit(RenderPipelines.GUI_TEXTURED, icon, sx + 1, sy + 1, 0f, 0f, 32, 32, 32, 32);
        }

        if (hovered >= 0) {
            Spell shown = spells[hovered];
            g.centeredText(font, shown.displayName().toUpperCase(), cx, cy - 8, theme.title());
            g.centeredText(font, shown.description(), cx, cy + 6, theme.description());
        }
    }

    /** Slot 0 at 12 o'clock, going clockwise. */
    private double slotAngle(int index) {
        return -Math.PI / 2 + (2 * Math.PI * index) / spells.length;
    }

    private void updateHover(int dx, int dy) {
        if (Math.hypot(dx, dy) < DEADZONE) {
            hovered = -1;
            return;
        }
        double step = 2 * Math.PI / spells.length;
        double angle = Math.atan2(dy, dx) + Math.PI / 2;
        angle = ((angle % (2 * Math.PI)) + 2 * Math.PI) % (2 * Math.PI);
        hovered = (int) Math.floor((angle + step / 2) / step) % spells.length;
    }

    private void confirm() {
        if (hovered >= 0) {
            onSelect.accept(spells[hovered]);
        }
        onClose();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        confirm();
        return true;
    }

}
