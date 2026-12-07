package electrodynamics.common.block.gastransformer;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import electrodynamics.common.block.gastransformer.util.BlockGenericAdvancedGasTransformer;
import electrodynamics.common.tile.pipelines.gas.gastransformer.compressor.GenericTileAdvancedCompressor;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import voltaic.common.block.states.VoltaicBlockStates;

public class BlockAdvancedCompressor extends BlockGenericAdvancedGasTransformer {

    public BlockAdvancedCompressor(boolean isDecompressor, ResourceLocation id) {
	super(isDecompressor ? GenericTileAdvancedCompressor.TileAdvancedDecompressor::new
		: GenericTileAdvancedCompressor.TileAdvancedCompressor::new, id);
	registerDefaultState(stateDefinition.any().setValue(VoltaicBlockStates.LIT, false));
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
	if (state.hasProperty(VoltaicBlockStates.LIT) && state.getValue(VoltaicBlockStates.LIT))
	    return 15;
	return super.getLightEmission(state, level, pos);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
	BlockState state = super.getStateForPlacement(context);
	if (state == null)
	    return null;

	return state.setValue(VoltaicBlockStates.LIT, false);
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
	super.createBlockStateDefinition(builder);
	builder.add(VoltaicBlockStates.LIT);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
	throw new UnsupportedOperationException("Need to implement CODEC");
    }

}
