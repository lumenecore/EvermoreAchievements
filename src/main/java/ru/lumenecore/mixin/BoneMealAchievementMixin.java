package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AdditionalAchievementEvents;

@Mixin(BoneMealItem.class)
public abstract class BoneMealAchievementMixin {
    @Unique private static final ThreadLocal<Level> EVERMORE$LEVEL = new ThreadLocal<>();
    @Unique private static final ThreadLocal<BlockPos> EVERMORE$POS = new ThreadLocal<>();
    @Unique private static final ThreadLocal<BlockState> EVERMORE$ORIGINAL_STATE = new ThreadLocal<>();

    @Inject(method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;", at = @At("HEAD"))
    private void evermore$captureTarget(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        BlockPos pos = context.getClickedPos().immutable();
        EVERMORE$LEVEL.set(context.getLevel());
        EVERMORE$POS.set(pos);
        EVERMORE$ORIGINAL_STATE.set(context.getLevel().getBlockState(pos));
    }

    @Inject(method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;", at = @At("RETURN"))
    private void evermore$afterBoneMeal(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        Level originalLevel = EVERMORE$LEVEL.get();
        BlockPos originalPos = EVERMORE$POS.get();
        BlockState originalState = EVERMORE$ORIGINAL_STATE.get();
        EVERMORE$LEVEL.remove();
        EVERMORE$POS.remove();
        EVERMORE$ORIGINAL_STATE.remove();

        if (originalLevel != context.getLevel() || originalPos == null
                || !originalPos.equals(context.getClickedPos()) || originalState == null) {
            return;
        }

        BlockState updated = context.getLevel().getBlockState(originalPos);
        if (context.getPlayer() instanceof ServerPlayer player
                && cir.getReturnValue() != null
                && cir.getReturnValue().consumesAction()
                && !originalState.equals(updated)) {
            AdditionalAchievementEvents.onBoneMealUse(player, context.getLevel(), originalPos, originalState, true);
        }
    }
}
