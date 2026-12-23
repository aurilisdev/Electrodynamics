package electrodynamics.common.tile.electricitygrid.generators;

import electrodynamics.common.block.subtype.SubtypeMachine;
import electrodynamics.common.inventory.container.tile.ContainerSolarPanel;
import electrodynamics.common.settings.ElectrodynamicsConfig;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import voltaic.api.multiblock.subnodebased.TileMultiSubnode;
import voltaic.api.multiblock.subnodebased.parent.IMultiblockParentBlock;
import voltaic.api.multiblock.subnodebased.parent.IMultiblockParentTile;
import voltaic.common.item.subtype.SubtypeItemUpgrade;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.utilities.object.TargetValue;
import voltaic.prefab.utilities.object.TransferPack;
import voltaic.registers.VoltaicCapabilities;

public class TileAdvancedSolarPanel extends TileSolarPanel implements IMultiblockParentTile {

    public final TargetValue currentRotation = new TargetValue();

    public TileAdvancedSolarPanel(BlockPos worldPosition, BlockState blockState) {
	super(ElectrodynamicsTiles.TILE_ADVANCEDSOLARPANEL.get(), worldPosition, blockState, 2.25,
		SubtypeItemUpgrade.improvedsolarcell);
	this.<ComponentElectrodynamic>requireComponent(IComponentType.Electrodynamic)
		.voltage(VoltaicCapabilities.DEFAULT_VOLTAGE * 2);
	forceComponent(new ComponentContainerProvider(SubtypeMachine.advancedsolarpanel.tag(), this)
		.createMenu((id, player) -> new ContainerSolarPanel(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));
    }

    @Override
    public TransferPack getProduced() {
	Level level = this.level;
	if (level == null)
	    return TransferPack.EMPTY;

	double mod = getSunlightFactor();
	double temp = level.getBiome(getBlockPos()).value().getBaseTemperature();
	double lerped = Mth.lerp((temp + 1) / 3.0, 1.5, 3) / 3.0;
	return TransferPack.ampsVoltage(
		getMultiplier() * ElectrodynamicsConfig.INSTANCE.ADVANCEDSOLARPANEL_AMPERAGE.get() * lerped * mod
			* (level.isRaining() || level.isThundering() ? 0.8f : 1),
		this.<ComponentElectrodynamic>requireComponent(IComponentType.Electrodynamic).getVoltage());
    }

    @Override
    protected BlockPos getSkyCheckPos() {
	// The 3x3 panel head sits one block above the parent, so check two blocks up to
	// clear our own subnodes.
	return worldPosition.above(2);
    }

    @Override
    public IMultiblockParentBlock.SubnodeWrapper getSubNodes() {
	return SubtypeMachine.Subnodes.ADVANCEDSOLARPANEL;
    }

    @Override
    public void onSubnodeDestroyed(Level level, TileMultiSubnode subnode) {
	level.destroyBlock(worldPosition, true);
    }

    @Override
    public InteractionResult onSubnodeUseWithoutItem(Level level, Player player, BlockHitResult hit,
	    TileMultiSubnode subnode) {
	return useWithoutItem(level, player, hit);
    }

    @Override
    public InteractionResult onSubnodeUseWithItem(Level level, ItemStack used, Player player, InteractionHand hand,
	    BlockHitResult hit, TileMultiSubnode subnode) {
	return useWithItem(level, used, player, hand, hit);
    }

    @Override
    public int getSubdnodeComparatorSignal(Level level, TileMultiSubnode subnode) {
	return getComparatorSignal(level);
    }

    @Override
    public Direction getFacingDirection() {
	return getFacing();
    }

}
