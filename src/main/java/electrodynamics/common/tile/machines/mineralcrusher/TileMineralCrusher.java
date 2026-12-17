package electrodynamics.common.tile.machines.mineralcrusher;

import electrodynamics.common.block.subtype.SubtypeMachine;
import electrodynamics.common.inventory.container.tile.ContainerMineralCrusher;
import electrodynamics.common.inventory.container.tile.ContainerProcessorO2O;
import electrodynamics.registers.ElectrodynamicsRecipes;
import electrodynamics.registers.ElectrodynamicsSounds;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import voltaic.api.particle.ParticleAPI;
import voltaic.prefab.sound.ITickableSound;
import voltaic.prefab.sound.SoundBarrierMethods;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentProcessor;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.BlockEntityUtils;
import voltaic.registers.VoltaicCapabilities;

public class TileMineralCrusher extends GenericTile implements ITickableSound {

    private final int procCount;

    public long clientRunningTicks = 0;
    private boolean isSoundPlaying = false;

    public TileMineralCrusher(BlockPos pos, BlockState state) {
	this(ElectrodynamicsTiles.TILE_MINERALCRUSHER.get(), 1, pos, state);

	addComponent(new ComponentContainerProvider(SubtypeMachine.mineralcrusher.tag(), this)
		.createMenu((id, player) -> new ContainerMineralCrusher(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));
    }

    public TileMineralCrusher(BlockEntityType<?> type, int procCount, BlockPos pos, BlockState state) {
	super(type, pos, state);

	this.procCount = procCount;

	int inputsPerProc = 1;
	int outputPerProc = 1;
	int biprodsPerProc = 1;

	addComponent(new ComponentTickable(this).tickClient(this::tickClient));
	addComponent(new ComponentElectrodynamic(this, false, true)
		.setInputDirections(BlockEntityUtils.MachineDirection.BACK)
		.voltage(VoltaicCapabilities.DEFAULT_VOLTAGE * 2 * Math.pow(2, procCount - 1)));
	addComponent(new ComponentInventory(this,
		ComponentInventory.InventoryBuilder.newInv()
			.processors(procCount, inputsPerProc, outputPerProc, biprodsPerProc).upgrades(3))
		.validUpgrades(ContainerProcessorO2O.VALID_UPGRADES).valid(machineValidator())
		.implementMachineInputsAndOutputs());
	addComponent(new ComponentProcessor(this, procCount)
		.canProcess((component, level, procNumber) -> component.canProcessItem2ItemRecipe(level, procNumber,
			ElectrodynamicsRecipes.MINERAL_CRUSHER_TYPE.get()))
		.process(ComponentProcessor::processItem2ItemRecipe));
    }

    protected void tickClient(Level level, ComponentTickable tickable) {
	if (!this.<ComponentProcessor>requireComponent(IComponentType.Processor).isAnyActive())
	    return;

	Direction direction = getFacing();
	if (level.getRandom().nextDouble() < 0.15) {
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
	double progress = Math.sin(0.05 * Math.PI * (clientRunningTicks % 20));
	if (progress < 0.3) {
	    for (int i = 0; i < 5; i++) {
		double d4 = level.getRandom().nextDouble() * 4.0 / 16.0 + 0.5 - 2.0 / 16.0;
		double d6 = level.getRandom().nextDouble() * 4.0 / 16.0 + 0.5 - 2.0 / 16.0;
		level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + d4 + direction.getStepX() * 0.2,
			worldPosition.getY() + 0.4, worldPosition.getZ() + d6 + direction.getStepZ() * 0.2, 0.0D, 0.0D,
			0.0D);
	    }
	    for (int procNum = 0; procNum < procCount; procNum++) {

		ComponentInventory inv = requireComponent(IComponentType.Inventory);

		ItemStack stack = inv.getInputsForProcessor(procNum).get(0);

		if (stack.getItem() instanceof BlockItem it) {

		    Block block = it.getBlock();
		    for (int i = 0; i < 5; i++) {
			double d4 = level.getRandom().nextDouble() * 4.0 / 16.0 + 0.5 - 2.0 / 16.0;
			double d6 = level.getRandom().nextDouble() * 4.0 / 16.0 + 0.5 - 2.0 / 16.0;
			ParticleAPI.addGrindedParticle(level, worldPosition.getX() + d4 + direction.getStepX() * 0.2,
				worldPosition.getY() + 0.4, worldPosition.getZ() + d6 + direction.getStepZ() * 0.2,
				0.0D, 0.0D, 0.0D, block.defaultBlockState(), worldPosition);
		    }
		}
	    }
	}
	clientRunningTicks++;

	if (!isSoundPlaying) {
	    isSoundPlaying = true;
	    SoundBarrierMethods.playTileSound(ElectrodynamicsSounds.SOUND_MINERALCRUSHER.get(), this, true);
	}
    }

    @Override
    public void setNotPlaying() {
	isSoundPlaying = false;
    }

    @Override
    public boolean shouldPlaySound() {
	return this.<ComponentProcessor>requireComponent(IComponentType.Processor).isAnyActive();
    }

    @Override
    public int getComparatorSignal(Level level) {
	return (int) ((double) this.<ComponentProcessor>requireComponent(IComponentType.Processor).getTotalActive()
		/ (double) Math.max(1,
			this.<ComponentProcessor>requireComponent(IComponentType.Processor).getProcessorCount())
		* 15.0);
    }

}
