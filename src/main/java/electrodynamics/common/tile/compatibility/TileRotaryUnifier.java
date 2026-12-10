package electrodynamics.common.tile.compatibility;

import javax.annotation.Nullable;

import electrodynamics.common.inventory.container.tile.ContainerRotaryUnifier;
import electrodynamics.common.settings.ElectrodynamicsConfig;
// PARKED: Mekanism - no 1.21.4+ build available.
// import electrodynamics.compatibility.mekanism.MekanismHandler;
import electrodynamics.registers.ElectrodynamicsSounds;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import voltaic.Voltaic;
import voltaic.api.gas.GasAction;
import voltaic.api.gas.GasStack;
import voltaic.api.gas.IGasHandler;
import voltaic.api.gas.PropertyGasTank;
import voltaic.common.block.states.VoltaicBlockStates;
import voltaic.prefab.properties.types.PropertyTypes;
import voltaic.prefab.properties.variant.SingleProperty;
import voltaic.prefab.sound.ITickableSound;
import voltaic.prefab.sound.SoundBarrierMethods;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentProcessor;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.tile.types.GenericGasTile;
import voltaic.prefab.utilities.BlockEntityUtils;
import voltaic.registers.VoltaicCapabilities;

public class TileRotaryUnifier extends GenericGasTile implements ITickableSound {

    public static final int MAX_GAS_AMOUNT = 1000;
    public static final int MAX_CHEM_AMOUNT = 1000;

    // PARKED: Mekanism - no 1.21.4+ build available.
    // private final boolean mekIsLoaded;
    public final int chemStackIndex;
    public final SingleProperty<Boolean> conversionIsFlipped = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "conversionisflipped", false))
	    .setUpdateServer();
    public final PropertyGasTank gasTank = new PropertyGasTank(this, "gastank", MAX_GAS_AMOUNT, 1000, 1000);

    public Direction gasIO;
    public Direction chemicalIO;

    private boolean playing = false;

    public TileRotaryUnifier(BlockPos worldPos, BlockState blockState) {
	super(ElectrodynamicsTiles.TILE_ROTARYUNIFIER.get(), worldPos, blockState);
	addComponent(new ComponentTickable(this).tickClient(this::tickClient));
	addComponent(new ComponentElectrodynamic(this, false, true)
		.maxJoules(ElectrodynamicsConfig.INSTANCE.ROTARY_UNIFIER_USAGE.get() * 20)
		.voltage(VoltaicCapabilities.DEFAULT_VOLTAGE * 4)
		.setInputDirections(BlockEntityUtils.MachineDirection.BOTTOM));
	addComponent(new ComponentInventory(this, ComponentInventory.InventoryBuilder.newInv().upgrades(3))
		.validUpgrades(ContainerRotaryUnifier.VALID_UPGRADES).valid(machineValidator()));
	addComponent(new ComponentProcessor(this).usage(ElectrodynamicsConfig.INSTANCE.ROTARY_UNIFIER_USAGE.get(), 0)
		.canProcess(this::canProcess).process(this::process));
	addComponent(new ComponentContainerProvider("rotaryunifier", this)
		.createMenu((id, player) -> new ContainerRotaryUnifier(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));
	gasIO = BlockEntityUtils.getRelativeSide(getFacing(), BlockEntityUtils.MachineDirection.RIGHT.mappedDir);
	chemicalIO = BlockEntityUtils.getRelativeSide(getFacing(), BlockEntityUtils.MachineDirection.LEFT.mappedDir);
	// PARKED: Mekanism - no 1.21.4+ build available. Restored with the dependency.
	// The else-branch behaviour is kept unconditional, since Mekanism can never
	// load.
	// mekIsLoaded = ModList.get().isLoaded(Voltaic.MEKANISM_ID);
	// if (mekIsLoaded) {
	// chemStackIndex = MekanismHandler.addProperty(this);
	// gasTank.setValidator(MekanismHandler.getTankPredicate());
	// } else {
	// chemStackIndex = 0;
	// gasTank.setValidator(stack -> false);
	// }
	chemStackIndex = 0;
	gasTank.setValidator(stack -> false);
    }

    private void tickClient(Level level, ComponentTickable tickable) {

	ComponentProcessor proc = requireComponent(IComponentType.Processor);

	if (!proc.isActive(0))
	    return;

	if (!playing) {
	    playing = true;
	    SoundBarrierMethods.playTileSound(ElectrodynamicsSounds.SOUND_COMPRESSORRUNNING.get(), this, true);
	}

	Direction direction = getFacing();
	double axisShift = 0;
	double yShift = 0;

	axisShift = Voltaic.RANDOM.nextDouble(0.64) + 0.18;
	yShift = Voltaic.RANDOM.nextDouble(0.57) + 0.25;

	double xShift = direction.getAxis() == Direction.Axis.X
		? direction.getStepX() * (direction.getStepX() == -1 ? -1 : 0)
		: axisShift;
	double zShift = direction.getAxis() == Direction.Axis.Z
		? direction.getStepZ() * (direction.getStepZ() == -1 ? -1 : 0)
		: axisShift;

	level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + xShift, worldPosition.getY() + yShift,
		worldPosition.getZ() + zShift, 0.0D, 0.0D, 0.0D);

	xShift = direction.getAxis() == Direction.Axis.X ? direction.getStepX() * (direction.getStepX() == -1 ? 0 : 1)
		: axisShift;
	zShift = direction.getAxis() == Direction.Axis.Z ? direction.getStepZ() * (direction.getStepZ() == -1 ? 0 : 1)
		: axisShift;

	level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + xShift, worldPosition.getY() + yShift,
		worldPosition.getZ() + zShift, 0.0D, 0.0D, 0.0D);
    }

    private void process(ComponentProcessor componentProcessor, Level level, int index) {
	// PARKED: Mekanism - no 1.21.4+ build available.
	// if (mekIsLoaded) {
	// MekanismHandler.process(this, componentProcessor);
	// }

    }

    private boolean canProcess(ComponentProcessor componentProcessor, Level level, int index) {
	boolean update = false;
	// PARKED: Mekanism - no 1.21.4+ build available.
	// if (mekIsLoaded) {
	// update = MekanismHandler.canProcess(this, componentProcessor);
	// }
	if (BlockEntityUtils.isLit(this) ^ update) {
	    BlockEntityUtils.updateLit(this, update);
	}
	return update;
    }

    @Override
    @Nullable
    public IGasHandler getGasHandlerCapability(@Nullable Direction side) {
	if (side == null || side != gasIO)
	    return null;
	return new IGasHandler() {
	    @Override
	    public int getTanks() {
		return 1;
	    }

	    @Override
	    public GasStack getGasInTank(int tank) {
		return gasTank.getGasInTank(0);
	    }

	    @Override
	    public int getTankCapacity(int tank) {
		return gasTank.getTankCapacity(0);
	    }

	    @Override
	    public int getTankMaxTemperature(int tank) {
		return gasTank.getTankMaxTemperature(0);
	    }

	    @Override
	    public int getTankMaxPressure(int tank) {
		return gasTank.getTankMaxPressure(0);
	    }

	    @Override
	    public boolean isGasValid(int tank, GasStack gas) {
		return gasTank.isGasValid(gas);
	    }

	    @Override
	    public int fill(GasStack gas, GasAction action) {
		return conversionIsFlipped.getValue() ? 0 : gasTank.fill(gas, action);
	    }

	    @Override
	    public GasStack drain(GasStack gas, GasAction action) {
		return conversionIsFlipped.getValue() ? gasTank.drain(gas, action) : GasStack.EMPTY;
	    }

	    @Override
	    public GasStack drain(int maxFill, GasAction action) {
		return conversionIsFlipped.getValue() ? gasTank.drain(maxFill, action) : GasStack.EMPTY;
	    }

	    @Override
	    public int heat(int tank, int deltaTemperature, GasAction action) {
		return gasTank.heat(tank, deltaTemperature, action);
	    }

	    @Override
	    public int bringPressureTo(int tank, int atm, GasAction action) {
		return gasTank.bringPressureTo(tank, atm, action);
	    }
	};
    }

    @Override
    public void onBlockStateUpdate(Level level, BlockState oldState, BlockState newState) {
	super.onBlockStateUpdate(level, oldState, newState);
	if (!level.isClientSide() && oldState.hasProperty(VoltaicBlockStates.FACING)
		&& newState.hasProperty(VoltaicBlockStates.FACING)
		&& oldState.getValue(VoltaicBlockStates.FACING) != newState.getValue(VoltaicBlockStates.FACING)) {
	    gasIO = BlockEntityUtils.getRelativeSide(getFacing(), BlockEntityUtils.MachineDirection.RIGHT.mappedDir);
	    chemicalIO = BlockEntityUtils.getRelativeSide(getFacing(),
		    BlockEntityUtils.MachineDirection.RIGHT.mappedDir);
	}
    }

    @Override
    protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
	super.saveAdditional(compound, registries);
	compound.putInt("gasio", gasIO.ordinal());
	compound.putInt("chemicalio", chemicalIO.ordinal());
    }

    @Override
    protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
	super.loadAdditional(compound, registries);
	gasIO = Direction.values()[compound.getIntOr("gasio", 0)];
	chemicalIO = Direction.values()[compound.getIntOr("chemicalio", 0)];
    }

    @Override
    public InteractionResult useWithoutItem(Level level, Player player, BlockHitResult hit) {
	// PARKED: Mekanism - no 1.21.4+ build available. Restored with the dependency.
	// if (mekIsLoaded)
	// return super.useWithoutItem(level, player, hit);
	return InteractionResult.PASS;
    }

    @Override
    public void setNotPlaying() {
	playing = false;
    }

    @Override
    public boolean shouldPlaySound() {
	return this.<ComponentProcessor>requireComponent(IComponentType.Processor).isActive(0);
    }
}
