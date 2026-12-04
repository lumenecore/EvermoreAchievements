package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(FishingHook.class)
public abstract class FishingHookAchievementMixin {
    @Inject(method = "retrieve(Lnet/minecraft/world/item/ItemStack;)I", at = @At("RETURN"))
    private void evermore$afterRetrieve(ItemStack fishingRod, CallbackInfoReturnable<Integer> cir) {
        if (cir.getReturnValueI() <= 0) return;

        FishingHook hook = (FishingHook) (Object) this;
        Player owner = hook.getPlayerOwner();
        if (owner instanceof ServerPlayer player && player.serverLevel().isThundering()) {
            AchievementEvents.award(player, "adventures/extreme_fishing", "complete");
        }
    }
}
