package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;
import ru.lumenecore.achievement.AdditionalAchievementEvents;

@Mixin(ItemEntity.class)
public abstract class CatGiftItemAchievementMixin {
    @Unique private boolean evermore$checkedForCatGift;
    @Unique private int evermore$stackCountBeforePickup;
    @Unique private Item evermore$itemBeforePickup;

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void evermore$checkFreshCatGift(CallbackInfo ci) {
        if (evermore$checkedForCatGift) {
            return;
        }
        evermore$checkedForCatGift = true;
        ItemEntity itemEntity = (ItemEntity) (Object) this;
        AchievementEvents.trackCatGift(itemEntity);
    }

    @Inject(method = "playerTouch(Lnet/minecraft/world/entity/player/Player;)V", at = @At("HEAD"))
    private void evermore$capturePickupStack(Player player, CallbackInfo ci) {
        evermore$itemBeforePickup = ((ItemEntity) (Object) this).getItem().getItem();
        evermore$stackCountBeforePickup = ((ItemEntity) (Object) this).getItem().getCount();
    }

    @Inject(method = "playerTouch(Lnet/minecraft/world/entity/player/Player;)V", at = @At("TAIL"))
    private void evermore$checkCatGiftPickup(Player player, CallbackInfo ci) {
        ItemEntity itemEntity = (ItemEntity) (Object) this;
        boolean actuallyPickedUp = itemEntity.isRemoved()
                || itemEntity.getItem().getCount() < evermore$stackCountBeforePickup;
        if (actuallyPickedUp && player instanceof ServerPlayer serverPlayer) {
            AchievementEvents.onCatGiftPickedUp(serverPlayer, itemEntity);
            AdditionalAchievementEvents.onItemPickedUp(serverPlayer, itemEntity, evermore$itemBeforePickup);
        }
        evermore$itemBeforePickup = null;
    }
}
