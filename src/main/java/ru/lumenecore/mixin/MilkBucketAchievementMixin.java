package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;






@Mixin(ItemStack.class)
public abstract class MilkBucketAchievementMixin {
    @Unique
    private boolean evermore$hadEffectsBeforeMilk;

    @Unique
    private boolean evermore$consumingChorusFruit;

    @Unique
    private Vec3 evermore$positionBeforeChorus;

    @Inject(
            method = "finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD")
    )
    private void evermore$captureEffectsBeforeMilk(
            Level level,
            LivingEntity user,
            CallbackInfoReturnable<ItemStack> cir
    ) {
        ItemStack stack = (ItemStack) (Object) this;
        evermore$hadEffectsBeforeMilk = !level.isClientSide
                && stack.is(Items.MILK_BUCKET)
                && user instanceof ServerPlayer
                && !user.getActiveEffects().isEmpty();

        evermore$consumingChorusFruit = !level.isClientSide
                && stack.is(Items.CHORUS_FRUIT)
                && user instanceof ServerPlayer;
        evermore$positionBeforeChorus = evermore$consumingChorusFruit ? user.position() : null;
    }

    @Inject(
            method = "finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN")
    )
    private void evermore$afterMilkDrunk(
            Level level,
            LivingEntity user,
            CallbackInfoReturnable<ItemStack> cir
    ) {
        boolean hadEffectsBeforeMilk = evermore$hadEffectsBeforeMilk;
        boolean consumedChorusFruit = evermore$consumingChorusFruit;
        Vec3 positionBeforeChorus = evermore$positionBeforeChorus;
        evermore$hadEffectsBeforeMilk = false;
        evermore$consumingChorusFruit = false;
        evermore$positionBeforeChorus = null;

        if (level.isClientSide || !(user instanceof ServerPlayer player)) {
            return;
        }

        if (hadEffectsBeforeMilk && user.getActiveEffects().isEmpty()) {
            AchievementEvents.award(player, "adventures/like_it_was_never_there", "complete");
        }

        
        if (consumedChorusFruit && positionBeforeChorus != null
                && user.position().distanceToSqr(positionBeforeChorus) > 1.0E-4D) {
            AchievementEvents.award(player, "farming/where_eyes_lead", "complete");
        }
    }
}
