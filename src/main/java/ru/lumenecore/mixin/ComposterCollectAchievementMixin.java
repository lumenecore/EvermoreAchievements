package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(ComposterBlock.class)
public abstract class ComposterCollectAchievementMixin {
    @Inject(
            method = "extractProduce(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At("TAIL")
    )
    private static void evermore$afterBoneMealCollected(
            Entity user,
            BlockState state,
            Level level,
            BlockPos pos,
            CallbackInfoReturnable<BlockState> cir
    ) {
        if (user instanceof ServerPlayer player
                && !level.isClientSide
                && cir.getReturnValue() != null
                && cir.getReturnValue().getValue(ComposterBlock.LEVEL) == 0) {
            AchievementEvents.award(player, "craft/zero_waste_production", "complete");
        }
    }
}
