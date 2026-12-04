package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(ChiseledBookShelfBlock.class)
public abstract class ChiseledBookshelfFullAchievementMixin {
    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void evermore$afterBookInserted(ItemStack stack, BlockState state, Level level,
                                            BlockPos pos, Player player, InteractionHand hand,
                                            BlockHitResult hit,
                                            CallbackInfoReturnable<InteractionResult> cir) {
        if (!(player instanceof ServerPlayer serverPlayer) || level.isClientSide()
                || cir.getReturnValue() == null || !cir.getReturnValue().consumesAction()) {
            return;
        }
        BlockState updated = level.getBlockState(pos);
        boolean full = ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.stream()
                .allMatch(property -> updated.hasProperty(property) && updated.getValue(property));
        if (full) {
            AchievementEvents.award(serverPlayer, "craft/bookworm", "complete");
        }
    }
}
