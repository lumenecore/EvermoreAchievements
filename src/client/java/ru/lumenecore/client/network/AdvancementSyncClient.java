package ru.lumenecore.client.network;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.resources.ResourceLocation;
import ru.lumenecore.client.screen.EvermoreAchievementsScreen;
import ru.lumenecore.network.AdvancementProgressPayload;
import ru.lumenecore.network.AdvancementSnapshotRequestPayload;
import ru.lumenecore.network.AdvancementSnapshotPayload;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public final class AdvancementSyncClient {
    private static long assemblingRevision = Long.MIN_VALUE;
    private static long latestAppliedRevision = Long.MIN_VALUE;
    private static int expectedChunkCount;
    private static int expectedEntryCount;
    private static int requestRetryTicks;
    private static boolean receivedCategories;
    private static List<AdvancementSnapshotPayload.CategoryData> categories = List.of();
    private static final Map<Integer, List<AdvancementSnapshotPayload.EntryData>> chunks = new HashMap<>();
    private static final Map<ResourceLocation, PendingProgress> pendingProgress = new HashMap<>();
    private static final Map<ResourceLocation, Integer> currentEntryIndexes = new HashMap<>();
    private static AdvancementSnapshotPayload.Snapshot currentSnapshot;

    private AdvancementSyncClient() {
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(
                AdvancementSnapshotPayload.TYPE,
                (payload, context) -> context.client().execute(() -> receiveSnapshotChunk(payload))
        );
        ClientPlayNetworking.registerGlobalReceiver(
                AdvancementProgressPayload.TYPE,
                (payload, context) -> context.client().execute(() -> receiveProgress(payload))
        );

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            clear();
            if (client.getSingleplayerServer() == null) {
                requestSnapshot();
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> clear());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getConnection() == null
                    || client.getSingleplayerServer() != null
                    || currentSnapshot != null) {
                return;
            }
            requestRetryTicks++;
            if (requestRetryTicks >= 20) {
                requestRetryTicks = 0;
                requestSnapshot();
            }
        });
    }

    public static AdvancementSnapshotPayload.Snapshot getSnapshot() {
        return currentSnapshot;
    }

    private static void requestSnapshot() {
        
        
        if (ClientPlayNetworking.canSend(AdvancementSnapshotRequestPayload.TYPE)) {
            ClientPlayNetworking.send(new AdvancementSnapshotRequestPayload());
        }
    }

    private static void receiveSnapshotChunk(AdvancementSnapshotPayload payload) {
        if (payload.revision() < assemblingRevision || payload.revision() < latestAppliedRevision) {
            return;
        }

        if (payload.revision() != assemblingRevision) {
            beginAssembly(payload);
        }

        if (payload.chunkCount() != expectedChunkCount
                || payload.totalEntryCount() != expectedEntryCount) {
            clearAssembly();
            return;
        }

        if (payload.chunkIndex() == 0) {
            categories = payload.categories();
            receivedCategories = true;
        }
        chunks.putIfAbsent(payload.chunkIndex(), payload.entries());

        if (chunks.size() != expectedChunkCount || !receivedCategories) {
            return;
        }

        List<AdvancementSnapshotPayload.EntryData> entries = new ArrayList<>(expectedEntryCount);
        for (int index = 0; index < expectedChunkCount; index++) {
            List<AdvancementSnapshotPayload.EntryData> chunk = chunks.get(index);
            if (chunk == null) {
                return;
            }
            entries.addAll(chunk);
        }

        if (entries.size() != expectedEntryCount) {
            clearAssembly();
            return;
        }

        long completedSnapshotRevision = assemblingRevision;
        currentSnapshot = new AdvancementSnapshotPayload.Snapshot(
                completedSnapshotRevision, categories, entries
        );
        rebuildEntryIndexes(entries);
        latestAppliedRevision = completedSnapshotRevision;
        clearAssembly();
        applyPendingProgress();
        EvermoreAchievementsScreen.markAdvancementsDirty();
    }

    private static void receiveProgress(AdvancementProgressPayload payload) {
        if (assemblingRevision == Long.MIN_VALUE && payload.revision() <= latestAppliedRevision) {
            return;
        }
        for (AdvancementProgressPayload.ProgressData update : payload.updates()) {
            PendingProgress previous = pendingProgress.get(update.id());
            if (previous == null || payload.revision() > previous.revision) {
                pendingProgress.put(update.id(), new PendingProgress(payload.revision(), update));
            }
        }

        
        
        
        if (currentSnapshot != null
                && assemblingRevision == Long.MIN_VALUE
                && payload.revision() > latestAppliedRevision) {
            applyPendingProgress();
        }
    }

    private static void applyPendingProgress() {
        if (currentSnapshot == null || pendingProgress.isEmpty()) {
            return;
        }

        List<AdvancementSnapshotPayload.EntryData> updatedEntries =
                new ArrayList<>(currentSnapshot.entries());
        boolean changed = false;
        long appliedRevision = latestAppliedRevision;

        for (Map.Entry<ResourceLocation, PendingProgress> pending : pendingProgress.entrySet()) {
            PendingProgress value = pending.getValue();
            if (value.revision <= latestAppliedRevision) {
                continue;
            }

            Integer index = currentEntryIndexes.get(pending.getKey());
            if (index == null || index < 0 || index >= updatedEntries.size()) {
                
                appliedRevision = Math.max(appliedRevision, value.revision);
                continue;
            }

            AdvancementSnapshotPayload.EntryData previous = updatedEntries.get(index);
            AdvancementProgressPayload.ProgressData update = value.data;
            updatedEntries.set(index, new AdvancementSnapshotPayload.EntryData(
                    previous.id(),
                    previous.advancement(),
                    previous.categoryRootId(),
                    update.started(),
                    update.done(),
                    update.completedCriteria()
            ));
            changed = true;
            appliedRevision = Math.max(appliedRevision, value.revision);
        }

        long revisionToApply = appliedRevision;
        pendingProgress.entrySet().removeIf(entry -> entry.getValue().revision <= revisionToApply);
        latestAppliedRevision = Math.max(latestAppliedRevision, revisionToApply);

        if (changed) {
            currentSnapshot = new AdvancementSnapshotPayload.Snapshot(
                    latestAppliedRevision,
                    currentSnapshot.categories(),
                    updatedEntries
            );
            EvermoreAchievementsScreen.markAdvancementsDirty();
        }
    }

    private static void rebuildEntryIndexes(List<AdvancementSnapshotPayload.EntryData> entries) {
        currentEntryIndexes.clear();
        for (int index = 0; index < entries.size(); index++) {
            currentEntryIndexes.put(entries.get(index).id(), index);
        }
    }

    private static void beginAssembly(AdvancementSnapshotPayload payload) {
        assemblingRevision = payload.revision();
        expectedChunkCount = payload.chunkCount();
        expectedEntryCount = payload.totalEntryCount();
        categories = List.of();
        receivedCategories = false;
        chunks.clear();
        
    }

    private static void clearAssembly() {
        assemblingRevision = Long.MIN_VALUE;
        expectedChunkCount = 0;
        expectedEntryCount = 0;
        receivedCategories = false;
        categories = List.of();
        chunks.clear();
    }

    private static void clear() {
        clearAssembly();
        latestAppliedRevision = Long.MIN_VALUE;
        requestRetryTicks = 0;
        pendingProgress.clear();
        currentEntryIndexes.clear();
        currentSnapshot = null;
        EvermoreAchievementsScreen.markAdvancementsDirty();
    }

    private record PendingProgress(long revision, AdvancementProgressPayload.ProgressData data) {
    }
}
