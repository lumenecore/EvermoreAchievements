package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.MerchantResultSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;
import ru.lumenecore.achievement.AdditionalAchievementEvents;

@Mixin(MerchantResultSlot.class)
public abstract class MerchantTradeAchievementMixin {
    @Shadow @Final private MerchantContainer slots;
    @Shadow @Final private Merchant merchant;

    @Inject(method = "onTake(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"))
    private void evermore$afterTradeTaken(Player player, ItemStack result, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        
        
        MerchantOffer offer = slots.getActiveOffer();
        if (offer == null) {
            return;
        }

        int emeraldsPaid = 0;
        ItemStack firstCost = offer.getCostA();
        ItemStack secondCost = offer.getCostB();
        if (firstCost.is(Items.EMERALD)) {
            emeraldsPaid += firstCost.getCount();
        }
        if (secondCost.is(Items.EMERALD)) {
            emeraldsPaid += secondCost.getCount();
        }
        AchievementEvents.onVillagerTrade(serverPlayer, emeraldsPaid);
        if (merchant instanceof WanderingTrader trader && trader.hasEffect(MobEffects.INVISIBILITY)) {
            AchievementEvents.award(serverPlayer, "farming/secret_shopper", "complete");
        }
    }
    @Inject(method = "onTake(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V", at = @At("TAIL"))
    private void evermore$checkMasterVillager(Player player, ItemStack result, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        if (merchant instanceof Villager villager) {
            AdditionalAchievementEvents.onMasterVillagerTrade(serverPlayer, villager);
        }
    }

}
