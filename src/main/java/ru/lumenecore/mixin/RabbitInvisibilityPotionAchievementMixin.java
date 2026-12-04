package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.projectile.AbstractThrownPotion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(LivingEntity.class)
public abstract class RabbitInvisibilityPotionAchievementMixin {
    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("RETURN"))
    private void evermore$onRabbitInvisibility(MobEffectInstance effect, Entity source,
                                               CallbackInfoReturnable<Boolean> cir) {
        LivingEntity target = (LivingEntity) (Object) this;
        if (!Boolean.TRUE.equals(cir.getReturnValue())) {
            return;
        }

        ServerPlayer potionThrower = source instanceof AbstractThrownPotion potion
                && potion.getOwner() instanceof ServerPlayer owner ? owner : null;
        if (target instanceof Rabbit && effect.is(MobEffects.INVISIBILITY)) {
            ServerPlayer player = source instanceof ServerPlayer directPlayer ? directPlayer : potionThrower;
            if (player != null) {
                AchievementEvents.award(player, "exploration/disappearing_trick", "complete");
            }
        }
    }
}
