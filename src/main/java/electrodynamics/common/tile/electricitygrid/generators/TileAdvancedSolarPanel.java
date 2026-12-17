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

	// MC 1.21.9 removed Level#getTimeOfDay(float) and MC 26.1 removed Level#getDayTime();
	// levelData.getGameTime() % 24000 is the same day time the old call returned.
	double mod = 1.0f - Mth.clamp(1.0F
		- (Mth.cos(((level.getLevelData().getGameTime() % 24000L) / 24000.0F) * ((float) Math.PI * 2f)) * 2.0f + 0.2f),
		0.0f, 1.0f);
	double temp = level.getBiomeManager().getBiome(getBlockPos()).value().getBaseTemperature();
	double lerped = Mth.lerp((temp + 1) / 3.0, 1.5, 3) / 3.0;
	return TransferPack.ampsVoltage(
		getMultiplier() * ElectrodynamicsConfig.INSTANCE.ADVANCEDSOLARPANEL_AMPERAGE.get() * lerped * mod
			* (level.isRaining() || level.isThundering() ? 0.8f : 1),
		this.<ComponentElectrodynamic>requireComponent(IComponentType.Electrodynamic).getVoltage());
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
