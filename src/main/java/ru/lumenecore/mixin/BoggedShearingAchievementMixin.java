package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.Bogged;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(Bogged.class)
public abstract class BoggedShearingAchievementMixin {
    @Unique
    private boolean evermore$usedShears;

    @Inject(method = "mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"))
    private void evermore$captureShears(Player player, InteractionHand hand,
                                        CallbackInfoReturnable<InteractionResult> cir) {
        evermore$usedShears = player.getItemInHand(hand).is(Items.SHEARS);
    }

    @Inject(method = "mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("RETURN"))
    private void evermore$afterShearing(Player player, InteractionHand hand,
                                        CallbackInfoReturnable<InteractionResult> cir) {
        boolean usedShears = evermore$usedShears;
        evermore$usedShears = false;
        if (usedShears && player instanceof ServerPlayer serverPlayer
                && cir.getReturnValue() != null && cir.getReturnValue().consumesAction()) {
            AchievementEvents.award(serverPlayer, "adventures/nothing_extra", "complete");
        }
    }
}
