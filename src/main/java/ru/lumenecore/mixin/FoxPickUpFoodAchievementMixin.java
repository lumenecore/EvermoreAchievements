package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(Fox.class)
public abstract class FoxPickUpFoodAchievementMixin {
    @Inject(method = "pickUpItem(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/item/ItemEntity;)V", at = @At("HEAD"))
    private void evermore$rememberFoodGiver(ServerLevel level, ItemEntity itemEntity, CallbackInfo ci) {
        AchievementEvents.trackFoxFoodGiver((Fox) (Object) this, itemEntity);
    }
}
