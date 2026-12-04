package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AdditionalAchievementEvents;

@Mixin(BlockItem.class)
public abstract class BlockItemPlaceAchievementMixin {
    @Shadow @Final private Block block;

    @Inject(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;", at = @At("RETURN"))
    private void evermore$afterTorchPlaced(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (!(context.getPlayer() instanceof ServerPlayer player) || cir.getReturnValue() == null
                || !cir.getReturnValue().consumesAction()) return;
        if (block == Blocks.TORCH || block == Blocks.SOUL_TORCH || block == Blocks.REDSTONE_TORCH) {
            AdditionalAchievementEvents.onTorchPlaced(player);
        } else if (block == Blocks.CARVED_PUMPKIN && context.getLevel() instanceof ServerLevel) {
            AdditionalAchievementEvents.onCarvedPumpkinPlaced(player, context.getClickedPos());
        } else if (block == Blocks.SPONGE
                && context.getLevel().getBlockState(context.getClickedPos()).is(Blocks.WET_SPONGE)) {
            ru.lumenecore.achievement.AchievementEvents.award(player, "adventures/dry_spell", "complete");
        }
    }
}
