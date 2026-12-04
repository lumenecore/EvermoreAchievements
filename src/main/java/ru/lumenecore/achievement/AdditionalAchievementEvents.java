package ru.lumenecore.achievement;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import ru.lumenecore.mixin.SinglePoolElementAccessor;
import ru.lumenecore.mixin.MerchantContainerAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;


public final class AdditionalAchievementEvents {
    private static final List<String> FLOWERS = List.of(
            "dandelion", "poppy", "blue_orchid", "allium", "azure_bluet", "red_tulip",
            "orange_tulip", "white_tulip", "pink_tulip", "oxeye_daisy", "cornflower",
            "lily_of_the_valley", "wither_rose", "sunflower", "lilac", "rose_bush", "peony",
            "torchflower", "pitcher_plant", "cactus_flower", "wildflowers", "pink_petals"
    );
    private static final List<String> CROPS = List.of(
            "wheat", "carrot", "potato", "beetroot", "pumpkin", "melon", "cocoa_beans",
            "sugar_cane", "cactus", "sweet_berries", "glow_berries", "nether_wart",
            "bamboo", "kelp", "sea_pickle"
    );
    

    private static final Map<Item, String> SMELT_INPUT_CRITERIA = createSmeltInputCriteria();
    
    private static final Set<Item> FIRST_BLANKS_INPUTS = Set.of(
            Items.RAW_IRON, Items.RAW_COPPER, Items.RAW_GOLD
    );
    private static final Map<AbstractFurnaceBlockEntity, Deque<Item>> SMELTED_INPUTS = new WeakHashMap<>();

    private static final List<String> MOUNTS = List.of(
            "horse", "donkey", "mule", "camel", "pig", "strider", "skeleton_horse",
            "zombie_horse", "llama"
    );
    private static final List<String> PROFESSIONS = List.of(
            "armorer", "librarian", "farmer", "weaponsmith", "toolsmith", "fletcher",
            "cleric", "cartographer", "mason", "fisherman", "butcher", "shepherd", "leatherworker"
    );

    private static final Map<Item, String> MUSHROOM_CRITERIA = createCriteria(
            List.of("red_mushroom", "brown_mushroom", "crimson_fungus", "warped_fungus"), ""
    );
    private static final Map<Item, String> FLOWER_CRITERIA = createCriteria(FLOWERS, "flower_");
    private static final Map<Item, String> CROP_CRITERIA = createCriteria(CROPS, "crop_");
    private static final Map<Item, String> LEAF_CRITERIA = createLeafCriteria();
    private static final Map<UUID, AppleDropOwner> APPLE_DROPS_FROM_LEAVES = new HashMap<>();
    private static long tickCounter;
    private static final List<PendingMasterCheck> PENDING_MASTER_CHECKS = new ArrayList<>();
    private static final Map<UUID, Boolean> VILLAGER_SLEEPING_STATE = new HashMap<>();
    private static final Map<UUID, Vec3> LAST_SOUL_SAND_POSITION = new HashMap<>();
    private static final Map<UUID, Boolean> PREVIOUS_SLEEPING_STATE = new HashMap<>();
    private static final Map<UUID, SleepStart> SLEEP_STARTS = new HashMap<>();
    private static final Map<UUID, Long> NIGHT_OBSERVED_DAYS = new HashMap<>();
    private static final List<PendingRavagerCheck> PENDING_RAVAGER_CHECKS = new ArrayList<>();
    private static final List<PendingParrotDanceCheck> PENDING_PARROT_DANCE_CHECKS = new ArrayList<>();

    private AdditionalAchievementEvents() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(AdditionalAchievementEvents::onServerTick);
        PlayerBlockBreakEvents.AFTER.register(AdditionalAchievementEvents::onBlockBroken);
        ServerEntityEvents.EQUIPMENT_CHANGE.register(AdditionalAchievementEvents::onEquipmentChange);
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
            if (blocked && entity instanceof ServerPlayer player
                    && source.getEntity() instanceof Ravager ravager) {
                PENDING_RAVAGER_CHECKS.add(new PendingRavagerCheck(
                        player, ravager, tickCounter + 1L));
            }
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (player instanceof ServerPlayer serverPlayer) {
                
                
                if (world instanceof ServerLevel level
                        && world.getBlockState(hit.getBlockPos()).is(Blocks.JUKEBOX)
                        && level.getBlockEntity(hit.getBlockPos()) instanceof JukeboxBlockEntity jukebox
                        && jukebox.getTheItem().isEmpty()) {
                    ItemStack heldStack = player.getItemInHand(hand);
                    ResourceLocation heldId = BuiltInRegistries.ITEM.getKey(heldStack.getItem());
                    if (heldId != null && heldId.getPath().startsWith("music_disc_")) {
                        PENDING_PARROT_DANCE_CHECKS.add(new PendingParrotDanceCheck(
                                serverPlayer.getUUID(), level.dimension(), hit.getBlockPos().immutable(),
                                heldStack.getItem(), tickCounter + 200L));
                    }
                }
                if (world instanceof ServerLevel level && level.dimension() == Level.NETHER
                        && world.getBlockState(hit.getBlockPos()).getBlock() instanceof BedBlock) {
                    onNetherBedUse(serverPlayer);
                }
                if (world.getBlockState(hit.getBlockPos()).is(Blocks.FLOWER_POT)
                        && player.getItemInHand(hand).is(Items.CACTUS)) {
                    AchievementEvents.award(serverPlayer, "adventures/prickly_roommate", "complete");
                }
                BlockState targetState = world.getBlockState(hit.getBlockPos());
                if (player.getItemInHand(hand).getItem() instanceof ShovelItem
                        && targetState.getBlock() instanceof CampfireBlock
                        && targetState.getValue(CampfireBlock.LIT)) {
                    AchievementEvents.award(serverPlayer, "craft/fire_safety", "complete");
                }
            }
            return InteractionResult.PASS;
        });
    }

    private static void onServerTick(MinecraftServer server) {
        tickCounter++;
        processPendingMasterChecks();
        processPendingRavagerChecks();
        processPendingParrotDanceChecks(server);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            checkCurrentMount(player);
            checkSoulSandWalking(player);
            checkLavaBath(player);
            checkCompletedSleep(player);
            if (tickCounter % 5L == 0L) {
                checkOpenMasterVillager(player);
                scanInventory(player);
                checkNetherConditions(player);
                checkSleepingVillagers(player);
                checkArmadillos(player);
                checkEndermanStare(player);
                checkChunkStructures(player);
                checkBastionVariant(player);
                checkSpyglassGolemOffer(player);
                checkMagmaBreathing(player);
                checkWitchPotionDrinking(player);
            }
        }
        cleanupSleepTracking(server);
        if (tickCounter % 200L == 0L) {
            cleanupAppleDrops(server);
        }
    }

    private static void cleanupSleepTracking(MinecraftServer server) {
        PREVIOUS_SLEEPING_STATE.keySet().removeIf(
                playerId -> server.getPlayerList().getPlayer(playerId) == null);
        SLEEP_STARTS.keySet().removeIf(
                playerId -> server.getPlayerList().getPlayer(playerId) == null);
        NIGHT_OBSERVED_DAYS.keySet().removeIf(
                playerId -> server.getPlayerList().getPlayer(playerId) == null);
    }

    private static void scanInventory(ServerPlayer player) {
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) continue;

            String mushroom = MUSHROOM_CRITERIA.get(stack.getItem());
            if (mushroom != null) AchievementEvents.award(player, "collections/my_mushroom", mushroom);

            String flower = FLOWER_CRITERIA.get(stack.getItem());
            if (flower != null) AchievementEvents.award(player, "collections/gift_for_mom", flower);

            String crop = CROP_CRITERIA.get(stack.getItem());
            if (crop != null) AchievementEvents.award(player, "collections/bountiful_harvest", crop);

            String leaves = LEAF_CRITERIA.get(stack.getItem());
            if (leaves != null) AchievementEvents.award(player, "collections/forest_herbarium", leaves);

            if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) {
                AchievementEvents.award(player, "craft/for_a_rainy_day", "complete");
            }
            if (stack.is(Items.LAPIS_LAZULI)) {
                AchievementEvents.award(player, "craft/key_to_knowledge", "complete");
            }
            if (stack.is(Items.REDSTONE)) {
                AchievementEvents.award(player, "craft/eureka", "complete");
            }
            if (stack.is(Items.ANCIENT_DEBRIS)) {
                AchievementEvents.award(player, "craft/through_the_ages", "complete");
            }
            if (stack.is(Items.NETHER_WART)) {
                AchievementEvents.award(player, "adventures/basic_essentials", "complete");
            }
            if (stack.is(Items.DEAD_BUSH)) {
                AchievementEvents.award(player, "adventures/deadwood", "complete");
            }
            if (stack.is(Items.SUGAR_CANE)) {
                AchievementEvents.award(player, "farming/sweetest_thing", "complete");
            }
            if (stack.is(Items.GLOW_INK_SAC)) {
                AchievementEvents.award(player, "adventures/little_glow", "complete");
            }
            if (stack.is(Items.BUNDLE)) {
                var contents = stack.get(DataComponents.BUNDLE_CONTENTS);
                if (contents != null && !contents.isEmpty()) {
                    AchievementEvents.award(player, "craft/whats_in_the_bundle", "complete");
                }
            }
        }
    }

    
    private static void checkSoulSandWalking(ServerPlayer player) {
        
        
        BlockPos supportPos = BlockPos.containing(player.getX(), player.getY() - 0.1D, player.getZ());
        boolean onSoulSand = player.onGround() && player.serverLevel()
                .getBlockState(supportPos).is(net.minecraft.world.level.block.Blocks.SOUL_SAND);
        UUID playerId = player.getUUID();
        if (!onSoulSand) {
            LAST_SOUL_SAND_POSITION.remove(playerId);
            return;
        }

        Vec3 current = player.position();
        Vec3 previous = LAST_SOUL_SAND_POSITION.put(playerId, current);
        if (previous == null) return;

        double dx = current.x - previous.x;
        double dz = current.z - previous.z;
        double distanceSquared = dx * dx + dz * dz;
        
        if (distanceSquared <= 0.0001D || distanceSquared > 1.0D) return;

        AchievementEvents.award(player, "adventures/soulful_walk", "complete");
        if (hasSoulSpeedThree(player)) {
            AchievementEvents.award(player, "adventures/soul_speed_marathon", "complete");
        }
    }

    private static boolean hasSoulSpeedThree(ServerPlayer player) {
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        var enchantments = boots.get(DataComponents.ENCHANTMENTS);
        if (enchantments == null) return false;

        for (var holder : enchantments.keySet()) {
            boolean soulSpeed = holder.unwrapKey().map(key -> key.location()
                    .equals(ResourceLocation.withDefaultNamespace("soul_speed"))).orElse(false);
            if (soulSpeed && enchantments.getLevel(holder) >= 3) return true;
        }
        return false;
    }

    private static void checkLavaBath(ServerPlayer player) {
        if (player.isInLava() && player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            AchievementEvents.award(player, "adventures/a_little_steam", "complete");
        }
    }

    
    public static void onZombieVillagerCured(ServerPlayer player, String profession) {
        if (player != null && PROFESSIONS.contains(profession)) {
            AchievementEvents.award(player, "farming/second_chance", "profession_" + profession);
        }
    }

    private static void checkNetherConditions(ServerPlayer player) {
        if (player.isAutoSpinAttack() && player.serverLevel().isThundering()
                && (player.getMainHandItem().is(Items.TRIDENT) || player.getOffhandItem().is(Items.TRIDENT))) {
            AchievementEvents.award(player, "adventures/storm_of_the_sea", "complete");
        }
        if (player.serverLevel().dimension() != Level.NETHER) return;
        if (player.getY() >= 128.0D) {
            AchievementEvents.award(player, "challenges/above_the_roof", "complete");
        }
        BlockPos feetPos = player.blockPosition();
        boolean inWaterCauldron = player.serverLevel().getBlockState(feetPos).is(net.minecraft.world.level.block.Blocks.WATER_CAULDRON)
                || player.serverLevel().getBlockState(feetPos.below()).is(net.minecraft.world.level.block.Blocks.WATER_CAULDRON);
        if (player.isInWater() || inWaterCauldron) {
            AchievementEvents.award(player, "adventures/against_the_rules", "complete");
        }
        if (player.isFullyFrozen()) {
            AchievementEvents.award(player, "adventures/cold_around_here", "complete");
        }
    }

    private static void checkArmadillos(ServerPlayer player) {
        for (Armadillo armadillo : player.serverLevel().getEntitiesOfClass(Armadillo.class,
                player.getBoundingBox().inflate(12.0D))) {
            if (armadillo.isScared()) {
                AchievementEvents.award(player, "adventures/not_in_the_mood", "complete");
                return;
            }
        }
    }

    private static void checkSleepingVillagers(ServerPlayer player) {
        for (Villager villager : player.serverLevel().getEntitiesOfClass(Villager.class,
                player.getBoundingBox().inflate(8.0D))) {
            boolean sleeping = villager.isSleeping();
            Boolean wasSleeping = VILLAGER_SLEEPING_STATE.put(villager.getUUID(), sleeping);
            if (Boolean.TRUE.equals(wasSleeping) && !sleeping) {
                AchievementEvents.award(player, "adventures/wake_up_call", "complete");
            }
        }
    }

    private static void checkEndermanStare(ServerPlayer player) {
        if (!player.getItemBySlot(EquipmentSlot.HEAD).is(Items.CARVED_PUMPKIN)) return;
        for (EnderMan enderman : player.serverLevel().getEntitiesOfClass(EnderMan.class,
                player.getBoundingBox().inflate(32.0D))) {
            Vec3 look = player.getViewVector(1.0F).normalize();
            Vec3 toEnderman = new Vec3(enderman.getX() - player.getX(),
                    enderman.getEyeY() - player.getEyeY(), enderman.getZ() - player.getZ());
            double distance = toEnderman.length();
            if (distance > 0.0D && look.dot(toEnderman.scale(1.0D / distance)) > 1.0D - 0.025D / distance
                    && player.hasLineOfSight(enderman)) {
                AchievementEvents.award(player, "adventures/incognito", "complete");
                return;
            }
        }
    }

    
    private static void checkCompletedSleep(ServerPlayer player) {
        UUID playerId = player.getUUID();
        ServerLevel level = player.serverLevel();
        long worldTime = level.getDayTime();
        long currentDay = Math.floorDiv(worldTime, 24_000L);
        long timeOfDay = Math.floorMod(worldTime, 24_000L);

        
        
        if (timeOfDay >= 12_000L) {
            NIGHT_OBSERVED_DAYS.put(playerId, currentDay);
        } else if (timeOfDay <= 1_000L) {
            Long nightDay = NIGHT_OBSERVED_DAYS.get(playerId);
            if (nightDay != null && currentDay > nightDay) {
                AchievementEvents.award(player, "adventures/day_after_day", "complete");
                NIGHT_OBSERVED_DAYS.remove(playerId);
            }
        }

        boolean sleeping = player.isSleeping();
        boolean wasSleeping = PREVIOUS_SLEEPING_STATE.getOrDefault(playerId, false);
        if (sleeping && !wasSleeping) {
            boolean daytimeThunderSleep = level.isThundering() && timeOfDay < 12_000L;
            if (daytimeThunderSleep) {
                SLEEP_STARTS.put(playerId, new SleepStart(true));
            } else {
                SLEEP_STARTS.remove(playerId);
            }
        } else if (!sleeping && wasSleeping) {
            SleepStart start = SLEEP_STARTS.remove(playerId);
            if (start != null && start.daytimeThunderSleep()) {
                
                
                AchievementEvents.award(player, "adventures/afternoon_nap", "complete");
            }
        }

        PREVIOUS_SLEEPING_STATE.put(playerId, sleeping);
    }

    
    public static void onParrotStartedDancing(ServerLevel level, Parrot parrot, BlockPos jukeboxPos) {
        Iterator<PendingParrotDanceCheck> iterator = PENDING_PARROT_DANCE_CHECKS.iterator();
        while (iterator.hasNext()) {
            PendingParrotDanceCheck pending = iterator.next();
            if (!pending.dimension().equals(level.dimension())
                    || !pending.jukeboxPos().equals(jukeboxPos)) {
                continue;
            }

            ServerPlayer player = level.getServer().getPlayerList().getPlayer(pending.playerId());
            iterator.remove();
            if (player != null && player.serverLevel() == level) {
                AchievementEvents.award(player, "adventures/dance_of_the_parrot", "complete");
                return;
            }
        }

        
        
        AchievementEvents.awardNearestPlayer(
                level, parrot, "adventures/dance_of_the_parrot", "complete", 16.0D);
    }

    
    private static void processPendingParrotDanceChecks(MinecraftServer server) {
        Iterator<PendingParrotDanceCheck> iterator = PENDING_PARROT_DANCE_CHECKS.iterator();
        while (iterator.hasNext()) {
            PendingParrotDanceCheck pending = iterator.next();
            ServerPlayer player = server.getPlayerList().getPlayer(pending.playerId());
            ServerLevel level = server.getLevel(pending.dimension());

            if (player == null || level == null || player.serverLevel() != level) {
                iterator.remove();
                continue;
            }

            if (level.hasChunkAt(pending.jukeboxPos())
                    && level.getBlockEntity(pending.jukeboxPos()) instanceof JukeboxBlockEntity jukebox) {
                boolean sameDisc = jukebox.getTheItem().is(pending.disc());
                boolean playing = jukebox.getSongPlayer().isPlaying();
                if (sameDisc && playing) {
                    AABB danceArea = new AABB(pending.jukeboxPos()).inflate(3.0D);
                    Vec3 jukeboxCenter = pending.jukeboxPos().getCenter();
                    boolean parrotNearby = !level.getEntitiesOfClass(Parrot.class, danceArea,
                            parrot -> parrot.isAlive()
                                    && parrot.distanceToSqr(jukeboxCenter) <= 9.0D).isEmpty();
                    if (parrotNearby) {
                        AchievementEvents.award(player, "adventures/dance_of_the_parrot", "complete");
                        iterator.remove();
                        continue;
                    }
                }
            }

            if (tickCounter > pending.expiresAt()) {
                iterator.remove();
            }
        }
    }

    private static void checkWitchPotionDrinking(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        AABB searchArea = player.getBoundingBox().inflate(64.0D);
        for (Witch witch : level.getEntitiesOfClass(Witch.class, searchArea,
                candidate -> candidate.isAlive() && candidate.isDrinkingPotion())) {
            ItemStack heldItem = witch.getMainHandItem();
            if (heldItem.get(DataComponents.POTION_CONTENTS) == null) {
                heldItem = witch.getOffhandItem();
            }
            onWitchDrinkingPotion(witch, heldItem);
        }
    }

    private static void checkSpyglassGolemOffer(ServerPlayer player) {
        if (!player.isUsingItem() || !player.getUseItem().is(Items.SPYGLASS)) return;
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getViewVector(1.0F);
        for (IronGolem golem : level.getEntitiesOfClass(IronGolem.class,
                player.getBoundingBox().inflate(32.0D), candidate -> candidate.getOfferFlowerTick() > 0)) {
            boolean villagerNearby = !level.getEntitiesOfClass(Villager.class,
                    golem.getBoundingBox().inflate(5.0D), Villager::isAlive).isEmpty();
            if (!villagerNearby || !player.hasLineOfSight(golem)) continue;

            Vec3 target = golem.position().add(0.0D, golem.getBbHeight() * 0.55D, 0.0D);
            Vec3 toTarget = target.subtract(player.getEyePosition());
            double distance = toTarget.length();
            if (distance > 0.0D && look.dot(toTarget.scale(1.0D / distance))
                    > 1.0D - 0.025D / distance) {
                AchievementEvents.award(player, "adventures/romance_in_detail", "complete");
                return;
            }
        }
    }

    
    public static void onWitchDrinkingPotion(Witch witch, ItemStack heldItem) {
        if (!(witch.level() instanceof ServerLevel level) || !witch.isDrinkingPotion()) return;

        ItemStack potionStack = heldItem;
        if (potionStack == null || potionStack.isEmpty()
                || potionStack.get(DataComponents.POTION_CONTENTS) == null) {
            potionStack = witch.getMainHandItem();
        }
        if (potionStack.isEmpty() || potionStack.get(DataComponents.POTION_CONTENTS) == null) {
            potionStack = witch.getOffhandItem();
        }
        if (potionStack.isEmpty()) return;

        PotionContents contents = potionStack.get(DataComponents.POTION_CONTENTS);
        if (contents == null) return;

        String criterion = null;
        if (contents.is(Potions.HEALING)) criterion = "potion_healing";
        else if (contents.is(Potions.FIRE_RESISTANCE)) criterion = "potion_fire_resistance";
        else if (contents.is(Potions.WATER_BREATHING)) criterion = "potion_water_breathing";
        else if (contents.is(Potions.SWIFTNESS)) criterion = "potion_swiftness";

        if (criterion != null) {
            AchievementEvents.awardNearestPlayer(level, witch,
                    "collections/taste_and_color", criterion, 128.0D);
        }
    }

    
    public static void onSnowCauldronFilled(ServerLevel level, BlockPos pos) {
        
        
        AABB area = new AABB(pos).inflate(128.0D);
        Vec3 center = pos.getCenter();
        ServerPlayer nearest = level.getEntitiesOfClass(ServerPlayer.class, area, ServerPlayer::isAlive)
                .stream()
                .filter(player -> player.distanceToSqr(center) <= 128.0D * 128.0D)
                .min(Comparator.comparingDouble(player -> player.distanceToSqr(center)))
                .orElse(null);
        if (nearest != null) {
            AchievementEvents.award(nearest, "adventures/snowy_snow", "complete");
        }
    }

    private static void checkMagmaBreathing(ServerPlayer player) {
        if (!player.isInWater()) return;
        BlockPos feet = player.blockPosition();
        for (int y = 0; y <= 1; y++) {
            BlockState state = player.serverLevel().getBlockState(feet.above(y));
            if (state.is(Blocks.BUBBLE_COLUMN) && state.getValue(BubbleColumnBlock.DRAG_DOWN)) {
                AchievementEvents.award(player, "adventures/breathing_exercises", "complete");
                return;
            }
        }
    }

    private static void processPendingRavagerChecks() {
        Iterator<PendingRavagerCheck> iterator = PENDING_RAVAGER_CHECKS.iterator();
        while (iterator.hasNext()) {
            PendingRavagerCheck pending = iterator.next();
            if (tickCounter < pending.checkAt) continue;
            if (pending.player.isAlive() && pending.ravager.isAlive()
                    && pending.player.serverLevel() == pending.ravager.level()
                    && pending.ravager.getStunnedTick() > 0) {
                AchievementEvents.award(pending.player, "adventures/wrong_target", "complete");
            }
            iterator.remove();
        }
    }

    private static void checkCurrentMount(ServerPlayer player) {
        Entity vehicle = player.getVehicle();
        if (vehicle == null) return;
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType());
        if (id != null && "minecraft".equals(id.getNamespace()) && MOUNTS.contains(id.getPath())) {
            AchievementEvents.award(player, "collections/with_the_wind", "ride_" + id.getPath());
        }
    }

    private static void checkChunkStructures(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        ChunkAccess chunk = level.getChunkAt(player.blockPosition());
        Registry<Structure> structureRegistry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        Set<String> referencedStarts = new HashSet<>();
        
        
        
        
        for (var entry : chunk.getAllReferences().entrySet()) {
            ResourceLocation id = structureRegistry.getKey(entry.getKey());
            if (id == null || !"minecraft".equals(id.getNamespace())) continue;
            for (long startChunk : entry.getValue()) {
                referencedStarts.add(id + ":" + startChunk);
                if (referencedStarts.size() >= 2) {
                    AchievementEvents.award(player, "exploration/two_in_one", "complete");
                    return;
                }
            }
        }
    }

    private static void checkBastionVariant(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos pos = player.blockPosition();
        StructureManager structureManager = level.structureManager();
        Registry<Structure> structureRegistry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        for (Structure structure : structureManager.getAllStructuresAt(pos).keySet()) {
            ResourceLocation id = structureRegistry.getKey(structure);
            if (id == null || !"minecraft".equals(id.getNamespace())
                    || !"bastion_remnant".equals(id.getPath())) continue;

            
            
            StructureStart start = structureManager.getStructureAt(pos, structure);
            if (start == null || !start.isValid() || !start.getBoundingBox().isInside(pos)) continue;

            
            
            for (var piece : start.getPieces()) {
                if (!(piece instanceof PoolElementStructurePiece poolPiece)
                        || !(poolPiece.getElement() instanceof SinglePoolElement singlePiece)) {
                    continue;
                }

                ResourceLocation templateId = ((SinglePoolElementAccessor) singlePiece)
                        .evermore$getTemplate().left().orElse(null);
                if (templateId == null || !"minecraft".equals(templateId.getNamespace())) continue;

                String path = templateId.getPath();
                if (path.startsWith("bastion/bridge/")) {
                    AchievementEvents.award(player, "exploration/nether_architecture", "bastion_bridge");
                } else if (path.startsWith("bastion/hoglin_stable/")) {
                    AchievementEvents.award(player, "exploration/nether_architecture", "bastion_hoglin_stable");
                } else if (path.startsWith("bastion/units/")) {
                    AchievementEvents.award(player, "exploration/nether_architecture", "bastion_housing_units");
                } else if (path.startsWith("bastion/treasure/")) {
                    AchievementEvents.award(player, "exploration/nether_architecture", "bastion_treasure_room");
                }
            }
        }
    }

    private static void onBlockBroken(Level world, net.minecraft.world.entity.player.Player player,
                                      BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(world instanceof ServerLevel level) || !(player instanceof ServerPlayer serverPlayer)
                || !state.is(BlockTags.LEAVES)) return;

        AABB nearby = new AABB(pos).inflate(2.5D);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, nearby)) {
            if (item.getItem().is(Items.APPLE) && item.getAge() <= 5 && item.getOwner() == null
                    && item.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 6.25D) {
                APPLE_DROPS_FROM_LEAVES.put(item.getUUID(), new AppleDropOwner(
                        serverPlayer.getUUID(), level, level.getGameTime() + 6000L));
            }
        }
    }

    public static void onItemPickedUp(ServerPlayer player, ItemEntity itemEntity, Item item) {
        AchievementEvents.onTrackedItemPickedUp(player, itemEntity);
        if (item == Items.SLIME_BALL) {
            for (Panda panda : player.serverLevel().getEntitiesOfClass(Panda.class,
                    itemEntity.getBoundingBox().inflate(6.0D))) {
                if (panda.isSneezing()) {
                    AchievementEvents.award(player, "challenges/bless_you", "complete");
                    break;
                }
            }
        }
        if (item == Items.EGG) {
            AchievementEvents.award(player, "farming/champions_breakfast", "complete");
        }
        String mushroom = MUSHROOM_CRITERIA.get(item);
        if (mushroom != null) AchievementEvents.award(player, "collections/my_mushroom", mushroom);
        String flower = FLOWER_CRITERIA.get(item);
        if (flower != null) AchievementEvents.award(player, "collections/gift_for_mom", flower);
        String crop = CROP_CRITERIA.get(item);
        if (crop != null) AchievementEvents.award(player, "collections/bountiful_harvest", crop);

        AppleDropOwner owner = APPLE_DROPS_FROM_LEAVES.get(itemEntity.getUUID());
        if (owner != null && owner.level == player.serverLevel() && owner.playerId.equals(player.getUUID())) {
            AchievementEvents.award(player, "farming/apple_from_tree", "complete");
            APPLE_DROPS_FROM_LEAVES.remove(itemEntity.getUUID());
        }
    }

    private static void cleanupAppleDrops(MinecraftServer server) {
        APPLE_DROPS_FROM_LEAVES.entrySet().removeIf(entry -> {
            AppleDropOwner owner = entry.getValue();
            return owner.level.getGameTime() > owner.expiresAt
                    || server.getPlayerList().getPlayer(owner.playerId) == null;
        });
    }

    
    public static void onFurnaceInputConsumed(AbstractFurnaceBlockEntity furnace, ItemStack inputBefore) {
        if (inputBefore == null || inputBefore.isEmpty()) return;

        ItemStack inputAfter = furnace.getItem(0);
        boolean consumed = inputAfter.isEmpty()
                || inputAfter.getItem() != inputBefore.getItem()
                || inputAfter.getCount() < inputBefore.getCount();
        if (!consumed) return;

        Item inputItem = inputBefore.getItem();
        if (!SMELT_INPUT_CRITERIA.containsKey(inputItem)) return;

        
        
        ServerPlayer viewer = null;
        if (furnace.getLevel() instanceof ServerLevel level) {
            AABB area = new AABB(furnace.getBlockPos()).inflate(8.0D);
            viewer = level.getEntitiesOfClass(ServerPlayer.class, area, candidate ->
                            candidate.containerMenu.slots.stream()
                                    .anyMatch(slot -> slot.container == furnace))
                    .stream()
                    .min(Comparator.comparingDouble(candidate ->
                            candidate.distanceToSqr(furnace.getBlockPos().getCenter())))
                    .orElse(null);
        }

        if (viewer != null) {
            awardSmeltedInput(viewer, inputItem);
        } else {
            SMELTED_INPUTS.computeIfAbsent(furnace, ignored -> new ArrayDeque<>()).addLast(inputItem);
        }
    }

    private static void awardSmeltedInput(ServerPlayer player, Item input) {
        String criterion = SMELT_INPUT_CRITERIA.get(input);
        if (criterion != null) {
            AchievementEvents.award(player, "collections/everything_has_a_use", criterion);
        }
        if (FIRST_BLANKS_INPUTS.contains(input)) {
            AchievementEvents.award(player, "craft/first_blanks", "complete");
        }
    }

    
    public static void onFurnaceResultTaken(ServerPlayer player, ItemStack result, Container container) {
        if (!result.isEmpty() && result.has(DataComponents.FOOD)) {
            AchievementEvents.award(player, "craft/fresh_from_the_furnace", "complete");
        }
        if (!(container instanceof AbstractFurnaceBlockEntity furnace) || result.isEmpty()) return;

        Deque<Item> inputs = SMELTED_INPUTS.get(furnace);
        if (inputs == null || inputs.isEmpty()) return;

        int outputsTaken = Math.min(result.getCount(), inputs.size());
        for (int i = 0; i < outputsTaken; i++) {
            awardSmeltedInput(player, inputs.removeFirst());
        }
        if (inputs.isEmpty()) SMELTED_INPUTS.remove(furnace);
    }

    
    public static void onMasterVillagerTrade(ServerPlayer player, Villager villager) {
        if (tryAwardMasterVillager(player, villager)) {
            PENDING_MASTER_CHECKS.removeIf(pending -> pending.player == player && pending.villager == villager);
            return;
        }

        
        
        
        PENDING_MASTER_CHECKS.removeIf(pending -> pending.player == player && pending.villager == villager);
        PENDING_MASTER_CHECKS.add(new PendingMasterCheck(player, villager, tickCounter + 1200L));
    }

    
    public static void onVillagerCareerLevelChanged(Villager villager) {
        onVillagerCareerLevelChanged(villager, null);
    }

    





    public static void onVillagerCareerLevelChanged(Villager villager, ServerPlayer tradePlayer) {
        if (villager.getVillagerData().level() < 5) return;

        ServerPlayer creditedPlayer = tradePlayer;
        if (creditedPlayer == null && villager.getTradingPlayer() instanceof ServerPlayer activePlayer) {
            creditedPlayer = activePlayer;
        }
        if (creditedPlayer != null) {
            tryAwardMasterVillager(creditedPlayer, villager);
        }

        Iterator<PendingMasterCheck> iterator = PENDING_MASTER_CHECKS.iterator();
        while (iterator.hasNext()) {
            PendingMasterCheck pending = iterator.next();
            if (pending.villager == villager) {
                if (creditedPlayer == null || pending.player != creditedPlayer) {
                    tryAwardMasterVillager(pending.player, villager);
                }
                iterator.remove();
            }
        }
    }

    
    private static void checkOpenMasterVillager(ServerPlayer player) {
        for (Slot slot : player.containerMenu.slots) {
            if (slot.container instanceof MerchantContainerAccessor accessor) {
                Merchant merchant = accessor.evermore$getMerchant();
                if (merchant instanceof Villager villager) {
                    onMasterVillagerTrade(player, villager);
                    return;
                }
            }
        }
    }

    private static void processPendingMasterChecks() {
        Iterator<PendingMasterCheck> iterator = PENDING_MASTER_CHECKS.iterator();
        while (iterator.hasNext()) {
            PendingMasterCheck pending = iterator.next();
            if (pending.player.isRemoved() || pending.villager.isRemoved()
                    || !pending.player.isAlive() || !pending.villager.isAlive()) {
                iterator.remove();
                continue;
            }
            if (tryAwardMasterVillager(pending.player, pending.villager)
                    || tickCounter >= pending.expiresAt) {
                iterator.remove();
            }
        }
    }

    private static boolean tryAwardMasterVillager(ServerPlayer player, Villager villager) {
        if (villager.getVillagerData().level() < 5) return false;

        String profession = villager.getVillagerData().profession().unwrapKey()
                .map(key -> key.location().getPath()).orElse("");
        if (!PROFESSIONS.contains(profession)) return false;

        AchievementEvents.award(player, "craft/master_" + profession, "complete");
        AchievementEvents.award(player, "farming/highest_qualification", "profession_" + profession);
        return true;
    }

    public static void onDisenchant(ServerPlayer player) {
        AchievementEvents.award(player, "craft/disappointment", "complete");
    }

    public static void onNetherBedUse(ServerPlayer player) {
        if (player.serverLevel().dimension() == Level.NETHER) {
            AchievementEvents.award(player, "adventures/not_best_place_to_sleep", "complete");
        }
    }

    public static void onBlazeKilledBySnowball(Entity entity, net.minecraft.world.damagesource.DamageSource source) {
        if (!(entity instanceof net.minecraft.world.entity.monster.Blaze)
                || !(source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Snowball)
                || !(source.getEntity() instanceof ServerPlayer player)) return;
        AchievementEvents.award(player, "adventures/seriously", "complete");
    }

    private static void onEquipmentChange(LivingEntity entity, EquipmentSlot slot,
                                          ItemStack previous, ItemStack current) {
        if (slot != EquipmentSlot.BODY || current.isEmpty() || entity.tickCount < 2
                || ItemStack.matches(previous, current)) return;
        ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (entityId == null || !"minecraft".equals(entityId.getNamespace())) return;

        String advancement = null;
        if ("horse".equals(entityId.getPath()) && isHorseArmor(current)) {
            advancement = "craft/horse_in_a_coat";
        } else if ("wolf".equals(entityId.getPath()) && current.is(Items.WOLF_ARMOR)) {
            advancement = "craft/dressed_for_the_occasion";
        }
        if (advancement == null || !(entity.level() instanceof ServerLevel level)) return;

        ServerPlayer player = level.getEntitiesOfClass(ServerPlayer.class, entity.getBoundingBox().inflate(8.0D))
                .stream().filter(ServerPlayer::isAlive)
                .min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(entity)))
                .orElse(null);
        if (player != null) AchievementEvents.award(player, advancement, "complete");
    }

    private static boolean isHorseArmor(ItemStack stack) {
        return stack.is(Items.LEATHER_HORSE_ARMOR) || stack.is(Items.IRON_HORSE_ARMOR)
                || stack.is(Items.GOLDEN_HORSE_ARMOR) || stack.is(Items.DIAMOND_HORSE_ARMOR);
    }

    public static void onCarvedPumpkinPlaced(ServerPlayer player, BlockPos pos) {
        ServerLevel level = player.serverLevel();
        if (level.dimension() != Level.NETHER && level.dimension() != Level.END) return;
        boolean created = !level.getEntitiesOfClass(IronGolem.class, new AABB(pos).inflate(4.0D),
                golem -> golem.tickCount <= 2).isEmpty();
        if (!created) return;
        String advancement = level.dimension() == Level.NETHER
                ? "adventures/against_all_laws" : "adventures/beyond_the_possible";
        AchievementEvents.award(player, advancement, "complete");
    }

    public static void onBoneMealUse(ServerPlayer player, Level level, BlockPos pos,
                                     BlockState originalState, boolean successful) {
        if (!successful) return;
        if (originalState.is(BlockTags.SAPLINGS)) {
            
            
            BlockState current = level.getBlockState(pos);
            if (!current.is(BlockTags.SAPLINGS) && hasTreeLogsAt(level, pos)) {
                AchievementEvents.award(player, "farming/forest_begins_here", "complete");
            }
        } else if (originalState.getBlock() instanceof net.minecraft.world.level.block.MushroomBlock) {
            AchievementEvents.award(player, "farming/well_thats_a_hat", "complete");
        }
    }

    private static boolean hasTreeLogsAt(Level level, BlockPos saplingPos) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = -1; y <= 2; y++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    cursor.set(saplingPos.getX() + x, saplingPos.getY() + y, saplingPos.getZ() + z);
                    if (level.getBlockState(cursor).is(BlockTags.LOGS)) return true;
                }
            }
        }
        return false;
    }

    public static void onPaintingPlaced(ServerPlayer player) {
        AchievementEvents.award(player, "adventures/home_gallery", "complete");
    }

    public static void onTorchPlaced(ServerPlayer player) {
        AchievementEvents.award(player, "adventures/let_there_be_light", "complete");
    }

    public static void onInventoryOpened(ServerPlayer player) {
        AchievementEvents.award(player, "exploration/beginning_of_big_journey", "complete");
    }

    private static Map<Item, String> createSmeltInputCriteria() {
        Map<Item, String> result = new HashMap<>();
        addSmeltItems(result, "smelt_raw_iron", "raw_iron");
        addSmeltItems(result, "smelt_raw_copper", "raw_copper");
        addSmeltItems(result, "smelt_raw_gold", "raw_gold");
        addSmeltItems(result, "smelt_iron_ore", "iron_ore", "deepslate_iron_ore");
        addSmeltItems(result, "smelt_copper_ore", "copper_ore", "deepslate_copper_ore");
        addSmeltItems(result, "smelt_gold_ore", "gold_ore", "deepslate_gold_ore");
        addSmeltItems(result, "smelt_nether_gold_ore", "nether_gold_ore");
        addSmeltItems(result, "smelt_ancient_debris", "ancient_debris");
        addSmeltItems(result, "smelt_cobblestone", "cobblestone");
        addSmeltItems(result, "smelt_stone", "stone");
        addSmeltItems(result, "smelt_stone_bricks", "stone_bricks");
        addSmeltItems(result, "smelt_basalt", "basalt");
        addSmeltItems(result, "smelt_quartz_block", "quartz_block");
        addSmeltItems(result, "smelt_nether_bricks", "nether_bricks");
        addSmeltItems(result, "smelt_polished_blackstone_bricks", "polished_blackstone_bricks");
        addSmeltItems(result, "smelt_sand", "sand");
        addSmeltItems(result, "smelt_red_sand", "red_sand");
        addSmeltItems(result, "smelt_clay_ball", "clay_ball");
        addSmeltItems(result, "smelt_netherrack", "netherrack");
        addSmeltItems(result, "smelt_resin_clump", "resin_clump");
        addSmeltItems(result, "smelt_cactus", "cactus");
        addSmeltItems(result, "smelt_sea_pickle", "sea_pickle");
        addSmeltItems(result, "smelt_wet_sponge", "wet_sponge");
        addSmeltItems(result, "smelt_kelp", "kelp");
        addSmeltItems(result, "smelt_chorus_fruit", "chorus_fruit");
        addSmeltItems(result, "smelt_potato", "potato");
        addSmeltItems(result, "smelt_beef", "beef");
        addSmeltItems(result, "smelt_chicken", "chicken");
        addSmeltItems(result, "smelt_cod", "cod");
        addSmeltItems(result, "smelt_mutton", "mutton");
        addSmeltItems(result, "smelt_porkchop", "porkchop");
        addSmeltItems(result, "smelt_rabbit", "rabbit");
        addSmeltItems(result, "smelt_salmon", "salmon");

        addSmeltItems(result, "smelt_white_terracotta", "white_terracotta");
        addSmeltItems(result, "smelt_orange_terracotta", "orange_terracotta");
        addSmeltItems(result, "smelt_magenta_terracotta", "magenta_terracotta");
        addSmeltItems(result, "smelt_light_blue_terracotta", "light_blue_terracotta");
        addSmeltItems(result, "smelt_yellow_terracotta", "yellow_terracotta");
        addSmeltItems(result, "smelt_lime_terracotta", "lime_terracotta");
        addSmeltItems(result, "smelt_pink_terracotta", "pink_terracotta");
        addSmeltItems(result, "smelt_gray_terracotta", "gray_terracotta");
        addSmeltItems(result, "smelt_light_gray_terracotta", "light_gray_terracotta");
        addSmeltItems(result, "smelt_cyan_terracotta", "cyan_terracotta");
        addSmeltItems(result, "smelt_purple_terracotta", "purple_terracotta");
        addSmeltItems(result, "smelt_blue_terracotta", "blue_terracotta");
        addSmeltItems(result, "smelt_brown_terracotta", "brown_terracotta");
        addSmeltItems(result, "smelt_green_terracotta", "green_terracotta");
        addSmeltItems(result, "smelt_red_terracotta", "red_terracotta");
        addSmeltItems(result, "smelt_black_terracotta", "black_terracotta");

        
        
        addSmeltItems(result, "smelt_wood",
                "oak_log", "oak_wood", "stripped_oak_log", "stripped_oak_wood",
                "spruce_log", "spruce_wood", "stripped_spruce_log", "stripped_spruce_wood",
                "birch_log", "birch_wood", "stripped_birch_log", "stripped_birch_wood",
                "jungle_log", "jungle_wood", "stripped_jungle_log", "stripped_jungle_wood",
                "acacia_log", "acacia_wood", "stripped_acacia_log", "stripped_acacia_wood",
                "dark_oak_log", "dark_oak_wood", "stripped_dark_oak_log", "stripped_dark_oak_wood",
                "mangrove_log", "mangrove_wood", "stripped_mangrove_log", "stripped_mangrove_wood",
                "cherry_log", "cherry_wood", "stripped_cherry_log", "stripped_cherry_wood",
                "pale_oak_log", "pale_oak_wood", "stripped_pale_oak_log", "stripped_pale_oak_wood");
        return Map.copyOf(result);
    }

    private static void addSmeltItems(Map<Item, String> target, String criterion, String... itemIds) {
        for (String id : itemIds) {
            BuiltInRegistries.ITEM.getOptional(ResourceLocation.withDefaultNamespace(id))
                    .filter(item -> item != Items.AIR)
                    .ifPresent(item -> target.put(item, criterion));
        }
    }

    private static Map<Item, String> createCriteria(List<String> itemIds, String prefix) {
        Map<Item, String> result = new HashMap<>();
        for (String id : itemIds) {
            BuiltInRegistries.ITEM.getOptional(ResourceLocation.withDefaultNamespace(id))
                    .filter(item -> item != Items.AIR)
                    .ifPresent(item -> result.put(item, prefix + id));
        }
        return Map.copyOf(result);
    }

    private static Map<Item, String> createLeafCriteria() {
        Map<Item, String> result = new HashMap<>();
        addLeafCriterion(result, "oak_leaves", "leaves_oak");
        addLeafCriterion(result, "spruce_leaves", "leaves_spruce");
        addLeafCriterion(result, "birch_leaves", "leaves_birch");
        addLeafCriterion(result, "jungle_leaves", "leaves_jungle");
        addLeafCriterion(result, "acacia_leaves", "leaves_acacia");
        addLeafCriterion(result, "dark_oak_leaves", "leaves_dark_oak");
        addLeafCriterion(result, "mangrove_leaves", "leaves_mangrove");
        addLeafCriterion(result, "cherry_leaves", "leaves_cherry");
        addLeafCriterion(result, "pale_oak_leaves", "leaves_pale_oak");
        addLeafCriterion(result, "azalea_leaves", "leaves_azalea");
        addLeafCriterion(result, "flowering_azalea_leaves", "leaves_flowering_azalea");
        return Map.copyOf(result);
    }

    private static void addLeafCriterion(Map<Item, String> target, String itemId, String criterion) {
        BuiltInRegistries.ITEM.getOptional(ResourceLocation.withDefaultNamespace(itemId))
                .filter(item -> item != Items.AIR)
                .ifPresent(item -> target.put(item, criterion));
    }

    private record AppleDropOwner(UUID playerId, ServerLevel level, long expiresAt) { }
    private record PendingMasterCheck(ServerPlayer player, Villager villager, long expiresAt) { }

    private record PendingRavagerCheck(ServerPlayer player, Ravager ravager, long checkAt) {
    }

    private record SleepStart(boolean daytimeThunderSleep) { }

    private record PendingParrotDanceCheck(UUID playerId, ResourceKey<Level> dimension,
                                           BlockPos jukeboxPos, Item disc, long expiresAt) { }

}
