package electrodynamics.compatibility.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import electrodynamics.common.world.OreGeneration;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.LakeFeature;
import net.minecraft.world.level.levelgen.feature.LakeFeature.Configuration;

@Mixin(LakeFeature.class)
public class MixinLakeFeature {

    // MC 26.1: LakeFeature#place was rewritten, so the previous local-capture list no
    // longer matches. The capture list below was read from the actual LocalVariableTable
    // of the mojmap client jar at the first WorldGenLevel#setBlock call site (bytecode
    // offset 808): slots origin/level/random/config/grid/spots/fluid/xx/zz/yy/placePos/
    // placeAir. The old code checked the world fluid at an offset cell; the lake fill
    // state captured here is equivalent for lava lakes and keeps the sulfur-around-lakes
    // behaviour (in-game verification pending).
    @Inject(method = "place(Lnet/minecraft/world/level/levelgen/feature/FeaturePlaceContext;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/WorldGenLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z", ordinal = 0), locals = LocalCapture.CAPTURE_FAILHARD)
    private static void spawnSulfurInlakes(FeaturePlaceContext<Configuration> context, CallbackInfoReturnable<Boolean> cir,
	    BlockPos origin, WorldGenLevel level, RandomSource random, Configuration config, boolean[] grid, int spots,
	    BlockState fluid, int xx, int zz, int yy, BlockPos placePos, boolean placeAir) {
	if (fluid.getFluidState().is(FluidTags.LAVA)) {
	    OreGeneration.generateSulfurAround(random, placePos, level);
	}
    }
}