package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AdditionalAchievementEvents;

@Mixin(FurnaceResultSlot.class)
public abstract class FurnaceResultAchievementMixin {
    @Inject(method = "onTake(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V", at = @At("TAIL"))
    private void evermore$afterSmelting(Player player, ItemStack result, CallbackInfo ci) {
        if (player instanceof ServerPlayer serverPlayer) {
            AdditionalAchievementEvents.onFurnaceResultTaken(serverPlayer, result, ((Slot) (Object) this).container);
        }
    }
}
