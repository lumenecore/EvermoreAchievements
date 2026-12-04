package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(Creeper.class)
public abstract class CreeperAchievementMixin {
    @Unique
    @Nullable
    private ServerPlayer evermore$targetPlayer;

    @Unique
    private float evermore$effectiveHealthBeforeExplosion;

    @Inject(method = "explodeCreeper()V", at = @At("HEAD"))
    private void evermore$beforeExplosion(CallbackInfo ci) {
        Creeper creeper = (Creeper) (Object) this;
        LivingEntity target = creeper.getTarget();
        if (target instanceof ServerPlayer player) {
            evermore$targetPlayer = player;
            evermore$effectiveHealthBeforeExplosion = player.getHealth() + player.getAbsorptionAmount();
        } else {
            evermore$targetPlayer = null;
        }
    }

    @Inject(method = "explodeCreeper()V", at = @At("TAIL"))
    private void evermore$afterExplosion(CallbackInfo ci) {
        ServerPlayer player = evermore$targetPlayer;
        evermore$targetPlayer = null;
        if (player != null && player.isAlive()
                && player.getHealth() + player.getAbsorptionAmount() >= evermore$effectiveHealthBeforeExplosion) {
            AchievementEvents.award(player, "adventures/no_trespassing", "complete");
        }
    }
}
