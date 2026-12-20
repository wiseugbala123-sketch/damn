package com.example.carriemod.fabric;

import com.example.carriemod.client.CarrieClient;
import com.example.carriemod.client.rage.ClientRageState;
import com.example.carriemod.rage.RagePackets;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class CarrieModFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(RagePackets.Sync.TYPE,
                (payload, context) -> ClientRageState.apply(payload));

        KeyMappingHelper.registerKeyMapping(CarrieClient.RAGE_KEY);
        KeyMappingHelper.registerKeyMapping(CarrieClient.WHEEL_KEY);

        ClientTickEvents.END_CLIENT_TICK.register(CarrieClient::onClientTick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> CarrieClient.onDisconnect());
    }
}
