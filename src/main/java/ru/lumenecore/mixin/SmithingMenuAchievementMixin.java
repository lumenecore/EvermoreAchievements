package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;


@Mixin(AbstractContainerMenu.class)
public abstract class SmithingMenuAchievementMixin {
    @Unique private ItemStack evermore$trimTemplateBefore = ItemStack.EMPTY;
    @Unique private ItemStack evermore$trimMaterialBefore = ItemStack.EMPTY;
    @Unique private ServerPlayer evermore$trimTakingPlayer;

    @Inject(method = "clicked(IILnet/minecraft/world/inventory/ClickType;Lnet/minecraft/world/entity/player/Player;)V",
            at = @At("HEAD"))
    private void evermore$beforeSmithingTrimTake(
            int slotId, int button, ClickType clickType, Player player, CallbackInfo ci
    ) {
        evermore$trimTakingPlayer = null;
        evermore$trimTemplateBefore = ItemStack.EMPTY;
        evermore$trimMaterialBefore = ItemStack.EMPTY;

        if (!((Object) this instanceof SmithingMenu menu)
                || !(player instanceof ServerPlayer serverPlayer)
                || slotId != SmithingMenu.RESULT_SLOT
                || !menu.getSlot(SmithingMenu.RESULT_SLOT).hasItem()) {
            return;
        }

        ItemStack template = menu.getSlot(SmithingMenu.TEMPLATE_SLOT).getItem();
        ItemStack material = menu.getSlot(SmithingMenu.ADDITIONAL_SLOT).getItem();
        if (template.isEmpty() || material.isEmpty()) return;

        evermore$trimTemplateBefore = template.copy();
        evermore$trimMaterialBefore = material.copy();
        evermore$trimTakingPlayer = serverPlayer;
    }

    @Inject(method = "clicked(IILnet/minecraft/world/inventory/ClickType;Lnet/minecraft/world/entity/player/Player;)V",
            at = @At("TAIL"))
    private void evermore$afterSmithingTrimTake(
            int slotId, int button, ClickType clickType, Player player, CallbackInfo ci
    ) {
        ServerPlayer takingPlayer = evermore$trimTakingPlayer;
        ItemStack templateBefore = evermore$trimTemplateBefore;
        ItemStack materialBefore = evermore$trimMaterialBefore;
        evermore$trimTakingPlayer = null;
        evermore$trimTemplateBefore = ItemStack.EMPTY;
        evermore$trimMaterialBefore = ItemStack.EMPTY;

        if (takingPlayer == null || !((Object) this instanceof SmithingMenu menu)) return;

        ItemStack templateAfter = menu.getSlot(SmithingMenu.TEMPLATE_SLOT).getItem();
        ItemStack materialAfter = menu.getSlot(SmithingMenu.ADDITIONAL_SLOT).getItem();
        boolean inputsConsumed = !ItemStack.matches(templateBefore, templateAfter)
                || !ItemStack.matches(materialBefore, materialAfter);
        if (inputsConsumed) {
            AchievementEvents.onSmithingTrimApplied(takingPlayer, templateBefore, materialBefore);
        }
    }
}
