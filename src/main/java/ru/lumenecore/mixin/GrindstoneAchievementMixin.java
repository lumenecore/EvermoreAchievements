package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AdditionalAchievementEvents;


@Mixin(AbstractContainerMenu.class)
public abstract class GrindstoneAchievementMixin {
    @Unique private ItemStack evermore$inputBeforeFirst = ItemStack.EMPTY;
    @Unique private ItemStack evermore$inputBeforeSecond = ItemStack.EMPTY;
    @Unique private ServerPlayer evermore$pendingPlayer;

    @Inject(method = "clicked(IILnet/minecraft/world/inventory/ClickType;Lnet/minecraft/world/entity/player/Player;)V", at = @At("HEAD"))
    private void evermore$beforeGrindstoneTake(int slotId, int button, ClickType clickType, Player player, CallbackInfo ci) {
        evermore$pendingPlayer = null;
        evermore$inputBeforeFirst = ItemStack.EMPTY;
        evermore$inputBeforeSecond = ItemStack.EMPTY;

        if (!((Object) this instanceof GrindstoneMenu menu)
                || !(player instanceof ServerPlayer serverPlayer)
                || slotId != GrindstoneMenu.RESULT_SLOT
                || !menu.getSlot(GrindstoneMenu.RESULT_SLOT).hasItem()) {
            return;
        }

        ItemStack first = menu.getSlot(GrindstoneMenu.INPUT_SLOT).getItem();
        ItemStack second = menu.getSlot(GrindstoneMenu.ADDITIONAL_SLOT).getItem();
        boolean hasEnchantments = EnchantmentHelper.hasAnyEnchantments(first)
                || EnchantmentHelper.hasAnyEnchantments(second);
        if (!hasEnchantments) return;

        evermore$inputBeforeFirst = first.copy();
        evermore$inputBeforeSecond = second.copy();
        evermore$pendingPlayer = serverPlayer;
    }

    @Inject(method = "clicked(IILnet/minecraft/world/inventory/ClickType;Lnet/minecraft/world/entity/player/Player;)V", at = @At("TAIL"))
    private void evermore$afterGrindstoneTake(int slotId, int button, ClickType clickType, Player player, CallbackInfo ci) {
        ServerPlayer pendingPlayer = evermore$pendingPlayer;
        evermore$pendingPlayer = null;
        if (pendingPlayer == null || !((Object) this instanceof GrindstoneMenu menu)) return;

        ItemStack firstAfter = menu.getSlot(GrindstoneMenu.INPUT_SLOT).getItem();
        ItemStack secondAfter = menu.getSlot(GrindstoneMenu.ADDITIONAL_SLOT).getItem();
        boolean inputsChanged = !ItemStack.matches(evermore$inputBeforeFirst, firstAfter)
                || !ItemStack.matches(evermore$inputBeforeSecond, secondAfter);

        evermore$inputBeforeFirst = ItemStack.EMPTY;
        evermore$inputBeforeSecond = ItemStack.EMPTY;

        if (inputsChanged) AdditionalAchievementEvents.onDisenchant(pendingPlayer);
    }
}
