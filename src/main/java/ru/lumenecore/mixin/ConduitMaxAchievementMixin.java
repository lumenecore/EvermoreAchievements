package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(ConduitBlockEntity.class)
public abstract class ConduitMaxAchievementMixin {
    @Inject(method = "serverTick(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/ConduitBlockEntity;)V",
            at = @At("TAIL"))
    private static void evermore$checkMaxConduit(Level level, BlockPos pos, BlockState state,
                                                ConduitBlockEntity blockEntity, CallbackInfo ci) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        ConduitBlockEntityAccessor accessor = (ConduitBlockEntityAccessor) blockEntity;
        if (!accessor.evermore$isActive() || accessor.evermore$getActivatingBlocks().size() < 42) return;

        AABB area = new AABB(pos).inflate(16.0D);
        for (ServerPlayer player : serverLevel.getEntitiesOfClass(ServerPlayer.class, area)) {
            AchievementEvents.award(player, "adventures/king_of_seas", "complete");
        }
    }
}
