package electrodynamics.common.block.connect;

import java.util.HashSet;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import electrodynamics.common.network.type.GasNetwork;
import electrodynamics.common.tile.pipelines.gas.GenericTileGasPipe;
import electrodynamics.common.tile.pipelines.gas.TileGasPipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import voltaic.api.gas.Gas;
import voltaic.api.network.cable.type.IGasPipe;
import voltaic.common.block.connect.AbstractRefreshingConnectBlock;
import voltaic.common.block.connect.EnumConnectType;
import voltaic.common.network.utils.GasUtilities;

public class BlockGasPipe extends AbstractRefreshingConnectBlock<GenericTileGasPipe> {

    public static final HashSet<Block> PIPESET = new HashSet<>();

    public final IGasPipe pipe;

    public BlockGasPipe(IGasPipe pipe, Identifier id) {
	super(pipe.getProperties().sound(pipe.getSoundType()).strength(0.15f).dynamicShape().noOcclusion()
		.setId(ResourceKey.create(Registries.BLOCK, id)), pipe.getRadius());

	this.pipe = pipe;

	PIPESET.add(this);

    }

    /*
     * @Override public boolean isFlammable(BlockState state, BlockGetter world,
     * BlockPos pos, Direction face) { return pipe.insulationMaterial.canCombust; }
     * 
     * @Override public int getFlammability(BlockState state, BlockGetter world,
     * BlockPos pos, Direction face) { if (!pipe.insulationMaterial.canCombust) {
     * return 0; }
     * 
     * return state.hasProperty(ElectrodynamicsBlockStates.WATERLOGGED) &&
     * state.getValue(ElectrodynamicsBlockStates.WATERLOGGED) ? 0 : 150; }
     * 
     * @Override public int getFireSpreadSpeed(BlockState state, BlockGetter world,
     * BlockPos pos, Direction face) { if (!pipe.insulationMaterial.canCombust) {
     * return 0; }
     * 
     * return state.hasProperty(ElectrodynamicsBlockStates.WATERLOGGED) &&
     * state.getValue(ElectrodynamicsBlockStates.WATERLOGGED) ? 0 : 400; }
     * 
     * @Override public void onCaughtFire(BlockState state, Level world, BlockPos
     * pos, Direction face, LivingEntity igniter) { super.onCaughtFire(state, world,
     * pos, face, igniter); Scheduler.schedule(5, () -> world.setBlockAndUpdate(pos,
     * ElectrodynamicsBlocks.BLOCKS_GASPIPE.getValue(SubtypeGasPipe.getPipeForType(
     * pipe.pipeMaterial, InsulationMaterial.NONE)).defaultBlockState())); }
     * 
     */

    @Override
    public void entityInside(BlockState state, Level worldIn, BlockPos pos, Entity entityIn,
	    InsideBlockEffectApplier applier, boolean blockOverlap) {
	if (worldIn.getBlockEntity(pos) instanceof TileGasPipe pipe) {
	    GasNetwork network = pipe.getNetwork();
	    if (worldIn.isClientSide() || network.transmittedThisTick <= 0)
		return;

	    double multipler = 1.0;// pipe.insulationMaterial == InsulationMaterial.NONE ? 1.0 : 1.2;

	    if (network.temperatureOfTransmitted >= Gas.MINIMUM_HEAT_BURN_TEMP * multipler) {

		entityIn.hurt(entityIn.damageSources().inFire(), 1.0F);

	    } else if (network.temperatureOfTransmitted > 0
		    && network.temperatureOfTransmitted <= Gas.MINIMUM_FREEZE_TEMP / multipler) {

		entityIn.hurt(entityIn.damageSources().freeze(), 1.0F);

	    }

	}
    }

    @Override
    public EnumConnectType getConnection(BlockState otherState, @Nullable BlockEntity otherTile,
	    GenericTileGasPipe thisConductor, Direction dir) {
	EnumConnectType connection = EnumConnectType.NONE;
	if (otherTile instanceof GenericTileGasPipe) {
	    connection = EnumConnectType.WIRE;
	} else if (GasUtilities.isGasReciever(otherTile, dir.getOpposite())) {
	    connection = EnumConnectType.INVENTORY;
	}
	return connection;
    }

    @Override
    public @Nullable GenericTileGasPipe getCableIfValid(BlockEntity tile) {
	if (tile instanceof GenericTileGasPipe pipe)
	    return pipe;
	return null;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
	return new TileGasPipe(pos, state);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
	throw new UnsupportedOperationException("Need to implement CODEC");
    }

}
