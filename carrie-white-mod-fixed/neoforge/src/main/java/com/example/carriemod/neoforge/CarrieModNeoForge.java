package com.example.carriemod.neoforge;

import com.example.carriemod.CarrieMod;
import com.example.carriemod.rage.RageManager;
import com.example.carriemod.rage.RagePackets;
import com.example.carriemod.rage.RageSounds;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(CarrieMod.MOD_ID)
public final class CarrieModNeoForge {
    public CarrieModNeoForge(IEventBus modBus, ModContainer container) {
        CarrieMod.init(FMLPaths.CONFIGDIR.get(), new NeoForgePlatform());

        DeferredRegister<SoundEvent> sounds = DeferredRegister.create(Registries.SOUND_EVENT, CarrieMod.MOD_ID);
        sounds.register("rage.transform", () -> RageSounds.TRANSFORM);
        sounds.register(modBus);

        modBus.addListener(CarrieModNeoForge::registerPayloads);

        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e) -> {
            if (e.getEntity() instanceof ServerPlayer player) {
                RageManager.tick(player);
            }
        });
        NeoForge.EVENT_BUS.addListener((LivingDeathEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer player) {
                RageManager.onDeath(player);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer player) {
                RageManager.onLogin(player);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer player) {
                RageManager.onLogout(player);
            }
        });
        NeoForge.EVENT_BUS.addListener((ServerStartingEvent e) -> RageManager.clear());
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> RageManager.clear());
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        // Clientbound handlers are registered in CarrieModNeoForgeClient (RegisterClientPayloadHandlersEvent).
        registrar.playToClient(RagePackets.Sync.TYPE, RagePackets.Sync.CODEC);
        registrar.playToServer(RagePackets.ToggleRequest.TYPE, RagePackets.ToggleRequest.CODEC,
                (payload, context) -> {
                    if (context.player() instanceof ServerPlayer player) {
                        RageManager.toggle(player);
                    }
                });
    }
}
