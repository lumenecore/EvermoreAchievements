package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;


@Mixin({Cat.class, Wolf.class})
public abstract class PetCollarDyeAchievementMixin {
    @Unique
    private boolean evermore$usedDyeOnPet;

    @Unique
    private DyeColor evermore$oldCollarColor;

    @Inject(
            method = "mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD")
    )
    private void evermore$captureDyeUse(
            Player player,
            InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        evermore$usedDyeOnPet = player instanceof ServerPlayer
                && player.getItemInHand(hand).getItem() instanceof DyeItem;
        evermore$oldCollarColor = evermore$getCollarColor();
    }

    @Inject(
            method = "mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("RETURN")
    )
    private void evermore$afterDyeUse(
            Player player,
            InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        boolean usedDye = evermore$usedDyeOnPet;
        DyeColor previousColor = evermore$oldCollarColor;
        evermore$usedDyeOnPet = false;
        evermore$oldCollarColor = null;

        if (!usedDye || !(player instanceof ServerPlayer serverPlayer)
                || cir.getReturnValue() == null || !cir.getReturnValue().consumesAction()) {
            return;
        }

        Object self = this;
        if (!(self instanceof TamableAnimal pet) || !pet.isOwnedBy(player)) {
            return;
        }

        DyeColor currentColor = evermore$getCollarColor();
        if (previousColor != null && currentColor != null && previousColor != currentColor) {
            AchievementEvents.award(serverPlayer, "adventures/fashion_verdict", "complete");
        }
    }

    @Unique
    private DyeColor evermore$getCollarColor() {
        Object self = this;
        if (self instanceof Cat cat) {
            return cat.getCollarColor();
        }
        if (self instanceof Wolf wolf) {
            return wolf.getCollarColor();
        }
        return null;
    }
}
