package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(SuspiciousStewEffects.class)
public abstract class SuspiciousStewAchievementMixin {
    @Inject(method = "onConsume(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/component/Consumable;)V", at = @At("TAIL"))
    private void evermore$afterSuspiciousStew(Level level, LivingEntity entity, ItemStack stack,
                                               Consumable consumable, CallbackInfo ci) {
        if (!(entity instanceof ServerPlayer player) || !stack.is(Items.SUSPICIOUS_STEW)) {
            return;
        }
        SuspiciousStewEffects effects = (SuspiciousStewEffects) (Object) this;
        boolean hasBeneficialEffect = effects.effects().stream()
                .anyMatch(entry -> entry.effect().value().isBeneficial());
        if (hasBeneficialEffect) {
            AchievementEvents.award(player, "farming/gourmet", "complete");
        }
        for (var entry : effects.effects()) {
            ResourceLocation effectId = BuiltInRegistries.MOB_EFFECT.getKey(entry.effect().value());
            if (effectId == null || !"minecraft".equals(effectId.getNamespace())) continue;
            String criterion = switch (effectId.getPath()) {
                case "night_vision", "jump_boost", "weakness", "blindness", "poison",
                     "saturation", "fire_resistance", "wither", "regeneration" -> "stew_" + effectId.getPath();
                default -> null;
            };
            if (criterion != null) AchievementEvents.award(player, "collections/at_your_own_risk", criterion);
        }
    }
}
