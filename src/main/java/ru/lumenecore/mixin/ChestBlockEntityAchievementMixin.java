package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(ChestBlockEntity.class)
public abstract class ChestBlockEntityAchievementMixin {
    @Inject(method = "startOpen(Lnet/minecraft/world/entity/player/Player;)V", at = @At("HEAD"))
    private void evermore$whenChestOpens(Player player, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        ChestBlockEntity chest = (ChestBlockEntity) (Object) this;
        Level rawLevel = chest.getLevel();
        if (rawLevel instanceof ServerLevel level) {
            BlockPos pos = chest.getBlockPos();
            AchievementEvents.onChestOpened(serverPlayer, level, pos);
        }
    }
}
