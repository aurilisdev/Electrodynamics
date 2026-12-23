package electrodynamics.common.tile.pipelines.fluid;

import org.jspecify.annotations.Nullable;

import electrodynamics.common.tile.pipelines.GenericTileValve;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import voltaic.prefab.utilities.BlockEntityUtils;
import voltaic.prefab.utilities.CapabilityUtils;

public class TileFluidValve extends GenericTileValve {

    private boolean isLocked = false;

    public TileFluidValve(BlockPos pos, BlockState state) {
	super(ElectrodynamicsTiles.TILE_FLUIDVALVE.get(), pos, state);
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
	if (BlockEntityUtils.getRelativeSide(facing, INPUT_DIR.mappedDir) == side
		|| BlockEntityUtils.getRelativeSide(facing, OUTPUT_DIR.mappedDir) == side) {

	    BlockEntity relative = level.getBlockEntity(worldPosition.relative(side.getOpposite()));

	    if (relative == null)
		return CapabilityUtils.EMPTY_FLUID;

	    isLocked = true;

	    ResourceHandler<FluidResource> fluid = level.getCapability(Capabilities.Fluid.BLOCK, relative.getBlockPos(),
		    relative.getBlockState(), relative, side);

	    isLocked = false;

	    return fluid == null ? CapabilityUtils.EMPTY_FLUID : new CapDispatcher(fluid);
	}

	return null;
    }

    // MC 1.21.9+: the fluid capability is a ResourceHandler<FluidResource>; the
    // legacy
    // IFluidHandler surface (getTanks/fill/drain with FluidAction) no longer
    // exists.
    // The re-entrancy guards are preserved one-for-one: queries answer with an
    // empty
    // or single-slot sentinel while locked, and mutations pass the caller's
    // transaction
    // through so simulation stays a non-committed transaction.
    private class CapDispatcher implements ResourceHandler<FluidResource> {

	private final ResourceHandler<FluidResource> parent;

	private CapDispatcher(ResourceHandler<FluidResource> parent) {
	    this.parent = parent;
	}

	@Override
	public int size() {
	    if (isClosed || isLocked)
		return 1;
	    isLocked = true;
	    int tanks = parent.size();
	    isLocked = false;
	    return tanks;
	}

	@Override
	public FluidResource getResource(int index) {
	    if (isClosed || isLocked)
		return FluidResource.EMPTY;
	    isLocked = true;
	    FluidResource resource = parent.getResource(index);
	    isLocked = false;
	    return resource;
	}

	@Override
	public long getAmountAsLong(int index) {
	    if (isClosed || isLocked)
		return 0;
	    isLocked = true;
	    long amount = parent.getAmountAsLong(index);
	    isLocked = false;
	    return amount;
	}

	@Override
	public long getCapacityAsLong(int index, @SuppressWarnings("null") FluidResource resource) {
	    if (isClosed || isLocked)
		return 0;
	    isLocked = true;
	    long cap = parent.getCapacityAsLong(index, resource);
	    isLocked = false;
	    return cap;
	}

	@Override
	public boolean isValid(int index, @SuppressWarnings("null") FluidResource resource) {
	    if (isClosed || isLocked)
		return false;
	    isLocked = true;
	    boolean valid = parent.isValid(index, resource);
	    isLocked = false;
	    return valid;
	}

	@Override
	public int insert(int index, @SuppressWarnings("null") FluidResource resource, int amount, TransactionContext transaction) {
	    if (isClosed || isLocked)
		return 0;
	    isLocked = true;
	    int inserted = parent.insert(index, resource, amount, transaction);
	    isLocked = false;
	    return inserted;
	}

	@Override
	public int extract(int index, @SuppressWarnings("null") FluidResource resource, int amount, TransactionContext transaction) {
	    if (isClosed || isLocked)
		return 0;
	    isLocked = true;
	    int extracted = parent.extract(index, resource, amount, transaction);
	    isLocked = false;
	    return extracted;
	}

    }

}
