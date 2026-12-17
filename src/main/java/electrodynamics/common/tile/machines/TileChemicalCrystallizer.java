package electrodynamics.common.tile.machines;

import electrodynamics.common.block.subtype.SubtypeMachine;
import electrodynamics.common.inventory.container.tile.ContainerChemicalCrystallizer;
import electrodynamics.registers.ElectrodynamicsRecipes;
import electrodynamics.registers.ElectrodynamicsSounds;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import voltaic.prefab.sound.ITickableSound;
import voltaic.prefab.sound.SoundBarrierMethods;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.tile.components.type.ComponentFluidHandlerMulti;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentProcessor;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.tile.types.GenericMaterialTile;
import voltaic.prefab.utilities.BlockEntityUtils;
import voltaic.registers.VoltaicCapabilities;

public class TileChemicalCrystallizer extends GenericMaterialTile implements ITickableSound {
    public static final int MAX_TANK_CAPACITY = 5000;
    // client-exclusive variable that is never saved
    private boolean isSoundPlaying = false;

    public TileChemicalCrystallizer(BlockPos worldPosition, BlockState blockState) {
	super(ElectrodynamicsTiles.TILE_CHEMICALCRYSTALLIZER.get(), worldPosition, blockState);

	addComponent(new ComponentTickable(this).tickClient(this::tickClient));
	addComponent(new ComponentElectrodynamic(this, false, true)
		.setInputDirections(BlockEntityUtils.MachineDirection.BACK)
		.voltage(VoltaicCapabilities.DEFAULT_VOLTAGE * 2));
	addComponent(new ComponentFluidHandlerMulti(this).setInputTanks(1, MAX_TANK_CAPACITY)
		.setInputDirections(BlockEntityUtils.MachineDirection.LEFT, BlockEntityUtils.MachineDirection.RIGHT)
		.setRecipeType(ElectrodynamicsRecipes.CHEMICAL_CRYSTALIZER_TYPE.get()));
	addComponent(new ComponentInventory(this,
		ComponentInventory.InventoryBuilder.newInv().processors(1, 0, 1, 0).bucketInputs(1).upgrades(3))
		//
		.setDirectionsBySlot(0, BlockEntityUtils.MachineDirection.TOP, BlockEntityUtils.MachineDirection.BOTTOM,
			BlockEntityUtils.MachineDirection.FRONT)
		.validUpgrades(ContainerChemicalCrystallizer.VALID_UPGRADES).valid(machineValidator()));
	addComponent(new ComponentProcessor(this)
		.canProcess((component, level, procNumber) -> component.consumeBucket().canProcessFluid2ItemRecipe(
			level, procNumber, ElectrodynamicsRecipes.CHEMICAL_CRYSTALIZER_TYPE.get()))
		.process(ComponentProcessor::processFluid2ItemRecipe));
	addComponent(new ComponentContainerProvider(SubtypeMachine.chemicalcrystallizer.tag(), this)
		.createMenu((id, player) -> new ContainerChemicalCrystallizer(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));
    }

    protected void tickClient(Level level, ComponentTickable tickable) {
	if (!shouldPlaySound())
	    return;

	if (level.getRandom().nextDouble() < 0.15) {
	    Direction direction = getFacing();
	    double d4 = level.getRandom().nextDouble();
	    double d5 = direction.getAxis() == Direction.Axis.X
		    ? direction.getStepX() * (direction.getStepX() == -1 ? 0 : 1)
		    : d4;
	    double d6 = level.getRandom().nextDouble();
	    double d7 = direction.getAxis() == Direction.Axis.Z
		    ? direction.getStepZ() * (direction.getStepZ() == -1 ? 0 : 1)
		    : d4;
	    level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + d5, worldPosition.getY() + d6,
		    worldPosition.getZ() + d7, 0.0D, 0.0D, 0.0D);
	}

	if (!isSoundPlaying) {
	    isSoundPlaying = true;
	    SoundBarrierMethods.playTileSound(ElectrodynamicsSounds.SOUND_HUM.get(), this, true);
	}
    }

    @Override
    public void setNotPlaying() {
	isSoundPlaying = false;
    }

    @Override
    public boolean shouldPlaySound() {
	return this.<ComponentProcessor>requireComponent(IComponentType.Processor).isActive(0);
    }

    @Override
    public int getComparatorSignal(Level level) {
	return this.<ComponentProcessor>requireComponent(IComponentType.Processor).isActive(0) ? 15 : 0;
    }

}
