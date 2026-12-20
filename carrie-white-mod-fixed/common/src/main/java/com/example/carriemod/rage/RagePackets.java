package com.example.carriemod.rage;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

public final class RagePackets {
    private RagePackets() {}

    /** Server to clients: one player's Rage state. Clients count down locally from remainingTicks. */
    public record Sync(UUID player, boolean active, int remainingTicks, int totalTicks, int cooldownTicks)
            implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<Sync> TYPE =
                new CustomPacketPayload.Type<>(RageIds.id("rage_sync"));
        public static final StreamCodec<ByteBuf, Sync> CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Sync::player,
                ByteBufCodecs.BOOL, Sync::active,
                ByteBufCodecs.VAR_INT, Sync::remainingTicks,
                ByteBufCodecs.VAR_INT, Sync::totalTicks,
                ByteBufCodecs.VAR_INT, Sync::cooldownTicks,
                Sync::new);

        @Override
        public CustomPacketPayload.Type<Sync> type() {
            return TYPE;
        }
    }

    /** Client to server: the player pressed the Rage key or picked Rage on the wheel. */
    public record ToggleRequest() implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<ToggleRequest> TYPE =
                new CustomPacketPayload.Type<>(RageIds.id("rage_toggle"));
        public static final StreamCodec<ByteBuf, ToggleRequest> CODEC = StreamCodec.unit(new ToggleRequest());

        @Override
        public CustomPacketPayload.Type<ToggleRequest> type() {
            return TYPE;
        }
    }
}
