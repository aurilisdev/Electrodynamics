package electrodynamics.common.tile.electricitygrid;

import electrodynamics.common.settings.ElectrodynamicsConfig;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import voltaic.Voltaic;
import voltaic.api.electricity.ICapabilityElectrodynamic;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.BlockEntityUtils;
import voltaic.prefab.utilities.object.TransferPack;
import voltaic.registers.VoltaicCapabilities;

public class TileCircuitBreaker extends GenericTile {

    public static final int TRIP_CURVE = 20;

    private boolean recievedRedstoneSignal = false;
    private boolean tripped = false;

    private int tripCurveTimer = 0;

    private boolean isLocked = false;

    public static final BlockEntityUtils.MachineDirection OUTPUT = BlockEntityUtils.MachineDirection.FRONT;
    public static final BlockEntityUtils.MachineDirection INPUT = BlockEntityUtils.MachineDirection.BACK;

    public TileCircuitBreaker(BlockPos worldPosition, BlockState blockState) {
	super(ElectrodynamicsTiles.TILE_CIRCUITBREAKER.get(), worldPosition, blockState);
	addComponent(new ComponentElectrodynamic(this, true, true).receivePower(this::receivePower)
		.getConnectedLoad(this::getConnectedLoad).setOutputDirections(OUTPUT).setInputDirections(INPUT)
		//
		.voltage(-1).getAmpacity(this::getAmpacity).getMinimumVoltage(this::getMinimumVoltage));
	addComponent(new ComponentTickable(this).tickServer(this::tickServer));
    }

    public void tickServer(Level level, ComponentTickable tickable) {
	if (tripCurveTimer > 0) {
	    tripCurveTimer--;
	    return;
	}
	if (tripped) {
	    level.playSound(null, getBlockPos(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS);
	}
	tripped = false;
    }

    // will not transfer power if is recieving redstone signal, voltage exceeds
    // recieving end voltage, or if current exceeds
    // recieving
    // end current if recieving end is wire
    public TransferPack receivePower(TransferPack transfer, boolean debug) {
	Level level = this.level;
	if (level == null || recievedRedstoneSignal || isLocked || tripped)
	    return TransferPack.EMPTY;

	Direction output = BlockEntityUtils.getRelativeSide(getFacing(), OUTPUT.mappedDir);

	BlockEntity tile = level.getBlockEntity(worldPosition.relative(output));

	if (tile == null)
	    return TransferPack.EMPTY;

	isLocked = true;

	ICapabilityElectrodynamic electro = level.getCapability(VoltaicCapabilities.CAPABILITY_ELECTRODYNAMIC_BLOCK,
		tile.getBlockPos(), tile.getBlockState(), tile, output.getOpposite());

	if (electro == null) {
	    isLocked = false;

	    return TransferPack.EMPTY;
	}

	if (electro.getMinimumVoltage() > -1 && electro.getMinimumVoltage() < transfer.getVoltage()) {
	    tripped = true;
	    tripCurveTimer = TRIP_CURVE;
	    level.playSound(null, getBlockPos(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS);

	    isLocked = false;

	    return transfer;
	}

	if (electro.getAmpacity() > 0 && electro.getAmpacity() < transfer.getAmpsInTicks()) {
	    Voltaic.LOGGER.info("tripped");
	    tripped = true;
	    tripCurveTimer = TRIP_CURVE;
	    level.playSound(null, getBlockPos(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS);

	    isLocked = false;

	    return transfer;

	}

	if (debug) {

	    TransferPack accepted = electro.receivePower(TransferPack.joulesVoltage(
		    transfer.getJoules() * ElectrodynamicsConfig.INSTANCE.CIRCUITBREAKER_EFFICIENCY.get(),
		    transfer.getVoltage()), debug);

	    isLocked = false;

	    if (accepted.getJoules() > 0)
		return TransferPack.joulesVoltage(
			accepted.getJoules() / ElectrodynamicsConfig.INSTANCE.CIRCUITBREAKER_EFFICIENCY.get(),
			accepted.getVoltage());
	    return TransferPack.EMPTY;

	}

	TransferPack accepted = electro.receivePower(TransferPack.joulesVoltage(
		transfer.getJoules() * ElectrodynamicsConfig.INSTANCE.CIRCUITBREAKER_EFFICIENCY.get(),
		transfer.getVoltage()), debug);

	isLocked = false;

	return TransferPack.joulesVoltage(
		accepted.getJoules() / ElectrodynamicsConfig.INSTANCE.CIRCUITBREAKER_EFFICIENCY.get(),
		accepted.getVoltage());
    }

    public TransferPack getConnectedLoad(ICapabilityElectrodynamic.LoadProfile lastEnergy, Direction dir) {
	Level level = this.level;
	if (level == null || recievedRedstoneSignal || isLocked || tripped)
	    return TransferPack.EMPTY;

	Direction output = BlockEntityUtils.getRelativeSide(getFacing(), OUTPUT.mappedDir);

	if (dir != output.getOpposite())
	    return TransferPack.EMPTY;

	BlockEntity tile = level.getBlockEntity(worldPosition.relative(output));

	if (tile == null)
	    return TransferPack.EMPTY;

	isLocked = true;

	ICapabilityElectrodynamic electro = level.getCapability(VoltaicCapabilities.CAPABILITY_ELECTRODYNAMIC_BLOCK,
		tile.getBlockPos(), tile.getBlockState(), tile, output.getOpposite());

	if (electro == null) {
	    isLocked = false;
	    return TransferPack.EMPTY;
	}

	if (electro.getMinimumVoltage() > -1 && (electro.getMinimumVoltage() < lastEnergy.lastUsage().getVoltage()
		|| electro.getMinimumVoltage() < lastEnergy.maximumAvailable().getVoltage())) {
	    tripped = true;
	    tripCurveTimer = TRIP_CURVE;
	    level.playSound(null, getBlockPos(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS);

	    isLocked = false;

	    return TransferPack.EMPTY;
	}

	if (electro.getAmpacity() > 0 && electro.getAmpacity() <= lastEnergy.lastUsage().getAmpsInTicks()) {

	    tripped = true;
	    tripCurveTimer = TRIP_CURVE;
	    level.playSound(null, getBlockPos(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS);

	    isLocked = false;

	    return TransferPack.EMPTY;

	}

	ICapabilityElectrodynamic.LoadProfile transformed = new ICapabilityElectrodynamic.LoadProfile(
		TransferPack.joulesVoltage(
			lastEnergy.lastUsage().getJoules()
				* ElectrodynamicsConfig.INSTANCE.CIRCUITBREAKER_EFFICIENCY.get(),
			lastEnergy.lastUsage().getVoltage()),
		TransferPack.joulesVoltage(
			lastEnergy.maximumAvailable().getJoules()
				* ElectrodynamicsConfig.INSTANCE.CIRCUITBREAKER_EFFICIENCY.get(),
			lastEnergy.maximumAvailable().getVoltage()));

	isLocked = true;

	TransferPack returner = electro.getConnectedLoad(transformed, dir);

	isLocked = false;

	return TransferPack.joulesVoltage(
		returner.getJoules() / ElectrodynamicsConfig.INSTANCE.CIRCUITBREAKER_EFFICIENCY.get(),
		returner.getVoltage());
    }

    public double getMinimumVoltage() {
	Level level = this.level;
	if (level == null)
	    return 0;

	Direction facing = getFacing();
	if (isLocked)
	    return 0;
	BlockEntity output = level.getBlockEntity(worldPosition.relative(facing));
	if (output == null)
	    return -1;
	isLocked = true;

	ICapabilityElectrodynamic electro = level.getCapability(VoltaicCapabilities.CAPABILITY_ELECTRODYNAMIC_BLOCK,
		output.getBlockPos(), output.getBlockState(), output, facing.getOpposite());

	if (electro == null) {
	    isLocked = false;
	    return -1;
	}

	double minimumVoltage = electro.getMinimumVoltage();

	isLocked = false;
	return minimumVoltage;
    }

    public double getAmpacity() {
	Direction facing = getFacing();
	if (isLocked)
	    return 0;

	Level level = this.level;
	if (level == null)
	    return 0;

	BlockEntity output = level.getBlockEntity(worldPosition.relative(facing));
	if (output == null)
	    return -1;
	isLocked = true;

	ICapabilityElectrodynamic electro = level.getCapability(VoltaicCapabilities.CAPABILITY_ELECTRODYNAMIC_BLOCK,
		output.getBlockPos(), output.getBlockState(), output, facing.getOpposite());

	if (electro == null) {
	    isLocked = false;
	    return -1;
	}
	double ampacity = electro.getAmpacity();
	isLocked = false;
	return ampacity;
    }

    @Override
    public void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
	super.saveAdditional(compound, registries);
	compound.putBoolean("hasredstonesignal", recievedRedstoneSignal);
	compound.putBoolean("tripped", tripped);
	compound.putInt("timer", tripCurveTimer);
    }

    @Override
    protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
	super.loadAdditional(compound, registries);
	recievedRedstoneSignal = compound.getBooleanOr("hasredstonesignal", false);
	tripped = compound.getBooleanOr("tripped", false);
	tripCurveTimer = compound.getIntOr("timer", 0);
    }

    @Override
    public void onNeighbourChanged(LevelReader reader, BlockPos neighbor, boolean blockStateTrigger) {
	if (reader instanceof Level level) {
	    if (level.isClientSide)
		return;

	    recievedRedstoneSignal = reader.hasNeighborSignal(getBlockPos());
	    if (BlockEntityUtils.isLit(this) ^ recievedRedstoneSignal) {
		BlockEntityUtils.updateLit(this, recievedRedstoneSignal);
		if (recievedRedstoneSignal) {
		    level.playSound(null, getBlockPos(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS);
		} else {
		    level.playSound(null, getBlockPos(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS);
		}
	    }
	}
    }

    @Override
    public void onPlace(Level level, BlockState oldState, boolean isMoving) {
	super.onPlace(level, oldState, isMoving);
	if (level.isClientSide)
	    return;
	recievedRedstoneSignal = level.hasNeighborSignal(getBlockPos());
	if (BlockEntityUtils.isLit(this) ^ recievedRedstoneSignal) {
	    BlockEntityUtils.updateLit(this, recievedRedstoneSignal);
	    if (recievedRedstoneSignal) {
		level.playSound(null, getBlockPos(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS);
	    }
	}
    }

}
