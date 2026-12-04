package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

import java.util.Comparator;

@Mixin(Level.class)
public abstract class CandleCakeLitAchievementMixin {
    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
            at = @At("HEAD"))
    private void evermore$checkCandleCakeLit(BlockPos pos, BlockState newState, int flags, int recursionLeft,
                                              CallbackInfoReturnable<Boolean> cir) {
        Level level = (Level) (Object) this;
        if (!(level instanceof ServerLevel serverLevel)
                || !(newState.getBlock() instanceof CandleCakeBlock)
                || !newState.hasProperty(BlockStateProperties.LIT)
                || !newState.getValue(BlockStateProperties.LIT)) {
            return;
        }

        BlockState oldState = level.getBlockState(pos);
        if (oldState.getBlock() != newState.getBlock()
                || !oldState.hasProperty(BlockStateProperties.LIT)
                || oldState.getValue(BlockStateProperties.LIT)) {
            return;
        }

        ServerPlayer player = serverLevel.getEntitiesOfClass(ServerPlayer.class,
                        new AABB(pos).inflate(12.0D)).stream()
                .filter(ServerPlayer::isAlive)
                .min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(
                        pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D)))
                .orElse(null);
        if (player != null) {
            AchievementEvents.award(player, "adventures/little_celebration", "complete");
        }
    }
}
