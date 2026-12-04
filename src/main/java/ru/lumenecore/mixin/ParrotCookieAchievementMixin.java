package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(Parrot.class)
public abstract class ParrotCookieAchievementMixin {
    @Unique private boolean evermore$cookieWasUsed;

    @Inject(
            method = "mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD")
    )
    private void evermore$captureCookie(Player player, InteractionHand hand,
                                        CallbackInfoReturnable<InteractionResult> cir) {
        evermore$cookieWasUsed = player instanceof ServerPlayer
                && player.getItemInHand(hand).is(Items.COOKIE);
    }

    @Inject(
            method = "mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("RETURN")
    )
    private void evermore$afterCookie(Player player, InteractionHand hand,
                                      CallbackInfoReturnable<InteractionResult> cir) {
        boolean cookieWasUsed = evermore$cookieWasUsed;
        evermore$cookieWasUsed = false;
        if (cookieWasUsed && player instanceof ServerPlayer serverPlayer
                && cir.getReturnValue() != null && cir.getReturnValue().consumesAction()) {
            AchievementEvents.award(serverPlayer, "farming/forbidden_fruit", "complete");
        }
    }
}
