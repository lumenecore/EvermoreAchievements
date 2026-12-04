package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

import java.util.List;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class SignedBookAchievementMixin {
    @Shadow public ServerPlayer player;

    @Inject(
            method = "signBook(Lnet/minecraft/server/network/FilteredText;Ljava/util/List;I)V",
            at = @At("TAIL")
    )
    private void evermore$afterBookSigning(FilteredText title, List<FilteredText> pages,
                                           int slot, CallbackInfo ci) {
        
        AchievementEvents.award(player, "adventures/born_masterpiece", "complete");
    }
}
