package ru.lumenecore.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractThrownPotion;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(AbstractThrownPotion.class)
public abstract class ThrownPotionWaterAchievementMixin {
    @Unique
    private ServerPlayer evermore$burningOwner;

    @Inject(method = "onHitAsWater(Lnet/minecraft/server/level/ServerLevel;)V", at = @At("HEAD"))
    private void evermore$captureBurningOwner(ServerLevel level, CallbackInfo ci) {
        AbstractThrownPotion potion = (AbstractThrownPotion) (Object) this;
        Entity owner = potion.getOwner();
        PotionContents contents = potion.getItem().get(DataComponents.POTION_CONTENTS);
        if (owner instanceof ServerPlayer player && player.isOnFire()
                && potion.getItem().is(Items.SPLASH_POTION)
                && contents != null && contents.is(Potions.WATER)) {
            evermore$burningOwner = player;
        } else {
            evermore$burningOwner = null;
        }
    }

    @Inject(method = "onHitAsWater(Lnet/minecraft/server/level/ServerLevel;)V", at = @At("TAIL"))
    private void evermore$awardIfSelfExtinguished(ServerLevel level, CallbackInfo ci) {
        ServerPlayer owner = evermore$burningOwner;
        evermore$burningOwner = null;
        if (owner == null || !owner.isAlive() || owner.isOnFire()) return;
        AbstractThrownPotion potion = (AbstractThrownPotion) (Object) this;
        if (owner.serverLevel() == potion.level() && owner.distanceToSqr(potion) <= 16.0D) {
            AchievementEvents.award(owner, "adventures/wet_job", "complete");
        }
    }
}
