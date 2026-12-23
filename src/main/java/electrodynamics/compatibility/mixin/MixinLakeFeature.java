package electrodynamics.compatibility.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import electrodynamics.common.world.OreGeneration;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.LakeFeature;

@Mixin(LakeFeature.class)
public class MixinLakeFeature {

    // MC 26.3: LakeFeature is a record whose place(level, gen, random, origin)
    // fills a
    // 16x8x16 box starting at origin.offset(-8, -4, -8); fluid goes into the yy < 4
    // layer,
    // yy >= 4 becomes CAVE_AIR. A bare @Inject cannot capture the fill loop's
    // locals (that
    // was the InvalidInjectionException), and reading a filled cell back at TAIL no
    // longer
    // sees the stone underneath, which generateSulfurAround requires as its anchor.
    // So this
    // runs once after a successful placement and scans the fluid layer for lava
    // cells whose
    // block below is still ore-replaceable stone/deepslate, spawning sulfur around
    // those
    // floor cells instead. Behaviour note: pre-26.3 the check fired per fill cell
    // BEFORE the
    // fluid overwrote it; the net effect (sulfur veins around lava lakes) is
    // preserved, only
    // shifted one block down to the stone under the lake floor. In-game
    // verification pending.
    @SuppressWarnings("static-method")
    @Inject(method = "place(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Z", at = @At("TAIL"))
    private void spawnSulfurInlakes(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random,
	    BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
	if (!cir.getReturnValueZ()) {
	    return;
	}

	BlockPos base = pos.offset(-8, -4, -8);
	for (int xx = 0; xx < 16; xx++) {
	    for (int zz = 0; zz < 16; zz++) {
		for (int yy = 0; yy < 4; yy++) {
		    BlockPos cell = base.offset(xx, yy, zz);
		    if (!level.getBlockState(cell).getFluidState().is(FluidTags.LAVA)) {
			continue;
		    }

		    BlockPos below = cell.below();
		    BlockState belowState = level.getBlockState(below);
		    if (belowState.is(BlockTags.STONE_ORE_REPLACEABLES)
			    || belowState.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES)) {
			OreGeneration.generateSulfurAround(random, below, level);
		    }
		}
	    }
	}
    }
}
