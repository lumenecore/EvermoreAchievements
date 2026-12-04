package ru.lumenecore.network;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import ru.lumenecore.mixin.PlayerAdvancementsAccessor;
import ru.lumenecore.achievement.AdditionalAchievementEvents;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;


public final class AdvancementSyncServer {
    private static final int ENTRIES_PER_SNAPSHOT_PACKET = 64;
    private static final int SNAPSHOT_PACKETS_PER_TICK = 4;
    private static final int PROGRESS_UPDATES_PER_PACKET = 128;
    private static final int PROGRESS_PACKETS_PER_TICK = 8;
    private static final int MAX_SNAPSHOT_CHUNKS = 16_384;
    private static final List<String> VANILLA_ROOT_ORDER = List.of(
            "story/root", "nether/root", "end/root", "adventure/root", "husbandry/root"
    );
    private static final List<String> EVERMORE_ROOT_ORDER = List.of(
            "exploration/root", "adventures/root", "farming/root",
            "craft/root", "collections/root", "challenges/root"
    );

    
    private static final Map<UUID, Set<ResourceLocation>> DIRTY_PROGRESS = new HashMap<>();
    private static final Set<UUID> SNAPSHOT_REQUESTED = new HashSet<>();
    private static final Map<UUID, PendingSnapshot> SNAPSHOT_SENDS = new HashMap<>();
    private static final AtomicLong REVISION = new AtomicLong();

    
    private static AdvancementTree cachedTree;
    private static List<AdvancementSnapshotPayload.CategoryData> cachedCategories = List.of();
    private static List<CatalogEntry> cachedCatalog = List.of();

    private AdvancementSyncServer() {
    }

    public static void register() {
        PayloadTypeRegistry.playS2C().register(
                AdvancementSnapshotPayload.TYPE,
                AdvancementSnapshotPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.playS2C().register(
                AdvancementProgressPayload.TYPE,
                AdvancementProgressPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.playC2S().register(
                AdvancementSnapshotRequestPayload.TYPE,
                AdvancementSnapshotRequestPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.playC2S().register(
                InventoryOpenedPayload.TYPE,
                InventoryOpenedPayload.STREAM_CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                InventoryOpenedPayload.TYPE,
                (payload, context) -> AdditionalAchievementEvents.onInventoryOpened(context.player())
        );

        ServerPlayNetworking.registerGlobalReceiver(
                AdvancementSnapshotRequestPayload.TYPE,
                (payload, context) -> {
                    ServerPlayer player = context.player();
                    if (ServerPlayNetworking.canSend(player, AdvancementSnapshotPayload.TYPE)
                            && SNAPSHOT_REQUESTED.add(player.getUUID())) {
                        sendFullSnapshot(player);
                    }
                }
        );

        
        
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                DIRTY_PROGRESS.remove(handler.player.getUUID())
        );

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID playerId = handler.player.getUUID();
            DIRTY_PROGRESS.remove(playerId);
            SNAPSHOT_REQUESTED.remove(playerId);
            SNAPSHOT_SENDS.remove(playerId);
        });

        ServerTickEvents.END_SERVER_TICK.register(AdvancementSyncServer::tick);

        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> {
            if (success) {
                invalidateCatalog();
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    DIRTY_PROGRESS.remove(player.getUUID());
                    sendFullSnapshot(player);
                }
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            DIRTY_PROGRESS.clear();
            SNAPSHOT_REQUESTED.clear();
            SNAPSHOT_SENDS.clear();
            invalidateCatalog();
        });
    }

    
    public static void markProgressDirty(ServerPlayer player, AdvancementHolder advancement) {
        if (player == null || player.isRemoved() || advancement == null) {
            return;
        }
        DIRTY_PROGRESS.computeIfAbsent(player.getUUID(), ignored -> new HashSet<>())
                .add(advancement.id());
    }

    private static void tick(MinecraftServer server) {
        flushSnapshotChunks(server);
        flushDirtyProgress(server);
    }

    private static void flushSnapshotChunks(MinecraftServer server) {
        if (SNAPSHOT_SENDS.isEmpty()) {
            return;
        }

        var iterator = SNAPSHOT_SENDS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, PendingSnapshot> pendingEntry = iterator.next();
            ServerPlayer player = server.getPlayerList().getPlayer(pendingEntry.getKey());
            if (player == null) {
                iterator.remove();
                SNAPSHOT_REQUESTED.remove(pendingEntry.getKey());
                DIRTY_PROGRESS.remove(pendingEntry.getKey());
                continue;
            }
            if (!ServerPlayNetworking.canSend(player, AdvancementSnapshotPayload.TYPE)) {
                iterator.remove();
                SNAPSHOT_REQUESTED.remove(pendingEntry.getKey());
                continue;
            }

            PendingSnapshot pending = pendingEntry.getValue();
            int sentThisTick = 0;
            while (pending.nextChunkIndex < pending.chunkCount
                    && sentThisTick < SNAPSHOT_PACKETS_PER_TICK) {
                int chunkIndex = pending.nextChunkIndex++;
                int from = chunkIndex * ENTRIES_PER_SNAPSHOT_PACKET;
                int to = Math.min(pending.snapshot.entries.size(), from + ENTRIES_PER_SNAPSHOT_PACKET);
                List<AdvancementSnapshotPayload.EntryData> entries =
                        pending.snapshot.entries.subList(from, to);
                List<AdvancementSnapshotPayload.CategoryData> categories = chunkIndex == 0
                        ? pending.snapshot.categories
                        : List.of();

                ServerPlayNetworking.send(player, new AdvancementSnapshotPayload(
                        pending.revision,
                        chunkIndex,
                        pending.chunkCount,
                        pending.snapshot.entries.size(),
                        categories,
                        entries
                ));
                sentThisTick++;
            }

            if (pending.nextChunkIndex >= pending.chunkCount) {
                iterator.remove();
            }
        }
    }

    private static void flushDirtyProgress(MinecraftServer server) {
        if (DIRTY_PROGRESS.isEmpty()) {
            return;
        }

        
        
        
        Map<UUID, List<ResourceLocation>> pending = new HashMap<>();
        int maxUpdatesThisTick = PROGRESS_UPDATES_PER_PACKET * PROGRESS_PACKETS_PER_TICK;
        var dirtyIterator = DIRTY_PROGRESS.entrySet().iterator();
        while (dirtyIterator.hasNext()) {
            Map.Entry<UUID, Set<ResourceLocation>> entry = dirtyIterator.next();
            UUID playerId = entry.getKey();
            if (SNAPSHOT_SENDS.containsKey(playerId)) {
                continue;
            }

            ServerPlayer player = server.getPlayerList().getPlayer(playerId);
            if (player == null || !ServerPlayNetworking.canSend(player, AdvancementProgressPayload.TYPE)) {
                dirtyIterator.remove();
                continue;
            }

            Set<ResourceLocation> dirtyIds = entry.getValue();
            List<ResourceLocation> selectedIds = new ArrayList<>(Math.min(dirtyIds.size(), maxUpdatesThisTick));
            var idIterator = dirtyIds.iterator();
            while (idIterator.hasNext() && selectedIds.size() < maxUpdatesThisTick) {
                selectedIds.add(idIterator.next());
                idIterator.remove();
            }
            if (dirtyIds.isEmpty()) {
                dirtyIterator.remove();
            }
            if (!selectedIds.isEmpty()) {
                pending.put(playerId, selectedIds);
            }
        }
        if (pending.isEmpty()) {
            return;
        }

        for (Map.Entry<UUID, List<ResourceLocation>> playerUpdates : pending.entrySet()) {
            ServerPlayer player = server.getPlayerList().getPlayer(playerUpdates.getKey());
            if (player == null) {
                continue;
            }

            List<AdvancementProgressPayload.ProgressData> updates = new ArrayList<>();
            Map<AdvancementHolder, AdvancementProgress> progressMap =
                    ((PlayerAdvancementsAccessor) player.getAdvancements()).evermore$getServerProgress();
            for (ResourceLocation advancementId : playerUpdates.getValue()) {
                AdvancementHolder holder = server.getAdvancements().get(advancementId);
                if (holder == null || holder.value().isRoot() || holder.value().display().isEmpty()) {
                    continue;
                }

                AdvancementProgress progress = progressMap.get(holder);
                Set<String> completedCriteria = new HashSet<>();
                if (progress != null) {
                    for (String criterion : progress.getCompletedCriteria()) {
                        completedCriteria.add(criterion);
                    }
                }

                updates.add(new AdvancementProgressPayload.ProgressData(
                        advancementId,
                        progress != null && progress.hasProgress(),
                        progress != null && progress.isDone(),
                        List.copyOf(completedCriteria)
                ));
            }

            for (int from = 0; from < updates.size(); from += PROGRESS_UPDATES_PER_PACKET) {
                int to = Math.min(updates.size(), from + PROGRESS_UPDATES_PER_PACKET);
                ServerPlayNetworking.send(player, new AdvancementProgressPayload(
                        REVISION.incrementAndGet(),
                        updates.subList(from, to)
                ));
            }
        }
    }

    private static void sendFullSnapshot(ServerPlayer player) {
        if (!ServerPlayNetworking.canSend(player, AdvancementSnapshotPayload.TYPE)) {
            return;
        }
        
        
        SNAPSHOT_REQUESTED.add(player.getUUID());

        
        DIRTY_PROGRESS.remove(player.getUUID());
        SnapshotData snapshot = createSnapshot(player);
        int chunkCount = Math.max(1,
                (int) Math.ceil(snapshot.entries.size() / (double) ENTRIES_PER_SNAPSHOT_PACKET));
        if (chunkCount > MAX_SNAPSHOT_CHUNKS) {
            throw new IllegalStateException("Advancement catalog is too large to synchronize: " + snapshot.entries.size());
        }

        SNAPSHOT_SENDS.put(player.getUUID(), new PendingSnapshot(
                REVISION.incrementAndGet(), snapshot, chunkCount
        ));
    }

    
    private static void invalidateCatalog() {
        cachedTree = null;
        cachedCategories = List.of();
        cachedCatalog = List.of();
    }

    private static SnapshotData createSnapshot(ServerPlayer player) {
        AdvancementTree tree = player.serverLevel().getServer().getAdvancements().tree();
        ensureCatalogCache(tree);

        Map<AdvancementHolder, AdvancementProgress> progressMap =
                ((PlayerAdvancementsAccessor) player.getAdvancements()).evermore$getServerProgress();
        List<AdvancementSnapshotPayload.EntryData> entries = new ArrayList<>(cachedCatalog.size());
        for (CatalogEntry catalogEntry : cachedCatalog) {
            AdvancementProgress progress = progressMap.get(catalogEntry.holder);
            Set<String> completed = new HashSet<>();
            if (progress != null) {
                for (String criterion : progress.getCompletedCriteria()) {
                    completed.add(criterion);
                }
            }

            entries.add(new AdvancementSnapshotPayload.EntryData(
                    catalogEntry.holder.id(),
                    catalogEntry.advancement,
                    catalogEntry.categoryRootId,
                    progress != null && progress.hasProgress(),
                    progress != null && progress.isDone(),
                    List.copyOf(completed)
            ));
        }

        return new SnapshotData(cachedCategories, entries);
    }

    private static void ensureCatalogCache(AdvancementTree tree) {
        if (cachedTree == tree) {
            return;
        }

        List<AdvancementNode> roots = new ArrayList<>();
        for (AdvancementNode root : tree.roots()) {
            ResourceLocation id = root.holder().id();
            if (root.advancement().display().isPresent()) {
                roots.add(root);
            }
        }

        roots.sort(Comparator
                .comparingInt((AdvancementNode node) -> vanillaRootGroup(node.holder().id()))
                .thenComparingInt(node -> categoryOrder(node.holder().id()))
                .thenComparing(node -> node.advancement().display()
                        .map(display -> display.getTitle().getString()).orElse(""),
                        String.CASE_INSENSITIVE_ORDER)
                .thenComparing(node -> node.holder().id().toString()));

        List<AdvancementSnapshotPayload.CategoryData> categories = new ArrayList<>(roots.size());
        Map<AdvancementHolder, ResourceLocation> categoryByAdvancement = new HashMap<>();
        for (AdvancementNode root : roots) {
            ResourceLocation categoryId = root.holder().id();
            categories.add(new AdvancementSnapshotPayload.CategoryData(categoryId, root.advancement()));
            mapCategory(root, categoryId, categoryByAdvancement);
        }

        List<CatalogEntry> catalog = new ArrayList<>();
        for (AdvancementNode node : tree.nodes()) {
            AdvancementHolder holder = node.holder();
            Advancement advancement = node.advancement();
            if (advancement.isRoot() || advancement.display().isEmpty()) {
                continue;
            }
            catalog.add(new CatalogEntry(
                    holder, advancement, categoryByAdvancement.get(holder)
            ));
        }
        catalog.sort(Comparator.comparing(entry -> entry.holder.id().toString()));

        cachedTree = tree;
        cachedCategories = List.copyOf(categories);
        cachedCatalog = List.copyOf(catalog);
    }

    private static int vanillaRootGroup(ResourceLocation id) {
        return "minecraft".equals(id.getNamespace()) && VANILLA_ROOT_ORDER.contains(id.getPath()) ? 0 : 1;
    }

    private static int categoryOrder(ResourceLocation id) {
        if ("minecraft".equals(id.getNamespace())) {
            int vanillaIndex = VANILLA_ROOT_ORDER.indexOf(id.getPath());
            if (vanillaIndex >= 0) {
                return vanillaIndex;
            }
        }
        if ("evermoreachievements".equals(id.getNamespace())) {
            int evermoreIndex = EVERMORE_ROOT_ORDER.indexOf(id.getPath());
            if (evermoreIndex >= 0) {
                return evermoreIndex;
            }
        }
        return Integer.MAX_VALUE;
    }

    private static void mapCategory(
            AdvancementNode root,
            ResourceLocation categoryId,
            Map<AdvancementHolder, ResourceLocation> output
    ) {
        
        Deque<AdvancementNode> pending = new ArrayDeque<>();
        pending.push(root);
        while (!pending.isEmpty()) {
            AdvancementNode node = pending.pop();
            output.put(node.holder(), categoryId);
            for (AdvancementNode child : node.children()) {
                pending.push(child);
            }
        }
    }

    private record CatalogEntry(
            AdvancementHolder holder,
            Advancement advancement,
            ResourceLocation categoryRootId
    ) {
    }

    private record SnapshotData(
            List<AdvancementSnapshotPayload.CategoryData> categories,
            List<AdvancementSnapshotPayload.EntryData> entries
    ) {
        private SnapshotData {
            categories = List.copyOf(categories);
            entries = List.copyOf(entries);
        }
    }

    private static final class PendingSnapshot {
        private final long revision;
        private final SnapshotData snapshot;
        private final int chunkCount;
        private int nextChunkIndex;

        private PendingSnapshot(long revision, SnapshotData snapshot, int chunkCount) {
            this.revision = revision;
            this.snapshot = snapshot;
            this.chunkCount = chunkCount;
        }
    }
}
