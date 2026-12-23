package electrodynamics.common.tile.pipelines.fluid;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import electrodynamics.common.inventory.container.tile.ContainerFluidPipeFilter;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import voltaic.prefab.properties.types.PropertyTypes;
import voltaic.prefab.properties.variant.SingleProperty;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.utilities.BlockEntityUtils;
import voltaic.prefab.utilities.CapabilityUtils;

public class TileFluidPipeFilter extends GenericTile {

    public static final BlockEntityUtils.MachineDirection INPUT_DIR = BlockEntityUtils.MachineDirection.FRONT;
    public static final BlockEntityUtils.MachineDirection OUTPUT_DIR = BlockEntityUtils.MachineDirection.BACK;

    private boolean isLocked = false;

    public final SingleProperty[] filteredFluids = { (SingleProperty) //
	    property(
		    new SingleProperty<>(getPropertyManager(), PropertyTypes.FLUID_STACK, "fluidone", FluidStack.EMPTY))
		    .setUpdateServer(),
	    (SingleProperty) //
	    property(
		    new SingleProperty<>(getPropertyManager(), PropertyTypes.FLUID_STACK, "fluidtwo", FluidStack.EMPTY))
		    .setUpdateServer(),
	    (SingleProperty) //
	    property(new SingleProperty<>(getPropertyManager(), PropertyTypes.FLUID_STACK, "fluidthree",
		    FluidStack.EMPTY)).setUpdateServer(),
	    (SingleProperty) //
	    property(new SingleProperty<>(getPropertyManager(), PropertyTypes.FLUID_STACK, "fluidfour",
		    FluidStack.EMPTY)).setUpdateServer() };

    public final SingleProperty<Boolean> isWhitelist = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "iswhitelist", false)).setUpdateServer();

    public TileFluidPipeFilter(BlockPos worldPos, BlockState blockState) {
	super(ElectrodynamicsTiles.TILE_FLUIDPIPEFILTER.get(), worldPos, blockState);

	addComponent(new ComponentContainerProvider("fluidpipefilter", this)
		.createMenu((id, inv) -> new ContainerFluidPipeFilter(id, inv, getCoordsArray())));
    }

    @Override
    @Nullable
    public ResourceHandler<FluidResource> getFluidHandlerCapability(@Nullable Direction side) {
	if (side == null || isLocked)
	    return null;

	Level level = this.level;
	if (level == null)
	    return null;

	Direction facing = getFacing();
	if (side == BlockEntityUtils.getRelativeSide(facing, OUTPUT_DIR.mappedDir))
	    return CapabilityUtils.EMPTY_FLUID;

	if (side == BlockEntityUtils.getRelativeSide(facing, INPUT_DIR.mappedDir)) {
	    BlockEntity output = level.getBlockEntity(getBlockPos().relative(side.getOpposite()));

	    if (output == null)
		return CapabilityUtils.EMPTY_FLUID;

	    isLocked = true;

	    ResourceHandler<FluidResource> fluid = level.getCapability(Capabilities.Fluid.BLOCK, output.getBlockPos(),
		    output.getBlockState(), output, side);

	    isLocked = false;

	    return fluid == null ? CapabilityUtils.EMPTY_FLUID
		    : new FilteredFluidCap(fluid, getFilteredFluids(), isWhitelist.getValue());
	}
	return null;
    }

    private List<Fluid> getFilteredFluids() {
	List<Fluid> fluids = new ArrayList<>();
	for (SingleProperty<FluidStack> prop : filteredFluids) {
	    if (!prop.getValue().isEmpty()) {
		fluids.add(prop.getValue().getFluid());
	    }
	}
	return fluids;
    }

    // MC 1.21.9+: adapted from the legacy IFluidHandler wrapper to
    // ResourceHandler<FluidResource>.
    // The whitelist/blacklist semantics and the re-entrancy lock are preserved;
    // note the
    // original fill() validity check ignored the tank index, so the transfer API's
    // index is
    // likewise not consulted here.
    private class FilteredFluidCap implements ResourceHandler<FluidResource> {

	private final ResourceHandler<FluidResource> outputCap;
	private final List<Fluid> validFluids;
	private final boolean whitelist;

	private FilteredFluidCap(ResourceHandler<FluidResource> outputCap, List<Fluid> validFluids, boolean whitelist) {
	    this.outputCap = outputCap;
	    this.validFluids = validFluids;
	    this.whitelist = whitelist;
	}

	@Override
	public int size() {
	    if (isLocked)
		return 0;
	    isLocked = true;
	    int count = outputCap.size();
	    isLocked = false;
	    return count;
	}

	@Override
	public FluidResource getResource(int index) {
	    if (isLocked)
		return FluidResource.EMPTY;
	    isLocked = true;
	    FluidResource resource = outputCap.getResource(index);
	    isLocked = false;
	    return resource;
	}

	@Override
	public long getAmountAsLong(int index) {
	    if (isLocked)
		return 0;
	    isLocked = true;
	    long amount = outputCap.getAmountAsLong(index);
	    isLocked = false;
	    return amount;
	}

	@Override
	public long getCapacityAsLong(int index, @SuppressWarnings("null") FluidResource resource) {
	    if (isLocked)
		return 0;
	    isLocked = true;
	    long cap = outputCap.getCapacityAsLong(index, resource);
	    isLocked = false;
	    return cap;
	}

	@Override
	public boolean isValid(int index, @SuppressWarnings("null") FluidResource resource) {

	    if (isLocked)
		return false;

	    if (whitelist) {

		if (validFluids.isEmpty())
		    return false;

		if (validFluids.contains(resource.getFluid())) {
		    isLocked = true;
		    boolean valid = outputCap.isValid(index, resource);
		    isLocked = false;
		    return valid;
		}

		return false;

	    }

	    if (validFluids.isEmpty() || !validFluids.contains(resource.getFluid())) {
		isLocked = true;
		boolean valid = outputCap.isValid(index, resource);
		isLocked = false;
		return valid;
	    }

	    return false;
	}

	@Override
	public int insert(int index, @SuppressWarnings("null") FluidResource resource, int amount, TransactionContext transaction) {

	    if (isLocked)
		return 0;

	    if (isValid(index, resource)) {
		isLocked = true;
		int inserted = outputCap.insert(index, resource, amount, transaction);
		isLocked = false;
		return inserted;
	    }

	    return 0;
	}

	@Override
	public int extract(int index, @SuppressWarnings("null") FluidResource resource, int amount, TransactionContext transaction) {
	    isLocked = true;
	    int extracted = outputCap.extract(index, resource, amount, transaction);
	    isLocked = false;
	    return extracted;
	}

    }

}
