package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(ShovelItem.class)
public abstract class ShovelPathAchievementMixin {
    @Unique private static final ThreadLocal<PathAttempt> EVERMORE$ATTEMPT = new ThreadLocal<>();

    @Inject(method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"))
    private void evermore$capturePathAttempt(UseOnContext context,
                                              CallbackInfoReturnable<InteractionResult> cir) {
        if (!(context.getPlayer() instanceof ServerPlayer player)) {
            EVERMORE$ATTEMPT.remove();
            return;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState before = level.getBlockState(pos);
        EVERMORE$ATTEMPT.set(new PathAttempt(player, level, pos, before));
    }

    @Inject(method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
            at = @At("RETURN"))
    private void evermore$awardCreatedPath(UseOnContext context,
                                            CallbackInfoReturnable<InteractionResult> cir) {
        PathAttempt attempt = EVERMORE$ATTEMPT.get();
        EVERMORE$ATTEMPT.remove();
        if (attempt == null || cir.getReturnValue() == null || !cir.getReturnValue().consumesAction()) {
            return;
        }
        BlockState after = attempt.level.getBlockState(attempt.pos);
        String path = BuiltInRegistries.BLOCK.getKey(after.getBlock()).getPath();
        if ("dirt_path".equals(path) && !after.equals(attempt.before)) {
            AchievementEvents.award(attempt.player, "craft/path_laid", "complete");
        }
    }

    @Unique
    private record PathAttempt(ServerPlayer player, Level level, BlockPos pos, BlockState before) {
    }
}
