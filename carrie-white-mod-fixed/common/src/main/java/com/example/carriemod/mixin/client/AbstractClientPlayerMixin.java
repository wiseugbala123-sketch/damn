package com.example.carriemod.mixin.client;

import com.example.carriemod.client.CarrieSkinState;
import com.example.carriemod.client.rage.ClientRageState;
import com.example.carriemod.rage.RageConfig;
import com.example.carriemod.rage.RageIds;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

/**
 * Swaps in the Carrie skin for players in Carrie mode (CarrieSkinState) and, if
 * config.skinOnRage is on, for any player while they are enraged. Enraged players get the
 * variant with glowing red eyes. Cape, elytra, and arm model are kept.
 *
 * PlayerSkin's constructor may differ slightly on 26.3; match it to the current fields.
 */
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    private static final Identifier CARRIE_SKIN = RageIds.id("textures/entity/carrie_white.png");
    private static final Identifier CARRIE_RAGE_SKIN = RageIds.id("textures/entity/carrie_white_rage.png");

    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void carriemod$overrideSkin(CallbackInfoReturnable<PlayerSkin> cir) {
        UUID id = ((AbstractClientPlayer) (Object) this).getUUID();
        RageConfig cfg = RageConfig.get();
        boolean enraged = ClientRageState.isActive(id);
        boolean carrie = CarrieSkinState.isActive(id) || (cfg.skinOnRage && enraged);
        if (!carrie) {
            return;
        }
        PlayerSkin original = cir.getReturnValue();
        cir.setReturnValue(new PlayerSkin(
                enraged && cfg.glowingEyes ? CARRIE_RAGE_SKIN : CARRIE_SKIN,
                null,
                original.capeTexture(),
                original.elytraTexture(),
                original.model(),
                original.secure()));
    }
}
