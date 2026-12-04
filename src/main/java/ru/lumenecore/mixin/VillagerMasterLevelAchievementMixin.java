package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AdditionalAchievementEvents;

@Mixin(Villager.class)
public abstract class VillagerMasterLevelAchievementMixin {
    
    @Shadow private Player lastTradedPlayer;

    @Unique private ServerPlayer evermore$playerForCareerUpdate;

    



    @Inject(method = "rewardTradeXp(Lnet/minecraft/world/item/trading/MerchantOffer;)V", at = @At("TAIL"))
    private void evermore$rememberTradePlayer(MerchantOffer offer, CallbackInfo ci) {
        Player trader = lastTradedPlayer;
        if (trader == null) {
            trader = ((Villager) (Object) this).getTradingPlayer();
        }
        if (trader instanceof ServerPlayer serverPlayer) {
            AdditionalAchievementEvents.onMasterVillagerTrade(serverPlayer, (Villager) (Object) this);
        }
    }

    @Inject(method = "increaseMerchantCareer()V", at = @At("HEAD"))
    private void evermore$captureCareerPlayer(CallbackInfo ci) {
        evermore$playerForCareerUpdate = lastTradedPlayer instanceof ServerPlayer serverPlayer
                ? serverPlayer
                : null;
    }

    @Inject(method = "increaseMerchantCareer()V", at = @At("TAIL"))
    private void evermore$afterCareerLevelIncrease(CallbackInfo ci) {
        AdditionalAchievementEvents.onVillagerCareerLevelChanged(
                (Villager) (Object) this,
                evermore$playerForCareerUpdate
        );
        evermore$playerForCareerUpdate = null;
    }
}
