package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(SignBlock.class)
public abstract class SignHoneycombAchievementMixin {
    @Unique
    private static final ThreadLocal<ServerPlayer> EVERMORE_PENDING_PLAYER = new ThreadLocal<>();
    @Unique
    private static final ThreadLocal<ServerPlayer> EVERMORE_PENDING_DYE_PLAYER = new ThreadLocal<>();

    @Inject(
            method = "useItemOn(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD")
    )
    private void evermore$captureHoneycombUse(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        EVERMORE_PENDING_PLAYER.remove();
        EVERMORE_PENDING_DYE_PLAYER.remove();
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (stack.is(Items.HONEYCOMB)) EVERMORE_PENDING_PLAYER.set(serverPlayer);
            if (stack.getItem() instanceof DyeItem) EVERMORE_PENDING_DYE_PLAYER.set(serverPlayer);
        }
    }

    @Inject(
            method = "useItemOn(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;",
            at = @At("RETURN")
    )
    private void evermore$afterSignWaxed(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        ServerPlayer pendingPlayer = EVERMORE_PENDING_PLAYER.get();
        ServerPlayer pendingDyePlayer = EVERMORE_PENDING_DYE_PLAYER.get();
        EVERMORE_PENDING_PLAYER.remove();
        EVERMORE_PENDING_DYE_PLAYER.remove();
        if (cir.getReturnValue() != null && cir.getReturnValue().consumesAction()) {
            if (pendingPlayer != null) {
                AchievementEvents.award(pendingPlayer, "craft/no_more_words", "complete");
            }
            if (pendingDyePlayer != null) {
                AchievementEvents.award(pendingDyePlayer, "craft/bright_sign", "complete");
            }
        }
    }
}
