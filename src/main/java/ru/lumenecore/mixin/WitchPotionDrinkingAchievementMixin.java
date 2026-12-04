package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Witch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AdditionalAchievementEvents;

@Mixin(Witch.class)
public abstract class WitchPotionDrinkingAchievementMixin {
    @Inject(method = "setUsingItem(Z)V", at = @At("TAIL"))
    private void evermore$checkPotionWhenDrinkingStarts(boolean usingItem, CallbackInfo ci) {
        if (!usingItem) return;
        Witch witch = (Witch) (Object) this;
        if (witch.level() instanceof ServerLevel) {
            AdditionalAchievementEvents.onWitchDrinkingPotion(witch, witch.getMainHandItem());
        }
    }

    @Inject(method = "aiStep()V", at = @At("TAIL"))
    private void evermore$checkPotionDuringDrinking(CallbackInfo ci) {
        Witch witch = (Witch) (Object) this;
        if (witch.level() instanceof ServerLevel && witch.isDrinkingPotion()) {
            AdditionalAchievementEvents.onWitchDrinkingPotion(witch, witch.getMainHandItem());
        }
    }
}
