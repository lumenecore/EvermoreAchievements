package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(Player.class)
public abstract class PlayerAnimalInteractionAchievementMixin {
    @Unique private Entity evermore$target;
    @Unique private boolean evermore$serverInteraction;
    @Unique private boolean evermore$sheepWasSheared;
    @Unique private boolean evermore$snowGolemHadPumpkin;
    @Unique private boolean evermore$usedBowlOnMooshroom;
    @Unique private boolean evermore$fedAnimal;
    @Unique private boolean evermore$fedDolphin;

    @Inject(method = "interactOn(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"))
    private void evermore$captureInteraction(Entity target, InteractionHand hand,
                                              CallbackInfoReturnable<InteractionResult> cir) {
        Player player = (Player) (Object) this;
        evermore$target = target;
        evermore$serverInteraction = player instanceof ServerPlayer && !player.level().isClientSide();
        evermore$sheepWasSheared = false;
        evermore$snowGolemHadPumpkin = false;
        evermore$usedBowlOnMooshroom = false;
        evermore$fedAnimal = false;
        evermore$fedDolphin = false;
        if (!evermore$serverInteraction) {
            return;
        }

        ItemStack held = player.getItemInHand(hand);
        evermore$sheepWasSheared = target instanceof Sheep sheep && sheep.isSheared();
        evermore$snowGolemHadPumpkin = target instanceof SnowGolem snowGolem && snowGolem.hasPumpkin();
        evermore$usedBowlOnMooshroom = target instanceof MushroomCow && held.is(Items.BOWL);
        evermore$fedAnimal = (target instanceof Animal animal && animal.isFood(held))
                || (target instanceof Parrot parrot && parrot.isFood(held));
        evermore$fedDolphin = target instanceof Dolphin && (held.is(Items.COD) || held.is(Items.SALMON)
                || held.is(Items.TROPICAL_FISH) || held.is(Items.PUFFERFISH));
    }

    @Inject(method = "interactOn(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("RETURN"))
    private void evermore$awardSuccessfulInteraction(Entity target, InteractionHand hand,
                                                       CallbackInfoReturnable<InteractionResult> cir) {
        Player player = (Player) (Object) this;
        Entity capturedTarget = evermore$target;
        boolean serverInteraction = evermore$serverInteraction;
        boolean sheepWasSheared = evermore$sheepWasSheared;
        boolean snowGolemHadPumpkin = evermore$snowGolemHadPumpkin;
        boolean usedBowlOnMooshroom = evermore$usedBowlOnMooshroom;
        boolean fedAnimal = evermore$fedAnimal;
        boolean fedDolphin = evermore$fedDolphin;

        evermore$target = null;
        evermore$serverInteraction = false;
        evermore$sheepWasSheared = false;
        evermore$snowGolemHadPumpkin = false;
        evermore$usedBowlOnMooshroom = false;
        evermore$fedAnimal = false;
        evermore$fedDolphin = false;

        if (!serverInteraction || !(player instanceof ServerPlayer serverPlayer)
                || cir.getReturnValue() == null || !cir.getReturnValue().consumesAction()) {
            return;
        }

        if (capturedTarget instanceof SnowGolem snowGolem
                && snowGolemHadPumpkin && !snowGolem.hasPumpkin()) {
            AchievementEvents.award(serverPlayer, "farming/identity_confirmed", "complete");
        }
        if (capturedTarget instanceof Sheep sheep
                && !sheepWasSheared && sheep.isSheared()) {
            AchievementEvents.award(serverPlayer, "farming/wool_worth_it", "complete");
        }
        if (capturedTarget instanceof MushroomCow && usedBowlOnMooshroom) {
            AchievementEvents.award(serverPlayer, "farming/mushroom_season", "complete");
        }
        if (fedAnimal) {
            AchievementEvents.award(serverPlayer, "farming/a_tasty_treat", "complete");
        }
        if (fedDolphin) {
            AchievementEvents.award(serverPlayer, "adventures/fish_day", "complete");
        }
    }
}
