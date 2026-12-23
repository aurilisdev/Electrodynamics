package electrodynamics.common.tile.machines.furnace;

import java.util.List;

import org.jspecify.annotations.Nullable;

import electrodynamics.common.block.subtype.SubtypeMachine;
import electrodynamics.common.inventory.container.tile.ContainerElectricFurnace;
import electrodynamics.common.settings.ElectrodynamicsConfig;
import electrodynamics.prefab.utilities.RecipeUtils;
import electrodynamics.registers.ElectrodynamicsSounds;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import voltaic.Voltaic;
import voltaic.common.item.ItemUpgrade;
import voltaic.common.item.subtype.SubtypeItemUpgrade;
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
import voltaic.registers.VoltaicDataComponentTypes;

public class TileElectricFurnace extends GenericTile implements ITickableSound {

    protected SmeltingRecipe @Nullable [] cachedRecipe = {};

    private @Nullable List<RecipeHolder<SmeltingRecipe>> cachedRecipes = null;

    private boolean isSoundPlaying = false;

    private final int procCount;

    public TileElectricFurnace(BlockPos worldPosition, BlockState blockState) {
	this(ElectrodynamicsTiles.TILE_ELECTRICFURNACE.get(), 1, worldPosition, blockState);

	addComponent(new ComponentContainerProvider(SubtypeMachine.electricfurnace.tag(), this)
		.createMenu((id, player) -> new ContainerElectricFurnace(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));

    }

    public TileElectricFurnace(BlockEntityType<?> type, int procCount, BlockPos worldPosition, BlockState blockState) {
	super(type, worldPosition, blockState);

	this.procCount = procCount;

	int inputsPerProc = 1;
	int outputPerProc = 1;

	addComponent(new ComponentTickable(this).tickClient(this::tickClient));
	addComponent(new ComponentElectrodynamic(this, false, true)
		.setInputDirections(BlockEntityUtils.MachineDirection.BACK)
		.voltage(VoltaicCapabilities.DEFAULT_VOLTAGE * Math.pow(2, procCount - 1))
		.maxJoules(ElectrodynamicsConfig.INSTANCE.ELECTRICFURNACE_USAGE_PER_TICK.get() * 20 * procCount));
	addComponent(new ComponentInventory(this,
		ComponentInventory.InventoryBuilder.newInv().processors(procCount, inputsPerProc, outputPerProc, 0)
			.upgrades(3))
		.validUpgrades(ContainerElectricFurnace.VALID_UPGRADES).valid(machineValidator())
		.implementMachineInputsAndOutputs());
	addComponent(new ComponentProcessor(this, procCount).canProcess(this::canProcess).process(this::process));
	cachedRecipe = new SmeltingRecipe[procCount];
    }

    protected boolean canProcess(ComponentProcessor component, Level level, int procNumber) {
	boolean canProcess = checkConditions(component, level, procNumber);

	if (BlockEntityUtils.isLit(this) ^ (canProcess || component.isAnyActive()) || component.isActive(procNumber)) {
	    BlockEntityUtils.updateLit(this, canProcess || component.isActive(procNumber));
	}

	return canProcess;
    }

    private boolean checkConditions(ComponentProcessor component, Level level, int procNumber) {
	component.setShouldKeepProgress(true, procNumber);
	ComponentInventory inv = requireComponent(IComponentType.Inventory);
	ItemStack input = inv.getInputsForProcessor(procNumber).get(0);
	if (input.isEmpty()) {
	    component.setShouldKeepProgress(false, procNumber);
	    component.operatingTicks.setValue(0.0, procNumber);
	    component.usage(0.0, procNumber);
	    return false;
	}
	cachedRecipes = RecipeUtils.getAllRecipes(level, RecipeType.SMELTING);

	SmeltingRecipe[] pCachedRecipe = cachedRecipe;
	if (pCachedRecipe == null) {
	    component.setShouldKeepProgress(false, procNumber);
	    component.operatingTicks.setValue(0.0, procNumber);
	    component.usage(0.0, procNumber);
	    return false;
	}

	if (pCachedRecipe[procNumber] == null) {
	    pCachedRecipe[procNumber] = getMatchedRecipe(level, input);
	    if (pCachedRecipe[procNumber] == null) {
		component.setShouldKeepProgress(false, procNumber);
		component.operatingTicks.setValue(0.0, procNumber);
		component.usage(0.0, procNumber);
		return false;
	    }
	}

	if (!pCachedRecipe[procNumber].matches(new SingleRecipeInput(input), level)) {
	    pCachedRecipe[procNumber] = null;
	    component.setShouldKeepProgress(false, procNumber);
	    component.operatingTicks.setValue(0.0, procNumber);
	    component.usage(0.0, procNumber);
	    return false;
	}

	component.usage.setValue(ElectrodynamicsConfig.INSTANCE.ELECTRICFURNACE_USAGE_PER_TICK.get(), procNumber);
	component.requiredTicks.setValue(RecipeUtils.getDefaultCookTicks(pCachedRecipe[procNumber])
		* ElectrodynamicsConfig.INSTANCE.ELECTRICFURNACE_TIME_MODIFIER.get(), procNumber);

	ComponentElectrodynamic electro = requireComponent(IComponentType.Electrodynamic);
	if (electro.getJoulesStored() < component.getUsage(procNumber) * component.operatingSpeed.getValue())
	    return false;

	ItemStack output = inv.getOutputContents().get(procNumber);
	ItemStack result = pCachedRecipe[procNumber].assemble(new SingleRecipeInput(ItemStack.EMPTY));
	return (output.isEmpty() || output.getItem() == result.getItem())
		&& output.getCount() + result.getCount() <= output.getMaxStackSize();

    }

    protected void process(ComponentProcessor component, Level level, int procNumber) {
	ComponentInventory inv = requireComponent(IComponentType.Inventory);
	ItemStack input = inv.getInputsForProcessor(procNumber).get(0);
	ItemStack output = inv.getOutputsForProcessor(procNumber).get(0);
	SmeltingRecipe[] pCachedRecipe = cachedRecipe;
	if (pCachedRecipe == null)
	    return;

	ItemStack result = pCachedRecipe[procNumber].assemble(new SingleRecipeInput(ItemStack.EMPTY));
	int index = inv.getOutputSlots().get(procNumber);
	if (!output.isEmpty()) {
	    output.setCount(output.getCount() + result.getCount());
	    inv.setItem(index, output);
	} else {
	    inv.setItem(index, result.copy());
	}
	input.shrink(1);
	inv.setItem(inv.getInputSlotsForProcessor(procNumber).get(0), input.copy());
	for (ItemStack stack : inv.getUpgradeContents()) {
	    if (!stack.isEmpty() && ((ItemUpgrade) stack.getItem()).subtype == SubtypeItemUpgrade.experience) {
		stack.set(VoltaicDataComponentTypes.XP,
			stack.getOrDefault(VoltaicDataComponentTypes.XP, 0.0) + pCachedRecipe[procNumber].experience());
		break;
	    }
	}
    }

    protected void tickClient(Level level, ComponentTickable tickable) {
	if (!this.<ComponentProcessor>requireComponent(IComponentType.Processor).isAnyActive())
	    return;

	double threshhold = 0.15;

	if (procCount == 2) {
	    threshhold = 0.20;
	} else if (procCount == 3) {
	    threshhold = 0.30;
	}

	double random = level.getRandom().nextDouble();

	if (random < threshhold) {

	    Direction direction = getFacing();
	    double axisShift = 0;
	    double yShift = 0;

	    switch (procCount) {

	    case 1:

		axisShift = Voltaic.RANDOM.nextDouble(0.64) + 0.18;
		yShift = Voltaic.RANDOM.nextDouble(0.57) + 0.25;

		double xShift = direction.getAxis() == Direction.Axis.X
			? direction.getStepX() * (direction.getStepX() == -1 ? 0 : 1)
			: axisShift;
		double zShift = direction.getAxis() == Direction.Axis.Z
			? direction.getStepZ() * (direction.getStepZ() == -1 ? 0 : 1)
			: axisShift;

		level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + xShift, worldPosition.getY() + yShift,
			worldPosition.getZ() + zShift, 0.0D, 0.0D, 0.0D);
		level.addParticle(ParticleTypes.FLAME, worldPosition.getX() + xShift, worldPosition.getY() + yShift,
			worldPosition.getZ() + zShift, 0.0D, 0.0D, 0.0D);

		break;
	    case 2:

		int randInt = level.getRandom().nextIntBetweenInclusive(0, 2);

		axisShift = Voltaic.RANDOM.nextDouble(0.64) + 0.18;
		yShift = Voltaic.RANDOM.nextDouble(0.38) + 0.37;

		xShift = direction.getAxis() == Direction.Axis.X
			? direction.getStepX() * (direction.getStepX() == -1 ? 0 : 1)
			: axisShift;
		zShift = direction.getAxis() == Direction.Axis.Z
			? direction.getStepZ() * (direction.getStepZ() == -1 ? 0 : 1)
			: axisShift;

		level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + xShift, worldPosition.getY() + yShift,
			worldPosition.getZ() + zShift, 0.0D, 0.0D, 0.0D);
		level.addParticle(ParticleTypes.FLAME, worldPosition.getX() + xShift, worldPosition.getY() + yShift,
			worldPosition.getZ() + zShift, 0.0D, 0.0D, 0.0D);

		if (randInt == 1) {
		    direction = direction.getClockWise();
		} else if (randInt == 2) {
		    direction = direction.getCounterClockWise();
		}

		axisShift = Voltaic.RANDOM.nextDouble(0.64) + 0.18;
		yShift = Voltaic.RANDOM.nextDouble(0.38) + 0.37;

		xShift = direction.getAxis() == Direction.Axis.X
			? direction.getStepX() * (direction.getStepX() == -1 ? 0 : 1)
			: axisShift;
		zShift = direction.getAxis() == Direction.Axis.Z
			? direction.getStepZ() * (direction.getStepZ() == -1 ? 0 : 1)
			: axisShift;

		level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + xShift, worldPosition.getY() + yShift,
			worldPosition.getZ() + zShift, 0.0D, 0.0D, 0.0D);
		// level.addParticle(ParticleTypes.FLAME, worldPosition.getX() + xShift,
		// worldPosition.getY() + yShift, worldPosition.getZ() + zShift, 0.0D, 0.0D,
		// 0.0D);

		break;
	    case 3:

		randInt = level.getRandom().nextIntBetweenInclusive(0, 2);

		axisShift = Voltaic.RANDOM.nextDouble(0.64) + 0.18;
		yShift = Voltaic.RANDOM.nextDouble(0.38) + 0.37;

		xShift = direction.getAxis() == Direction.Axis.X
			? direction.getStepX() * (direction.getStepX() == -1 ? 0 : 1)
			: axisShift;
		zShift = direction.getAxis() == Direction.Axis.Z
			? direction.getStepZ() * (direction.getStepZ() == -1 ? 0 : 1)
			: axisShift;

		level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + xShift, worldPosition.getY() + yShift,
			worldPosition.getZ() + zShift, 0.0D, 0.0D, 0.0D);
		level.addParticle(ParticleTypes.FLAME, worldPosition.getX() + xShift, worldPosition.getY() + yShift,
			worldPosition.getZ() + zShift, 0.0D, 0.0D, 0.0D);

		if (randInt == 1) {
		    direction = direction.getClockWise();
		} else if (randInt == 2) {
		    direction = direction.getCounterClockWise();
		}

		axisShift = Voltaic.RANDOM.nextDouble(0.64) + 0.18;
		yShift = Voltaic.RANDOM.nextDouble(0.38) + 0.37;

		xShift = direction.getAxis() == Direction.Axis.X
			? direction.getStepX() * (direction.getStepX() == -1 ? 0 : 1)
			: axisShift;
		zShift = direction.getAxis() == Direction.Axis.Z
			? direction.getStepZ() * (direction.getStepZ() == -1 ? 0 : 1)
			: axisShift;

		level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + xShift, worldPosition.getY() + yShift,
			worldPosition.getZ() + zShift, 0.0D, 0.0D, 0.0D);

		break;
	    default:
		break;

	    }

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
	return this.<ComponentProcessor>requireComponent(IComponentType.Processor).isAnyActive();
    }

    private @Nullable SmeltingRecipe getMatchedRecipe(Level level, ItemStack stack) {
	List<RecipeHolder<SmeltingRecipe>> pCachedRecipes = cachedRecipes;
	if (pCachedRecipes != null) {
	    for (RecipeHolder<SmeltingRecipe> recipe : pCachedRecipes) {
		if (recipe.value().matches(new SingleRecipeInput(stack), level))
		    return recipe.value();
	    }
	}
	return null;
    }

    @Override
    public int getComparatorSignal(Level level) {
	return (int) ((double) this.<ComponentProcessor>requireComponent(IComponentType.Processor).getTotalActive()
		/ (double) Math.max(1,
			this.<ComponentProcessor>requireComponent(IComponentType.Processor).getProcessorCount())
		* 15.0);
    }

}
