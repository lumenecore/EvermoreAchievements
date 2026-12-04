package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Map;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(AxeItem.class)
public abstract class AxeItemAchievementMixin {
    @Shadow @Final protected static Map<Block, Block> STRIPPABLES;

    @Unique
    private static final ThreadLocal<StripAttempt> EVERMORE$STRIP_ATTEMPT = new ThreadLocal<>();

    @Inject(method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;", at = @At("HEAD"))
    private void evermore$beforeUseOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        PlayerContext captured = capture(context);
        if (captured == null || !captured.before.is(BlockTags.LOGS)
                || !STRIPPABLES.containsKey(captured.before.getBlock())) {
            EVERMORE$STRIP_ATTEMPT.remove();
            return;
        }
        EVERMORE$STRIP_ATTEMPT.set(new StripAttempt(captured.player, captured.level, captured.pos, captured.before));
    }

    @Inject(method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;", at = @At("RETURN"))
    private void evermore$afterUseOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        StripAttempt attempt = EVERMORE$STRIP_ATTEMPT.get();
        EVERMORE$STRIP_ATTEMPT.remove();
        if (attempt == null || cir.getReturnValue() == null || !cir.getReturnValue().consumesAction()) {
            return;
        }
        BlockState after = attempt.level.getBlockState(attempt.pos);
        if (!attempt.before.equals(after)) {
            AchievementEvents.award(attempt.player, "adventures/master_at_work", "complete");
        }
    }

    @Unique
    @Nullable
    private static PlayerContext capture(UseOnContext context) {
        if (!(context.getPlayer() instanceof ServerPlayer player)) {
            return null;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        return new PlayerContext(player, level, pos, level.getBlockState(pos));
    }

    @Unique
    private record PlayerContext(ServerPlayer player, Level level, BlockPos pos, BlockState before) {
    }

    @Unique
    private record StripAttempt(ServerPlayer player, Level level, BlockPos pos, BlockState before) {
    }
}
