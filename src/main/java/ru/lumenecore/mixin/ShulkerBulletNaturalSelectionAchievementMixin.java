package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

import java.util.Comparator;

@Mixin(ShulkerBullet.class)
public abstract class ShulkerBulletNaturalSelectionAchievementMixin {
    @Inject(method = "onHitEntity(Lnet/minecraft/world/phys/EntityHitResult;)V", at = @At("HEAD"))
    private void evermore$beforeShulkerBulletHits(EntityHitResult hit, CallbackInfo ci) {
        if (!(hit.getEntity() instanceof Shulker)) return;
        ShulkerBullet bullet = (ShulkerBullet) (Object) this;
        if (!(bullet.level() instanceof ServerLevel level)) return;
        ServerPlayer player = level.getEntitiesOfClass(ServerPlayer.class, bullet.getBoundingBox().inflate(24.0D))
                .stream().filter(ServerPlayer::isAlive)
                .min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(bullet)))
                .orElse(null);
        if (player != null) AchievementEvents.award(player, "challenges/natural_selection", "complete");
    }
}
