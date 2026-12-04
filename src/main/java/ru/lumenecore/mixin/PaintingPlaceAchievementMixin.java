package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.HangingEntityItem;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AdditionalAchievementEvents;

@Mixin(HangingEntityItem.class)
public abstract class PaintingPlaceAchievementMixin {
    @Inject(method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;", at = @At("RETURN"))
    private void evermore$afterPaintingPlaced(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (context.getItemInHand().is(Items.PAINTING)
                && context.getPlayer() instanceof ServerPlayer player
                && cir.getReturnValue() != null && cir.getReturnValue().consumesAction()) {
            AdditionalAchievementEvents.onPaintingPlaced(player);
        }
    }
}
