package ru.lumenecore.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.lumenecore.EvermoreAchievements;


public record AdvancementSnapshotRequestPayload() implements CustomPacketPayload {
    public static final Type<AdvancementSnapshotRequestPayload> TYPE = new Type<>(
            EvermoreAchievements.id("advancement_snapshot_request")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, AdvancementSnapshotRequestPayload> STREAM_CODEC =
            StreamCodec.of((buffer, payload) -> { }, buffer -> new AdvancementSnapshotRequestPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
