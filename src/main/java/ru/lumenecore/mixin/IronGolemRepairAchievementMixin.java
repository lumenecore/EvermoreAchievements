package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(IronGolem.class)
public abstract class IronGolemRepairAchievementMixin {
    @Unique private float evermore$healthBeforeRepair;
    @Unique private boolean evermore$usedIronIngot;

    @Inject(
            method = "mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD")
    )
    private void evermore$captureRepair(Player player, InteractionHand hand,
                                        CallbackInfoReturnable<InteractionResult> cir) {
        IronGolem golem = (IronGolem) (Object) this;
        evermore$healthBeforeRepair = golem.getHealth();
        evermore$usedIronIngot = player.getItemInHand(hand).is(Items.IRON_INGOT);
    }

    @Inject(
            method = "mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("RETURN")
    )
    private void evermore$awardAfterRepair(Player player, InteractionHand hand,
                                           CallbackInfoReturnable<InteractionResult> cir) {
        boolean usedIron = evermore$usedIronIngot;
        evermore$usedIronIngot = false;
        if (usedIron && player instanceof ServerPlayer serverPlayer
                && ((IronGolem) (Object) this).getHealth() > evermore$healthBeforeRepair) {
            AchievementEvents.award(serverPlayer, "farming/tech_maintenance", "complete");
        }
    }
}
