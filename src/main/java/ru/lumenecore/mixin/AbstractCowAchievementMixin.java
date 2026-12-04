package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.AbstractCow;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(AbstractCow.class)
public abstract class AbstractCowAchievementMixin {
    @Unique
    private boolean evermore$bucketUsedOnAdultCow;

    @Unique
    private boolean evermore$wasLightningMooshroomCow;

    @Inject(
            method = "mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD")
    )
    private void evermore$beforeMilking(Player player, InteractionHand hand,
                                        CallbackInfoReturnable<InteractionResult> cir) {
        AbstractCow cow = (AbstractCow) (Object) this;
        boolean bucketUsed = !cow.isBaby()
                && player instanceof ServerPlayer
                && player.getItemInHand(hand).is(Items.BUCKET);
        evermore$bucketUsedOnAdultCow = cow instanceof Cow && bucketUsed;
        evermore$wasLightningMooshroomCow = cow instanceof Cow
                && bucketUsed
                && AchievementEvents.isLightningMooshroomCow((Cow) cow);
    }

    @Inject(
            method = "mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("RETURN")
    )
    private void evermore$afterMilking(Player player, InteractionHand hand,
                                       CallbackInfoReturnable<InteractionResult> cir) {
        boolean wasMilking = evermore$bucketUsedOnAdultCow;
        boolean wasLightningMooshroomCow = evermore$wasLightningMooshroomCow;
        evermore$bucketUsedOnAdultCow = false;
        evermore$wasLightningMooshroomCow = false;

        if (wasMilking && player instanceof ServerPlayer serverPlayer) {
            
            
            
            
            
            AchievementEvents.award(serverPlayer, "farming/milky_rivers", "complete");
            if (wasLightningMooshroomCow) {
                AchievementEvents.onLightningMooshroomMilked(serverPlayer, (Cow) (Object) this);
            }
        }
    }
}
