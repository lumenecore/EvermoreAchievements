package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import java.util.Set;
import java.util.UUID;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(MushroomCow.class)
public abstract class MooshroomShearingAchievementMixin {
    @Unique private boolean evermore$wasShearsUse;
    @Unique private Set<UUID> evermore$nearbyCowsBeforeShearing = Set.of();

    @Inject(method = "mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;", at = @At("HEAD"))
    private void evermore$captureShears(Player player, InteractionHand hand,
                                        CallbackInfoReturnable<InteractionResult> cir) {
        evermore$wasShearsUse = player.getItemInHand(hand).is(Items.SHEARS);
        evermore$nearbyCowsBeforeShearing = AchievementEvents.getNearbyCowIds((MushroomCow) (Object) this);
    }

    @Inject(method = "mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;", at = @At("RETURN"))
    private void evermore$afterShearing(Player player, InteractionHand hand,
                                        CallbackInfoReturnable<InteractionResult> cir) {
        boolean shearsUse = evermore$wasShearsUse;
        evermore$wasShearsUse = false;
        Set<UUID> nearbyCowsBeforeShearing = evermore$nearbyCowsBeforeShearing;
        evermore$nearbyCowsBeforeShearing = Set.of();
        if (shearsUse && player instanceof ServerPlayer serverPlayer
                && cir.getReturnValue() != null && cir.getReturnValue().consumesAction()) {
            AchievementEvents.award(serverPlayer, "farming/clean_shave", "complete");
            AchievementEvents.onLightningMooshroomSheared(
                    (MushroomCow) (Object) this, nearbyCowsBeforeShearing);
        }
    }
}
