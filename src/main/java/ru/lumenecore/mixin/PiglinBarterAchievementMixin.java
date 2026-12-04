package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

import java.util.List;

@Mixin(PiglinAi.class)
public abstract class PiglinBarterAchievementMixin {
    @Inject(method = "throwItemsTowardPlayer(Lnet/minecraft/world/entity/monster/piglin/Piglin;Lnet/minecraft/world/entity/player/Player;Ljava/util/List;)V", at = @At("HEAD"))
    private static void evermore$afterBarterLootGenerated(Piglin piglin, Player player, List<ItemStack> items,
                                                           CallbackInfo ci) {
        if (player instanceof ServerPlayer serverPlayer) {
            AchievementEvents.onPiglinBarter(serverPlayer, items);
        }
    }
}
