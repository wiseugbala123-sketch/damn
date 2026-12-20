package com.example.carriemod.fabric;

import com.example.carriemod.CarrieMod;
import com.example.carriemod.rage.RageIds;
import com.example.carriemod.rage.RageManager;
import com.example.carriemod.rage.RagePackets;
import com.example.carriemod.rage.RageSounds;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;

public final class CarrieModFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        CarrieMod.init(FabricLoader.getInstance().getConfigDir(), new FabricPlatform());

        Registry.register(BuiltInRegistries.SOUND_EVENT, RageIds.id("rage.transform"), RageSounds.TRANSFORM);

        // Fabric API 26.x renamed playS2C()/playC2S() to clientboundPlay()/serverboundPlay().
        PayloadTypeRegistry.clientboundPlay().register(RagePackets.Sync.TYPE, RagePackets.Sync.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RagePackets.ToggleRequest.TYPE, RagePackets.ToggleRequest.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(RagePackets.ToggleRequest.TYPE,
                (payload, context) -> RageManager.toggle(context.player()));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                RageManager.tick(player);
            }
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer player) {
                RageManager.onDeath(player);
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> RageManager.onLogin(handler.getPlayer()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> RageManager.onLogout(handler.getPlayer()));
        ServerLifecycleEvents.SERVER_STARTING.register(server -> RageManager.clear());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> RageManager.clear());
    }
}
