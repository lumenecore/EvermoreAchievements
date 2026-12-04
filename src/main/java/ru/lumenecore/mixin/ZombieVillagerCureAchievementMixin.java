package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.ZombieVillager;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AdditionalAchievementEvents;

import java.util.UUID;

@Mixin(ZombieVillager.class)
public abstract class ZombieVillagerCureAchievementMixin {
    @Shadow @Nullable private UUID conversionStarter;

    @Inject(method = "finishConversion(Lnet/minecraft/server/level/ServerLevel;)V", at = @At("TAIL"))
    private void evermore$onCured(ServerLevel level, CallbackInfo ci) {
        if (conversionStarter == null) {
            return;
        }

        ServerPlayer player = level.getServer().getPlayerList().getPlayer(conversionStarter);
        if (player == null) {
            return;
        }

        ZombieVillager zombieVillager = (ZombieVillager) (Object) this;
        String profession = zombieVillager.getVillagerData().profession().unwrapKey()
                .map(key -> key.location().getPath()).orElse("");
        AdditionalAchievementEvents.onZombieVillagerCured(player, profession);
    }
}
