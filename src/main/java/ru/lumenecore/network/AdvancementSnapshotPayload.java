package ru.lumenecore.network;

import net.minecraft.advancements.Advancement;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import ru.lumenecore.EvermoreAchievements;

import java.util.ArrayList;
import java.util.List;






public record AdvancementSnapshotPayload(
        long revision,
        int chunkIndex,
        int chunkCount,
        int totalEntryCount,
        List<CategoryData> categories,
        List<EntryData> entries
) implements CustomPacketPayload {
    public static final Type<AdvancementSnapshotPayload> TYPE = new Type<>(
            EvermoreAchievements.id("advancement_snapshot")
    );

    private static final int MAX_CATEGORIES = 16_384;
    private static final int MAX_ENTRIES_PER_CHUNK = 64;
    private static final int MAX_COMPLETED_CRITERIA = 16_384;
    private static final int MAX_TOTAL_ENTRIES = 1_000_000;
    private static final int MAX_CHUNKS = 65_536;

    public static final StreamCodec<RegistryFriendlyByteBuf, AdvancementSnapshotPayload> STREAM_CODEC =
            StreamCodec.of(AdvancementSnapshotPayload::write, AdvancementSnapshotPayload::read);

    public AdvancementSnapshotPayload {
        if (chunkIndex < 0 || chunkCount < 1 || chunkIndex >= chunkCount) {
            throw new IllegalArgumentException("Invalid advancement snapshot chunk coordinates");
        }
        if (totalEntryCount < 0 || totalEntryCount > MAX_TOTAL_ENTRIES) {
            throw new IllegalArgumentException("Invalid advancement entry count: " + totalEntryCount);
        }
        if (chunkCount > MAX_CHUNKS) {
            throw new IllegalArgumentException("Too many advancement snapshot chunks: " + chunkCount);
        }
        categories = List.copyOf(categories);
        entries = List.copyOf(entries);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static void write(RegistryFriendlyByteBuf buffer, AdvancementSnapshotPayload payload) {
        buffer.writeLong(payload.revision);
        buffer.writeVarInt(payload.chunkIndex);
        buffer.writeVarInt(payload.chunkCount);
        buffer.writeVarInt(payload.totalEntryCount);

        buffer.writeVarInt(payload.categories.size());
        for (CategoryData category : payload.categories) {
            buffer.writeResourceLocation(category.id);
            Advancement.STREAM_CODEC.encode(buffer, category.advancement);
        }

        buffer.writeVarInt(payload.entries.size());
        for (EntryData entry : payload.entries) {
            buffer.writeResourceLocation(entry.id);
            Advancement.STREAM_CODEC.encode(buffer, entry.advancement);
            buffer.writeBoolean(entry.categoryRootId != null);
            if (entry.categoryRootId != null) {
                buffer.writeResourceLocation(entry.categoryRootId);
            }
            buffer.writeBoolean(entry.started);
            buffer.writeBoolean(entry.done);
            buffer.writeVarInt(entry.completedCriteria.size());
            for (String criterion : entry.completedCriteria) {
                buffer.writeUtf(criterion);
            }
        }
    }

    private static AdvancementSnapshotPayload read(RegistryFriendlyByteBuf buffer) {
        long revision = buffer.readLong();
        int chunkIndex = buffer.readVarInt();
        int chunkCount = buffer.readVarInt();
        int totalEntryCount = buffer.readVarInt();

        int categoryCount = readBoundedCount(buffer, MAX_CATEGORIES, "category");
        List<CategoryData> categories = new ArrayList<>(categoryCount);
        for (int i = 0; i < categoryCount; i++) {
            ResourceLocation id = buffer.readResourceLocation();
            Advancement advancement = Advancement.STREAM_CODEC.decode(buffer);
            categories.add(new CategoryData(id, advancement));
        }

        int entryCount = readBoundedCount(buffer, MAX_ENTRIES_PER_CHUNK, "entry");
        List<EntryData> entries = new ArrayList<>(entryCount);
        for (int i = 0; i < entryCount; i++) {
            ResourceLocation id = buffer.readResourceLocation();
            Advancement advancement = Advancement.STREAM_CODEC.decode(buffer);
            ResourceLocation categoryRootId = buffer.readBoolean() ? buffer.readResourceLocation() : null;
            boolean started = buffer.readBoolean();
            boolean done = buffer.readBoolean();
            int completedCount = readBoundedCount(buffer, MAX_COMPLETED_CRITERIA, "completed criterion");
            List<String> completedCriteria = new ArrayList<>(completedCount);
            for (int criterionIndex = 0; criterionIndex < completedCount; criterionIndex++) {
                completedCriteria.add(buffer.readUtf(32_767));
            }
            entries.add(new EntryData(
                    id, advancement, categoryRootId, started, done, completedCriteria
            ));
        }

        return new AdvancementSnapshotPayload(
                revision, chunkIndex, chunkCount, totalEntryCount, categories, entries
        );
    }

    private static int readBoundedCount(RegistryFriendlyByteBuf buffer, int maximum, String label) {
        int count = buffer.readVarInt();
        if (count < 0 || count > maximum) {
            throw new IllegalArgumentException("Invalid " + label + " count in advancement snapshot: " + count);
        }
        return count;
    }

    public record CategoryData(ResourceLocation id, Advancement advancement) {
    }

    public record EntryData(
            ResourceLocation id,
            Advancement advancement,
            ResourceLocation categoryRootId,
            boolean started,
            boolean done,
            List<String> completedCriteria
    ) {
        public EntryData {
            completedCriteria = List.copyOf(completedCriteria);
        }
    }

    public record Snapshot(
            long revision,
            List<CategoryData> categories,
            List<EntryData> entries
    ) {
        public Snapshot {
            categories = List.copyOf(categories);
            entries = List.copyOf(entries);
        }
    }
}
