package ru.lumenecore.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(Player.class)
public abstract class ParrotShoulderAchievementMixin {

    
    
    
    @Inject(
            method = "method_7298(Lnet/minecraft/class_2487;)Z",
            at = @At("TAIL"),
            remap = false
    )
    private void evermore$checkBothParrots(CompoundTag addedShoulderEntity,
                                           CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) {
            return;
        }
        Player player = (Player) (Object) this;
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        CompoundTag left = player.getShoulderEntityLeft();
        CompoundTag right = player.getShoulderEntityRight();
        if (isParrot(left) && isParrot(right)) {
            AchievementEvents.award(serverPlayer, "adventures/colorful_epaulettes", "complete");
        }
    }

    @Unique
    private static boolean isParrot(CompoundTag tag) {
        return tag != null && tag.getString("id").orElse("").equals("minecraft:parrot");
    }
}
