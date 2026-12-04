package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Parrot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AdditionalAchievementEvents;

@Mixin(Parrot.class)
public abstract class ParrotDanceAchievementMixin {
    @Inject(method = "setRecordPlayingNearby(Lnet/minecraft/core/BlockPos;Z)V", at = @At("TAIL"))
    private void evermore$awardWhenDancingStarts(BlockPos jukeboxPos, boolean isPartying, CallbackInfo ci) {
        Parrot parrot = (Parrot) (Object) this;
        if (isPartying && parrot.level() instanceof ServerLevel level) {
            AdditionalAchievementEvents.onParrotStartedDancing(level, parrot, jukeboxPos);
        }
    }
}
