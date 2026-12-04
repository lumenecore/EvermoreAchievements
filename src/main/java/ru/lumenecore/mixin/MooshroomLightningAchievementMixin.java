package ru.lumenecore.mixin;



import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.animal.MushroomCow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(MushroomCow.class)
public abstract class MooshroomLightningAchievementMixin {
    @Inject(
            method = "thunderHit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LightningBolt;)V",
            at = @At("TAIL")
    )
    private void evermore$markLightningStrike(ServerLevel level, LightningBolt lightning, CallbackInfo ci) {
        AchievementEvents.markLightningMooshroom((MushroomCow) (Object) this);
    }
}
