package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AdditionalAchievementEvents;


@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityAchievementMixin {
    @Unique
    private static final ThreadLocal<ItemStack> EVERMORE$INPUT_BEFORE_TICK = new ThreadLocal<>();

    @Inject(method = "serverTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)V",
            at = @At("HEAD"))
    private static void evermore$captureInput(ServerLevel level, BlockPos pos, BlockState state,
                                              AbstractFurnaceBlockEntity furnace, CallbackInfo ci) {
        EVERMORE$INPUT_BEFORE_TICK.set(furnace.getItem(0).copy());
    }

    @Inject(method = "serverTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)V",
            at = @At("TAIL"))
    private static void evermore$recordConsumedInput(ServerLevel level, BlockPos pos, BlockState state,
                                                     AbstractFurnaceBlockEntity furnace, CallbackInfo ci) {
        ItemStack inputBefore = EVERMORE$INPUT_BEFORE_TICK.get();
        EVERMORE$INPUT_BEFORE_TICK.remove();
        if (inputBefore != null && !inputBefore.isEmpty()) {
            AdditionalAchievementEvents.onFurnaceInputConsumed(furnace, inputBefore);
        }
    }
}
