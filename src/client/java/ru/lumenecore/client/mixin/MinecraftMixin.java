package ru.lumenecore.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.jetbrains.annotations.Nullable;
import ru.lumenecore.client.screen.EvermoreAchievementsScreen;
import ru.lumenecore.network.InventoryOpenedPayload;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    @Nullable
    public Screen screen;

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void evermore$replaceAdvancementScreen(@Nullable Screen requestedScreen, CallbackInfo ci) {
        if (requestedScreen instanceof AdvancementsScreen) {
            Minecraft client = (Minecraft) (Object) this;
            client.setScreen(new EvermoreAchievementsScreen(this.screen));
            ci.cancel();
        }
    }

    @Inject(method = "setScreen", at = @At("TAIL"))
    private void evermore$onPlayerInventoryOpened(@Nullable Screen requestedScreen, CallbackInfo ci) {
        if (!(requestedScreen instanceof InventoryScreen)) {
            return;
        }

        Minecraft client = (Minecraft) (Object) this;
        if (client.player != null && client.getConnection() != null) {
            ClientPlayNetworking.send(new InventoryOpenedPayload());
        }
    }
}
