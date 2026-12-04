package ru.lumenecore.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(ItemStack.class)
public abstract class FoxFoodConsumedAchievementMixin {
    @Inject(method = "finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"))
    private void evermore$onFoxEating(Level level, LivingEntity user, CallbackInfoReturnable<ItemStack> cir) {
        if (user instanceof Fox fox) {
            AchievementEvents.onFoxFinishedEating(fox, (ItemStack) (Object) this);
        }
    }
}
