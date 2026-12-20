package com.example.carriemod.rage;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** The only loader-specific surface Rage Mode needs. Implement once per loader. */
public interface RagePlatform {
    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    /** Client to server. Only ever called on the client. */
    void sendToServer(CustomPacketPayload payload);
}
