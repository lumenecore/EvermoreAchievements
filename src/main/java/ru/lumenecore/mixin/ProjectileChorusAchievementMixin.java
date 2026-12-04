
package ru.lumenecore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AchievementEvents;

@Mixin(AbstractArrow.class)
public abstract class ProjectileChorusAchievementMixin {

    @Inject(
            method = "onHitBlock(Lnet/minecraft/world/phys/BlockHitResult;)V",
            at = @At("HEAD")
    )
    private void evermore$afterArrowHitsChorus(
            BlockHitResult hit,
            CallbackInfo ci
    ) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;

        if (!(arrow.getOwner() instanceof ServerPlayer player)) return;

        if (!arrow.level().getBlockState(hit.getBlockPos())
                .is(Blocks.CHORUS_FLOWER)) return;

        AchievementEvents.award(
                player,
                "adventures/bullseye_chorus",
                "complete"
        );
    }
}
