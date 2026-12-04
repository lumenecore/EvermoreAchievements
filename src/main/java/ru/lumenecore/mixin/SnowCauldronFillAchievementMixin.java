package ru.lumenecore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.lumenecore.achievement.AdditionalAchievementEvents;

@Mixin(LayeredCauldronBlock.class)
public abstract class SnowCauldronFillAchievementMixin {
    @Inject(method = "handlePrecipitation(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/biome/Biome$Precipitation;)V",
            at = @At("TAIL"))
    private void evermore$awardWhenSnowCauldronBecomesFull(BlockState oldState, Level level,
                                                           BlockPos pos, Biome.Precipitation precipitation,
                                                           CallbackInfo ci) {
        if (precipitation != Biome.Precipitation.SNOW || !(level instanceof ServerLevel serverLevel)) return;

        BlockState newState = level.getBlockState(pos);
        if (newState.is(Blocks.POWDER_SNOW_CAULDRON)
                && newState.getValue(LayeredCauldronBlock.LEVEL) == LayeredCauldronBlock.MAX_FILL_LEVEL) {
            AdditionalAchievementEvents.onSnowCauldronFilled(serverLevel, pos);
        }
    }
}
