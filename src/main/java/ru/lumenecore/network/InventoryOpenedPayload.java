package ru.lumenecore.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.lumenecore.EvermoreAchievements;


public record InventoryOpenedPayload() implements CustomPacketPayload {
    public static final Type<InventoryOpenedPayload> TYPE = new Type<>(
            EvermoreAchievements.id("inventory_opened")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, InventoryOpenedPayload> STREAM_CODEC =
            StreamCodec.of((buffer, payload) -> { }, buffer -> new InventoryOpenedPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
