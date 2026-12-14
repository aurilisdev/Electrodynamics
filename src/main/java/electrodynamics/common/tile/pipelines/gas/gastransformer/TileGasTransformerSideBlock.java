package electrodynamics.common.tile.pipelines.gas.gastransformer;

import java.util.Optional;

import javax.annotation.Nullable;

import electrodynamics.common.settings.ElectrodynamicsConfig;
import electrodynamics.prefab.utilities.ElectroNbtUtils;
import electrodynamics.registers.ElectrodynamicsBlocks;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import voltaic.api.gas.IGasHandler;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.CapabilityInputType;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.utils.IComponentFluidHandler;
import voltaic.prefab.utilities.BlockEntityUtils;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.ResourceHandler;

public class TileGasTransformerSideBlock extends GenericTile implements IAddonTankManager {

    private BlockPos ownerPos = BlockEntityUtils.OUT_OF_REACH;
    private boolean isLeft = false;

    public TileGasTransformerSideBlock(BlockPos worldPos, BlockState blockState) {
	super(ElectrodynamicsTiles.TILE_COMPRESSOR_SIDE.get(), worldPos, blockState);
    }

    public void setOwnerPos(BlockPos ownerPos) {
	this.ownerPos = ownerPos;
    }

    public void setIsLeft() {
	isLeft = true;
    }

    public boolean isLeft() {
	return isLeft;
    }

    @Override
    public void onPlace(Level level, BlockState oldState, boolean isMoving) {
	super.onPlace(level, oldState, isMoving);
	if (level.isClientSide())
	    return;

	updateTankCount(level);
    }

    @Override
    public void updateTankCount(Level level) {
	BlockPos abovePos = getBlockPos().above();
	BlockState aboveState = level.getBlockState(abovePos);
	BlockEntity aboveTile;
	int tankCount = 0;
	for (int i = 0; i < ElectrodynamicsConfig.INSTANCE.GAS_TRANSFORMER_ADDON_TANK_LIMIT.get(); i++) {
	    if (!aboveState.is(ElectrodynamicsBlocks.BLOCK_COMPRESSOR_ADDONTANK)) {
		break;
	    }
	    aboveTile = level.getBlockEntity(abovePos);
	    if (aboveTile == null || !(aboveTile instanceof TileGasTransformerAddonTank tank)) {
		break;
	    }
	    abovePos = abovePos.above();
	    aboveState = level.getBlockState(abovePos);
	    tank.setOwnerPos(getBlockPos());
	    tankCount++;
	}
	BlockEntity owner = level.getBlockEntity(ownerPos);
	if (owner != null && owner instanceof IMultiblockGasTransformer compressor) {
	    compressor.updateAddonTanks(tankCount, isLeft);
	}
    }

    @Override
    public void onBlockDestroyed(Level level) {
	if (level.isClientSide())
	    return;
	if (level.getBlockEntity(ownerPos) instanceof IMultiblockGasTransformer compressor) {
	    level.destroyBlock(ownerPos, !compressor.hasBeenDestroyed());
	}
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
	super.saveAdditional(output);
	CompoundTag compound = new CompoundTag();
	compound.put("owner", ElectroNbtUtils.writeBlockPos(ownerPos));
	compound.putBoolean("isleft", isLeft);
	output.store(compound);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
	super.loadAdditional(input);
	CompoundTag compound = new CompoundTag();
	for (String key : input.keySet()) {
	    input.read(key, ExtraCodecs.NBT).ifPresent(nbt -> compound.put(key, nbt));
	}
	Optional<BlockPos> optional = ElectroNbtUtils.readBlockPos(compound, "owner");
	ownerPos = optional.isPresent() ? optional.get() : BlockEntityUtils.OUT_OF_REACH;
	isLeft = compound.getBooleanOr("isleft", false);
    }

    @Override
    @Nullable
    public ResourceHandler<FluidResource> getFluidHandlerCapability(@Nullable Direction side) {
	Level level = this.level;
	if (level == null || ownerPos.equals(BlockEntityUtils.OUT_OF_REACH))
	    return null;

	if (level.getBlockEntity(ownerPos) instanceof GenericTileGasTransformer compressor
		&& compressor.hasComponent(IComponentType.FluidHandler)) {

	    if (isLeft)
		return compressor.<IComponentFluidHandler>requireComponent(IComponentType.FluidHandler)
			.getCapability(side, CapabilityInputType.INPUT);
	    return compressor.<IComponentFluidHandler>requireComponent(IComponentType.FluidHandler).getCapability(side,
		    CapabilityInputType.OUTPUT);

	}
	return null;
    }

    @Override
    public @Nullable IGasHandler getGasHandlerCapability(@Nullable Direction side) {
	Level level = this.level;
	if (level == null || ownerPos.equals(BlockEntityUtils.OUT_OF_REACH))
	    return null;

	if (level.getBlockEntity(ownerPos) instanceof GenericTileGasTransformer compressor)
	    return compressor.getGasHandlerCapability(side);

	return null;
    }

    @Override
    public InteractionResult useWithItem(Level level, ItemStack used, Player player, InteractionHand hand,
	    BlockHitResult hit) {
	if (level.getBlockEntity(ownerPos) instanceof GenericTileGasTransformer compressor)
	    return compressor.useWithItem(level, used, player, hand, hit);
	// TRY_WITH_EMPTY_HAND so the click falls through to useWithoutItem (1.21.4
	// fall-through semantics)
	return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    public InteractionResult useWithoutItem(Level level, Player player, BlockHitResult hit) {
	if (level.getBlockEntity(ownerPos) instanceof GenericTileGasTransformer compressor)
	    return compressor.useWithoutItem(level, player, hit);
	return InteractionResult.FAIL;
    }

}
