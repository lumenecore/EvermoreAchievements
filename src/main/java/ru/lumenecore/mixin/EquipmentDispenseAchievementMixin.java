package ru.lumenecore.mixin;

import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.EquipmentDispenseItemBehavior;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

@Mixin(EquipmentDispenseItemBehavior.class)
public abstract class EquipmentDispenseAchievementMixin {
    @Unique
    private static final ThreadLocal<DispenseAttempt> EVERMORE$ATTEMPT = new ThreadLocal<>();

    @Inject(method = "dispenseEquipment(Lnet/minecraft/core/dispenser/BlockSource;Lnet/minecraft/world/item/ItemStack;)Z",
            at = @At("HEAD"))
    private static void evermore$captureEquipment(BlockSource source, ItemStack stack,
                                                   CallbackInfoReturnable<Boolean> cir) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (stack.isEmpty() || equippable == null || !isArmorSlot(equippable.slot())) {
            EVERMORE$ATTEMPT.remove();
            return;
        }

        Map<ServerPlayer, EnumMap<EquipmentSlot, Item>> before = new HashMap<>();
        AABB nearby = new AABB(source.pos()).inflate(2.0D);
        for (ServerPlayer player : source.level().getEntitiesOfClass(ServerPlayer.class, nearby)) {
            EnumMap<EquipmentSlot, Item> equipment = new EnumMap<>(EquipmentSlot.class);
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                equipment.put(slot, player.getItemBySlot(slot).getItem());
            }
            before.put(player, equipment);
        }
        EVERMORE$ATTEMPT.set(new DispenseAttempt(stack.getItem(), before));
    }

    @Inject(method = "dispenseEquipment(Lnet/minecraft/core/dispenser/BlockSource;Lnet/minecraft/world/item/ItemStack;)Z",
            at = @At("RETURN"))
    private static void evermore$awardIfPlayerWasEquipped(BlockSource source, ItemStack stack,
                                                           CallbackInfoReturnable<Boolean> cir) {
        DispenseAttempt attempt = EVERMORE$ATTEMPT.get();
        EVERMORE$ATTEMPT.remove();
        if (attempt == null || !Boolean.TRUE.equals(cir.getReturnValue())) {
            return;
        }

        for (Map.Entry<ServerPlayer, EnumMap<EquipmentSlot, Item>> entry : attempt.before.entrySet()) {
            ServerPlayer player = entry.getKey();
            EnumMap<EquipmentSlot, Item> before = entry.getValue();
            for (EquipmentSlot slot : new EquipmentSlot[]{
                    EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                Item previous = before.getOrDefault(slot, Items.AIR);
                Item equippedNow = player.getItemBySlot(slot).getItem();
                if (equippedNow == attempt.item && previous != attempt.item) {
                    AchievementEvents.award(player, "craft/no_hands", "complete");
                    return;
                }
            }
        }
    }

    @Unique
    private static boolean isArmorSlot(EquipmentSlot slot) {
        return slot == EquipmentSlot.HEAD
                || slot == EquipmentSlot.CHEST
                || slot == EquipmentSlot.LEGS
                || slot == EquipmentSlot.FEET;
    }

    @Unique
    private record DispenseAttempt(Item item, Map<ServerPlayer, EnumMap<EquipmentSlot, Item>> before) {
    }
}
