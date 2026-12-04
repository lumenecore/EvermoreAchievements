package ru.lumenecore.client.screen;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;
import ru.lumenecore.client.mixin.ClientAdvancementsAccessor;
import ru.lumenecore.client.mixin.PlayerAdvancementsAccessor;
import ru.lumenecore.client.network.AdvancementSyncClient;
import ru.lumenecore.network.AdvancementSnapshotPayload;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.TreeSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;








public final class EvermoreAchievementsScreen extends Screen {
    private static final ResourceLocation BACKGROUND = texture("background");

    private static final ResourceLocation CARD_UNSTARTED = texture("unstarted");
    private static final ResourceLocation CARD_IN_PROGRESS = texture("in_progress");
    private static final ResourceLocation CARD_COMPLETED = texture("completed");

    
    private static final ResourceLocation REQUIREMENT_COMPLETED = texture("requirements/requirement_completed");
    private static final ResourceLocation REQUIREMENT_UNCOMPLETED = texture("requirements/requirement_uncompleted");

    private static final ResourceLocation MOD_TAB = texture("layout/mod_tab");
    private static final ResourceLocation MOD_TAB_HOVER = texture("layout/mod_tab_hover");
    private static final ResourceLocation MOD_TAB_SELECTED = texture("layout/mod_tab_selected");
    private static final ResourceLocation SEARCH_FIELD = texture("layout/search_field");
    private static final ResourceLocation SIDEBAR_COMPACT = texture("layout/sidebar_compact");
    private static final ResourceLocation SIDEBAR_COMPACT_HOVER = texture("layout/sidebar_compact_hover");
    private static final ResourceLocation SIDEBAR_COMPACT_SELECTED = texture("layout/sidebar_compact_selected");

    private static final ResourceLocation ACHIEVEMENT_PROGRESS_ZERO = texture("progress_badges/zero");
    private static final ResourceLocation ACHIEVEMENT_PROGRESS_PARTIAL = texture("progress_badges/in_progress");
    private static final ResourceLocation ACHIEVEMENT_PROGRESS_COMPLETED = texture("progress_badges/completed");

    private static final ResourceLocation ALL_CATEGORY_ID = ResourceLocation.fromNamespaceAndPath(
            "evermoreachievements", "all"
    );

    private static final int CARD_HEIGHT = 54;
    private static final int CARD_ICON_AREA_WIDTH = 54;
    private static final int CARD_ICON_SIZE = 32;
    private static final float CARD_ICON_SCALE = 2.0F;
    private static final int REQUIREMENT_CARD_HEIGHT = 40;
    private static final int REQUIREMENT_ICON_AREA_WIDTH = 40;
    private static final int REQUIREMENT_ICON_SIZE = 24;
    private static final int REQUIREMENT_TEXT_LEFT_INSET = 49;
    private static final int REQUIREMENT_TEXT_RIGHT_INSET = 8;
    private static final int REQUIREMENT_MAX_TEXT_LINES = 2;
    private static final int CARD_LINE_HEIGHT = 9;
    private static final int CARD_MAX_VISIBLE_DESCRIPTION_LINES = 3;
    private static final long CARD_HOVER_SCROLL_DELAY_MS = 450L;
    private static final double CARD_HOVER_SCROLL_MILLIS_PER_LINE = 700.0;
    private static final int CARD_GAP = 5;
    private static final int GRID_COLUMNS = 3;
    private static final int REQUIREMENT_COLUMNS = 4;

    private static final int OUTER_MARGIN = 8;
    private static final int MOD_TAB_TOP = 8;
    private static final int MOD_TAB_HEIGHT = 28;
    private static final int MOD_TAB_GAP = 6;
    private static final int TOOLBAR_TOP = 42;
    private static final int TOOLBAR_HEIGHT = 24;
    private static final int TOOLBAR_CONTROL_GAP = 6;
    private static final int SEARCH_FIELD_TEXT_INSET = 10;
    private static final int SIDEBAR_COMPACT_WIDTH = 40;
    private static final int SIDEBAR_ROW_HEIGHT = 40;
    private static final int SIDEBAR_ROW_GAP = 4;
    private static final int SIDEBAR_GAP = 10;
    private static final int SIDEBAR_ICON_LEFT_INSET = 12;
    private static final int SIDEBAR_ICON_SIZE = 16;
    private static final int SIDEBAR_ICON_TO_TEXT_GAP = 7;
    private static final int SIDEBAR_TEXT_RIGHT_INSET = 12;
    private static final int SIDEBAR_TEXTURE_EDGE = 5;
    private static final int MOD_TAB_TEXTURE_WIDTH = 256;
    private static final int MOD_TAB_TEXTURE_HEIGHT = 40;
    private static final int SEARCH_TEXTURE_WIDTH = 256;
    private static final int SEARCH_TEXTURE_HEIGHT = 32;
    private static final int SEARCH_TEXTURE_SAFE_EDGE = 5;
    private static final int SIDEBAR_TEXTURE_WIDTH = 40;
    private static final int SIDEBAR_TEXTURE_HEIGHT = 40;
    private static final int PROGRESS_BADGE_TEXTURE_WIDTH = 128;
    private static final int PROGRESS_BADGE_TEXTURE_HEIGHT = 20;
    private static final int PROGRESS_BADGE_HEIGHT = 20;
    private static final int PROGRESS_BADGE_EDGE = 5;
    private static final int PROGRESS_BADGE_TEXT_OFFSET_Y = 1;

    
    
    private static final int CARD_TEXTURE_WIDTH = 256;
    private static final int CARD_TEXTURE_HEIGHT = CARD_HEIGHT;
    
    
    private static final int REQUIREMENT_TEXTURE_WIDTH = 256;
    private static final int REQUIREMENT_TEXTURE_HEIGHT = REQUIREMENT_CARD_HEIGHT;
    private static final int REQUIREMENT_TEXTURE_RIGHT_EDGE = 5;
    private static final int BACKGROUND_TEXTURE_WIDTH = 16;
    private static final int BACKGROUND_TEXTURE_HEIGHT = 16;

    private static final int COLOR_TEXT = 0xFFF0F0F0;
    private static final int COLOR_MUTED = 0xFFB5B5B5;
    private static final int COLOR_COMPLETE = 0xFF9BC7A5;
    private static final int COLOR_PROGRESS = 0xFFE0C18A;
    private static final int MOD_TAB_PROGRESS_TINT = 0x3337FF00; 
    private static final int SIDEBAR_DIM_MAX_ALPHA = 0x40; 

    private static final List<String> ROOT_ORDER = List.of(
            "story/root", "nether/root", "end/root", "adventure/root", "husbandry/root"
    );
    private static final List<String> EVERMORE_ROOT_ORDER = List.of(
            "exploration/root", "adventures/root", "farming/root",
            "craft/root", "collections/root", "challenges/root"
    );
    private static final int MOD_TAB_MIN_WIDTH = 100;
    private static final int MOD_TAB_MAX_WIDTH = 220;
    private static final Map<String, Optional<ResourceLocation>> MOD_ICON_TEXTURE_CACHE = new HashMap<>();

    private static volatile boolean advancementsDirty = true;
    private static String lastSelectedNamespace = "minecraft";

    private final Screen parent;
    private final List<AchievementCategory> categories = new ArrayList<>();
    private final List<AchievementEntry> allAchievements = new ArrayList<>();
    private final Map<ResourceLocation, OpaqueTextureMask> modTabOpaqueMasks = new HashMap<>();
    private final Map<String, ModTabInfo> modTabInfoCache = new HashMap<>();
    private final Map<String, Optional<ModContainer>> modContainerCache = new HashMap<>();

    @Nullable
    private EditBox searchBox;
    private String searchValue = "";
    private int searchFieldWidth;
    private String selectedNamespace = lastSelectedNamespace;
    private String selectedSidebarKey = lastSelectedNamespace + ":all";
    private int sidebarX;
    private int sidebarRight;
    private boolean sidebarExpanded;
    private float sidebarAnimationProgress;
    private long sidebarAnimationLastUpdateMillis = -1L;
    @Nullable
    private ClientPacketListener lastConnection;
    @Nullable
    private IntegratedServer snapshotServer;

    private boolean snapshotInFlight;
    private boolean removed;
    private boolean dataLoaded;
    private long clientTickCounter;
    private long lastSnapshotRequestTick = -100;
    private long lastAppliedNetworkRevision = Long.MIN_VALUE;

    private int panelX;
    private int panelWidth;
    private int contentTop;
    private int contentBottom;
    private int contentLeft;
    private int contentRight;
    private double listScroll;
    private double targetListScroll;
    private int maxListScroll;
    @Nullable
    private ResourceLocation hoveredAchievementId;
    private long hoveredAchievementSinceMillis;
    private double tabScroll;
    private double targetTabScroll;
    private int maxTabScroll;
    private boolean revealSelectedTab = true;

    public EvermoreAchievementsScreen(@Nullable Screen parent) {
        super(Component.translatable("gui.evermoreachievements.title"));
        this.parent = parent;
    }

    public static void markAdvancementsDirty() {
        advancementsDirty = true;
    }

    @Override
    protected void init() {
        super.init();
        removed = false;
        revealSelectedTab = true;
        refreshAdvancementsIfNeeded(true);

        int searchTextY = TOOLBAR_TOP + (TOOLBAR_HEIGHT - font.lineHeight) / 2;
        searchBox = new EditBox(font, OUTER_MARGIN + SEARCH_FIELD_TEXT_INSET, searchTextY,
                Math.max(1, width - OUTER_MARGIN * 2 - SEARCH_FIELD_TEXT_INSET - 18), font.lineHeight,
                Component.translatable("gui.evermoreachievements.search"));
        searchBox.setBordered(false);
        searchBox.setMaxLength(100);
        searchBox.setTextColor(0xFFF0F0F0);
        searchBox.setTextColorUneditable(0xFFF0F0F0);
        searchBox.setValue(searchValue);
        
        searchBox.setHint(Component.empty());
        searchBox.setResponder(value -> {
            searchValue = value;
            updateLayout();
        });
        addRenderableWidget(searchBox);
        updateLayout();
    }

    @Override
    public void tick() {
        super.tick();
        clientTickCounter++;
        refreshAdvancementsIfNeeded(false);
    }

    





    private void refreshAdvancementsIfNeeded(boolean force) {
        Minecraft minecraft = Minecraft.getInstance();
        IntegratedServer integratedServer = minecraft.getSingleplayerServer();

        
        if (integratedServer != null) {
            if (snapshotServer != integratedServer) {
                snapshotServer = integratedServer;
                snapshotInFlight = false;
                dataLoaded = false;
                categories.clear();
                allAchievements.clear();
                lastConnection = null;
                lastAppliedNetworkRevision = Long.MIN_VALUE;
            }

            boolean dirty = advancementsDirty;
            if (!snapshotInFlight && (force || !dataLoaded || dirty
                    || clientTickCounter - lastSnapshotRequestTick >= 20)) {
                requestIntegratedServerSnapshot(integratedServer);
            }
            advancementsDirty = false;
            return;
        }

        snapshotServer = null;
        snapshotInFlight = false;
        ClientPacketListener connection = minecraft.getConnection();
        AdvancementSnapshotPayload.Snapshot networkSnapshot = AdvancementSyncClient.getSnapshot();

        
        
        
        if (connection != null && networkSnapshot != null) {
            if (connection != lastConnection
                    || networkSnapshot.revision() != lastAppliedNetworkRevision
                    || advancementsDirty || !dataLoaded) {
                rebuildFromMultiplayerSnapshot(networkSnapshot);
                lastConnection = connection;
                lastAppliedNetworkRevision = networkSnapshot.revision();
                dataLoaded = true;
                updateLayout();
            }
        } else {
            
            
            int treeNodeCount = connection == null ? 0
                    : connection.getAdvancements().getTree().nodes().size();
            if (connection != lastConnection || treeNodeCount == 0 || advancementsDirty || !dataLoaded) {
                rebuildFromClient(connection);
                lastConnection = connection;
                lastAppliedNetworkRevision = Long.MIN_VALUE;
                dataLoaded = !categories.isEmpty() || connection == null;
                updateLayout();
            }
        }
        advancementsDirty = false;
    }

    private void rebuildFromMultiplayerSnapshot(AdvancementSnapshotPayload.Snapshot snapshot) {
        categories.clear();
        allAchievements.clear();

        Map<ResourceLocation, List<AchievementEntry>> entriesByCategory = new HashMap<>();
        for (AdvancementSnapshotPayload.CategoryData category : snapshot.categories()) {
            entriesByCategory.put(category.id(), new ArrayList<>());
        }

        for (AdvancementSnapshotPayload.EntryData data : snapshot.entries()) {
            DisplayInfo display = data.advancement().display().orElse(null);
            if (display == null) {
                continue;
            }

            AdvancementHolder holder = new AdvancementHolder(data.id(), data.advancement());
            ProgressSnapshot progress = new ProgressSnapshot(
                    data.started(), data.done(), Set.copyOf(data.completedCriteria())
            );
            AchievementEntry entry = new AchievementEntry(
                    holder, data.advancement(), display, progress, data.categoryRootId()
            );
            allAchievements.add(entry);

            List<AchievementEntry> categoryEntries = entriesByCategory.get(data.categoryRootId());
            if (categoryEntries != null) {
                categoryEntries.add(entry);
            }
        }

        allAchievements.sort(Comparator.comparing(
                entry -> getAchievementTitle(entry).getString(), String.CASE_INSENSITIVE_ORDER
        ));
        categories.add(new AchievementCategory(
                ALL_CATEGORY_ID,
                Component.translatable("gui.evermoreachievements.tab.all"),
                new ItemStack(Items.COMPASS),
                allAchievements,
                true
        ));

        for (AdvancementSnapshotPayload.CategoryData category : snapshot.categories()) {
            DisplayInfo display = category.advancement().display().orElse(null);
            if (display == null) {
                continue;
            }
            List<AchievementEntry> categoryEntries = entriesByCategory.getOrDefault(category.id(), List.of());
            categoryEntries.sort(Comparator.comparing(
                    entry -> getAchievementTitle(entry).getString(), String.CASE_INSENSITIVE_ORDER
            ));
            categories.add(new AchievementCategory(
                    category.id(), display.getTitle(), display.getIcon().copy(), categoryEntries, false
            ));
        }

        ensureSelectedNamespace();
    }

    private void requestIntegratedServerSnapshot(IntegratedServer server) {
        Minecraft minecraft = Minecraft.getInstance();
        if (snapshotInFlight || minecraft.player == null || removed) {
            return;
        }

        snapshotInFlight = true;
        lastSnapshotRequestTick = clientTickCounter;
        UUID playerId = minecraft.player.getUUID();

        server.execute(() -> {
            ServerSnapshot snapshot = createServerSnapshot(server, playerId);
            minecraft.execute(() -> {
                snapshotInFlight = false;
                if (removed || Minecraft.getInstance().getSingleplayerServer() != server
                        || snapshotServer != server || snapshot == null) {
                    return;
                }
                rebuildFromServerSnapshot(snapshot);
                dataLoaded = true;
                updateLayout();
            });
        });
    }

    @Nullable
    private static ServerSnapshot createServerSnapshot(IntegratedServer server, UUID playerId) {
        AdvancementTree tree = server.getAdvancements().tree();
        if (tree.nodes().isEmpty()) {
            return null;
        }

        ServerPlayer serverPlayer = server.getPlayerList().getPlayer(playerId);
        Map<AdvancementHolder, AdvancementProgress> serverProgress = Map.of();
        if (serverPlayer != null) {
            PlayerAdvancements advancements = serverPlayer.getAdvancements();
            serverProgress = new HashMap<>(((PlayerAdvancementsAccessor) advancements).evermore$getProgress());
        }

        List<AdvancementNode> roots = new ArrayList<>();
        for (AdvancementNode root : tree.roots()) {
            if (root.advancement().display().isPresent()) {
                roots.add(root);
            }
        }
        roots.sort(categoryRootComparator());

        Map<AdvancementHolder, ResourceLocation> categoryRootByHolder = new HashMap<>();
        for (AdvancementNode root : roots) {
            collectCategoryRootMapping(root, root.holder().id(), categoryRootByHolder);
        }

        Map<AdvancementHolder, AchievementEntry> entryMap = new HashMap<>();
        List<AchievementEntry> allEntries = new ArrayList<>();

        for (AdvancementNode node : tree.nodes()) {
            AdvancementHolder holder = node.holder();
            Advancement advancement = node.advancement();
            if (advancement.isRoot()) {
                continue;
            }

            DisplayInfo display = advancement.display().orElse(null);
            if (display == null) {
                continue;
            }

            ProgressSnapshot progress = ProgressSnapshot.from(serverProgress.get(holder));
            AchievementEntry entry = new AchievementEntry(
                    holder, advancement, display, progress, categoryRootByHolder.get(holder)
            );
            entryMap.put(holder, entry);
            allEntries.add(entry);
        }

        allEntries.sort(Comparator.comparing(
                entry -> getAchievementTitle(entry).getString(), String.CASE_INSENSITIVE_ORDER
        ));

        List<CategorySnapshot> categorySnapshots = new ArrayList<>();
        for (AdvancementNode root : roots) {
            DisplayInfo rootDisplay = root.advancement().display().orElseThrow();
            List<AchievementEntry> categoryEntries = new ArrayList<>();
            collectCategoryEntries(root, entryMap, categoryEntries);
            categoryEntries.sort(Comparator.comparing(
                    entry -> getAchievementTitle(entry).getString(), String.CASE_INSENSITIVE_ORDER
            ));
            categorySnapshots.add(new CategorySnapshot(
                    root.holder().id(), rootDisplay.getTitle(), rootDisplay.getIcon().copy(), categoryEntries
            ));
        }

        return new ServerSnapshot(allEntries, categorySnapshots);
    }

    private static void collectCategoryRootMapping(
            AdvancementNode root,
            ResourceLocation categoryRootId,
            Map<AdvancementHolder, ResourceLocation> output
    ) {
        Deque<AdvancementNode> pending = new ArrayDeque<>();
        pending.push(root);
        while (!pending.isEmpty()) {
            AdvancementNode node = pending.pop();
            output.put(node.holder(), categoryRootId);
            for (AdvancementNode child : node.children()) {
                pending.push(child);
            }
        }
    }

    private static void collectCategoryEntries(
            AdvancementNode root,
            Map<AdvancementHolder, AchievementEntry> entryMap,
            List<AchievementEntry> output
    ) {
        
        Deque<AdvancementNode> pending = new ArrayDeque<>();
        pending.push(root);
        while (!pending.isEmpty()) {
            AdvancementNode node = pending.pop();
            AchievementEntry entry = entryMap.get(node.holder());
            if (entry != null) {
                output.add(entry);
            }
            for (AdvancementNode child : node.children()) {
                pending.push(child);
            }
        }
    }

    private void rebuildFromServerSnapshot(ServerSnapshot snapshot) {
        categories.clear();
        allAchievements.clear();
        allAchievements.addAll(snapshot.allEntries);

        categories.add(new AchievementCategory(
                ALL_CATEGORY_ID,
                Component.translatable("gui.evermoreachievements.tab.all"),
                new ItemStack(Items.COMPASS),
                allAchievements,
                true
        ));

        for (CategorySnapshot categorySnapshot : snapshot.categories) {
            categories.add(new AchievementCategory(
                    categorySnapshot.id,
                    categorySnapshot.title,
                    categorySnapshot.icon,
                    categorySnapshot.entries,
                    false
            ));
        }

        ensureSelectedNamespace();
    }

    
    private void rebuildFromClient(@Nullable ClientPacketListener connection) {
        categories.clear();
        allAchievements.clear();

        if (connection == null) {
            ensureSelectedNamespace();
            return;
        }

        ClientAdvancements clientAdvancements = connection.getAdvancements();
        AdvancementTree tree = clientAdvancements.getTree();
        List<AdvancementNode> roots = new ArrayList<>();
        for (AdvancementNode root : tree.roots()) {
            if (root.advancement().display().isPresent()) {
                roots.add(root);
            }
        }

        roots.sort(categoryRootComparator());

        Map<AdvancementHolder, ResourceLocation> categoryRootByHolder = new HashMap<>();
        for (AdvancementNode root : roots) {
            collectCategoryRootMapping(root, root.holder().id(), categoryRootByHolder);
        }

        Map<AdvancementHolder, AchievementEntry> entryMap = new HashMap<>();
        Map<AdvancementHolder, AdvancementProgress> rawProgress =
                ((ClientAdvancementsAccessor) clientAdvancements).evermore$getProgress();

        for (AdvancementNode node : tree.nodes()) {
            AdvancementHolder holder = node.holder();
            Advancement advancement = node.advancement();
            if (advancement.isRoot()) {
                continue;
            }
            DisplayInfo display = advancement.display().orElse(null);
            if (display == null) {
                continue;
            }
            AchievementEntry entry = new AchievementEntry(
                    holder, advancement, display, ProgressSnapshot.from(rawProgress.get(holder)),
                    categoryRootByHolder.get(holder)
            );
            entryMap.put(holder, entry);
            allAchievements.add(entry);
        }

        allAchievements.sort(Comparator.comparing(
                entry -> getAchievementTitle(entry).getString(), String.CASE_INSENSITIVE_ORDER
        ));

        categories.add(new AchievementCategory(
                ALL_CATEGORY_ID,
                Component.translatable("gui.evermoreachievements.tab.all"),
                new ItemStack(Items.COMPASS),
                allAchievements,
                true
        ));

        for (AdvancementNode root : roots) {
            DisplayInfo display = root.advancement().display().orElse(null);
            if (display == null) {
                continue;
            }
            List<AchievementEntry> categoryEntries = new ArrayList<>();
            collectCategoryEntries(root, entryMap, categoryEntries);
            categoryEntries.sort(Comparator.comparing(
                    entry -> getAchievementTitle(entry).getString(), String.CASE_INSENSITIVE_ORDER
            ));
            categories.add(new AchievementCategory(
                    root.holder().id(), display.getTitle(), display.getIcon().copy(), categoryEntries, false
            ));
        }

        ensureSelectedNamespace();
    }

    private void ensureSelectedNamespace() {
        Set<String> availableNamespaces = new TreeSet<>();
        for (AchievementCategory category : categories) {
            if (!category.all) {
                availableNamespaces.add(category.id.getNamespace());
            }
        }
        for (AchievementEntry entry : allAchievements) {
            availableNamespaces.add(entry.holder.id().getNamespace());
        }

        if (!availableNamespaces.contains(selectedNamespace)) {
            String previousNamespace = selectedNamespace;
            if (availableNamespaces.contains("minecraft")) {
                selectedNamespace = "minecraft";
            } else if (availableNamespaces.contains("evermoreachievements")) {
                selectedNamespace = "evermoreachievements";
            } else if (!availableNamespaces.isEmpty()) {
                selectedNamespace = availableNamespaces.iterator().next();
            }
            selectedSidebarKey = selectedNamespace + ":all";
            revealSelectedTab = !previousNamespace.equals(selectedNamespace);
        }

        boolean sidebarSelectionExists = selectedSidebarKey.equals(selectedNamespace + ":all");
        if (!sidebarSelectionExists) {
            for (AchievementCategory category : categories) {
                if (!category.all && category.id.getNamespace().equals(selectedNamespace)
                        && category.id.toString().equals(selectedSidebarKey)) {
                    sidebarSelectionExists = true;
                    break;
                }
            }
        }
        if (!sidebarSelectionExists) {
            selectedSidebarKey = selectedNamespace + ":all";
        }

        lastSelectedNamespace = selectedNamespace;
    }

    private static Comparator<AdvancementNode> categoryRootComparator() {
        return Comparator
                .comparingInt((AdvancementNode node) -> rootNamespaceOrder(node.holder().id()))
                .thenComparingInt(node -> categoryOrder(node.holder().id()))
                .thenComparing(node -> node.advancement().display()
                        .map(display -> display.getTitle().getString()).orElse(""),
                        String.CASE_INSENSITIVE_ORDER)
                .thenComparing(node -> node.holder().id().toString());
    }

    private static int rootNamespaceOrder(ResourceLocation id) {
        if ("minecraft".equals(id.getNamespace())) {
            return 0;
        }
        if ("evermoreachievements".equals(id.getNamespace())) {
            return 1;
        }
        return 2;
    }

    private static int categoryOrder(ResourceLocation id) {
        if ("minecraft".equals(id.getNamespace())) {
            int index = ROOT_ORDER.indexOf(id.getPath());
            return index >= 0 ? index : Integer.MAX_VALUE;
        }
        if ("evermoreachievements".equals(id.getNamespace())) {
            int index = EVERMORE_ROOT_ORDER.indexOf(id.getPath());
            return index >= 0 ? index : Integer.MAX_VALUE;
        }
        return Integer.MAX_VALUE;
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(
                "evermoreachievements", "textures/gui/" + name + ".png"
        );
    }

    private void updateLayout() {
        int toolbarContentWidth = Math.max(4, width - OUTER_MARGIN * 2);
        int toolbarShareWidth = Math.max(4, toolbarContentWidth - TOOLBAR_CONTROL_GAP);
        
        searchFieldWidth = Math.max(1, Math.round(toolbarShareWidth * 0.65F * 0.75F));

        sidebarX = OUTER_MARGIN;
        sidebarRight = sidebarX + SIDEBAR_COMPACT_WIDTH;

        
        contentLeft = sidebarRight + SIDEBAR_GAP;
        contentRight = Math.max(contentLeft + 4, width - OUTER_MARGIN);
        contentTop = 76;
        contentBottom = Math.max(contentTop + 1, height - OUTER_MARGIN);

        if (searchBox != null) {
            searchBox.setX(OUTER_MARGIN + SEARCH_FIELD_TEXT_INSET);
            
            
            searchBox.setY(TOOLBAR_TOP + (TOOLBAR_HEIGHT - font.lineHeight) / 2);
            searchBox.setWidth(Math.max(1, searchFieldWidth - SEARCH_FIELD_TEXT_INSET - 18));
            searchBox.setHeight(font.lineHeight);
        }

        int cardWidth = getGridCardWidth();
        int cardHeight = getScaledCardHeight(cardWidth);
        int rows = (int) Math.ceil(getSelectedEntries().size() / (double) GRID_COLUMNS);
        int contentHeight = rows == 0 ? 0 : rows * cardHeight + (rows - 1) * CARD_GAP;
        maxListScroll = Math.max(0, contentHeight - (contentBottom - contentTop));
        listScroll = clamp(listScroll, 0.0, maxListScroll);
        targetListScroll = clamp(targetListScroll, 0.0, maxListScroll);

        int totalTabWidth = 0;
        List<ModTabInfo> modTabs = getModTabs();
        for (int index = 0; index < modTabs.size(); index++) {
            ModTabInfo tab = modTabs.get(index);
            totalTabWidth += getModTabWidth(tab.title, getModTabProgress(tab.namespace));
            if (index > 0) {
                totalTabWidth += MOD_TAB_GAP;
            }
        }
        int tabViewportWidth = Math.max(0, width - OUTER_MARGIN * 2);
        maxTabScroll = Math.max(0, totalTabWidth - tabViewportWidth);
        tabScroll = clamp(tabScroll, 0.0, maxTabScroll);
        targetTabScroll = clamp(targetTabScroll, 0.0, maxTabScroll);
        if (revealSelectedTab) {
            ensureSelectedModTabVisible(modTabs);
            revealSelectedTab = false;
        }
    }

    private int getGridCardWidth() {
        return Math.max(1, (contentRight - contentLeft - (GRID_COLUMNS - 1) * CARD_GAP) / GRID_COLUMNS);
    }

    private static int getScaledCardHeight(int renderedWidth) {
        return Math.max(1, Math.round(CARD_HEIGHT * (renderedWidth / (float) CARD_TEXTURE_WIDTH)));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private List<AchievementEntry> getSelectedEntries() {
        SidebarCategory selected = getSelectedSidebarCategory();
        if (selected == null) {
            return List.of();
        }

        String query = searchBox == null ? "" : searchBox.getValue().trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) {
            return selected.entries;
        }

        List<AchievementEntry> filtered = new ArrayList<>();
        for (AchievementEntry entry : selected.entries) {
            String title = getAchievementTitle(entry).getString().toLowerCase(Locale.ROOT);
            String description = entry.display.getDescription().getString().toLowerCase(Locale.ROOT);
            if (title.contains(query) || description.contains(query)) {
                filtered.add(entry);
            }
        }
        return filtered;
    }

    private SidebarCategory getSelectedSidebarCategory() {
        List<SidebarCategory> visible = getSidebarCategories();
        for (SidebarCategory category : visible) {
            if (category.key.equals(selectedSidebarKey)) {
                return category;
            }
        }
        return visible.isEmpty() ? null : visible.get(0);
    }

    private List<SidebarCategory> getSidebarCategories() {
        List<SidebarCategory> visible = new ArrayList<>();
        List<AchievementEntry> namespaceEntries = new ArrayList<>();
        for (AchievementEntry entry : allAchievements) {
            if (selectedNamespace.equals(entry.holder.id().getNamespace())) {
                namespaceEntries.add(entry);
            }
        }
        namespaceEntries.sort(Comparator.comparing(
                entry -> getAchievementTitle(entry).getString(), String.CASE_INSENSITIVE_ORDER
        ));
        visible.add(new SidebarCategory(
                selectedNamespace + ":all",
                Component.translatable("gui.evermoreachievements.tab.all"),
                new ItemStack(Items.COMPASS),
                namespaceEntries
        ));

        for (AchievementCategory category : categories) {
            if (category.all || !selectedNamespace.equals(category.id.getNamespace())) {
                continue;
            }
            List<AchievementEntry> entries = new ArrayList<>();
            for (AchievementEntry entry : category.entries) {
                if (selectedNamespace.equals(entry.holder.id().getNamespace())) {
                    entries.add(entry);
                }
            }
            visible.add(new SidebarCategory(
                    category.id.toString(), category.title, category.icon.copy(), entries
            ));
        }
        return visible;
    }

    private static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    
    private static Component getAchievementTitle(AchievementEntry entry) {
        return entry.display.getTitle();
    }

    private List<AchievementEntry> getSortedSelectedEntries() {
        List<AchievementEntry> sorted = new ArrayList<>(getSelectedEntries());
        sorted.sort(Comparator
                .comparingInt((AchievementEntry entry) -> getSortGroup(entry.progress))
                .thenComparing(Comparator.comparingInt(
                        (AchievementEntry entry) -> getAchievementPercentage(entry)
                ).reversed())
                .thenComparing(entry -> getAchievementTitle(entry).getString(), String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }

    private int getSortGroup(ProgressSnapshot progress) {
        return switch (getStatus(progress)) {
            case IN_PROGRESS -> 0;
            case UNSTARTED -> 1;
            case COMPLETED -> 2;
        };
    }

    private AchievementStatus getStatus(ProgressSnapshot progress) {
        if (progress.done) {
            return AchievementStatus.COMPLETED;
        }
        if (progress.started) {
            return AchievementStatus.IN_PROGRESS;
        }
        return AchievementStatus.UNSTARTED;
    }

    private int getCategoryPercentage(AchievementCategory category) {
        return getCompletionPercentage(category.entries);
    }

    private int getCompletionPercentage(List<AchievementEntry> entries) {
        if (entries.isEmpty()) {
            return 0;
        }
        return countCompleted(entries) * 100 / entries.size();
    }

    



    private boolean hasMultiStepProgress(AchievementEntry entry) {
        ResourceLocation advancementId = entry.holder.id();
        if ("minecraft".equals(advancementId.getNamespace())
                && "adventure/salvage_sherd".equals(advancementId.getPath())) {
            return false;
        }
        return entry.advancement.criteria().size() > 1;
    }

    private int getAchievementPercentage(AchievementEntry entry) {
        if (!hasMultiStepProgress(entry)) {
            return 0;
        }
        if (entry.progress.done) {
            return 100;
        }

        List<List<String>> groups = entry.advancement.requirements().requirements();
        if (!groups.isEmpty()) {
            int completedGroups = 0;
            for (List<String> group : groups) {
                boolean groupDone = false;
                for (String criterion : group) {
                    if (entry.progress.completedCriteria.contains(criterion)) {
                        groupDone = true;
                        break;
                    }
                }
                if (groupDone) {
                    completedGroups++;
                }
            }
            return completedGroups * 100 / groups.size();
        }

        int total = entry.advancement.criteria().size();
        if (total == 0) {
            return 0;
        }
        return entry.progress.completedCriteria.size() * 100 / total;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void renderBlurredBackground() {
        
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        refreshAdvancementsIfNeeded(false);
        updateLayout();
        smoothListScroll();
        smoothTabScroll();

        renderBackdrop(graphics);
        renderModTabs(graphics, mouseX, mouseY);
        renderToolbar(graphics);
        renderAchievementGrid(graphics, mouseX, mouseY);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderSearchHint(graphics);
        
        
        renderSidebar(graphics, mouseX, mouseY);
    }

    private void smoothListScroll() {
        double difference = targetListScroll - listScroll;
        if (Math.abs(difference) < 0.15) {
            listScroll = targetListScroll;
        } else {
            listScroll += difference * 0.24;
        }
    }

    private void smoothTabScroll() {
        double difference = targetTabScroll - tabScroll;
        if (Math.abs(difference) < 0.15) {
            tabScroll = targetTabScroll;
        } else {
            tabScroll += difference * 0.22;
        }
    }

    private void renderBackdrop(GuiGraphics graphics) {
        drawTexture(graphics, BACKGROUND, 0, 0, width, height,
                BACKGROUND_TEXTURE_WIDTH, BACKGROUND_TEXTURE_HEIGHT);
    }

    private void renderModTabs(GuiGraphics graphics, int mouseX, int mouseY) {
        List<ModTabInfo> tabs = getModTabs();
        int viewportLeft = OUTER_MARGIN;
        int viewportRight = Math.max(viewportLeft, width - OUTER_MARGIN);
        graphics.enableScissor(viewportLeft, MOD_TAB_TOP, viewportRight, MOD_TAB_TOP + MOD_TAB_HEIGHT);

        int x = viewportLeft - (int) Math.round(tabScroll);
        for (ModTabInfo tab : tabs) {
            String progress = getModTabProgress(tab.namespace);
            int tabWidth = getModTabWidth(tab.title, progress);
            if (x + tabWidth >= viewportLeft && x <= viewportRight) {
                drawModTab(graphics, x, MOD_TAB_TOP, tabWidth, MOD_TAB_HEIGHT,
                        tab, progress, selectedNamespace.equals(tab.namespace), mouseX, mouseY);
            }
            x += tabWidth + MOD_TAB_GAP;
        }
        graphics.disableScissor();
    }

    private List<ModTabInfo> getModTabs() {
        Set<String> namespaces = new TreeSet<>();
        for (AchievementCategory category : categories) {
            if (!category.all) {
                namespaces.add(category.id.getNamespace());
            }
        }
        for (AchievementEntry entry : allAchievements) {
            namespaces.add(entry.holder.id().getNamespace());
        }

        List<String> orderedNamespaces = new ArrayList<>(namespaces);
        orderedNamespaces.sort((first, second) -> {
            int firstOrder = modTabNamespaceOrder(first);
            int secondOrder = modTabNamespaceOrder(second);
            if (firstOrder != secondOrder) {
                return Integer.compare(firstOrder, secondOrder);
            }
            return getModDisplayName(first).compareToIgnoreCase(getModDisplayName(second));
        });

        List<ModTabInfo> tabs = new ArrayList<>(orderedNamespaces.size());
        for (String namespace : orderedNamespaces) {
            tabs.add(modTabInfoCache.computeIfAbsent(namespace, this::createModTabInfo));
        }
        return tabs;
    }

    private static int modTabNamespaceOrder(String namespace) {
        if ("minecraft".equals(namespace)) {
            return 0;
        }
        if ("evermoreachievements".equals(namespace)) {
            return 1;
        }
        return 2;
    }

    private String getModDisplayName(String namespace) {
        if ("minecraft".equals(namespace)) {
            return Component.translatable("gui.evermoreachievements.browser.minecraft").getString();
        }
        if ("evermoreachievements".equals(namespace)) {
            return "Evermore Achievements";
        }

        Optional<ModContainer> container = findModContainer(namespace);
        if (container.isPresent()) {
            String name = container.get().getMetadata().getName();
            String modId = container.get().getMetadata().getId();
            if (name != null && !name.isBlank()
                    && !name.equalsIgnoreCase(namespace)
                    && !name.equalsIgnoreCase(modId)) {
                return name;
            }
        }

        return humanizeModId(namespace);
    }

    private static String humanizeModId(String modId) {
        String normalized = modId.replace('_', ' ').replace('-', ' ').trim();
        if (normalized.isEmpty()) {
            return modId;
        }

        StringBuilder result = new StringBuilder();
        for (String part : normalized.split("\\s+")) {
            if (part.isEmpty()) {
                continue;
            }
            if (!result.isEmpty()) {
                result.append(' ');
            }
            result.append(part.substring(0, 1).toUpperCase(Locale.ROOT));
            if (part.length() > 1) {
                result.append(part.substring(1));
            }
        }
        return result.isEmpty() ? modId : result.toString();
    }

    private ModTabInfo createModTabInfo(String namespace) {
        if ("minecraft".equals(namespace)) {
            return new ModTabInfo(namespace,
                    Component.translatable("gui.evermoreachievements.browser.minecraft"),
                    null, new ItemStack(Items.GRASS_BLOCK));
        }

        if ("evermoreachievements".equals(namespace)) {
            return new ModTabInfo(namespace,
                    Component.literal("Evermore Achievements"),
                    null, new ItemStack(Items.BEACON));
        }

        Component title = Component.literal(getModDisplayName(namespace));
        Optional<ResourceLocation> iconTexture = findModContainer(namespace)
                .flatMap(container -> getModIconTexture(namespace, container));
        return new ModTabInfo(namespace, title, iconTexture.orElse(null), ItemStack.EMPTY);
    }

    private Optional<ModContainer> findModContainer(String namespace) {
        return modContainerCache.computeIfAbsent(namespace, this::findModContainerUncached);
    }

    private Optional<ModContainer> findModContainerUncached(String namespace) {
        FabricLoader loader = FabricLoader.getInstance();
        Optional<ModContainer> directMatch = loader.getModContainer(namespace);
        if (directMatch.isPresent()) {
            return directMatch;
        }

        Optional<ModContainer> providedIdMatch = loader.getAllMods().stream()
                .filter(container -> container.getMetadata().getProvides().contains(namespace))
                .findFirst();
        if (providedIdMatch.isPresent()) {
            return providedIdMatch;
        }

        List<String> rootFiles = new ArrayList<>();
        for (AchievementCategory category : categories) {
            if (category.all || !namespace.equals(category.id.getNamespace())) {
                continue;
            }
            String rootPath = category.id.getPath() + ".json";
            rootFiles.add("data/" + namespace + "/advancement/" + rootPath);
            rootFiles.add("data/" + namespace + "/advancements/" + rootPath);
        }

        if (rootFiles.isEmpty()) {
            rootFiles.add("data/" + namespace + "/advancement/root.json");
            rootFiles.add("data/" + namespace + "/advancements/root.json");
        }

        return loader.getAllMods().stream()
                .filter(container -> rootFiles.stream().anyMatch(path -> container.findPath(path).isPresent()))
                .findFirst();
    }

    private static Optional<ResourceLocation> getModIconTexture(String namespace, ModContainer container) {
        Optional<ResourceLocation> cached = MOD_ICON_TEXTURE_CACHE.get(namespace);
        if (cached != null) {
            return cached;
        }

        List<String> candidatePaths = new ArrayList<>();
        container.getMetadata().getIconPath(32).ifPresent(candidatePaths::add);
        container.getMetadata().getIconPath(64).ifPresent(candidatePaths::add);
        container.getMetadata().getIconPath(128).ifPresent(candidatePaths::add);

        ResourceLocation textureId = ResourceLocation.fromNamespaceAndPath(
                "evermoreachievements", "mod_icons/" + namespace
        );
        Optional<ResourceLocation> loaded = Optional.empty();
        for (String candidatePath : candidatePaths) {
            Optional<java.nio.file.Path> iconPath = container.findPath(candidatePath);
            if (iconPath.isEmpty()) {
                continue;
            }

            try (InputStream input = Files.newInputStream(iconPath.get())) {
                NativeImage image = NativeImage.read(input);
                DynamicTexture texture = new DynamicTexture(() -> textureId.toString(), image);
                Minecraft.getInstance().getTextureManager().register(textureId, texture);
                loaded = Optional.of(textureId);
                break;
            } catch (IOException | RuntimeException exception) {
                loaded = Optional.empty();
            }
        }

        MOD_ICON_TEXTURE_CACHE.put(namespace, loaded);
        return loaded;
    }

    private void ensureSelectedModTabVisible(List<ModTabInfo> tabs) {
        int x = OUTER_MARGIN;
        int viewportRight = width - OUTER_MARGIN;
        for (ModTabInfo tab : tabs) {
            int tabWidth = getModTabWidth(tab.title, getModTabProgress(tab.namespace));
            if (selectedNamespace.equals(tab.namespace)) {
                double visibleLeft = x - targetTabScroll;
                double visibleRight = visibleLeft + tabWidth;
                if (visibleLeft < OUTER_MARGIN) {
                    targetTabScroll = x - OUTER_MARGIN;
                } else if (visibleRight > viewportRight) {
                    targetTabScroll = x + tabWidth - viewportRight;
                }
                targetTabScroll = clamp(targetTabScroll, 0.0, maxTabScroll);
                tabScroll = clamp(tabScroll, 0.0, maxTabScroll);
                return;
            }
            x += tabWidth + MOD_TAB_GAP;
        }
    }

    private String getModTabProgress(String namespace) {
        int completed = 0;
        int total = 0;
        for (AchievementEntry entry : allAchievements) {
            if (namespace.equals(entry.holder.id().getNamespace())) {
                total++;
                if (entry.progress.done) {
                    completed++;
                }
            }
        }
        return completed + "/" + total;
    }

    private float getModTabProgressFraction(String namespace) {
        int completed = 0;
        int total = 0;
        for (AchievementEntry entry : allAchievements) {
            if (namespace.equals(entry.holder.id().getNamespace())) {
                total++;
                if (entry.progress.done) {
                    completed++;
                }
            }
        }
        return total == 0 ? 0.0F : completed / (float) total;
    }

    private int getModTabWidth(Component label, String progress) {
        int fixedWidth = 5 + 16 + 5 + 5 + font.width(progress) + 5;
        int titleWidth = Math.min(font.width(label.getString()), MOD_TAB_MAX_WIDTH - fixedWidth);
        return Math.max(MOD_TAB_MIN_WIDTH, fixedWidth + Math.max(0, titleWidth));
    }

    private Component getFittedModTabTitle(Component title, int maxWidth) {
        String value = title.getString();
        if (font.width(value) <= maxWidth) {
            return title;
        }
        String ellipsis = "…";
        String prefix = font.plainSubstrByWidth(value, Math.max(0, maxWidth - font.width(ellipsis)));
        return Component.literal(prefix + ellipsis);
    }

    private void drawModTab(
            GuiGraphics graphics,
            int x,
            int y,
            int tabWidth,
            int tabHeight,
            ModTabInfo tab,
            String progress,
            boolean selected,
            int mouseX,
            int mouseY
    ) {
        boolean hovered = mouseX >= x && mouseX < x + tabWidth
                && mouseY >= y && mouseY < y + tabHeight;
        ResourceLocation background = selected ? MOD_TAB_SELECTED : hovered ? MOD_TAB_HOVER : MOD_TAB;
        drawTexture(graphics, background, x, y, tabWidth, tabHeight,
                MOD_TAB_TEXTURE_WIDTH, MOD_TAB_TEXTURE_HEIGHT);
        drawModTabProgressFill(graphics, background, x, y, tabWidth, tabHeight,
                getModTabProgressFraction(tab.namespace));

        int iconX = x + 5;
        int iconY = y + (tabHeight - 16) / 2;
        if (tab.iconTexture != null) {
            drawTexture(graphics, tab.iconTexture, iconX, iconY, 16, 16, 16, 16);
        } else if (!tab.fallbackIcon.isEmpty()) {
            graphics.renderItem(tab.fallbackIcon, iconX, iconY);
        }

        int textX = iconX + 16 + 5;
        int textY = y + (tabHeight - font.lineHeight) / 2;
        int maxTitleWidth = Math.max(0, tabWidth - (textX - x) - 5 - font.width(progress) - 5);
        Component fittedTitle = getFittedModTabTitle(tab.title, maxTitleWidth);
        graphics.drawString(font, fittedTitle, textX, textY,
                selected ? COLOR_TEXT : COLOR_MUTED, false);
        int progressX = textX + font.width(fittedTitle.getString()) + 5;
        graphics.drawString(font, progress, progressX, textY, COLOR_MUTED, false);
    }

    private void drawModTabProgressFill(
            GuiGraphics graphics,
            ResourceLocation maskTexture,
            int x,
            int y,
            int tabWidth,
            int tabHeight,
            float progress
    ) {
        int fillWidth = Math.min(tabWidth, Math.max(0, Math.round(tabWidth * progress)));
        if (fillWidth <= 0 || tabWidth <= 0 || tabHeight <= 0) {
            return;
        }

        OpaqueTextureMask mask = getModTabOpaqueMask(maskTexture);
        if (mask.width <= 0 || mask.height <= 0) {
            
            
            mask = getModTabOpaqueMask(MOD_TAB);
        }
        if (mask.width <= 0 || mask.height <= 0) {
            return;
        }

        for (int targetY = 0; targetY < tabHeight; targetY++) {
            int sourceY = Math.min(mask.height - 1,
                    (int) (((long) (targetY * 2 + 1) * mask.height) / (tabHeight * 2L)));
            int runStart = -1;

            for (int targetX = 0; targetX < fillWidth; targetX++) {
                int sourceX = Math.min(mask.width - 1,
                        (int) (((long) (targetX * 2 + 1) * mask.width) / (tabWidth * 2L)));
                boolean opaque = mask.isFullyOpaque(sourceX, sourceY);

                if (opaque && runStart < 0) {
                    runStart = targetX;
                } else if (!opaque && runStart >= 0) {
                    graphics.fill(x + runStart, y + targetY, x + targetX, y + targetY + 1,
                            MOD_TAB_PROGRESS_TINT);
                    runStart = -1;
                }
            }

            if (runStart >= 0) {
                graphics.fill(x + runStart, y + targetY, x + fillWidth, y + targetY + 1,
                        MOD_TAB_PROGRESS_TINT);
            }
        }
    }

    private OpaqueTextureMask getModTabOpaqueMask(ResourceLocation texture) {
        return modTabOpaqueMasks.computeIfAbsent(texture, this::loadOpaqueTextureMask);
    }

    private OpaqueTextureMask loadOpaqueTextureMask(ResourceLocation texture) {
        try (InputStream input = Minecraft.getInstance().getResourceManager().open(texture);
             NativeImage image = NativeImage.read(input)) {
            int imageWidth = image.getWidth();
            int imageHeight = image.getHeight();
            boolean[] opaquePixels = new boolean[imageWidth * imageHeight];
            for (int pixelY = 0; pixelY < imageHeight; pixelY++) {
                for (int pixelX = 0; pixelX < imageWidth; pixelX++) {
                    
                    
                    opaquePixels[pixelY * imageWidth + pixelX] =
                            (image.getPixel(pixelX, pixelY) >>> 24) == 255;
                }
            }
            return new OpaqueTextureMask(imageWidth, imageHeight, opaquePixels);
        } catch (IOException | RuntimeException exception) {
            return OpaqueTextureMask.EMPTY;
        }
    }

    private void renderToolbar(GuiGraphics graphics) {
        drawNineSliceTexture(graphics, SEARCH_FIELD, OUTER_MARGIN, TOOLBAR_TOP,
                searchFieldWidth, TOOLBAR_HEIGHT, SEARCH_TEXTURE_WIDTH, SEARCH_TEXTURE_HEIGHT,
                SEARCH_TEXTURE_SAFE_EDGE);
    }

    



    private void drawNineSliceTexture(
            GuiGraphics graphics,
            ResourceLocation texture,
            int x,
            int y,
            int width,
            int height,
            int textureWidth,
            int textureHeight,
            int edge
    ) {
        int edgeX = Math.min(edge, Math.max(1, width / 2));
        int edgeY = Math.min(edge, Math.max(1, height / 2));
        int centerWidth = Math.max(0, width - edgeX * 2);
        int centerHeight = Math.max(0, height - edgeY * 2);
        int sourceCenterWidth = textureWidth - edge * 2;
        int sourceCenterHeight = textureHeight - edge * 2;

        
        graphics.blit(RenderType::guiTextured, texture, x, y,
                0.0F, 0.0F, edgeX, edgeY,
                edge, edge, textureWidth, textureHeight);
        if (centerWidth > 0) {
            graphics.blit(RenderType::guiTextured, texture, x + edgeX, y,
                    (float) edge, 0.0F, centerWidth, edgeY,
                    sourceCenterWidth, edge, textureWidth, textureHeight);
        }
        graphics.blit(RenderType::guiTextured, texture, x + width - edgeX, y,
                (float) (textureWidth - edge), 0.0F, edgeX, edgeY,
                edge, edge, textureWidth, textureHeight);

        
        if (centerHeight > 0) {
            graphics.blit(RenderType::guiTextured, texture, x, y + edgeY,
                    0.0F, (float) edge, edgeX, centerHeight,
                    edge, sourceCenterHeight, textureWidth, textureHeight);
            if (centerWidth > 0) {
                graphics.blit(RenderType::guiTextured, texture, x + edgeX, y + edgeY,
                        (float) edge, (float) edge, centerWidth, centerHeight,
                        sourceCenterWidth, sourceCenterHeight, textureWidth, textureHeight);
            }
            graphics.blit(RenderType::guiTextured, texture, x + width - edgeX, y + edgeY,
                    (float) (textureWidth - edge), (float) edge, edgeX, centerHeight,
                    edge, sourceCenterHeight, textureWidth, textureHeight);
        }

        
        graphics.blit(RenderType::guiTextured, texture, x, y + height - edgeY,
                0.0F, (float) (textureHeight - edge), edgeX, edgeY,
                edge, edge, textureWidth, textureHeight);
        if (centerWidth > 0) {
            graphics.blit(RenderType::guiTextured, texture, x + edgeX, y + height - edgeY,
                    (float) edge, (float) (textureHeight - edge), centerWidth, edgeY,
                    sourceCenterWidth, edge, textureWidth, textureHeight);
        }
        graphics.blit(RenderType::guiTextured, texture, x + width - edgeX, y + height - edgeY,
                (float) (textureWidth - edge), (float) (textureHeight - edge), edgeX, edgeY,
                edge, edge, textureWidth, textureHeight);
    }

    private void renderSearchHint(GuiGraphics graphics) {
        if (searchBox == null || !searchBox.getValue().isEmpty() || searchBox.isFocused()) {
            return;
        }
        String hint = Component.translatable("gui.evermoreachievements.search").getString();
        int y = searchBox.getY();
        graphics.drawString(font, hint, OUTER_MARGIN + SEARCH_FIELD_TEXT_INSET, y,
                0x668A969E, false);
    }

    private void renderSidebar(GuiGraphics graphics, int mouseX, int mouseY) {
        List<SidebarCategory> sidebarCategories = getSidebarCategories();
        int expandedWidth = getSidebarExpandedWidth(sidebarCategories);
        int sidebarMenuBottom = Math.min(contentBottom,
                contentTop + sidebarCategories.size() * (SIDEBAR_ROW_HEIGHT + SIDEBAR_ROW_GAP)
                        - SIDEBAR_ROW_GAP);
        boolean inSidebarHeight = mouseY >= contentTop && mouseY < sidebarMenuBottom;
        boolean overCompactSidebar = mouseX >= sidebarX && mouseX < sidebarX + SIDEBAR_COMPACT_WIDTH;
        boolean overExpandedSidebar = sidebarExpanded
                && mouseX >= sidebarX && mouseX < sidebarX + expandedWidth;
        sidebarExpanded = inSidebarHeight && (overCompactSidebar || overExpandedSidebar);
        updateSidebarAnimation();

        float progress = sidebarAnimationProgress;
        int visibleWidth = getSidebarAnimatedWidth(expandedWidth);
        
        float textFade = Math.max(0.0F, Math.min(1.0F, (progress - 0.94F) / 0.06F));
        textFade = textFade * textFade * (3.0F - 2.0F * textFade);
        int textAlpha = Math.round(textFade * 255.0F);

        int dimAlpha = Math.round(SIDEBAR_DIM_MAX_ALPHA * progress);
        if (dimAlpha > 0) {
            
            
            graphics.fill(0, 0, width, height, dimAlpha << 24);
        }

        
        
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 500.0F);
        for (int index = 0; index < sidebarCategories.size(); index++) {
            SidebarCategory category = sidebarCategories.get(index);
            int y = contentTop + index * (SIDEBAR_ROW_HEIGHT + SIDEBAR_ROW_GAP);
            if (y + SIDEBAR_ROW_HEIGHT > contentBottom) {
                break;
            }

            boolean selected = category.key.equals(selectedSidebarKey);
            boolean hovered = mouseX >= sidebarX && mouseX < sidebarX + visibleWidth
                    && mouseY >= y && mouseY < y + SIDEBAR_ROW_HEIGHT;
            ResourceLocation buttonTexture = selected ? SIDEBAR_COMPACT_SELECTED
                    : hovered ? SIDEBAR_COMPACT_HOVER : SIDEBAR_COMPACT;

            drawSidebarTexture(graphics, buttonTexture, sidebarX, y, visibleWidth);

            
            graphics.renderItem(category.icon,
                    sidebarX + SIDEBAR_ICON_LEFT_INSET, y + (SIDEBAR_ROW_HEIGHT - SIDEBAR_ICON_SIZE) / 2);

            if (textAlpha > 0) {
                String title = category.title.getString();
                int labelX = sidebarX + SIDEBAR_ICON_LEFT_INSET + SIDEBAR_ICON_SIZE
                        + SIDEBAR_ICON_TO_TEXT_GAP;
                int labelY = y + (SIDEBAR_ROW_HEIGHT - font.lineHeight) / 2;
                int baseColor = selected ? COLOR_TEXT : COLOR_MUTED;
                int titleColor = (textAlpha << 24) | (baseColor & 0x00FFFFFF);
                graphics.drawString(font, title, labelX, labelY, titleColor, false);
            }
        }
        graphics.pose().popPose();
    }

    



    private void drawSidebarTexture(
            GuiGraphics graphics,
            ResourceLocation texture,
            int x,
            int y,
            int width
    ) {
        int edge = SIDEBAR_TEXTURE_EDGE;
        int centerWidth = Math.max(0, width - edge * 2);

        graphics.blit(RenderType::guiTextured, texture, x, y,
                0.0F, 0.0F, edge, SIDEBAR_ROW_HEIGHT,
                edge, SIDEBAR_TEXTURE_HEIGHT, SIDEBAR_TEXTURE_WIDTH, SIDEBAR_TEXTURE_HEIGHT);

        if (centerWidth > 0) {
            graphics.blit(RenderType::guiTextured, texture, x + edge, y,
                    (float) edge, 0.0F, centerWidth, SIDEBAR_ROW_HEIGHT,
                    SIDEBAR_TEXTURE_WIDTH - edge * 2, SIDEBAR_TEXTURE_HEIGHT,
                    SIDEBAR_TEXTURE_WIDTH, SIDEBAR_TEXTURE_HEIGHT);
        }

        graphics.blit(RenderType::guiTextured, texture, x + width - edge, y,
                (float) (SIDEBAR_TEXTURE_WIDTH - edge), 0.0F, edge, SIDEBAR_ROW_HEIGHT,
                edge, SIDEBAR_TEXTURE_HEIGHT, SIDEBAR_TEXTURE_WIDTH, SIDEBAR_TEXTURE_HEIGHT);
    }

    private int getSidebarExpandedWidth(List<SidebarCategory> sidebarCategories) {
        int widestTitle = 0;
        for (SidebarCategory category : sidebarCategories) {
            widestTitle = Math.max(widestTitle, font.width(category.title.getString()));
        }
        return Math.max(SIDEBAR_COMPACT_WIDTH,
                SIDEBAR_ICON_LEFT_INSET + SIDEBAR_ICON_SIZE + SIDEBAR_ICON_TO_TEXT_GAP
                        + widestTitle + SIDEBAR_TEXT_RIGHT_INSET);
    }

    private void updateSidebarAnimation() {
        long now = System.nanoTime() / 1_000_000L;
        if (sidebarAnimationLastUpdateMillis < 0L) {
            sidebarAnimationLastUpdateMillis = now;
            return;
        }

        long elapsed = Math.max(0L, Math.min(50L, now - sidebarAnimationLastUpdateMillis));
        sidebarAnimationLastUpdateMillis = now;
        float target = sidebarExpanded ? 1.0F : 0.0F;
        float smoothing = 1.0F - (float) Math.exp(-elapsed / 75.0);
        sidebarAnimationProgress += (target - sidebarAnimationProgress) * smoothing;
        if (Math.abs(target - sidebarAnimationProgress) < 0.002F) {
            sidebarAnimationProgress = target;
        }
    }

    private int getSidebarAnimatedWidth(int expandedWidth) {
        return Math.round(SIDEBAR_COMPACT_WIDTH
                + (expandedWidth - SIDEBAR_COMPACT_WIDTH) * sidebarAnimationProgress);
    }

    private ResourceLocation getAchievementCardTexture(AchievementStatus status) {
        return switch (status) {
            case UNSTARTED -> CARD_UNSTARTED;
            case IN_PROGRESS -> CARD_IN_PROGRESS;
            case COMPLETED -> CARD_COMPLETED;
        };
    }

    private void renderAchievementGrid(GuiGraphics graphics, int mouseX, int mouseY) {
        List<AchievementEntry> entries = getSortedSelectedEntries();
        int cardWidth = getGridCardWidth();
        int cardHeight = getScaledCardHeight(cardWidth);

        AchievementEntry hoveredEntry = getEntryAt(mouseX, mouseY);
        ResourceLocation currentHoveredId = hoveredEntry == null ? null : hoveredEntry.holder.id();
        long now = System.currentTimeMillis();
        if (currentHoveredId == null) {
            hoveredAchievementId = null;
            hoveredAchievementSinceMillis = 0L;
        } else if (!currentHoveredId.equals(hoveredAchievementId)) {
            hoveredAchievementId = currentHoveredId;
            hoveredAchievementSinceMillis = now;
        }
        long hoverElapsedMillis = hoveredEntry == null ? 0L : Math.max(0L, now - hoveredAchievementSinceMillis);

        graphics.enableScissor(contentLeft, contentTop, contentRight, contentBottom);
        for (int i = 0; i < entries.size(); i++) {
            int column = i % GRID_COLUMNS;
            int row = i / GRID_COLUMNS;
            int x = contentLeft + column * (cardWidth + CARD_GAP);
            int y = contentTop + row * (cardHeight + CARD_GAP) - (int) Math.round(listScroll);
            if (y + cardHeight < contentTop || y > contentBottom) {
                continue;
            }
            AchievementEntry entry = entries.get(i);
            boolean hovered = hoveredEntry != null
                    && hoveredEntry.holder.id().equals(entry.holder.id());
            renderAchievementCard(graphics, entry, x, y, cardWidth, hovered, hoverElapsedMillis);
        }
        graphics.disableScissor();
    }

    private void renderAchievementCard(
            GuiGraphics graphics,
            AchievementEntry entry,
            int x,
            int y,
            int renderedWidth
    ) {
        renderAchievementCard(graphics, entry, x, y, renderedWidth, false, 0L);
    }

    private void renderAchievementCard(
            GuiGraphics graphics,
            AchievementEntry entry,
            int x,
            int y,
            int renderedWidth,
            boolean hovered,
            long hoverElapsedMillis
    ) {
        float scale = renderedWidth / (float) CARD_TEXTURE_WIDTH;
        int renderedHeight = getScaledCardHeight(renderedWidth);
        AchievementStatus status = getStatus(entry.progress);
        ResourceLocation cardTexture = getAchievementCardTexture(status);

        
        
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        drawTexture(graphics, cardTexture, 0, 0, CARD_TEXTURE_WIDTH, CARD_HEIGHT,
                CARD_TEXTURE_WIDTH, CARD_TEXTURE_HEIGHT);

        int iconX = (CARD_ICON_AREA_WIDTH - CARD_ICON_SIZE) / 2 + 1;
        int iconY = (CARD_HEIGHT - CARD_ICON_SIZE) / 2;
        graphics.pose().pushPose();
        graphics.pose().translate(iconX, iconY, 0.0F);
        graphics.pose().scale(CARD_ICON_SCALE, CARD_ICON_SCALE, 1.0F);
        graphics.pose().last().normal().identity();
        graphics.renderItem(entry.display.getIcon(), 0, 0);
        graphics.pose().popPose();
        graphics.pose().popPose();

        boolean showProgress = hasMultiStepProgress(entry);
        int achievementPercent = showProgress ? getAchievementPercentage(entry) : 0;
        String progressBadgeText = showProgress ? achievementPercent + "%" : "";
        int progressBadgeWidth = showProgress
                ? font.width(progressBadgeText) + PROGRESS_BADGE_EDGE * 2
                : 0;
        
        int progressBadgeX = x + renderedWidth - progressBadgeWidth;
        int progressBadgeY = y;

        
        int textX = x + Math.round((CARD_ICON_AREA_WIDTH + 8) * scale);
        int textRight = x + renderedWidth - Math.round(15 * scale);
        int textWidth = Math.max(1, textRight - textX);
        String title = font.plainSubstrByWidth(getAchievementTitle(entry).getString(), textWidth);
        List<FormattedCharSequence> descriptionLines = font.split(entry.display.getDescription(), textWidth);

        
        
        int maxTextLines = renderedHeight / CARD_LINE_HEIGHT;
        int maxDescriptionLines = Math.max(0, maxTextLines - 1);
        int visibleLines = Math.min(
                Math.min(CARD_MAX_VISIBLE_DESCRIPTION_LINES, maxDescriptionLines),
                descriptionLines.size()
        );

        int textLines = 1 + visibleLines;
        int textBlockHeight = textLines * CARD_LINE_HEIGHT;
        int textBlockTop = y + (renderedHeight - textBlockHeight) / 2;
        graphics.drawString(font, title, textX, textBlockTop, COLOR_TEXT, false);

        if (visibleLines > 0) {
            int descriptionTop = textBlockTop + CARD_LINE_HEIGHT;
            int descriptionViewportBottom = descriptionTop + visibleLines * CARD_LINE_HEIGHT;
            int extraLines = Math.max(0, descriptionLines.size() - visibleLines);
            double scrollPixels = 0.0;
            if (hovered && extraLines > 0) {
                long animationElapsed = Math.max(0L, hoverElapsedMillis - CARD_HOVER_SCROLL_DELAY_MS);
                double scrollLines = Math.min(
                        extraLines,
                        animationElapsed / CARD_HOVER_SCROLL_MILLIS_PER_LINE
                );
                scrollPixels = scrollLines * CARD_LINE_HEIGHT;
            }

            int descriptionClipRight = Math.max(textX + 1, textRight);
            graphics.enableScissor(textX, descriptionTop, descriptionClipRight, descriptionViewportBottom);
            graphics.pose().pushPose();
            graphics.pose().translate(0.0, -scrollPixels, 0.0);
            for (int i = 0; i < descriptionLines.size(); i++) {
                int lineY = descriptionTop + i * CARD_LINE_HEIGHT;
                graphics.drawString(font, descriptionLines.get(i), textX, lineY, COLOR_MUTED, false);
            }
            graphics.pose().popPose();
            graphics.disableScissor();
        }

        if (showProgress) {
            ResourceLocation badgeTexture = getAchievementProgressBadgeTexture(achievementPercent);
            drawProgressBadgeTexture(graphics, badgeTexture, progressBadgeX, progressBadgeY,
                    progressBadgeWidth, PROGRESS_BADGE_HEIGHT);
            int badgeTextY = progressBadgeY + (PROGRESS_BADGE_HEIGHT - font.lineHeight) / 2
                    + PROGRESS_BADGE_TEXT_OFFSET_Y;
            graphics.drawString(font, progressBadgeText,
                    progressBadgeX + PROGRESS_BADGE_EDGE, badgeTextY, 0xFFFFFFFF, false);
        }
    }

    private ResourceLocation getAchievementProgressBadgeTexture(int percentage) {
        if (percentage >= 100) {
            return ACHIEVEMENT_PROGRESS_COMPLETED;
        }
        if (percentage <= 0) {
            return ACHIEVEMENT_PROGRESS_ZERO;
        }
        return ACHIEVEMENT_PROGRESS_PARTIAL;
    }

    



    private void drawProgressBadgeTexture(
            GuiGraphics graphics,
            ResourceLocation texture,
            int x,
            int y,
            int width,
            int height
    ) {
        int edge = PROGRESS_BADGE_EDGE;
        int centerWidth = Math.max(0, width - edge * 2);

        graphics.blit(RenderType::guiTextured, texture, x, y,
                0.0F, 0.0F, edge, height,
                edge, PROGRESS_BADGE_TEXTURE_HEIGHT,
                PROGRESS_BADGE_TEXTURE_WIDTH, PROGRESS_BADGE_TEXTURE_HEIGHT);

        if (centerWidth > 0) {
            graphics.blit(RenderType::guiTextured, texture, x + edge, y,
                    (float) edge, 0.0F, centerWidth, height,
                    PROGRESS_BADGE_TEXTURE_WIDTH - edge * 2, PROGRESS_BADGE_TEXTURE_HEIGHT,
                    PROGRESS_BADGE_TEXTURE_WIDTH, PROGRESS_BADGE_TEXTURE_HEIGHT);
        }

        graphics.blit(RenderType::guiTextured, texture, x + width - edge, y,
                (float) (PROGRESS_BADGE_TEXTURE_WIDTH - edge), 0.0F, edge, height,
                edge, PROGRESS_BADGE_TEXTURE_HEIGHT,
                PROGRESS_BADGE_TEXTURE_WIDTH, PROGRESS_BADGE_TEXTURE_HEIGHT);
    }

    private @Nullable AchievementEntry getEntryAt(double mouseX, double mouseY) {
        if (mouseX < contentLeft || mouseX > contentRight
                || mouseY < contentTop || mouseY > contentBottom) {
            return null;
        }

        List<AchievementEntry> entries = getSortedSelectedEntries();
        int cardWidth = getGridCardWidth();
        int cardHeight = getScaledCardHeight(cardWidth);
        for (int i = 0; i < entries.size(); i++) {
            int column = i % GRID_COLUMNS;
            int row = i / GRID_COLUMNS;
            int x = contentLeft + column * (cardWidth + CARD_GAP);
            int y = contentTop + row * (cardHeight + CARD_GAP) - (int) Math.round(listScroll);
            if (mouseX >= x && mouseX < x + cardWidth && mouseY >= y && mouseY < y + cardHeight) {
                return entries.get(i);
            }
        }
        return null;
    }

    private void drawTexture(
            GuiGraphics graphics,
            ResourceLocation texture,
            int x,
            int y,
            int width,
            int height,
            int textureWidth,
            int textureHeight
    ) {
        graphics.blit(RenderType::guiTextured, texture, x, y,
                0.0F, 0.0F, width, height,
                textureWidth, textureHeight, textureWidth, textureHeight);
    }

    



    private void drawRequirementCardTexture(
            GuiGraphics graphics,
            ResourceLocation texture,
            int x,
            int y,
            int width
    ) {
        int leftWidth = Math.min(REQUIREMENT_ICON_AREA_WIDTH, width);
        int rightWidth = Math.min(REQUIREMENT_TEXTURE_RIGHT_EDGE,
                Math.max(0, width - leftWidth));
        int centerWidth = Math.max(0, width - leftWidth - rightWidth);
        int sourceCenterWidth = REQUIREMENT_TEXTURE_WIDTH
                - REQUIREMENT_ICON_AREA_WIDTH - REQUIREMENT_TEXTURE_RIGHT_EDGE;

        if (leftWidth > 0) {
            graphics.blit(RenderType::guiTextured, texture, x, y,
                    0.0F, 0.0F, leftWidth, REQUIREMENT_CARD_HEIGHT,
                    leftWidth, REQUIREMENT_TEXTURE_HEIGHT,
                    REQUIREMENT_TEXTURE_WIDTH, REQUIREMENT_TEXTURE_HEIGHT);
        }
        if (centerWidth > 0) {
            graphics.blit(RenderType::guiTextured, texture, x + leftWidth, y,
                    (float) REQUIREMENT_ICON_AREA_WIDTH, 0.0F,
                    centerWidth, REQUIREMENT_CARD_HEIGHT,
                    sourceCenterWidth, REQUIREMENT_TEXTURE_HEIGHT,
                    REQUIREMENT_TEXTURE_WIDTH, REQUIREMENT_TEXTURE_HEIGHT);
        }
        if (rightWidth > 0) {
            graphics.blit(RenderType::guiTextured, texture, x + width - rightWidth, y,
                    (float) (REQUIREMENT_TEXTURE_WIDTH - REQUIREMENT_TEXTURE_RIGHT_EDGE), 0.0F,
                    rightWidth, REQUIREMENT_CARD_HEIGHT,
                    rightWidth, REQUIREMENT_TEXTURE_HEIGHT,
                    REQUIREMENT_TEXTURE_WIDTH, REQUIREMENT_TEXTURE_HEIGHT);
        }
    }

    private int countCompleted(List<AchievementEntry> entries) {
        int completed = 0;
        for (AchievementEntry entry : entries) {
            if (entry.progress.done) {
                completed++;
            }
        }
        return completed;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && searchBox != null) {
            boolean insideSearchField = mouseX >= OUTER_MARGIN && mouseX < OUTER_MARGIN + searchFieldWidth
                    && mouseY >= TOOLBAR_TOP && mouseY < TOOLBAR_TOP + TOOLBAR_HEIGHT;
            if (insideSearchField) {
                
                
                double widgetX = Math.max(searchBox.getX(),
                        Math.min(mouseX, searchBox.getX() + searchBox.getWidth() - 1));
                double widgetY = searchBox.getY() + searchBox.getHeight() / 2.0;
                setFocused(searchBox);
                searchBox.setFocused(true);
                searchBox.mouseClicked(widgetX, widgetY, button);
                return true;
            }
            searchBox.setFocused(false);
            setFocused(null);
        }
        if (button == 0) {
            if (mouseY >= MOD_TAB_TOP && mouseY < MOD_TAB_TOP + MOD_TAB_HEIGHT
                    && mouseX >= OUTER_MARGIN && mouseX < width - OUTER_MARGIN) {
                int x = OUTER_MARGIN - (int) Math.round(tabScroll);
                for (ModTabInfo tab : getModTabs()) {
                    int tabWidth = getModTabWidth(tab.title, getModTabProgress(tab.namespace));
                    if (mouseX >= x && mouseX < x + tabWidth) {
                        if (!selectedNamespace.equals(tab.namespace)) {
                            selectedNamespace = tab.namespace;
                            lastSelectedNamespace = selectedNamespace;
                            selectedSidebarKey = selectedNamespace + ":all";
                            revealSelectedTab = false;
                            listScroll = 0.0;
                            targetListScroll = 0.0;
                            updateLayout();
                        }
                        return true;
                    }
                    x += tabWidth + MOD_TAB_GAP;
                }
                return true;
            }

            List<SidebarCategory> sidebarCategories = getSidebarCategories();
            int activeSidebarWidth = getSidebarAnimatedWidth(getSidebarExpandedWidth(getSidebarCategories()));
            int sidebarMenuBottom = Math.min(contentBottom,
                    contentTop + sidebarCategories.size() * (SIDEBAR_ROW_HEIGHT + SIDEBAR_ROW_GAP)
                            - SIDEBAR_ROW_GAP);
            if (mouseY >= contentTop && mouseY < sidebarMenuBottom
                    && mouseX >= sidebarX && mouseX < sidebarX + activeSidebarWidth) {
                for (int i = 0; i < sidebarCategories.size(); i++) {
                    SidebarCategory category = sidebarCategories.get(i);
                    int y = contentTop + i * (SIDEBAR_ROW_HEIGHT + SIDEBAR_ROW_GAP);
                    if (mouseY >= y && mouseY < y + SIDEBAR_ROW_HEIGHT
                            && mouseX < sidebarX + activeSidebarWidth) {
                        selectedSidebarKey = category.key;
                        listScroll = 0.0;
                        targetListScroll = 0.0;
                        updateLayout();
                        return true;
                    }
                }
                return true;
            }

            AchievementEntry clickedEntry = getEntryAt(mouseX, mouseY);
            if (clickedEntry != null && hasMultiStepProgress(clickedEntry)) {
                Minecraft.getInstance().setScreen(new AchievementDetailsScreen(this, clickedEntry));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX >= OUTER_MARGIN && mouseX <= width - OUTER_MARGIN
                && mouseY >= MOD_TAB_TOP && mouseY < MOD_TAB_TOP + MOD_TAB_HEIGHT
                && maxTabScroll > 0) {
            targetTabScroll = clamp(targetTabScroll - verticalAmount * 48.0, 0.0, maxTabScroll);
            return true;
        }
        if (mouseX >= contentLeft && mouseX <= contentRight
                && mouseY >= contentTop && mouseY <= contentBottom) {
            targetListScroll = clamp(targetListScroll - verticalAmount * 56.0, 0.0, maxListScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public void removed() {
        removed = true;
        lastSelectedNamespace = selectedNamespace;
        if (searchBox != null) {
            searchValue = searchBox.getValue();
        }
        super.removed();
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        super.resize(minecraft, width, height);
        refreshAdvancementsIfNeeded(true);
        updateLayout();
    }

    private record ModTabInfo(
            String namespace,
            Component title,
            @Nullable ResourceLocation iconTexture,
            ItemStack fallbackIcon
    ) {
    }

    private record OpaqueTextureMask(int width, int height, boolean[] opaquePixels) {
        private static final OpaqueTextureMask EMPTY = new OpaqueTextureMask(0, 0, new boolean[0]);

        private boolean isFullyOpaque(int x, int y) {
            return x >= 0 && x < width && y >= 0 && y < height
                    && opaquePixels[y * width + x];
        }
    }

    private record SidebarCategory(String key, Component title, ItemStack icon, List<AchievementEntry> entries) {
    }

    private enum AchievementStatus {
        UNSTARTED,
        IN_PROGRESS,
        COMPLETED
    }

    private static final class AchievementCategory {
        private final ResourceLocation id;
        private final Component title;
        private final ItemStack icon;
        private final List<AchievementEntry> entries;
        private final boolean all;

        private AchievementCategory(
                ResourceLocation id,
                Component title,
                ItemStack icon,
                List<AchievementEntry> entries,
                boolean all
        ) {
            this.id = id;
            this.title = title;
            this.icon = icon;
            this.entries = entries;
            this.all = all;
        }
    }

    private static final class AchievementEntry {
        private final AdvancementHolder holder;
        private final Advancement advancement;
        private final DisplayInfo display;
        private final ProgressSnapshot progress;
        @Nullable
        private final ResourceLocation categoryRootId;

        private AchievementEntry(
                AdvancementHolder holder,
                Advancement advancement,
                DisplayInfo display,
                ProgressSnapshot progress,
                @Nullable ResourceLocation categoryRootId
        ) {
            this.holder = holder;
            this.advancement = advancement;
            this.display = display;
            this.progress = progress;
            this.categoryRootId = categoryRootId;
        }
    }

    private record CategorySnapshot(
            ResourceLocation id,
            Component title,
            ItemStack icon,
            List<AchievementEntry> entries
    ) {
    }

    private record ServerSnapshot(
            List<AchievementEntry> allEntries,
            List<CategorySnapshot> categories
    ) {
    }

    private record ProgressSnapshot(boolean started, boolean done, Set<String> completedCriteria) {
        private static ProgressSnapshot from(@Nullable AdvancementProgress progress) {
            if (progress == null) {
                return new ProgressSnapshot(false, false, Set.of());
            }
            Set<String> completed = new HashSet<>();
            for (String criterion : progress.getCompletedCriteria()) {
                completed.add(criterion);
            }
            return new ProgressSnapshot(progress.hasProgress(), progress.isDone(), Set.copyOf(completed));
        }
    }

    private record RequirementLine(
            String text,
            boolean complete,
            ItemStack icon,
            @Nullable ResourceLocation customTexture
    ) {
    }

    private record CriterionObject(String name, ItemStack icon, int firstToken) {
    }

    
    private static final class AchievementDetailsScreen extends Screen {
        private final EvermoreAchievementsScreen parent;
        private final AchievementEntry entry;
        private final List<RequirementLine> requirementLines;
        private int listTop;
        private int listBottom;
        private int listLeft;
        private int listRight;
        private double scroll;
        private double targetScroll;
        private int maxScroll;
        private boolean headerCardHovered;
        private long headerCardHoverStartMillis;

        private AchievementDetailsScreen(EvermoreAchievementsScreen parent, AchievementEntry entry) {
            super(Component.translatable("gui.evermoreachievements.details.title"));
            this.parent = parent;
            this.entry = entry;
            this.requirementLines = buildRequirementLines(entry);
        }

        private static List<RequirementLine> buildRequirementLines(AchievementEntry entry) {
            try {
                return buildRequirementLinesInternal(entry);
            } catch (RuntimeException exception) {
                return buildFallbackRequirementLines(entry);
            }
        }

        private static List<RequirementLine> buildFallbackRequirementLines(AchievementEntry entry) {
            List<RequirementLine> lines = new ArrayList<>();
            for (String criterion : entry.advancement.criteria().keySet()) {
                boolean complete = entry.progress.completedCriteria.contains(criterion);
                String label = localizeCriterionWords(criterionPath(criterion));
                if (label == null || label.isBlank()) {
                    label = criterion;
                }
                lines.add(new RequirementLine(label, complete, getSafeAdvancementIcon(entry), null));
            }
            lines.sort(Comparator.comparing(RequirementLine::complete));
            return lines;
        }

        private static ItemStack getSafeAdvancementIcon(AchievementEntry entry) {
            try {
                if (entry.display != null) {
                    ItemStack icon = entry.display.getIcon().copy();
                    if (!icon.isEmpty()) {
                        return icon;
                    }
                }
            } catch (RuntimeException ignored) {
            }
            return new ItemStack(Items.PAPER);
        }

        private static List<RequirementLine> buildRequirementLinesInternal(AchievementEntry entry) {
            List<RequirementLine> lines = new ArrayList<>();

            if (isSalvageSherd(entry)) {
                boolean obtainedSherd = entry.progress.completedCriteria.contains("has_sherd")
                        || entry.progress.completedCriteria.contains("minecraft:has_sherd");
                boolean russian = isRussianLanguage();
                return List.of(new RequirementLine(
                        russian ? "Получить керамический черепок" : "Obtain a pottery sherd",
                        obtainedSherd,
                        new ItemStack(Items.ANGLER_POTTERY_SHERD),
                        null
                ));
            }

            Set<String> includedCriteria = new HashSet<>();
            List<List<String>> groups = entry.advancement.requirements().requirements();
            for (List<String> group : groups) {
                for (String criterion : group) {
                    if (includedCriteria.add(criterion)) {
                        lines.add(buildSingleCriterionLine(entry, criterion));
                    }
                }
            }

            for (String criterion : entry.advancement.criteria().keySet()) {
                if (includedCriteria.add(criterion)) {
                    lines.add(buildSingleCriterionLine(entry, criterion));
                }
            }

            lines.sort(Comparator.comparing(RequirementLine::complete));
            return lines;
        }

        private static RequirementLine buildSingleCriterionLine(AchievementEntry entry, String criterion) {
            boolean complete = entry.progress.completedCriteria.contains(criterion);
            ItemStack fallbackIcon = getSafeAdvancementIcon(entry);
            try {
                boolean preferEntity = isBreedAllAnimals(entry) || isEntityActionCriterion(criterion);
                CriterionObject resolved = resolveCriterionObject(
                        entry, criterion, fallbackIcon, preferEntity
                );
                String label = formatCriterion(entry, criterion, resolved);
                if (label == null || label.isBlank()) {
                    label = criterion;
                }
                ResourceLocation customTexture = findCustomCriterionTexture(entry, criterion);
                return new RequirementLine(label, complete, resolved.icon.copy(), customTexture);
            } catch (RuntimeException exception) {
                String label = localizeCriterionWords(criterionPath(criterion));
                if (label == null || label.isBlank()) {
                    label = criterion;
                }
                return new RequirementLine(label, complete, fallbackIcon, null);
            }
        }

        private static RequirementLine buildRequirementGroupLine(
                AchievementEntry entry,
                List<String> group
        ) {
            boolean complete = group.stream().anyMatch(entry.progress.completedCriteria::contains);
            if (group.size() == 1) {
                return buildSingleCriterionLine(entry, group.get(0));
            }

            
            
            
            String summary = entry.display.getDescription().getString();
            ItemStack icon = entry.display.getIcon().copy();
            return new RequirementLine(
                    summary,
                    complete,
                    icon,
                    findFirstCustomCriterionTexture(entry, group)
            );
        }

        private static boolean isSalvageSherd(AchievementEntry entry) {
            ResourceLocation id = entry.holder.id();
            return "minecraft".equals(id.getNamespace())
                    && "adventure/salvage_sherd".equals(id.getPath());
        }

        private static boolean isRussianLanguage() {
            String language = Minecraft.getInstance().getLanguageManager().getSelected();
            return language != null && language.toLowerCase(Locale.ROOT).startsWith("ru");
        }

        @Nullable
        private static ResourceLocation findFirstCustomCriterionTexture(
                AchievementEntry entry,
                List<String> criteria
        ) {
            for (String criterion : criteria) {
                ResourceLocation texture = findCustomCriterionTexture(entry, criterion);
                if (texture != null) {
                    return texture;
                }
            }
            return null;
        }

        private static boolean isCollectionItemAdvancement(AchievementEntry entry) {
            ResourceLocation id = entry.holder.id();
            if (!"evermoreachievements".equals(id.getNamespace())) {
                return false;
            }
            return "collections/collector".equals(id.getPath())
                    || "collections/piece_by_piece".equals(id.getPath());
        }

        private static boolean isBreedAllAnimals(AchievementEntry entry) {
            ResourceLocation id = entry.holder.id();
            return "minecraft".equals(id.getNamespace())
                    && ("husbandry/bred_all_animals".equals(id.getPath())
                    || "husbandry/breed_all_animals".equals(id.getPath()));
        }

        private static boolean isEntityActionCriterion(String criterion) {
            String path = criterionPath(criterion);
            return path.startsWith("breed_")
                    || path.startsWith("bred_")
                    || path.startsWith("has_bred_")
                    || path.startsWith("tame_")
                    || path.startsWith("tamed_")
                    || path.startsWith("kill_")
                    || path.startsWith("killed_");
        }

        private static String formatCriterion(
                AchievementEntry entry,
                String criterion,
                CriterionObject resolved
        ) {
            String untranslatedVariant = getEnglishAnimalVariant(entry, criterion);
            if (untranslatedVariant != null) {
                return untranslatedVariant;
            }

            String customTranslation = findCriterionTranslation(entry, criterion);
            if (customTranslation != null) {
                return customTranslation;
            }

            
            
            if (isCollectionItemAdvancement(entry) && resolved != null && !resolved.name.isBlank()) {
                return resolved.name;
            }

            
            
            
            if (isBreedAllAnimals(entry) && resolved != null && !resolved.name.isBlank()) {
                return resolved.name;
            }

            String rawAdvancementPath = entry.holder.id().getPath();
            String advancementPath = rawAdvancementPath.replace('/', '.');
            String explicitKey = "advancements." + advancementPath + ".criteria." + criterion.replace('/', '.');
            String explicitTranslation = Component.translatable(explicitKey).getString();
            if (!explicitTranslation.equals(explicitKey)) {
                return explicitTranslation;
            }

            
            
            
            if (("collections/total_rout".equals(rawAdvancementPath) && criterion.startsWith("raid_"))
                    || ("collections/fishing_frenzy".equals(rawAdvancementPath)
                    && criterion.startsWith("fish_"))) {
                if (resolved != null && resolved.name != null && !resolved.name.isBlank()) {
                    return resolved.name;
                }
                String path = criterionPath(criterion);
                return localizeCriterionWords(path.replaceFirst("^(raid|fish)_", ""));
            }

            
            
            
            if (resolved != null && resolved.name != null && !resolved.name.isBlank()) {
                return resolved.name;
            }

            return localizeCriterionWords(criterionPath(criterion));
        }

        



        @Nullable
        private static String getEnglishAnimalVariant(AchievementEntry entry, String criterion) {
            ResourceLocation advancementId = entry.holder.id();
            if (!"minecraft".equals(advancementId.getNamespace())) {
                return null;
            }

            String path = criterionPath(criterion);
            if ("husbandry/whole_pack".equals(advancementId.getPath())) {
                return switch (path) {
                    case "ashen" -> "Ashen";
                    case "black" -> "Black";
                    case "chestnut" -> "Chestnut";
                    case "pale" -> "Pale";
                    case "rusty" -> "Rusty";
                    case "snowy" -> "Snowy";
                    case "spotted" -> "Spotted";
                    case "striped" -> "Striped";
                    case "woods" -> "Woods";
                    default -> null;
                };
            }

            if ("husbandry/complete_catalogue".equals(advancementId.getPath())) {
                return switch (path) {
                    case "all_black" -> "All Black";
                    case "black" -> "Black";
                    case "british_shorthair" -> "British Shorthair";
                    case "calico" -> "Calico";
                    case "jellie" -> "Jellie";
                    case "persian" -> "Persian";
                    case "ragdoll" -> "Ragdoll";
                    case "red" -> "Red";
                    case "siamese" -> "Siamese";
                    case "tabby" -> "Tabby";
                    case "white" -> "White";
                    default -> null;
                };
            }
            return null;
        }

        private static String criterionTranslationKey(AchievementEntry entry, String criterion) {
            String advancementPath = entry.holder.id().getPath().replace('/', '.');
            String criterionPath = criterion.replace(':', '.').replace('/', '.');
            return "criterion.evermoreachievements." + entry.holder.id().getNamespace()
                    + "." + advancementPath + "." + criterionPath;
        }

        




        @Nullable
        private static String findCriterionTranslation(AchievementEntry entry, String criterion) {
            String currentKey = criterionTranslationKey(entry, criterion);
            String currentValue = Component.translatable(currentKey).getString();
            if (!currentValue.equals(currentKey)) {
                return currentValue;
            }

            ResourceLocation advancementId = entry.holder.id();
            String namespace = advancementId.getNamespace();
            String path = advancementId.getPath();
            int separator = path.lastIndexOf('/');
            if (separator < 0) {
                return null;
            }

            String advancementName = path.substring(separator + 1);
            String criterionPath = criterion.replace(':', '.').replace('/', '.');
            String keyPrefix = "criterion.evermoreachievements." + namespace + ".";
            String[] legacyCategories = {
                    "adventure", "challenges", "craft", "end",
                    "exploration", "husbandry", "nether", "story"
            };

            for (String category : legacyCategories) {
                String legacyKey = keyPrefix + category + "." + advancementName + "." + criterionPath;
                String legacyValue = Component.translatable(legacyKey).getString();
                if (!legacyValue.equals(legacyKey)) {
                    return legacyValue;
                }
            }
            return null;
        }

        



        @Nullable
        private static ResourceLocation findCustomCriterionTexture(AchievementEntry entry, String criterion) {
            if (criterion == null || criterion.isBlank()) {
                return null;
            }

            String fileName = criterion.toLowerCase(Locale.ROOT)
                    .replace(':', '_')
                    .replace('\\', '_')
                    .replaceAll("[^a-z0-9/._-]", "_");
            String advancementPath = entry.holder.id().getPath();
            String path = "textures/gui/criteria/" + advancementPath + "/" + fileName + ".png";
            ResourceLocation ownNamespaceTexture = ResourceLocation.tryParse(
                    entry.holder.id().getNamespace() + ":" + path
            );
            if (ownNamespaceTexture != null) {
                try {
                    if (Minecraft.getInstance().getResourceManager()
                            .getResource(ownNamespaceTexture).isPresent()) {
                        return ownNamespaceTexture;
                    }
                } catch (RuntimeException ignored) {
                }
            }

            String legacyPath = "textures/gui/criteria/" + entry.holder.id().getNamespace() + "/"
                    + advancementPath + "/" + fileName + ".png";
            ResourceLocation legacyTexture = ResourceLocation.tryParse("evermoreachievements:" + legacyPath);
            if (legacyTexture == null) {
                return null;
            }
            try {
                return Minecraft.getInstance().getResourceManager().getResource(legacyTexture).isPresent()
                        ? legacyTexture : null;
            } catch (RuntimeException ignored) {
                return null;
            }
        }

        @Nullable
        private static CriterionObject resolveNetherTourCriterion(
                AchievementEntry entry,
                String criterionPath,
                ItemStack fallbackIcon
        ) {
            ResourceLocation advancementId = entry.holder.id();
            if (!"minecraft".equals(advancementId.getNamespace())
                    || !"nether/explore_nether".equals(advancementId.getPath())) {
                return null;
            }

            String blockPath = switch (criterionPath) {
                case "nether_wastes" -> "netherrack";
                case "soul_sand_valley" -> "soul_sand";
                case "crimson_forest" -> "crimson_hyphae";
                case "warped_forest" -> "warped_hyphae";
                case "basalt_deltas" -> "smooth_basalt";
                default -> null;
            };
            if (blockPath == null) {
                return null;
            }

            ResourceLocation blockId = ResourceLocation.withDefaultNamespace(blockPath);
            ItemStack icon = BuiltInRegistries.BLOCK.getOptional(blockId)
                    .filter(block -> block.asItem() != Items.AIR)
                    .map(block -> new ItemStack(block.asItem()))
                    .orElseGet(fallbackIcon::copy);

            String biomeTranslationKey = "biome.minecraft." + criterionPath;
            String biomeName = Component.translatable(biomeTranslationKey).getString();
            if (biomeName.equals(biomeTranslationKey)) {
                biomeName = localizeCriterionWords(criterionPath);
            }
            return new CriterionObject(biomeName, icon, 0);
        }

        @Nullable
        private static CriterionObject resolveNetherArchitectureCriterion(
                AchievementEntry entry,
                String criterionPath,
                ItemStack fallbackIcon
        ) {
            ResourceLocation advancementId = entry.holder.id();
            if (!"evermoreachievements".equals(advancementId.getNamespace())
                    || !"exploration/nether_architecture".equals(advancementId.getPath())) {
                return null;
            }

            ItemStack icon = switch (criterionPath) {
                case "bastion_bridge" -> new ItemStack(Blocks.GILDED_BLACKSTONE);
                case "bastion_hoglin_stable" -> new ItemStack(Blocks.CHISELED_POLISHED_BLACKSTONE);
                case "bastion_housing_units" -> new ItemStack(Blocks.POLISHED_BLACKSTONE_BRICKS);
                case "bastion_treasure_room" -> new ItemStack(Blocks.GOLD_BLOCK);
                default -> null;
            };
            return icon == null ? null : new CriterionObject("", icon, 0);
        }

        @Nullable
        private static CriterionObject resolveProfessionCriterion(AchievementEntry entry, String criterionPath) {
            ResourceLocation advancementId = entry.holder.id();
            if (!"evermoreachievements".equals(advancementId.getNamespace())
                    || !("farming/highest_qualification".equals(advancementId.getPath())
                    || "farming/second_chance".equals(advancementId.getPath()))) {
                return null;
            }

            ItemStack icon = switch (criterionPath) {
                case "profession_armorer" -> new ItemStack(Blocks.BLAST_FURNACE);
                case "profession_librarian" -> new ItemStack(Blocks.LECTERN);
                case "profession_farmer" -> new ItemStack(Blocks.COMPOSTER);
                case "profession_weaponsmith" -> new ItemStack(Blocks.GRINDSTONE);
                case "profession_toolsmith" -> new ItemStack(Blocks.SMITHING_TABLE);
                case "profession_fletcher" -> new ItemStack(Blocks.FLETCHING_TABLE);
                case "profession_cleric" -> new ItemStack(Blocks.BREWING_STAND);
                case "profession_cartographer" -> new ItemStack(Blocks.CARTOGRAPHY_TABLE);
                case "profession_mason" -> new ItemStack(Blocks.STONECUTTER);
                case "profession_fisherman" -> new ItemStack(Blocks.BARREL);
                case "profession_butcher" -> new ItemStack(Blocks.SMOKER);
                case "profession_shepherd" -> new ItemStack(Blocks.LOOM);
                case "profession_leatherworker" -> new ItemStack(Blocks.CAULDRON);
                default -> null;
            };
            return icon == null ? null : new CriterionObject("", icon, 0);
        }

        private static CriterionObject resolveCriterionObject(
                AchievementEntry entry,
                String criterion,
                ItemStack fallbackIcon,
                boolean preferEntity
        ) {
            CriterionObject namespacedObject = resolveNamespacedCriterionObject(
                    criterion, fallbackIcon, preferEntity
            );
            if (namespacedObject != null) {
                return namespacedObject;
            }

            String path = criterionPath(criterion);
            ResourceLocation advancementId = entry.holder.id();

            
            if ("evermoreachievements".equals(advancementId.getNamespace())
                    && "collections/by_the_book".equals(advancementId.getPath())
                    && path.startsWith("pattern_")) {
                String pattern = path.substring("pattern_".length());
                String templateItem = pattern + "_armor_trim_smithing_template";
                Optional<Item> item = BuiltInRegistries.ITEM.getOptional(
                        ResourceLocation.withDefaultNamespace(templateItem));
                if (item.isPresent() && item.get() != Items.AIR) {
                    ItemStack stack = new ItemStack(item.get());
                    return new CriterionObject(stack.getHoverName().getString(), stack, 0);
                }
            }

            
            if ("evermoreachievements".equals(advancementId.getNamespace())
                    && "collections/taste_and_color".equals(advancementId.getPath())) {
                ItemStack potionIcon = switch (path) {
                    case "potion_healing" -> PotionContents.createItemStack(Items.POTION, Potions.HEALING);
                    case "potion_fire_resistance" -> PotionContents.createItemStack(Items.POTION, Potions.FIRE_RESISTANCE);
                    case "potion_water_breathing" -> PotionContents.createItemStack(Items.POTION, Potions.WATER_BREATHING);
                    case "potion_swiftness" -> PotionContents.createItemStack(Items.POTION, Potions.SWIFTNESS);
                    default -> null;
                };
                if (potionIcon != null) {
                    return new CriterionObject(potionIcon.getHoverName().getString(), potionIcon, 0);
                }
            }

            
            if ("evermoreachievements".equals(advancementId.getNamespace())
                    && "collections/all_the_money".equals(advancementId.getPath())
                    && path.startsWith("material_")) {
                String material = path.substring("material_".length());
                String materialItem = switch (material) {
                    case "amethyst" -> "amethyst_shard";
                    case "copper" -> "copper_ingot";
                    case "diamond" -> "diamond";
                    case "emerald" -> "emerald";
                    case "gold" -> "gold_ingot";
                    case "iron" -> "iron_ingot";
                    case "lapis" -> "lapis_lazuli";
                    case "netherite" -> "netherite_ingot";
                    case "quartz" -> "quartz";
                    case "redstone" -> "redstone";
                    case "resin" -> "resin_brick";
                    default -> null;
                };
                if (materialItem != null) {
                    Optional<Item> item = BuiltInRegistries.ITEM.getOptional(
                            ResourceLocation.withDefaultNamespace(materialItem));
                    if (item.isPresent() && item.get() != Items.AIR) {
                        ItemStack stack = new ItemStack(item.get());
                        return new CriterionObject(stack.getHoverName().getString(), stack, 0);
                    }
                }
            }

            
            if ("collections/forest_herbarium".equals(entry.holder.id().getPath())) {
                String leafItem = switch (path) {
                    case "leaves_oak" -> "oak_leaves";
                    case "leaves_spruce" -> "spruce_leaves";
                    case "leaves_birch" -> "birch_leaves";
                    case "leaves_jungle" -> "jungle_leaves";
                    case "leaves_acacia" -> "acacia_leaves";
                    case "leaves_dark_oak" -> "dark_oak_leaves";
                    case "leaves_mangrove" -> "mangrove_leaves";
                    case "leaves_cherry" -> "cherry_leaves";
                    case "leaves_pale_oak" -> "pale_oak_leaves";
                    case "leaves_azalea" -> "azalea_leaves";
                    case "leaves_flowering_azalea" -> "flowering_azalea_leaves";
                    default -> null;
                };
                if (leafItem != null) {
                    Optional<Item> item = BuiltInRegistries.ITEM.getOptional(
                            ResourceLocation.withDefaultNamespace(leafItem)
                    );
                    if (item.isPresent() && item.get() != Items.AIR) {
                        ItemStack stack = new ItemStack(item.get());
                        return new CriterionObject(stack.getHoverName().getString(), stack, 0);
                    }
                }
            }

            
            
            if ("collections/at_your_own_risk".equals(entry.holder.id().getPath())) {
                String effectPath = path.startsWith("stew_") ? path.substring("stew_".length()) : path;
                Optional<MobEffect> effect = BuiltInRegistries.MOB_EFFECT.getOptional(
                        ResourceLocation.withDefaultNamespace(effectPath)
                );
                if (effect.isPresent()) {
                    return new CriterionObject(
                            effect.get().getDisplayName().getString(), fallbackIcon.copy(), 0
                    );
                }
            }

            
            
            if ("collections/barter_deal".equals(entry.holder.id().getPath())) {
                String tradePath = path.startsWith("barter_") ? path.substring("barter_".length()) : path;
                ItemStack tradeStack = switch (tradePath) {
                    case "enchanted_book", "book" -> new ItemStack(Items.ENCHANTED_BOOK);
                    case "iron_boots" -> new ItemStack(Items.IRON_BOOTS);
                    case "fire_resistance_potion" -> PotionContents.createItemStack(Items.POTION, Potions.FIRE_RESISTANCE);
                    case "splash_potion" -> PotionContents.createItemStack(Items.SPLASH_POTION, Potions.FIRE_RESISTANCE);
                    case "water_bottle" -> PotionContents.createItemStack(Items.POTION, Potions.WATER);
                    default -> {
                        ResourceLocation tradeItemId = ResourceLocation.tryParse("minecraft:" + tradePath);
                        Optional<Item> tradeItem = tradeItemId == null
                                ? Optional.empty() : BuiltInRegistries.ITEM.getOptional(tradeItemId);
                        yield tradeItem.filter(item -> item != Items.AIR).map(ItemStack::new).orElse(null);
                    }
                };
                if (tradeStack != null) {
                    return new CriterionObject(tradeStack.getHoverName().getString(), tradeStack, 0);
                }
            }

            
            
            
            if ("collections/end_of_shift".equals(entry.holder.id().getPath())
                    && path.startsWith("spawner_")) {
                String entityPath = path.substring("spawner_".length());
                ResourceLocation entityId = ResourceLocation.tryParse("minecraft:" + entityPath);
                if (entityId != null) {
                    CriterionObject entity = resolveEntityCriterion(entityId, 1, fallbackIcon);
                    if (entity != null) {
                        return entity;
                    }
                }
            }

            CriterionObject netherTourObject = resolveNetherTourCriterion(entry, path, fallbackIcon);
            if (netherTourObject != null) {
                return netherTourObject;
            }
            CriterionObject netherArchitectureObject = resolveNetherArchitectureCriterion(entry, path, fallbackIcon);
            if (netherArchitectureObject != null) {
                return netherArchitectureObject;
            }
            CriterionObject professionObject = resolveProfessionCriterion(entry, path);
            if (professionObject != null) {
                return professionObject;
            }
            String[] tokens = path.split("_");

            
            
            for (int start = 0; start < tokens.length; start++) {
                for (int end = tokens.length; end > start; end--) {
                    String candidate = String.join("_", java.util.Arrays.copyOfRange(tokens, start, end));
                    if (candidate.isBlank()) {
                        continue;
                    }
                    ResourceLocation id = ResourceLocation.tryParse("minecraft:" + candidate);
                    if (id == null) {
                        continue;
                    }

                    if (preferEntity) {
                        CriterionObject entity = resolveEntityCriterion(id, start, fallbackIcon);
                        if (entity != null) {
                            return entity;
                        }
                    }

                    Optional<Item> item = BuiltInRegistries.ITEM.getOptional(id);
                    if (item.isPresent() && item.get() != Items.AIR) {
                        ItemStack stack = new ItemStack(item.get());
                        return new CriterionObject(stack.getHoverName().getString(), stack, start);
                    }

                    Optional<Block> block = BuiltInRegistries.BLOCK.getOptional(id);
                    if (block.isPresent() && block.get().asItem() != Items.AIR) {
                        ItemStack stack = new ItemStack(block.get().asItem());
                        return new CriterionObject(stack.getHoverName().getString(), stack, start);
                    }

                    if (!preferEntity) {
                        CriterionObject entity = resolveEntityCriterion(id, start, fallbackIcon);
                        if (entity != null) {
                            return entity;
                        }
                    }

                    String biomeKey = "biome.minecraft." + candidate;
                    String biomeName = Component.translatable(biomeKey).getString();
                    if (!biomeName.equals(biomeKey)) {
                        return new CriterionObject(biomeName, fallbackIcon.copy(), start);
                    }

                    Optional<MobEffect> effect = BuiltInRegistries.MOB_EFFECT.getOptional(id);
                    if (effect.isPresent()) {
                        return new CriterionObject(effect.get().getDisplayName().getString(), fallbackIcon.copy(), start);
                    }

                    String structureKey = "structure.minecraft." + candidate;
                    String structureName = Component.translatable(structureKey).getString();
                    if (!structureName.equals(structureKey)) {
                        return new CriterionObject(structureName, fallbackIcon.copy(), start);
                    }

                    String enchantmentKey = "enchantment.minecraft." + candidate;
                    String enchantmentName = Component.translatable(enchantmentKey).getString();
                    if (!enchantmentName.equals(enchantmentKey)) {
                        return new CriterionObject(enchantmentName, fallbackIcon.copy(), start);
                    }
                }
            }
            return new CriterionObject("", fallbackIcon.copy(), tokens.length);
        }

        @Nullable
        private static CriterionObject resolveNamespacedCriterionObject(
                String criterion,
                ItemStack fallbackIcon,
                boolean preferEntity
        ) {
            if (criterion == null || criterion.indexOf(':') < 1) {
                return null;
            }

            ResourceLocation id = ResourceLocation.tryParse(criterion);
            if (id == null) {
                return null;
            }

            if (preferEntity) {
                CriterionObject entity = resolveEntityCriterion(id, 0, fallbackIcon);
                if (entity != null) {
                    return entity;
                }
            }

            Optional<Item> item = BuiltInRegistries.ITEM.getOptional(id);
            if (item.isPresent() && item.get() != Items.AIR) {
                ItemStack stack = new ItemStack(item.get());
                return new CriterionObject(stack.getHoverName().getString(), stack, 0);
            }

            Optional<Block> block = BuiltInRegistries.BLOCK.getOptional(id);
            if (block.isPresent() && block.get().asItem() != Items.AIR) {
                ItemStack stack = new ItemStack(block.get().asItem());
                return new CriterionObject(stack.getHoverName().getString(), stack, 0);
            }

            if (!preferEntity) {
                return resolveEntityCriterion(id, 0, fallbackIcon);
            }
            return null;
        }

        @Nullable
        private static CriterionObject resolveEntityCriterion(
                ResourceLocation id,
                int firstToken,
                ItemStack fallbackIcon
        ) {
            Optional<EntityType<?>> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(id);
            if (entityType.isEmpty()) {
                return null;
            }

            ResourceLocation eggId = ResourceLocation.tryParse(
                    id.getNamespace() + ":" + id.getPath() + "_spawn_egg"
            );
            Item egg = eggId == null
                    ? Items.AIR
                    : BuiltInRegistries.ITEM.getOptional(eggId).orElse(Items.AIR);
            ItemStack icon = egg == Items.AIR ? fallbackIcon.copy() : new ItemStack(egg);
            return new CriterionObject(entityType.get().getDescription().getString(), icon, firstToken);
        }

        private static String criterionPath(String criterion) {
            String path = criterion;
            int namespaceSeparator = path.indexOf(':');
            if (namespaceSeparator >= 0) {
                path = path.substring(namespaceSeparator + 1);
            }
            return path.replace('/', '_').toLowerCase(Locale.ROOT);
        }

        private static String localizeCriterionWords(String value) {
            if (value == null || value.isBlank()) {
                return "";
            }

            String language = Minecraft.getInstance().getLanguageManager().getSelected();
            boolean russian = language != null && language.toLowerCase(Locale.ROOT).startsWith("ru");
            if (value.equals("has_been_to")) {
                return russian ? "Посетить" : "Visit";
            }
            if (value.equals("killed_by")) {
                return russian ? "Погибнуть от" : "Killed by";
            }
            Map<String, String> words = russian ? RUSSIAN_CRITERION_WORDS : ENGLISH_CRITERION_WORDS;
            String[] tokens = value.replace('-', '_').split("_");
            List<String> translated = new ArrayList<>();
            for (String token : tokens) {
                if (token.isBlank()) {
                    continue;
                }
                String word = words.getOrDefault(token, token);
                if (!word.isBlank()) {
                    translated.add(word);
                }
            }
            if (translated.isEmpty()) {
                return "";
            }
            String result = String.join(" ", translated);
            return Character.toUpperCase(result.charAt(0)) + result.substring(1);
        }

        private static final Map<String, String> RUSSIAN_CRITERION_WORDS = Map.ofEntries(
                Map.entry("has", "Получить"), Map.entry("have", "Иметь"),
                Map.entry("get", "Получить"), Map.entry("got", "Получить"),
                Map.entry("obtain", "Получить"), Map.entry("obtained", "Получить"),
                Map.entry("killed", "Убить"), Map.entry("kill", "Убить"),
                Map.entry("killing", "Убить"), Map.entry("bred", "Развести"),
                Map.entry("breed", "Развести"), Map.entry("tamed", "Приручить"),
                Map.entry("tame", "Приручить"), Map.entry("used", "Использовать"),
                Map.entry("use", "Использовать"), Map.entry("crafted", "Создать"),
                Map.entry("craft", "Создать"), Map.entry("placed", "Поставить"),
                Map.entry("place", "Поставить"), Map.entry("mined", "Добыть"),
                Map.entry("mine", "Добыть"), Map.entry("visited", "Посетить"),
                Map.entry("visit", "Посетить"), Map.entry("entered", "Посетить"),
                Map.entry("enter", "Посетить"), Map.entry("consumed", "Съесть"),
                Map.entry("consume", "Съесть"), Map.entry("ate", "Съесть"),
                Map.entry("traded", "Обменять"), Map.entry("trade", "Торговать"),
                Map.entry("fished", "Выловить"), Map.entry("fish", "Рыба"),
                Map.entry("shot", "Попасть"), Map.entry("hit", "Попасть"),
                Map.entry("all", "всех"), Map.entry("any", "любого"),
                Map.entry("the", ""), Map.entry("a", ""), Map.entry("an", ""), Map.entry("been", ""),
                Map.entry("of", "из"), Map.entry("with", "с"), Map.entry("by", "от"),
                Map.entry("in", "в"), Map.entry("on", "на"), Map.entry("at", "у"),
                Map.entry("to", "в"), Map.entry("near", "рядом"),
                Map.entry("mob", "моб"), Map.entry("mobs", "мобов"),
                Map.entry("monster", "монстр"), Map.entry("monsters", "монстров"),
                Map.entry("animal", "животное"), Map.entry("animals", "животных"),
                Map.entry("biome", "биом"), Map.entry("biomes", "биомы"),
                Map.entry("dimension", "измерение"), Map.entry("allay", "эйлея"),
                Map.entry("nether", "Незер"), Map.entry("end", "Энд"),
                Map.entry("overworld", "обычный мир"), Map.entry("village", "деревня"),
                Map.entry("fortress", "крепость"), Map.entry("bastion", "бастион"),
                Map.entry("stronghold", "крепость"), Map.entry("mansion", "особняк"),
                Map.entry("monument", "монумент"), Map.entry("ancient", "древний"),
                Map.entry("city", "город"), Map.entry("deep", "глубинный"),
                Map.entry("dark", "мрак"), Map.entry("ocean", "океан"),
                Map.entry("forest", "лес"), Map.entry("desert", "пустыня"),
                Map.entry("jungle", "джунгли"), Map.entry("swamp", "болото"),
                Map.entry("snow", "снег"), Map.entry("ice", "лёд"),
                Map.entry("plains", "равнина"), Map.entry("badlands", "бедленд"),
                Map.entry("savanna", "саванна"), Map.entry("taiga", "тайга"),
                Map.entry("river", "река"), Map.entry("effect", "эффект"),
                Map.entry("effects", "эффекты"), Map.entry("potion", "зелье"),
                Map.entry("armor", "броня"), Map.entry("item", "предмет"),
                Map.entry("items", "предметы"), Map.entry("player", "игрок"),
                Map.entry("lightning", "молния"), Map.entry("bell", "колокол"),
                Map.entry("recipe", "рецепт"), Map.entry("sneak", "красться"),
                Map.entry("nearby", "поблизости"), Map.entry("fall", "упасть"),
                Map.entry("after", "после"), Map.entry("explosion", "взрыв"),
                Map.entry("from", "из"), Map.entry("through", "через"), Map.entry("and", "и"),
                Map.entry("while", "пока"), Map.entry("riding", "верхом"), Map.entry("horse", "лошадь"),
                Map.entry("target", "цель"), Map.entry("arrow", "стрела"), Map.entry("shoot", "выстрелить"),
                Map.entry("projectile", "снаряд"), Map.entry("avoid", "избежать"),
                Map.entry("vibration", "вибрация"), Map.entry("bee", "пчела"),
                Map.entry("nest", "гнездо"), Map.entry("destroyed", "разрушить"),
                Map.entry("cured", "вылечить"), Map.entry("villager", "житель"),
                Map.entry("sheared", "остричь"), Map.entry("equipment", "снаряжение"),
                Map.entry("channelled", "направить"), Map.entry("channeled", "направить"),
                Map.entry("summoned", "призвать"), Map.entry("entity", "существо"),
                Map.entry("container", "контейнер"), Map.entry("loot", "добыча"),
                Map.entry("changed", "изменить"), Map.entry("frost", "лёд"),
                Map.entry("walker", "ходок"), Map.entry("distance", "расстояние"),
                Map.entry("drink", "выпить"), Map.entry("brewed", "сварить"),
                Map.entry("filled", "наполнить"), Map.entry("bucket", "ведро"),
                Map.entry("hooked", "поймать на крючок"), Map.entry("rod", "удочка"),
                Map.entry("catalyst", "катализатор"), Map.entry("sculk", "скалк"),
                Map.entry("generated", "создать"), Map.entry("returned", "вернуться")
        );

        private static final Map<String, String> ENGLISH_CRITERION_WORDS = Map.ofEntries(
                Map.entry("has", "Have"), Map.entry("have", "Have"),
                Map.entry("get", "Get"), Map.entry("got", "Get"),
                Map.entry("obtain", "Obtain"), Map.entry("obtained", "Obtain"),
                Map.entry("killed", "Kill"), Map.entry("kill", "Kill"),
                Map.entry("killing", "Kill"), Map.entry("bred", "Breed"),
                Map.entry("breed", "Breed"), Map.entry("tamed", "Tame"),
                Map.entry("tame", "Tame"), Map.entry("used", "Use"),
                Map.entry("use", "Use"), Map.entry("crafted", "Craft"),
                Map.entry("craft", "Craft"), Map.entry("placed", "Place"),
                Map.entry("place", "Place"), Map.entry("mined", "Mine"),
                Map.entry("mine", "Mine"), Map.entry("visited", "Visit"),
                Map.entry("visit", "Visit"), Map.entry("entered", "Enter"),
                Map.entry("enter", "Enter"), Map.entry("consumed", "Consume"),
                Map.entry("consume", "Consume"), Map.entry("ate", "Eat"),
                Map.entry("traded", "Trade"), Map.entry("trade", "Trade"),
                Map.entry("fished", "Fish"), Map.entry("fish", "Fish"),
                Map.entry("shot", "Hit"), Map.entry("hit", "Hit"),
                Map.entry("all", "all"), Map.entry("any", "any"),
                Map.entry("the", "the"), Map.entry("a", "a"), Map.entry("an", "an"), Map.entry("been", ""),
                Map.entry("of", "of"), Map.entry("with", "with"), Map.entry("by", "by"),
                Map.entry("in", "in"), Map.entry("on", "on"), Map.entry("at", "at"),
                Map.entry("to", "to"), Map.entry("near", "near"),
                Map.entry("mob", "mob"), Map.entry("mobs", "mobs"),
                Map.entry("monster", "monster"), Map.entry("monsters", "monsters"),
                Map.entry("animal", "animal"), Map.entry("animals", "animals"),
                Map.entry("biome", "biome"), Map.entry("biomes", "biomes"),
                Map.entry("dimension", "dimension"), Map.entry("nether", "Nether"),
                Map.entry("end", "End"), Map.entry("overworld", "Overworld"),
                Map.entry("village", "village"), Map.entry("fortress", "fortress"),
                Map.entry("bastion", "bastion"), Map.entry("stronghold", "stronghold"),
                Map.entry("mansion", "mansion"), Map.entry("monument", "monument"),
                Map.entry("ancient", "ancient"), Map.entry("city", "city"),
                Map.entry("deep", "deep"), Map.entry("dark", "dark"),
                Map.entry("ocean", "ocean"), Map.entry("forest", "forest"),
                Map.entry("desert", "desert"), Map.entry("jungle", "jungle"),
                Map.entry("swamp", "swamp"), Map.entry("snow", "snow"),
                Map.entry("ice", "ice"), Map.entry("plains", "plains"),
                Map.entry("badlands", "badlands"), Map.entry("savanna", "savanna"),
                Map.entry("taiga", "taiga"), Map.entry("river", "river"),
                Map.entry("effect", "effect"), Map.entry("effects", "effects"),
                Map.entry("potion", "potion"), Map.entry("armor", "armor"),
                Map.entry("item", "item"), Map.entry("items", "items"),
                Map.entry("player", "player"), Map.entry("lightning", "lightning"),
                Map.entry("bell", "bell"), Map.entry("recipe", "recipe"),
                Map.entry("sneak", "sneak"), Map.entry("nearby", "nearby"),
                Map.entry("fall", "fall"), Map.entry("after", "after"),
                Map.entry("explosion", "explosion"),
                Map.entry("from", "from"), Map.entry("through", "through"), Map.entry("and", "and"),
                Map.entry("while", "while"), Map.entry("riding", "riding"), Map.entry("horse", "horse"),
                Map.entry("target", "target"), Map.entry("arrow", "arrow"), Map.entry("shoot", "shoot"),
                Map.entry("projectile", "projectile"), Map.entry("avoid", "avoid"),
                Map.entry("vibration", "vibration"), Map.entry("bee", "bee"),
                Map.entry("nest", "nest"), Map.entry("destroyed", "destroyed"),
                Map.entry("cured", "cured"), Map.entry("villager", "villager"),
                Map.entry("sheared", "sheared"), Map.entry("equipment", "equipment"),
                Map.entry("channelled", "channeled"), Map.entry("channeled", "channeled"),
                Map.entry("summoned", "summoned"), Map.entry("entity", "entity"),
                Map.entry("container", "container"), Map.entry("loot", "loot"),
                Map.entry("changed", "changed"), Map.entry("frost", "frost"),
                Map.entry("walker", "walker"), Map.entry("distance", "distance"),
                Map.entry("drink", "drink"), Map.entry("brewed", "brew"),
                Map.entry("filled", "fill"), Map.entry("bucket", "bucket"),
                Map.entry("hooked", "hook"), Map.entry("rod", "rod"),
                Map.entry("catalyst", "catalyst"), Map.entry("sculk", "sculk"),
                Map.entry("generated", "generate"), Map.entry("returned", "return")
        );

        @Override
        protected void init() {
            listLeft = OUTER_MARGIN;
            listRight = width - OUTER_MARGIN;
            listTop = 88;
            listBottom = height - OUTER_MARGIN;
            int columns = REQUIREMENT_COLUMNS;
            int rows = (int) Math.ceil(requirementLines.size() / (double) columns);
            int contentHeight = rows == 0 ? 0 : rows * REQUIREMENT_CARD_HEIGHT + (rows - 1) * CARD_GAP;
            maxScroll = Math.max(0, contentHeight - (listBottom - listTop));
            scroll = clamp(scroll, 0.0, maxScroll);
            targetScroll = clamp(targetScroll, 0.0, maxScroll);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        protected void renderBlurredBackground() {
            
        }

        @Override
        public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            parent.renderBackdrop(graphics);
            smoothScroll();

            int cardWidth = CARD_TEXTURE_WIDTH;
            int cardX = (width - cardWidth) / 2;
            boolean headerHovered = mouseX >= cardX && mouseX < cardX + cardWidth
                    && mouseY >= 28 && mouseY < 28 + CARD_HEIGHT;
            long now = System.currentTimeMillis();
            if (headerHovered && !headerCardHovered) {
                headerCardHoverStartMillis = now;
            }
            headerCardHovered = headerHovered;
            long headerHoverElapsed = headerHovered ? Math.max(0L, now - headerCardHoverStartMillis) : 0L;
            parent.renderAchievementCard(
                    graphics, entry, cardX, 28, cardWidth, headerHovered, headerHoverElapsed
            );

            int cardGap = CARD_GAP;
            int columns = REQUIREMENT_COLUMNS;
            int gridWidth = listRight - listLeft;
            int cellWidth = (gridWidth - (columns - 1) * cardGap) / columns;

            graphics.enableScissor(listLeft, listTop, listRight, listBottom);
            for (int i = 0; i < requirementLines.size(); i++) {
                int column = i % columns;
                int row = i / columns;
                int x = listLeft + column * (cellWidth + cardGap);
                int y = listTop + row * (REQUIREMENT_CARD_HEIGHT + cardGap) - (int) Math.round(scroll);
                if (y + REQUIREMENT_CARD_HEIGHT < listTop || y > listBottom) {
                    continue;
                }
                renderRequirementCard(graphics, requirementLines.get(i), x, y, cellWidth);
            }
            graphics.disableScissor();
            super.render(graphics, mouseX, mouseY, partialTick);
        }

        private void renderRequirementCard(
                GuiGraphics graphics,
                RequirementLine line,
                int x,
                int y,
                int cardWidth
        ) {
            ResourceLocation texture = line.complete ? REQUIREMENT_COMPLETED : REQUIREMENT_UNCOMPLETED;
            parent.drawRequirementCardTexture(graphics, texture, x, y, cardWidth);

            
            
            int iconCenterX = x + REQUIREMENT_ICON_AREA_WIDTH / 2;
            int iconCenterY = y + REQUIREMENT_CARD_HEIGHT / 2;
            int iconX = iconCenterX - REQUIREMENT_ICON_SIZE / 2;
            int iconY = iconCenterY - REQUIREMENT_ICON_SIZE / 2;
            if (line.customTexture != null) {
                parent.drawTexture(graphics, line.customTexture, iconX, iconY,
                        REQUIREMENT_ICON_SIZE, REQUIREMENT_ICON_SIZE,
                        REQUIREMENT_ICON_SIZE, REQUIREMENT_ICON_SIZE);
            } else {
                
                
                graphics.pose().pushPose();
                graphics.pose().translate(iconCenterX, iconCenterY, 0.0D);
                float iconScale = REQUIREMENT_ICON_SIZE / 16.0F;
                graphics.pose().scale(iconScale, iconScale, 1.0F);
                graphics.renderItem(line.icon, -8, -8);
                graphics.pose().popPose();
            }

            String label = line.text == null ? "" : line.text;
            int textX = x + REQUIREMENT_TEXT_LEFT_INSET;
            int maxTextWidth = Math.max(1, cardWidth - REQUIREMENT_TEXT_LEFT_INSET
                    - REQUIREMENT_TEXT_RIGHT_INSET);
            List<FormattedCharSequence> wrappedLines = font.split(Component.literal(label), maxTextWidth);
            int visibleLineCount = Math.min(REQUIREMENT_MAX_TEXT_LINES, wrappedLines.size());
            int textBlockHeight = visibleLineCount * font.lineHeight;
            int textY = y + (REQUIREMENT_CARD_HEIGHT - textBlockHeight) / 2;

            for (int lineIndex = 0; lineIndex < visibleLineCount; lineIndex++) {
                graphics.drawString(font, wrappedLines.get(lineIndex), textX,
                        textY + lineIndex * font.lineHeight, COLOR_TEXT, false);
            }
        }

        private void smoothScroll() {
            double difference = targetScroll - scroll;
            if (Math.abs(difference) < 0.15) {
                scroll = targetScroll;
            } else {
                scroll += difference * 0.24;
            }
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
            if (mouseY >= listTop && mouseY <= listBottom
                    && mouseX >= listLeft && mouseX <= listRight) {
                targetScroll = clamp(targetScroll - verticalAmount * 28.0, 0.0, maxScroll);
                return true;
            }
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }

        @Override
        public void onClose() {
            Minecraft.getInstance().setScreen(parent);
        }
    }

}
