package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.level.Level;
import net.minecraft.core.component.DataComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(CrossbowItem.class)
public abstract class CrossbowFireworkAchievementMixin {
    @Inject(method = "performShooting(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;FFLnet/minecraft/world/entity/LivingEntity;)V", at = @At("HEAD"))
    private static void evermore$afterFireworkShot(Level level, LivingEntity shooter, InteractionHand hand,
                                                   ItemStack crossbow, float velocity, float inaccuracy,
                                                   LivingEntity target, CallbackInfo ci) {
        if (!(shooter instanceof ServerPlayer player)) return;
        ChargedProjectiles charged = crossbow.get(DataComponents.CHARGED_PROJECTILES);
        if (charged != null && charged.getItems().stream().anyMatch(stack -> stack.is(Items.FIREWORK_ROCKET))) {
            AchievementEvents.award(player, "adventures/firework_show", "complete");
        }
    }
}
