package ru.lumenecore.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.raid.Raider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(Raider.class)
public abstract class RaiderDeathAchievementMixin {
    @Inject(method = "die(Lnet/minecraft/world/damagesource/DamageSource;)V", at = @At("HEAD"))
    private void evermore$beforeRaiderLeavesRaid(DamageSource source, CallbackInfo ci) {
        AchievementEvents.onRaidRaiderDeath((Raider) (Object) this, source);
    }
}
