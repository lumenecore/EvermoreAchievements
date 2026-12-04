package ru.lumenecore.client.mixin;

import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.client.screen.EvermoreAchievementsScreen;

@Mixin(ClientAdvancements.class)
public abstract class ClientAdvancementsMixin {
    @Inject(method = "update", at = @At("TAIL"))
    private void evermore$onAdvancementsUpdated(ClientboundUpdateAdvancementsPacket packet, CallbackInfo ci) {
        EvermoreAchievementsScreen.markAdvancementsDirty();
    }
}
