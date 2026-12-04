package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(Creeper.class)
public abstract class CreeperLightningAchievementMixin {
    @Inject(
            method = "thunderHit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LightningBolt;)V",
            at = @At("TAIL")
    )
    private void evermore$afterLightningStrike(ServerLevel level, LightningBolt lightning, CallbackInfo ci) {
        Creeper creeper = (Creeper) (Object) this;
        AchievementEvents.awardLightningStrike(
                level, lightning, creeper, "adventures/talk_show", "complete");
    }
}
