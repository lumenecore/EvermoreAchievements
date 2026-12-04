package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(BellBlock.class)
public abstract class BellRingAchievementMixin {
    @Inject(
            method = "useWithoutItem(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;",
            at = @At("RETURN")
    )
    private void evermore$afterBellRings(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hit,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (level.isClientSide
                || !(player instanceof ServerPlayer serverPlayer)
                || cir.getReturnValue() == null
                || !cir.getReturnValue().consumesAction()) {
            return;
        }
        AchievementEvents.award(serverPlayer, "craft/who_is_there", "complete");
        var raid = serverPlayer.serverLevel().getRaids().getNearbyRaid(pos, 96);
        if (raid != null && raid.isStarted() && !raid.isOver()) {
            AchievementEvents.award(serverPlayer, "adventures/raid_bell", "complete");
        }
    }
}
