package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

import java.util.Comparator;

@Mixin(CarvedPumpkinBlock.class)
public abstract class CarvedPumpkinSnowGolemAchievementMixin {
    @Inject(method = "trySpawnGolem(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
            at = @At("TAIL"))
    private void evermore$awardSnowGolemCreated(Level level, BlockPos pos, CallbackInfo ci) {
        if (!(level instanceof ServerLevel serverLevel) || !level.getBlockState(pos).isAir()) {
            return;
        }

        SnowGolem golem = serverLevel.getEntitiesOfClass(SnowGolem.class,
                        new AABB(pos).inflate(3.0D)).stream()
                .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(
                        pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D)))
                .orElse(null);
        if (golem == null) {
            return;
        }

        ServerPlayer player = serverLevel.getEntitiesOfClass(ServerPlayer.class,
                        golem.getBoundingBox().inflate(10.0D)).stream()
                .filter(ServerPlayer::isAlive)
                .min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(golem)))
                .orElse(null);
        if (player != null) {
            AchievementEvents.award(player, "farming/from_snow_and_sticks", "complete");
        }
    }
}
