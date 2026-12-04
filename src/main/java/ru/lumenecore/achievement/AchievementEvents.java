package ru.lumenecore.achievement;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownSplashPotion;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.InstrumentComponent;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.loot.LootTable;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import java.util.Comparator;
import java.util.UUID;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;


public final class AchievementEvents {
    private static final String MOD_ID = "evermoreachievements";
    private static final ResourceLocation SIMPLE_DUNGEON_LOOT = ResourceLocation.withDefaultNamespace("chests/simple_dungeon");

    private static final List<String> POTTERY_SHERDS = List.of(
            "angler_pottery_sherd", "archer_pottery_sherd", "arms_up_pottery_sherd",
            "blade_pottery_sherd", "brewer_pottery_sherd", "burn_pottery_sherd",
            "danger_pottery_sherd", "explorer_pottery_sherd", "flow_pottery_sherd",
            "friend_pottery_sherd", "guster_pottery_sherd", "heart_pottery_sherd",
            "heartbreak_pottery_sherd", "howl_pottery_sherd", "miner_pottery_sherd",
            "mourner_pottery_sherd", "plenty_pottery_sherd", "prize_pottery_sherd",
            "scrape_pottery_sherd", "sheaf_pottery_sherd", "shelter_pottery_sherd",
            "skull_pottery_sherd", "snort_pottery_sherd"
    );

    private static final List<String> MOB_HEADS = List.of(
            "creeper_head", "skeleton_skull", "wither_skeleton_skull",
            "zombie_head", "piglin_head", "dragon_head"
    );

    
    private static final List<String> MUSIC_DISCS = List.of(
            "music_disc_11", "music_disc_13", "music_disc_5", "music_disc_blocks",
            "music_disc_cat", "music_disc_chirp", "music_disc_creator",
            "music_disc_creator_music_box", "music_disc_far", "music_disc_mall",
            "music_disc_mellohi", "music_disc_otherside", "music_disc_pigstep",
            "music_disc_precipice", "music_disc_relic", "music_disc_stal",
            "music_disc_strad", "music_disc_wait", "music_disc_ward"
    );

    private static final Set<String> GOAT_HORN_INSTRUMENTS = Set.of(
            "ponder_goat_horn", "sing_goat_horn", "seek_goat_horn", "feel_goat_horn",
            "admire_goat_horn", "call_goat_horn", "yearn_goat_horn", "dream_goat_horn"
    );

    private static final List<String> DYE_ITEMS = List.of(
            "white_dye", "orange_dye", "magenta_dye", "light_blue_dye",
            "yellow_dye", "lime_dye", "pink_dye", "gray_dye",
            "light_gray_dye", "cyan_dye", "purple_dye", "blue_dye",
            "brown_dye", "green_dye", "red_dye", "black_dye"
    );

    private static final List<String> ENCHANTMENTS = List.of(
            "aqua_affinity", "bane_of_arthropods", "binding_curse", "blast_protection",
            "breach", "channeling", "density", "depth_strider", "efficiency",
            "feather_falling", "fire_aspect", "fire_protection", "flame", "fortune",
            "frost_walker", "impaling", "infinity", "knockback", "looting", "loyalty",
            "luck_of_the_sea", "lure", "mending", "multishot", "piercing", "power",
            "projectile_protection", "protection", "punch", "quick_charge", "respiration",
            "riptide", "sharpness", "silk_touch", "smite", "soul_speed", "sweeping_edge",
            "swift_sneak", "thorns", "unbreaking", "vanishing_curse", "wind_burst"
    );

    private static final Set<String> FOX_FOOD_ITEMS = Set.of(
            "apple", "baked_potato", "beetroot", "beetroot_soup", "bread", "carrot", "chorus_fruit",
            "cooked_chicken", "cooked_cod", "cooked_mutton", "cooked_porkchop", "cooked_rabbit",
            "cooked_salmon", "cookie", "dried_kelp", "enchanted_golden_apple", "glow_berries",
            "golden_apple", "golden_carrot", "honey_bottle", "melon_slice", "mushroom_stew",
            "poisonous_potato", "potato", "pufferfish", "pumpkin_pie", "rabbit_stew", "beef",
            "chicken", "cod", "mutton", "porkchop", "rabbit", "salmon", "rotten_flesh",
            "spider_eye", "cooked_beef", "suspicious_stew", "sweet_berries", "tropical_fish"
    );

    
    private static final Map<UUID, UUID> FOX_FOOD_GIVERS = new HashMap<>();

    private static final Set<Item> CAT_MORNING_GIFTS = Set.of(
            Items.RABBIT_FOOT, Items.RABBIT_HIDE, Items.STRING, Items.ROTTEN_FLESH,
            Items.FEATHER, Items.CHICKEN, Items.PHANTOM_MEMBRANE
    );
    private static final Map<UUID, CatGiftWindow> CAT_GIFT_WINDOWS = new HashMap<>();
    private static final Map<UUID, TrackedCatGift> TRACKED_CAT_GIFTS = new HashMap<>();
    private static final Map<UUID, RaidAttempt> RAID_ATTEMPTS = new HashMap<>();
    private static final Map<UUID, Boolean> PREVIOUS_FIRE_STATE = new HashMap<>();
    private static final Map<UUID, UUID> SQUID_INK_DROPS = new HashMap<>();
    private static final Map<UUID, UUID> DROWNED_TRIDENT_DROPS = new HashMap<>();

    private static final Map<Item, String> SHERD_ITEMS = createItemCriteria(POTTERY_SHERDS, "shard_");
    private static final Map<Item, String> HEAD_ITEMS = createItemCriteria(MOB_HEADS, "head_");
    private static final Map<Item, String> MUSIC_DISC_ITEMS = createItemCriteria(MUSIC_DISCS, "disc_");
    private static final Map<Item, String> DYE_CRITERIA = createItemCriteria(DYE_ITEMS, "dye_");
    private static final Map<Item, String> ICE_CRITERIA = Map.of(
            Items.ICE, "ice",
            Items.PACKED_ICE, "packed_ice",
            Items.BLUE_ICE, "blue_ice"
    );
    private static final Map<Item, String> ANVIL_CRITERIA = Map.of(
            Items.ANVIL, "anvil",
            Items.CHIPPED_ANVIL, "chipped_anvil",
            Items.DAMAGED_ANVIL, "damaged_anvil"
    );

    
    private static final Map<String, String> MOB_KILL_ADVANCEMENTS = Map.ofEntries(
            Map.entry("zombie", "last_one_standing"),
            Map.entry("zombie_villager", "dead_souls"),
            Map.entry("husk", "curse_of_the_desert"),
            Map.entry("spider", "web_of_fear"),
            Map.entry("skeleton", "bone_mender"),
            Map.entry("stray", "frozen_threat"),
            Map.entry("drowned", "dried_up"),
            Map.entry("bogged", "dirty_business"),
            Map.entry("creeper", "no_consequences"),
            Map.entry("witch", "witching_hour"),
            Map.entry("phantom", "might_as_well_sleep"),
            Map.entry("creaking", "keep_both_eyes_open"),
            Map.entry("pillager", "in_the_crosshairs"),
            Map.entry("vindicator", "war_axe"),
            Map.entry("evoker", "magic_outlawed"),
            Map.entry("vex", "little_nuisance"),
            Map.entry("ravager", "no_brakes"),
            Map.entry("cave_spider", "keep_your_eyes_peeled"),
            Map.entry("silverfish", "small_but_nasty"),
            Map.entry("endermite", "uninvited_guest"),
            Map.entry("enderman", "intense_interest"),
            Map.entry("shulker", "flight_is_fine"),
            Map.entry("wither_skeleton", "off_with_their_head"),
            Map.entry("blaze", "playing_with_fire"),
            Map.entry("ghast", "hot_air_balloon"),
            Map.entry("magma_cube", "division_without_remainder"),
            Map.entry("hoglin", "wild_boarishness"),
            Map.entry("zoglin", "past_its_prime"),
            Map.entry("piglin", "gold_rush"),
            Map.entry("piglin_brute", "brutality_is_punished"),
            Map.entry("zombified_piglin", "one_for_all"),
            Map.entry("breeze", "head_in_the_wind"),
            Map.entry("guardian", "eye_to_eye"),
            Map.entry("elder_guardian", "last_shift"),
            Map.entry("warden", "silence_is_golden"),
            Map.entry("axolotl", "alive_and_kicking"),
            Map.entry("armadillo", "tough_nut_armadillo"),
            Map.entry("bat", "night_visitor"),
            Map.entry("bee", "rest_in_honey"),
            Map.entry("camel", "ship_of_the_desert"),
            Map.entry("cat", "nine_lives"),
            Map.entry("chicken", "feather_and_ashes"),
            Map.entry("cod", "fish_of_my_dreams"),
            Map.entry("cow", "a_meaty_question"),
            Map.entry("dolphin", "last_swim"),
            Map.entry("donkey", "heavy_load"),
            Map.entry("fox", "wrong_season_coat"),
            Map.entry("frog", "frogtastrophe"),
            Map.entry("glow_squid", "fond_memories"),
            Map.entry("goat", "horny_temper"),
            Map.entry("horse", "kicked_the_bucket"),
            Map.entry("iron_golem", "breaking_not_building"),
            Map.entry("llama", "exchange_of_pleasantries"),
            Map.entry("mooshroom", "not_that_kind_of_cow"),
            Map.entry("mule", "burden_on_the_soul"),
            Map.entry("ocelot", "cat_and_mouse"),
            Map.entry("panda", "not_a_joking_matter"),
            Map.entry("parrot", "echoes_of_the_jungle"),
            Map.entry("polar_bear", "bear_necessity"),
            Map.entry("pig", "until_the_last_oink"),
            Map.entry("pufferfish", "puffed_up"),
            Map.entry("rabbit", "two_birds_one_stone"),
            Map.entry("salmon", "against_the_current"),
            Map.entry("sheep", "sheepish_fate"),
            Map.entry("snow_golem", "thaw"),
            Map.entry("sniffer", "sniffing_around"),
            Map.entry("squid", "ink_screen"),
            Map.entry("strider", "last_ride"),
            Map.entry("tadpole", "metamorphosis"),
            Map.entry("tropical_fish", "sea_of_colours"),
            Map.entry("turtle", "quiet_as_water"),
            Map.entry("wolf", "wolfish_fate"),
            Map.entry("wandering_trader", "black_friday"),
            Map.entry("trader_llama", "last_spit"),
            Map.entry("villager", "demographic_decline"),
            Map.entry("allay", "collection_complete")
    );

    
    private static final Map<UUID, Long> LIGHTNING_MOOSHROOMS = new HashMap<>();
    
    private static final Map<UUID, Long> LIGHTNING_MOOSHROOM_COWS = new HashMap<>();

    private static final Map<StructureStart, Boolean> ABANDONED_VILLAGE_CACHE = new WeakHashMap<>();
    private static final Map<StructureStart, Long> VILLAGE_SCAN_COOLDOWN = new WeakHashMap<>();
    private static long tickCounter;

    private AchievementEvents() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(AchievementEvents::onServerTick);
        PlayerBlockBreakEvents.AFTER.register(AchievementEvents::onPlayerBlockBreak);
        ServerLivingEntityEvents.AFTER_DEATH.register(AchievementEvents::onLivingEntityDeath);
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
            if (blocked || damageTaken <= 0.0F) return;

            if (!(entity instanceof ServerPlayer player)) return;
            markRaidDamaged(player);

            
            ResourceLocation attackerId = source.getEntity() == null ? null
                    : BuiltInRegistries.ENTITY_TYPE.getKey(source.getEntity().getType());
            if (attackerId != null && ResourceLocation.withDefaultNamespace("bee").equals(attackerId)) {
                award(player, "adventures/bee_retribution", "complete");
            }
            if ("cactus".equals(source.type().msgId())) {
                award(player, "adventures/a_little_lower", "complete");
            }
        });
    }

    private static void onServerTick(MinecraftServer server) {
        tickCounter++;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            scanCollectionInventory(player);
            checkSkeletonDuel(player);
            updateDepthAchievements(player);
            updateFireExtinguishAchievement(player);
            updateRaidProgress(player);

            
            
            if (!player.getShoulderEntityLeft().isEmpty()
                    && !player.getShoulderEntityRight().isEmpty()) {
                award(player, "adventures/colorful_epaulettes", "complete");
            }

            if (player.getItemBySlot(EquipmentSlot.HEAD).is(Items.DRAGON_HEAD)) {
                award(player, "adventures/not_the_size", "complete");
            }

            if (player.isInWater()) {
                award(player, "adventures/like_fish_in_water", "complete");
            }
            if (player.getY() > 1000.0D) {
                award(player, "challenges/above_the_stars", "complete");
            }

            if (tickCounter % 5L == 0L) {
                checkStructures(player);
            }
            if (tickCounter % 5L == 0L) {
                checkDungeonRoom(player);
            }
        }
        if (tickCounter % 200L == 0L) {
            cleanupCatGiftTracking(server);
            cleanupLightningMooshroomTracking(server);
        }
    }

    private static void updateDepthAchievements(ServerPlayer player) {
        if (player.serverLevel().dimension() != Level.OVERWORLD) return;

        if (player.getY() < 0.0D) {
            award(player, "exploration/to_the_bottom", "complete");
        }
        if (player.getY() < -65.0D) {
            award(player, "exploration/break_the_bottom", "complete");
        }
    }

    private static void updateFireExtinguishAchievement(ServerPlayer player) {
        UUID playerId = player.getUUID();
        boolean burningNow = player.isOnFire();
        boolean wasBurning = PREVIOUS_FIRE_STATE.getOrDefault(playerId, burningNow);
        if (wasBurning && !burningNow && player.isInWater()) {
            award(player, "adventures/one_less_problem", "complete");
        }
        PREVIOUS_FIRE_STATE.put(playerId, burningNow);
    }

    private static void updateRaidProgress(ServerPlayer player) {
        UUID playerId = player.getUUID();
        RaidAttempt attempt = RAID_ATTEMPTS.get(playerId);
        if (attempt != null && attempt.raid.isOver()) {
            if (attempt.raid.isVictory() && !attempt.tookDamage) {
                award(player, "challenges/no_scratch", "complete");
            }
            RAID_ATTEMPTS.remove(playerId);
            attempt = null;
        }

        Raid nearbyRaid = player.serverLevel().getRaids().getNearbyRaid(player.blockPosition(), 96);
        if (nearbyRaid != null && nearbyRaid.isStarted() && !nearbyRaid.isOver()) {
            if (attempt == null || attempt.raid != nearbyRaid) {
                RAID_ATTEMPTS.put(playerId, new RaidAttempt(nearbyRaid));
            }
        }
    }

    private static void markRaidDamaged(ServerPlayer player) {
        UUID playerId = player.getUUID();
        RaidAttempt attempt = RAID_ATTEMPTS.get(playerId);
        if (attempt == null) {
            Raid nearbyRaid = player.serverLevel().getRaids().getNearbyRaid(player.blockPosition(), 96);
            if (nearbyRaid != null && nearbyRaid.isStarted() && !nearbyRaid.isOver()) {
                attempt = new RaidAttempt(nearbyRaid);
                RAID_ATTEMPTS.put(playerId, attempt);
            }
        }
        if (attempt != null) {
            attempt.tookDamage = true;
        }
    }

    
    public static void openCatGiftWindow(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        CAT_GIFT_WINDOWS.put(player.getUUID(), new CatGiftWindow(
                level, player.blockPosition().immutable(), level.getGameTime() + 100L));
    }

    
    public static void trackCatGift(ItemEntity itemEntity) {
        if (!(itemEntity.level() instanceof ServerLevel level)
                || itemEntity.getAge() > 5
                || !CAT_MORNING_GIFTS.contains(itemEntity.getItem().getItem())
                || TRACKED_CAT_GIFTS.containsKey(itemEntity.getUUID())) {
            return;
        }

        UUID matchedOwnerId = null;
        for (Map.Entry<UUID, CatGiftWindow> entry : CAT_GIFT_WINDOWS.entrySet()) {
            CatGiftWindow window = entry.getValue();
            if (window.level != level || level.getGameTime() > window.expiresAt
                    || itemEntity.distanceToSqr(window.position.getX() + 0.5D,
                    window.position.getY() + 0.5D, window.position.getZ() + 0.5D) > 144.0D) {
                continue;
            }

            ServerPlayer owner = level.getServer().getPlayerList().getPlayer(entry.getKey());
            if (owner == null || owner.serverLevel() != level) {
                continue;
            }

            boolean nearbyOwnedCat = level.getEntitiesOfClass(Cat.class,
                            itemEntity.getBoundingBox().inflate(8.0D)).stream()
                    .anyMatch(cat -> cat.isTame() && cat.isOwnedBy(owner));
            if (nearbyOwnedCat) {
                matchedOwnerId = owner.getUUID();
                break;
            }
        }
        if (matchedOwnerId != null) {
            TRACKED_CAT_GIFTS.put(itemEntity.getUUID(), new TrackedCatGift(
                    matchedOwnerId, level, level.getGameTime() + 6000L));
            CAT_GIFT_WINDOWS.remove(matchedOwnerId);
        }
    }

    
    public static void onCatGiftPickedUp(ServerPlayer player, ItemEntity itemEntity) {
        TrackedCatGift gift = TRACKED_CAT_GIFTS.remove(itemEntity.getUUID());
        if (gift != null && gift.level == player.serverLevel()
                && gift.ownerId.equals(player.getUUID())) {
            award(player, "adventures/love_from_a_cat", "complete");
        }
    }

    
    public static void markLightningMooshroom(MushroomCow mooshroom) {
        if (mooshroom.level() instanceof ServerLevel level) {
            LIGHTNING_MOOSHROOMS.put(mooshroom.getUUID(), level.getGameTime() + 12000L);
        }
    }

    public static boolean isMarkedLightningMooshroom(MushroomCow mooshroom) {
        Long expiresAt = LIGHTNING_MOOSHROOMS.get(mooshroom.getUUID());
        return expiresAt != null && mooshroom.level() instanceof ServerLevel level
                && level.getGameTime() <= expiresAt;
    }

    
    public static Set<UUID> getNearbyCowIds(MushroomCow mooshroom) {
        if (!(mooshroom.level() instanceof ServerLevel level)) {
            return Set.of();
        }
        Set<UUID> result = new HashSet<>();
        for (Cow cow : level.getEntitiesOfClass(Cow.class, mooshroom.getBoundingBox().inflate(2.0D))) {
            result.add(cow.getUUID());
        }
        return Set.copyOf(result);
    }

    



    public static void onLightningMooshroomSheared(
            MushroomCow mooshroom,
            Set<UUID> cowsBeforeShearing
    ) {
        if (!(mooshroom.level() instanceof ServerLevel level)) {
            return;
        }
        Long expiresAt = LIGHTNING_MOOSHROOMS.remove(mooshroom.getUUID());
        if (expiresAt == null || level.getGameTime() > expiresAt) {
            return;
        }

        Cow convertedCow = level.getEntitiesOfClass(
                        Cow.class, mooshroom.getBoundingBox().inflate(2.0D))
                .stream()
                .filter(cow -> !cowsBeforeShearing.contains(cow.getUUID()))
                .filter(cow -> cow.distanceToSqr(mooshroom.position()) <= 2.25D)
                .min(Comparator.comparingDouble(cow -> cow.distanceToSqr(mooshroom.position())))
                .orElse(null);
        if (convertedCow != null) {
            LIGHTNING_MOOSHROOM_COWS.put(convertedCow.getUUID(), expiresAt);
        }
    }

    public static boolean isLightningMooshroomCow(Cow cow) {
        Long expiresAt = LIGHTNING_MOOSHROOM_COWS.get(cow.getUUID());
        return expiresAt != null && cow.level() instanceof ServerLevel level
                && level.getGameTime() <= expiresAt;
    }

    public static void onLightningMooshroomMilked(ServerPlayer player, Cow cow) {
        Long expiresAt = LIGHTNING_MOOSHROOM_COWS.remove(cow.getUUID());
        if (expiresAt != null && player.serverLevel().getGameTime() <= expiresAt) {
            award(player, "adventures/red_and_white", "complete");
        }
    }

    private static void cleanupLightningMooshroomTracking(MinecraftServer server) {
        LIGHTNING_MOOSHROOMS.entrySet().removeIf(entry -> {
            
            return server.overworld().getGameTime() > entry.getValue();
        });
        LIGHTNING_MOOSHROOM_COWS.entrySet().removeIf(entry ->
                server.overworld().getGameTime() > entry.getValue());
    }

    private static void cleanupCatGiftTracking(MinecraftServer server) {
        CAT_GIFT_WINDOWS.entrySet().removeIf(entry -> {
            CatGiftWindow window = entry.getValue();
            return window.level.getGameTime() > window.expiresAt
                    || server.getPlayerList().getPlayer(entry.getKey()) == null;
        });
        TRACKED_CAT_GIFTS.entrySet().removeIf(entry -> {
            TrackedCatGift gift = entry.getValue();
            return gift.level.getGameTime() > gift.expiresAt
                    || server.getPlayerList().getPlayer(gift.ownerId) == null;
        });
        RAID_ATTEMPTS.keySet().removeIf(playerId -> server.getPlayerList().getPlayer(playerId) == null);
        PREVIOUS_FIRE_STATE.keySet().removeIf(playerId -> server.getPlayerList().getPlayer(playerId) == null);
    }

    private static final class RaidAttempt {
        private final Raid raid;
        private boolean tookDamage;

        private RaidAttempt(Raid raid) {
            this.raid = raid;
        }
    }

    private record CatGiftWindow(ServerLevel level, BlockPos position, long expiresAt) {
    }

    private record TrackedCatGift(UUID ownerId, ServerLevel level, long expiresAt) {
    }

    private static Map<Item, String> createItemCriteria(List<String> itemIds, String criterionPrefix) {
        Map<Item, String> result = new HashMap<>();
        for (String itemId : itemIds) {
            BuiltInRegistries.ITEM.getOptional(ResourceLocation.withDefaultNamespace(itemId))
                    .filter(item -> item != Items.AIR)
                    .ifPresent(item -> result.put(item, criterionPrefix + itemId));
        }
        return Map.copyOf(result);
    }

    
    public static void award(ServerPlayer player, String advancementPath, String criterion) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MOD_ID, advancementPath);
        var holder = player.serverLevel().getServer().getAdvancements().get(id);
        if (holder == null) {
            return;
        }

        player.getAdvancements().award(holder, criterion);
    }

    
    public static void trackFoxFoodGiver(Fox fox, ItemEntity itemEntity) {
        ItemStack stack = itemEntity.getItem();
        if (stack.get(DataComponents.FOOD) == null || stack.get(DataComponents.CONSUMABLE) == null) {
            return;
        }
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!"minecraft".equals(itemId.getNamespace()) || !FOX_FOOD_ITEMS.contains(itemId.getPath())) {
            return;
        }
        if (!(fox.level() instanceof ServerLevel level)) {
            return;
        }

        ServerPlayer giver = itemEntity.getOwner() instanceof ServerPlayer owner
                ? owner
                : findNearbyPlayer(level, fox, 16.0D);
        if (giver != null) {
            FOX_FOOD_GIVERS.put(fox.getUUID(), giver.getUUID());
        }
    }

    
    public static void onFoxFinishedEating(Fox fox, ItemStack consumedStack) {
        if (!(fox.level() instanceof ServerLevel level)
                || consumedStack.get(DataComponents.FOOD) == null
                || consumedStack.get(DataComponents.CONSUMABLE) == null) {
            return;
        }

        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(consumedStack.getItem());
        if (!"minecraft".equals(itemId.getNamespace()) || !FOX_FOOD_ITEMS.contains(itemId.getPath())) {
            return;
        }

        UUID giverId = FOX_FOOD_GIVERS.remove(fox.getUUID());
        ServerPlayer giver = giverId == null ? null : level.getServer().getPlayerList().getPlayer(giverId);
        if (giver == null) {
            giver = findNearbyPlayer(level, fox, 16.0D);
        }
        if (giver != null) {
            award(giver, "collections/fox_heart", "food_" + itemId.getPath());
        }
    }

    private static ServerPlayer findNearbyPlayer(ServerLevel level, Entity entity, double radius) {
        return level.getEntitiesOfClass(ServerPlayer.class, entity.getBoundingBox().inflate(radius)).stream()
                .filter(ServerPlayer::isAlive)
                .min(Comparator.comparingDouble(player -> player.distanceToSqr(entity)))
                .orElse(null);
    }

    
    public static void awardNearestPlayer(
            ServerLevel level,
            Entity entity,
            String advancementPath,
            String criterion,
            double radius
    ) {
        ServerPlayer player = findNearbyPlayer(level, entity, radius);
        if (player != null) {
            award(player, advancementPath, criterion);
        }
    }

    




    public static void awardLightningStrike(
            ServerLevel level,
            LightningBolt lightning,
            Entity struckEntity,
            String advancementPath,
            String criterion
    ) {
        ServerPlayer cause = lightning.getCause();
        if (cause != null && cause.serverLevel() == level) {
            award(cause, advancementPath, criterion);
        } else {
            awardNearestPlayer(level, struckEntity, advancementPath, criterion, 32.0D);
        }
    }

    
    public static void onPiglinBarter(ServerPlayer player, List<ItemStack> barteredItems) {
        if (player == null || barteredItems == null) return;

        for (ItemStack stack : barteredItems) {
            if (stack == null || stack.isEmpty()) continue;

            
            
            if (stack.is(Items.POTION)) {
                PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
                if (contents != null && contents.is(Potions.WATER)) {
                    award(player, "collections/barter_deal", "barter_water_bottle");
                } else if (contents != null && contents.is(Potions.FIRE_RESISTANCE)) {
                    award(player, "collections/barter_deal", "barter_fire_resistance_potion");
                }
                continue;
            }
            if (stack.is(Items.SPLASH_POTION)) {
                award(player, "collections/barter_deal", "barter_splash_potion");
                continue;
            }

            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (itemId == null || !"minecraft".equals(itemId.getNamespace())) continue;

            String criterion = switch (itemId.getPath()) {
                case "book", "enchanted_book" -> "barter_enchanted_book";
                case "iron_boots" -> "barter_iron_boots";
                case "iron_nugget", "ender_pearl", "string", "quartz", "obsidian",
                     "crying_obsidian", "fire_charge", "leather", "soul_sand", "nether_brick",
                     "spectral_arrow", "gravel", "blackstone" -> "barter_" + itemId.getPath();
                default -> null;
            };
            if (criterion == null) continue;

            if (criterion.equals("barter_enchanted_book")) {
                var enchantments = stack.get(DataComponents.ENCHANTMENTS);
                var storedEnchantments = stack.get(DataComponents.STORED_ENCHANTMENTS);
                boolean enchanted = (enchantments != null && !enchantments.isEmpty())
                        || (storedEnchantments != null && !storedEnchantments.isEmpty());
                if (!enchanted) continue;
            }
            award(player, "collections/barter_deal", criterion);
        }
    }

    public static void onVillagerTrade(ServerPlayer player, int emeraldsPaid) {
        if (player.hasEffect(MobEffects.HERO_OF_THE_VILLAGE)) {
            award(player, "farming/by_favor", "complete");
        }
        if (emeraldsPaid > 50) {
            award(player, "farming/profitable_trade", "complete");
        }
    }

    public static void onPigstepInserted(ServerPlayer player, ServerLevel level, BlockPos jukeboxPos) {
        if (!isInsideStructure(level, player.blockPosition(), "bastion_remnant")
                || !isInsideStructure(level, jukeboxPos, "bastion_remnant")) {
            return;
        }
        if (level.getBlockEntity(jukeboxPos) instanceof JukeboxBlockEntity jukebox
                && jukebox.getTheItem().is(Items.MUSIC_DISC_PIGSTEP)) {
            award(player, "challenges/hellish_disco", "complete");
        }
    }

    public static void onChestOpened(ServerPlayer player, ServerLevel level, BlockPos pos) {
        if (isInsideStructure(level, pos, "buried_treasure")) {
            award(player, "exploration/lost_treasure", "complete");
        }
        if (level.dimension() == Level.NETHER && isInsideStructure(level, pos, "bastion_remnant")) {
            award(player, "exploration/someone_elses_treasure", "complete");
        }
    }

    
    public static void onTrackedItemPickedUp(ServerPlayer player, ItemEntity itemEntity) {
        UUID owner = SQUID_INK_DROPS.remove(itemEntity.getUUID());
        if (owner != null && owner.equals(player.getUUID()) && itemEntity.getItem().is(Items.INK_SAC)) {
            award(player, "adventures/ink_stain_to_remember", "complete");
        }
        owner = DROWNED_TRIDENT_DROPS.remove(itemEntity.getUUID());
        if (owner != null && owner.equals(player.getUUID()) && itemEntity.getItem().is(Items.TRIDENT)) {
            award(player, "adventures/gift_of_the_sea_king", "complete");
        }
    }

    
    public static void onCraftedItem(ServerPlayer player, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id == null || !"minecraft".equals(id.getNamespace())) return;
        String path = id.getPath();
        String[] tiers = {"wooden", "stone", "golden", "iron", "diamond", "netherite"};
        String[] tools = {"sword", "pickaxe", "axe", "shovel", "hoe"};
        for (String tier : tiers) {
            for (String tool : tools) {
                if (path.equals(tier + "_" + tool)) {
                    String advancement = switch (tier) {
                        case "wooden" -> "primitive_technology";
                        case "stone" -> "dawn_of_progress";
                        case "golden" -> "expensive_taste";
                        case "iron" -> "master_of_the_trade";
                        case "diamond" -> "highest_purity";
                        case "netherite" -> "crown_of_evolution";
                        default -> null;
                    };
                    if (advancement != null) award(player, "craft/" + advancement, tier + "_" + tool);
                }
            }
        }

        
        if (path.endsWith("_smithing_template")) {
            award(player, "craft/ctrl_c", "complete");
        }

        if (stack.is(Items.BREAD)) award(player, "farming/bread_is_king", "complete");
    }

    
    public static void onSmithingTrimApplied(ServerPlayer player, ItemStack template, ItemStack material) {
        if (template == null || template.isEmpty() || material == null || material.isEmpty()) return;

        ResourceLocation templateId = BuiltInRegistries.ITEM.getKey(template.getItem());
        if (templateId == null || !"minecraft".equals(templateId.getNamespace())) return;

        
        
        String suffix = "_armor_trim_smithing_template";
        String templatePath = templateId.getPath();
        if (!templatePath.endsWith(suffix)) return;

        String pattern = templatePath.substring(0, templatePath.length() - suffix.length());
        if (Set.of("sentry", "vex", "wild", "coast", "dune", "wayfinder", "raiser", "shaper",
                "host", "ward", "silence", "tide", "snout", "rib", "eye", "spire", "flow", "bolt")
                .contains(pattern)) {
            award(player, "collections/by_the_book", "pattern_" + pattern);
        }

        ResourceLocation materialId = BuiltInRegistries.ITEM.getKey(material.getItem());
        if (materialId == null || !"minecraft".equals(materialId.getNamespace())) return;
        String materialName = switch (materialId.getPath()) {
            case "amethyst_shard" -> "amethyst";
            case "copper_ingot" -> "copper";
            case "diamond" -> "diamond";
            case "emerald" -> "emerald";
            case "gold_ingot" -> "gold";
            case "iron_ingot" -> "iron";
            case "lapis_lazuli" -> "lapis";
            case "netherite_ingot" -> "netherite";
            case "quartz" -> "quartz";
            case "redstone" -> "redstone";
            case "resin_brick" -> "resin";
            default -> null;
        };
        if (materialName != null) {
            award(player, "collections/all_the_money", "material_" + materialName);
        }
    }

    private static void scanCollectionInventory(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        var inventory = player.getInventory();

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }

            if (stack.is(Items.RAW_COPPER)) {
                award(player, "craft/not_all_that_glitters", "complete");
            }
            if (stack.is(Items.BEEHIVE)) {
                award(player, "craft/honey_business", "complete");
            }

            String anvilCriterion = ANVIL_CRITERIA.get(stack.getItem());
            if (anvilCriterion != null) {
                award(player, "collections/blacksmith_life", anvilCriterion);
            }

            String sherdCriterion = SHERD_ITEMS.get(stack.getItem());
            if (sherdCriterion != null) {
                award(player, "collections/piece_by_piece", sherdCriterion);
            }

            String headCriterion = HEAD_ITEMS.get(stack.getItem());
            if (headCriterion != null) {
                award(player, "collections/collector", headCriterion);
            }

            String musicDiscCriterion = MUSIC_DISC_ITEMS.get(stack.getItem());
            if (musicDiscCriterion != null) {
                award(player, "collections/music_brought_us_together", musicDiscCriterion);
            }

            String dyeCriterion = DYE_CRITERIA.get(stack.getItem());
            if (dyeCriterion != null) {
                award(player, "collections/rainbow_colors", dyeCriterion);
            }

            String iceCriterion = ICE_CRITERIA.get(stack.getItem());
            if (iceCriterion != null) {
                award(player, "collections/cold_calculation", iceCriterion);
            }

            if (stack.is(Items.ENCHANTED_BOOK)) {
                award(player, "adventures/between_pages", "complete");
                var storedEnchantments = stack.get(DataComponents.STORED_ENCHANTMENTS);
                if (storedEnchantments != null) {
                    for (Holder<Enchantment> enchantment : storedEnchantments.keySet()) {
                        enchantment.unwrapKey().ifPresent(key -> {
                            ResourceLocation enchantmentId = key.location();
                            if ("minecraft".equals(enchantmentId.getNamespace())
                                    && ENCHANTMENTS.contains(enchantmentId.getPath())) {
                                award(player, "collections/from_cover_to_cover",
                                        "enchantment_" + enchantmentId.getPath());
                            }
                        });
                    }
                }
            }

            if (stack.is(Items.GOAT_HORN)) {
                InstrumentComponent instrument = stack.get(DataComponents.INSTRUMENT);
                if (instrument != null) {
                    Optional<Holder<Instrument>> holder = instrument.unwrap(level.registryAccess());
                    holder.flatMap(Holder::unwrapKey).ifPresent(key -> {
                        String instrumentId = key.location().getPath();
                        if (GOAT_HORN_INSTRUMENTS.contains(instrumentId)) {
                            award(player, "collections/horn_of_plenty", "horn_" + instrumentId);
                        }
                    });
                }
            }
        }
    }

    private static void checkStructures(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos pos = player.blockPosition();
        StructureManager manager = level.structureManager();
        Registry<Structure> structureRegistry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);

        for (Structure structure : manager.getAllStructuresAt(pos).keySet()) {
            StructureStart start = manager.getStructureWithPieceAt(pos, structure);
            if (start == null || !start.isValid()) {
                continue;
            }

            ResourceLocation structureId = structureRegistry.getKey(structure);
            if (structureId == null || !"minecraft".equals(structureId.getNamespace())) {
                continue;
            }

            String path = structureId.getPath();
            switch (path) {
                case "desert_pyramid" -> award(player, "exploration/forgotten_shrine", "complete");
                case "jungle_pyramid" -> award(player, "exploration/jungle_treasures", "complete");
                case "monument" -> award(player, "exploration/deep_dive", "complete");
                case "ancient_city" -> award(player, "exploration/underground_civilization", "complete");
                case "trail_ruins" -> award(player, "exploration/archaeological_interest", "complete");
                case "pillager_outpost" -> award(player, "exploration/uninvited_guests", "complete");
                case "swamp_hut" -> award(player, "exploration/on_chicken_legs", "complete");
                case "igloo" -> award(player, "exploration/cold_reception", "complete");
                default -> {
                    if (path.startsWith("shipwreck")) {
                        award(player, "exploration/underwater_expedition", "complete");
                    } else if (path.startsWith("mineshaft")) {
                        award(player, "exploration/work_wont_wait", "complete");
                    } else if (path.startsWith("ocean_ruin")) {
                        award(player, "exploration/underwater_hazards", "complete");
                    } else if (path.startsWith("ruined_portal")) {
                        if (level.dimension() == Level.NETHER) {
                            award(player, "exploration/meeting_on_the_other_side", "complete");
                        } else {
                            award(player, "exploration/between_worlds", "complete");
                        }
                    } else if (path.startsWith("village_")) {
                        award(player, "exploration/rural_routine", "complete");
                        if (hasCobwebInVillage(level, start)) {
                            award(player, "exploration/someone_lived_here", "complete");
                        }
                    }
                }
            }
        }
    }

    
    public static void onRaidRaiderDeath(Raider raider, DamageSource source) {
        ServerPlayer killer = resolvePlayerAttacker(source);
        if (killer == null) return;

        Raid raid = raider.getCurrentRaid();
        if (raid == null || raid.isOver()) return;

        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(raider.getType());
        if (id == null || !"minecraft".equals(id.getNamespace())) return;

        String criterion = switch (id.getPath()) {
            case "pillager" -> "raid_pillager";
            case "vindicator" -> "raid_vindicator";
            case "evoker" -> "raid_evoker";
            case "witch" -> "raid_witch";
            case "ravager" -> "raid_ravager";
            default -> null;
        };
        if (criterion != null) award(killer, "collections/total_rout", criterion);
    }

    private static ServerPlayer resolvePlayerAttacker(DamageSource source) {
        if (source.getEntity() instanceof ServerPlayer player) return player;
        Entity direct = source.getDirectEntity();
        if (direct instanceof Projectile projectile && projectile.getOwner() instanceof ServerPlayer player) {
            return player;
        }
        return null;
    }

    
    private static ServerPlayer resolveSplashPotionThrower(DamageSource source) {
        Entity direct = source.getDirectEntity();
        if (direct instanceof ThrownSplashPotion potion) {
            if (potion.getOwner() instanceof ServerPlayer owner) {
                return owner;
            }
            if (source.getEntity() instanceof ServerPlayer owner) {
                return owner;
            }
        }

        Entity sourceEntity = source.getEntity();
        if (sourceEntity instanceof ThrownSplashPotion potion
                && potion.getOwner() instanceof ServerPlayer owner) {
            return owner;
        }
        return null;
    }

    private static void onLivingEntityDeath(LivingEntity entity, DamageSource source) {
        AdditionalAchievementEvents.onBlazeKilledBySnowball(entity, source);
        if (!(entity instanceof Player)) {
            ServerPlayer splashPotionThrower = resolveSplashPotionThrower(source);
            if (splashPotionThrower != null) {
                award(splashPotionThrower, "adventures/side_effect", "complete");
            }
        }
        if (entity instanceof ServerPlayer player) {
            markRaidDamaged(player);
        }

        ResourceLocation victimId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        ServerPlayer killer = resolvePlayerAttacker(source);
        if (killer != null && victimId != null && "minecraft".equals(victimId.getNamespace())) {
            String achievement = MOB_KILL_ADVANCEMENTS.get(victimId.getPath());
            if (achievement != null) {
                award(killer, "collections/" + achievement, "complete");
            }

            
            
            if ("vex".equals(victimId.getPath())) {
                Raid raid = entity instanceof Vex vex && vex.getOwner() instanceof Raider owner
                        ? owner.getCurrentRaid() : null;
                if (raid == null) {
                    raid = killer.serverLevel().getRaids().getNearbyRaid(entity.blockPosition(), 128);
                }
                if (raid != null && !raid.isOver()) {
                    award(killer, "collections/total_rout", "raid_vex");
                }
            }

            if ("squid".equals(victimId.getPath())) {
                for (ItemEntity drop : killer.serverLevel().getEntitiesOfClass(ItemEntity.class,
                        entity.getBoundingBox().inflate(2.0D), item -> item.getItem().is(Items.INK_SAC))) {
                    SQUID_INK_DROPS.put(drop.getUUID(), killer.getUUID());
                }
            } else if ("drowned".equals(victimId.getPath())) {
                for (ItemEntity drop : killer.serverLevel().getEntitiesOfClass(ItemEntity.class,
                        entity.getBoundingBox().inflate(2.0D), item -> item.getItem().is(Items.TRIDENT))) {
                    DROWNED_TRIDENT_DROPS.put(drop.getUUID(), killer.getUUID());
                }
            }
        }

        
        
        ResourceLocation killerType = source.getEntity() == null ? null
                : BuiltInRegistries.ENTITY_TYPE.getKey(source.getEntity().getType());
        if (killerType != null && victimId != null && "minecraft".equals(killerType.getNamespace())
                && "frog".equals(killerType.getPath())
                && entity instanceof net.minecraft.world.entity.monster.Slime slime
                && slime.getSize() == 1) {
            if ("slime".equals(victimId.getPath())) {
                awardNearestPlayer((ServerLevel) entity.level(), entity, "adventures/royal_meal", "complete", 16.0D);
            } else if ("magma_cube".equals(victimId.getPath())) {
                awardNearestPlayer((ServerLevel) entity.level(), entity, "adventures/something_spicy", "complete", 16.0D);
            }
        }

        if (!(entity instanceof Ghast)
                || !(source.getDirectEntity() instanceof LargeFireball)
                || !(source.getEntity() instanceof ServerPlayer player)
                || !player.hasEffect(MobEffects.BLINDNESS)) {
            return;
        }
        
        award(player, "challenges/blind_sniper", "complete");
    }

    private static void onPlayerBlockBreak(Level world, Player player, BlockPos pos,
                                           BlockState state, BlockEntity blockEntity) {
        if (!(world instanceof ServerLevel level) || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        if (!state.is(Blocks.SPAWNER) || !(blockEntity instanceof SpawnerBlockEntity spawnerBlockEntity)) {
            return;
        }

        Entity displayedEntity = spawnerBlockEntity.getSpawner().getOrCreateDisplayEntity(level, pos);
        if (displayedEntity == null) {
            return;
        }

        ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(displayedEntity.getType());
        if (!"minecraft".equals(entityId.getNamespace())) {
            return;
        }

        String criterion = switch (entityId.getPath()) {
            case "zombie" -> "spawner_zombie";
            case "skeleton" -> "spawner_skeleton";
            case "spider" -> "spawner_spider";
            case "cave_spider" -> "spawner_cave_spider";
            case "silverfish" -> "spawner_silverfish";
            case "blaze" -> "spawner_blaze";
            case "magma_cube" -> "spawner_magma_cube";
            default -> null;
        };
        if (criterion != null) {
            award(serverPlayer, "collections/end_of_shift", criterion);
        }
    }

    public static boolean isInsideStructure(ServerLevel level, BlockPos pos, String expectedPath) {
        StructureManager manager = level.structureManager();
        Registry<Structure> structureRegistry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        for (Structure structure : manager.getAllStructuresAt(pos).keySet()) {
            ResourceLocation id = structureRegistry.getKey(structure);
            if (id == null || !expectedPath.equals(id.getPath())) {
                continue;
            }
            StructureStart start = manager.getStructureWithPieceAt(pos, structure);
            if (start != null && start.isValid()) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasCobwebInVillage(ServerLevel level, StructureStart start) {
        Boolean cached = ABANDONED_VILLAGE_CACHE.get(start);
        if (Boolean.TRUE.equals(cached)) {
            return true;
        }

        long now = level.getGameTime();
        Long lastScan = VILLAGE_SCAN_COOLDOWN.get(start);
        if (lastScan != null && now - lastScan < 100L) {
            return false;
        }
        VILLAGE_SCAN_COOLDOWN.put(start, now);

        BoundingBox box = start.getBoundingBox();
        int minY = Math.max(level.getMinY(), box.minY());
        int maxY = Math.min(level.getMaxY(), box.maxY());
        boolean found = false;

        
        
        int minChunkX = Math.floorDiv(box.minX(), 16);
        int maxChunkX = Math.floorDiv(box.maxX(), 16);
        int minChunkZ = Math.floorDiv(box.minZ(), 16);
        int maxChunkZ = Math.floorDiv(box.maxZ(), 16);
        for (int chunkX = minChunkX; chunkX <= maxChunkX && !found; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ && !found; chunkZ++) {
                int chunkMinX = chunkX * 16;
                int chunkMinZ = chunkZ * 16;
                if (!level.hasChunkAt(new BlockPos(chunkMinX, minY, chunkMinZ))) {
                    continue;
                }

                int minX = Math.max(box.minX(), chunkMinX);
                int maxX = Math.min(box.maxX(), chunkMinX + 15);
                int minZ = Math.max(box.minZ(), chunkMinZ);
                int maxZ = Math.min(box.maxZ(), chunkMinZ + 15);
                for (int x = minX; x <= maxX && !found; x++) {
                    for (int y = minY; y <= maxY && !found; y++) {
                        for (int z = minZ; z <= maxZ; z++) {
                            if (level.getBlockState(new BlockPos(x, y, z)).is(Blocks.COBWEB)) {
                                found = true;
                                break;
                            }
                        }
                    }
                }
            }
        }

        if (found) {
            ABANDONED_VILLAGE_CACHE.put(start, true);
            VILLAGE_SCAN_COOLDOWN.remove(start);
        }
        return found;
    }

    private static void checkDungeonRoom(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos center = player.blockPosition();
        List<BlockPos> spawners = new ArrayList<>();
        List<BlockPos> dungeonChests = new ArrayList<>();

        
        
        for (int x = -6; x <= 6; x++) {
            for (int y = -3; y <= 3; y++) {
                for (int z = -6; z <= 6; z++) {
                    BlockPos pos = center.offset(x, y, z);
                    if (!level.hasChunkAt(pos)) {
                        continue;
                    }

                    if (level.getBlockState(pos).is(Blocks.SPAWNER)) {
                        spawners.add(pos.immutable());
                    } else if (level.getBlockState(pos).is(Blocks.CHEST)) {
                        BlockEntity blockEntity = level.getBlockEntity(pos);
                        if (blockEntity instanceof RandomizableContainerBlockEntity container) {
                            ResourceKey<LootTable> lootTable = container.getLootTable();
                            if ((lootTable != null && SIMPLE_DUNGEON_LOOT.equals(lootTable.location()))
                                    || !container.isEmpty()) {
                                dungeonChests.add(pos.immutable());
                            }
                        }
                    }
                }
            }
        }

        for (BlockPos spawner : spawners) {
            for (BlockPos chest : dungeonChests) {
                if (spawner.distSqr(chest) > 100.0D) {
                    continue;
                }

                
                
                
                BlockEntity chestEntity = level.getBlockEntity(chest);
                boolean stillHasDungeonLootTable = chestEntity instanceof RandomizableContainerBlockEntity container
                        && container.getLootTable() != null
                        && SIMPLE_DUNGEON_LOOT.equals(container.getLootTable().location());
                if (stillHasDungeonLootTable || hasDungeonRoomShell(level, spawner)) {
                    award(player, "exploration/you_cant_hide", "complete");
                    return;
                }
            }
        }
    }

    private static boolean hasDungeonRoomShell(ServerLevel level, BlockPos spawner) {
        int dungeonWallBlocks = 0;
        for (int x = -4; x <= 4; x++) {
            for (int y = -3; y <= 3; y++) {
                for (int z = -4; z <= 4; z++) {
                    BlockPos pos = spawner.offset(x, y, z);
                    if (!level.hasChunkAt(pos)) {
                        continue;
                    }
                    var state = level.getBlockState(pos);
                    if (state.is(Blocks.COBBLESTONE) || state.is(Blocks.MOSSY_COBBLESTONE)) {
                        dungeonWallBlocks++;
                        if (dungeonWallBlocks >= 12) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static void checkSkeletonDuel(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        List<Skeleton> nearby = level.getEntitiesOfClass(Skeleton.class, player.getBoundingBox().inflate(32.0));
        for (Skeleton first : nearby) {
            if (!(first.getTarget() instanceof Skeleton second) || second == first) {
                continue;
            }
            if (second.getTarget() == first
                    && first.distanceToSqr(player) <= 32.0 * 32.0
                    && second.distanceToSqr(player) <= 32.0 * 32.0) {
                award(player, "adventures/territorial_dispute", "complete");
                return;
            }
        }
    }

}
