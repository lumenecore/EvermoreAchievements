package ru.lumenecore.mixin;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.network.AdvancementSyncServer;

@Mixin(PlayerAdvancements.class)
public abstract class PlayerAdvancementsSyncMixin {
    @Shadow private ServerPlayer player;

    @Inject(method = "award", at = @At("RETURN"))
    private void evermore$onCriterionAwarded(
            AdvancementHolder advancement,
            String criterion,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (cir.getReturnValue()) {
            AdvancementSyncServer.markProgressDirty(player, advancement);
        }
    }

    @Inject(method = "revoke", at = @At("RETURN"))
    private void evermore$onCriterionRevoked(
            AdvancementHolder advancement,
            String criterion,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (cir.getReturnValue()) {
            AdvancementSyncServer.markProgressDirty(player, advancement);
        }
    }
}
