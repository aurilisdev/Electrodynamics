package electrodynamics.common.block.gastransformer.thermoelectricmanipulator;

import org.jspecify.annotations.Nullable;

import electrodynamics.common.block.states.ElectrodynamicsBlockStates;
import electrodynamics.common.tile.pipelines.gas.gastransformer.thermoelectricmanipulator.TileBasicThermoelectricManipulator;
import electrodynamics.registers.ElectrodynamicsBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.redstone.Orientation;
import voltaic.common.block.states.VoltaicBlockStates;
import voltaic.common.block.voxelshapes.VoxelShapeProvider;
import voltaic.prefab.block.GenericMachineBlock;

public class BlockThermoelectricManipulator extends GenericMachineBlock {
    public BlockThermoelectricManipulator(Identifier id) {
	super(TileBasicThermoelectricManipulator::new, VoxelShapeProvider.DEFAULT, id);
	registerDefaultState(defaultBlockState().setValue(VoltaicBlockStates.LIT, false)
		.setValue(ElectrodynamicsBlockStates.MANIPULATOR_HEATING_STATUS,
			ElectrodynamicsBlockStates.ManipulatorHeatingStatus.OFF)
		.setValue(ElectrodynamicsBlockStates.COMPRESSORSIDE_HAS_TOPTANK, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
	super.createBlockStateDefinition(builder);
	builder.add(VoltaicBlockStates.LIT);
	builder.add(ElectrodynamicsBlockStates.MANIPULATOR_HEATING_STATUS);
	builder.add(ElectrodynamicsBlockStates.COMPRESSORSIDE_HAS_TOPTANK);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
	BlockState state = super.getStateForPlacement(context);
	if (state == null)
	    return null;

	return getStatusFromTop(context.getLevel(), context.getClickedPos(),
		state.setValue(VoltaicBlockStates.LIT, false).setValue(
			ElectrodynamicsBlockStates.MANIPULATOR_HEATING_STATUS,
			ElectrodynamicsBlockStates.ManipulatorHeatingStatus.OFF));
    }

    public BlockState getStatusFromTop(Level world, BlockPos pos, BlockState baseState) {
	if (!baseState.hasProperty(ElectrodynamicsBlockStates.COMPRESSORSIDE_HAS_TOPTANK))
	    return baseState;
	if (world.getBlockState(pos.above()).is(ElectrodynamicsBlocks.BLOCK_COMPRESSOR_ADDONTANK))
	    return baseState.setValue(ElectrodynamicsBlockStates.COMPRESSORSIDE_HAS_TOPTANK, true);
	return baseState.setValue(ElectrodynamicsBlockStates.COMPRESSORSIDE_HAS_TOPTANK, false);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
	    @Nullable Orientation orientation, boolean movedByPiston) {
	super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
	level.setBlockAndUpdate(pos, getStatusFromTop(level, pos, state));
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
	if (state.hasProperty(VoltaicBlockStates.LIT) && state.getValue(VoltaicBlockStates.LIT))
	    return 15;
	return super.getLightEmission(state, level, pos);
    }
}
