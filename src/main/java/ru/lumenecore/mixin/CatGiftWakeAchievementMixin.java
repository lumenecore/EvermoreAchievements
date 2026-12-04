package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(ServerPlayer.class)
public abstract class CatGiftWakeAchievementMixin {
    @Unique private boolean evermore$wasSleepingBeforeWake;

    @Inject(method = "stopSleepInBed(ZZ)V", at = @At("HEAD"))
    private void evermore$captureSleepState(boolean forcefulWakeUp, boolean updateLevelList, CallbackInfo ci) {
        evermore$wasSleepingBeforeWake = ((ServerPlayer) (Object) this).isSleeping();
    }

    @Inject(method = "stopSleepInBed(ZZ)V", at = @At("TAIL"))
    private void evermore$openGiftWindow(boolean forcefulWakeUp, boolean updateLevelList, CallbackInfo ci) {
        if (evermore$wasSleepingBeforeWake) {
            AchievementEvents.openCatGiftWindow((ServerPlayer) (Object) this);
        }
        evermore$wasSleepingBeforeWake = false;
    }
}
