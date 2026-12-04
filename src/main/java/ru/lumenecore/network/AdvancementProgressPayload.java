package ru.lumenecore.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import ru.lumenecore.EvermoreAchievements;

import java.util.ArrayList;
import java.util.List;


public record AdvancementProgressPayload(
        long revision,
        List<ProgressData> updates
) implements CustomPacketPayload {
    public static final Type<AdvancementProgressPayload> TYPE = new Type<>(
            EvermoreAchievements.id("advancement_progress")
    );

    private static final int MAX_UPDATES = 256;
    private static final int MAX_COMPLETED_CRITERIA = 16_384;

    public static final StreamCodec<RegistryFriendlyByteBuf, AdvancementProgressPayload> STREAM_CODEC =
            StreamCodec.of(AdvancementProgressPayload::write, AdvancementProgressPayload::read);

    public AdvancementProgressPayload {
        if (revision < 0) {
            throw new IllegalArgumentException("Negative advancement progress revision");
        }
        if (updates.size() > MAX_UPDATES) {
            throw new IllegalArgumentException("Too many advancement progress updates: " + updates.size());
        }
        updates = List.copyOf(updates);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static void write(RegistryFriendlyByteBuf buffer, AdvancementProgressPayload payload) {
        buffer.writeLong(payload.revision);
        buffer.writeVarInt(payload.updates.size());
        for (ProgressData update : payload.updates) {
            buffer.writeResourceLocation(update.id());
            buffer.writeBoolean(update.started());
            buffer.writeBoolean(update.done());
            buffer.writeVarInt(update.completedCriteria().size());
            for (String criterion : update.completedCriteria()) {
                buffer.writeUtf(criterion);
            }
        }
    }

    private static AdvancementProgressPayload read(RegistryFriendlyByteBuf buffer) {
        long revision = buffer.readLong();
        int updateCount = readBoundedCount(buffer, MAX_UPDATES, "advancement update");
        List<ProgressData> updates = new ArrayList<>(updateCount);

        for (int i = 0; i < updateCount; i++) {
            ResourceLocation id = buffer.readResourceLocation();
            boolean started = buffer.readBoolean();
            boolean done = buffer.readBoolean();
            int completedCount = readBoundedCount(buffer, MAX_COMPLETED_CRITERIA, "completed criterion");
            List<String> completedCriteria = new ArrayList<>(completedCount);
            for (int criterionIndex = 0; criterionIndex < completedCount; criterionIndex++) {
                completedCriteria.add(buffer.readUtf(32_767));
            }
            updates.add(new ProgressData(id, started, done, completedCriteria));
        }

        return new AdvancementProgressPayload(revision, updates);
    }

    private static int readBoundedCount(RegistryFriendlyByteBuf buffer, int maximum, String label) {
        int count = buffer.readVarInt();
        if (count < 0 || count > maximum) {
            throw new IllegalArgumentException("Invalid " + label + " count in advancement progress: " + count);
        }
        return count;
    }

    public record ProgressData(
            ResourceLocation id,
            boolean started,
            boolean done,
            List<String> completedCriteria
    ) {
        public ProgressData {
            completedCriteria = List.copyOf(completedCriteria);
        }
    }
}
