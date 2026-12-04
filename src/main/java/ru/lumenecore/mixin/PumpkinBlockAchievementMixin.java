package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(PumpkinBlock.class)
public abstract class PumpkinBlockAchievementMixin {
    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void evermore$afterCarving(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (!(player instanceof ServerPlayer serverPlayer) || level.isClientSide()) {
            return;
        }
        if (!stack.is(Items.SHEARS)) {
            return;
        }
        if (level.getBlockState(pos).is(Blocks.CARVED_PUMPKIN)) {
            AchievementEvents.award(serverPlayer, "adventures/scary_beautiful", "complete");
        }
    }
}
