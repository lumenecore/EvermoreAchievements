package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemBreakAchievementMixin {
    @Inject(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V", at = @At("TAIL"))
    private void evermore$afterItemBreak(int amount, ServerLevel level, ServerPlayer player,
                                        Consumer<Item> onBreak, CallbackInfo ci) {
        if (player != null && ((ItemStack) (Object) this).isEmpty()) {
            AchievementEvents.award(player, "adventures/as_intended", "complete");
        }
    }
}
