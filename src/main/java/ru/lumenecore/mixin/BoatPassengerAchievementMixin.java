package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.vehicle.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(Entity.class)
public abstract class BoatPassengerAchievementMixin {
    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at = @At("RETURN"))
    private void evermore$checkVillagerAndZombieBoat(Entity vehicle, boolean force,
                                                      CallbackInfoReturnable<Boolean> cir) {
        if (!Boolean.TRUE.equals(cir.getReturnValue()) || !(vehicle instanceof Boat boat)) {
            return;
        }
        Entity passenger = (Entity) (Object) this;
        if (!(passenger instanceof Villager) && !(passenger instanceof Zombie)) {
            return;
        }
        boolean hasVillager = boat.getPassengers().stream().anyMatch(Villager.class::isInstance);
        boolean hasZombie = boat.getPassengers().stream().anyMatch(Zombie.class::isInstance);
        if (!hasVillager || !hasZombie || !(boat.level() instanceof ServerLevel level)) {
            return;
        }

        ServerPlayer nearbyPlayer = level.getEntitiesOfClass(ServerPlayer.class,
                        boat.getBoundingBox().inflate(8.0D)).stream()
                .filter(ServerPlayer::isAlive)
                .min(java.util.Comparator.comparingDouble(player -> player.distanceToSqr(boat)))
                .orElse(null);
        if (nearbyPlayer != null) {
            AchievementEvents.award(nearbyPlayer, "adventures/cramped_together", "complete");
        }
    }
}
