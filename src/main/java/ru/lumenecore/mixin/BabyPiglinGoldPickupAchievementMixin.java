package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(Piglin.class)
public abstract class BabyPiglinGoldPickupAchievementMixin {
    @Unique
    private ServerPlayer evermore$goldGiver;

    @Inject(method = "pickUpItem(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/item/ItemEntity;)V",
            at = @At("HEAD"))
    private void evermore$captureGoldGiver(ServerLevel level, ItemEntity item, CallbackInfo ci) {
        Piglin piglin = (Piglin) (Object) this;
        evermore$goldGiver = null;
        if (!piglin.isBaby() || !item.getItem().is(Items.GOLD_INGOT)) return;

        if (item.getOwner() instanceof ServerPlayer owner && owner.serverLevel() == level) {
            evermore$goldGiver = owner;
        } else {
            evermore$goldGiver = level.getEntitiesOfClass(ServerPlayer.class,
                            new AABB(item.blockPosition()).inflate(8.0D), ServerPlayer::isAlive)
                    .stream().min(java.util.Comparator.comparingDouble(candidate -> candidate.distanceToSqr(item)))
                    .orElse(null);
        }
    }

    @Inject(method = "pickUpItem(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/item/ItemEntity;)V",
            at = @At("TAIL"))
    private void evermore$awardGoldGift(ServerLevel level, ItemEntity item, CallbackInfo ci) {
        ServerPlayer giver = evermore$goldGiver;
        evermore$goldGiver = null;
        if (giver != null && giver.isAlive()) {
            AchievementEvents.award(giver, "adventures/pocket_money", "complete");
        }
    }
}
