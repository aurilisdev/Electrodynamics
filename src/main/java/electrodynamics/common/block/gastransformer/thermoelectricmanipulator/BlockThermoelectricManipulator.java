package electrodynamics.common.block.gastransformer.thermoelectricmanipulator;

import javax.annotation.Nullable;

import electrodynamics.common.block.states.ElectrodynamicsBlockStates;
import electrodynamics.common.tile.pipelines.gas.gastransformer.thermoelectricmanipulator.TileBasicThermoelectricManipulator;
import electrodynamics.registers.ElectrodynamicsBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import voltaic.common.block.states.VoltaicBlockStates;
import voltaic.common.block.voxelshapes.VoxelShapeProvider;
import voltaic.prefab.block.GenericMachineBlock;

public class BlockThermoelectricManipulator extends GenericMachineBlock {
    public BlockThermoelectricManipulator(ResourceLocation id) {
	super(TileBasicThermoelectricManipulator::new, VoxelShapeProvider.DEFAULT, id);
	registerDefaultState(stateDefinition.any().setValue(VoltaicBlockStates.LIT, false)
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
    public void onNeighborChange(BlockState state, LevelReader level, BlockPos pos, BlockPos neighbor) {
	super.onNeighborChange(state, level, pos, neighbor);
	if (level instanceof Level world) {
	    world.setBlockAndUpdate(pos, getStatusFromTop(world, pos, state));
	}
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
	if (state.hasProperty(VoltaicBlockStates.LIT) && state.getValue(VoltaicBlockStates.LIT))
	    return 15;
	return super.getLightEmission(state, level, pos);
    }
}
