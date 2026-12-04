package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.windcharge.WindCharge;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

import java.util.HashMap;
import java.util.Map;

@Mixin(WindCharge.class)
public abstract class WindChargeAchievementMixin {
    @Unique
    @Nullable
    private ServerPlayer evermore$owner;

    @Unique
    @Nullable
    private ServerLevel evermore$level;

    @Unique
    private final Map<BlockPos, BlockState> evermore$mechanismsBefore = new HashMap<>();

    @Inject(method = "explode(Lnet/minecraft/world/phys/Vec3;)V", at = @At("HEAD"))
    private void evermore$captureMechanisms(Vec3 position, CallbackInfo ci) {
        WindCharge charge = (WindCharge) (Object) this;
        Entity owner = charge.getOwner();
        evermore$mechanismsBefore.clear();
        evermore$owner = owner instanceof ServerPlayer player ? player : null;
        evermore$level = evermore$owner == null ? null : evermore$owner.serverLevel();
        if (evermore$owner == null || evermore$level == null) {
            return;
        }

        BlockPos center = BlockPos.containing(position);
        for (int x = -4; x <= 4; x++) {
            for (int y = -4; y <= 4; y++) {
                for (int z = -4; z <= 4; z++) {
                    BlockPos pos = center.offset(x, y, z);
                    if (!evermore$level.hasChunkAt(pos)) {
                        continue;
                    }
                    BlockState state = evermore$level.getBlockState(pos);
                    if (isMechanism(state)) {
                        evermore$mechanismsBefore.put(pos.immutable(), state);
                    }
                }
            }
        }
    }

    @Inject(method = "explode(Lnet/minecraft/world/phys/Vec3;)V", at = @At("TAIL"))
    private void evermore$checkActivatedMechanisms(Vec3 position, CallbackInfo ci) {
        ServerPlayer player = evermore$owner;
        ServerLevel level = evermore$level;
        evermore$owner = null;
        evermore$level = null;
        if (player == null || level == null || evermore$mechanismsBefore.isEmpty()) {
            evermore$mechanismsBefore.clear();
            return;
        }

        boolean activated = false;
        for (Map.Entry<BlockPos, BlockState> entry : evermore$mechanismsBefore.entrySet()) {
            BlockState after = level.getBlockState(entry.getKey());
            if (becameActivated(entry.getValue(), after)) {
                activated = true;
                break;
            }
        }
        evermore$mechanismsBefore.clear();

        if (activated) {
            AchievementEvents.award(player, "adventures/wind_shift", "complete");
        }
    }

    @Unique
    private static boolean isMechanism(BlockState state) {
        return state.hasProperty(BlockStateProperties.POWERED)
                || state.hasProperty(BlockStateProperties.OPEN)
                || state.hasProperty(BlockStateProperties.LIT)
                || state.hasProperty(BlockStateProperties.TRIGGERED)
                || state.hasProperty(BlockStateProperties.POWER);
    }

    @Unique
    private static boolean becameActivated(BlockState before, BlockState after) {
        if (before.equals(after)) {
            return false;
        }
        if (before.hasProperty(BlockStateProperties.POWERED)
                && after.hasProperty(BlockStateProperties.POWERED)
                && !before.getValue(BlockStateProperties.POWERED)
                && after.getValue(BlockStateProperties.POWERED)) {
            return true;
        }
        if (before.hasProperty(BlockStateProperties.OPEN)
                && after.hasProperty(BlockStateProperties.OPEN)
                && !before.getValue(BlockStateProperties.OPEN)
                && after.getValue(BlockStateProperties.OPEN)) {
            return true;
        }
        if (before.hasProperty(BlockStateProperties.LIT)
                && after.hasProperty(BlockStateProperties.LIT)
                && !before.getValue(BlockStateProperties.LIT)
                && after.getValue(BlockStateProperties.LIT)) {
            return true;
        }
        if (before.hasProperty(BlockStateProperties.TRIGGERED)
                && after.hasProperty(BlockStateProperties.TRIGGERED)
                && !before.getValue(BlockStateProperties.TRIGGERED)
                && after.getValue(BlockStateProperties.TRIGGERED)) {
            return true;
        }
        return before.hasProperty(BlockStateProperties.POWER)
                && after.hasProperty(BlockStateProperties.POWER)
                && before.getValue(BlockStateProperties.POWER) < after.getValue(BlockStateProperties.POWER);
    }
}
