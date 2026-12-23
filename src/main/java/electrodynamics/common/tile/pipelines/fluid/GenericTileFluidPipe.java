package electrodynamics.common.tile.pipelines.fluid;

import java.util.Set;

import org.jspecify.annotations.Nullable;

import com.google.common.collect.Lists;
import com.google.common.collect.ObjectArrays;

import electrodynamics.common.network.type.FluidNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import voltaic.api.network.cable.type.IFluidPipe;
import voltaic.prefab.tile.types.GenericRefreshingConnectTile;

public abstract class GenericTileFluidPipe
	extends GenericRefreshingConnectTile<IFluidPipe, GenericTileFluidPipe, FluidNetwork> {

    private final ResourceHandler<FluidResource>[] handler = ObjectArrays.newArray(ResourceHandler.asClass(), 6);

    @Override
    @Nullable
    public ResourceHandler<FluidResource> getFluidHandlerCapability(@Nullable Direction side) {
	if (side == null)
	    return null;
	return handler[side.ordinal()];
    }

    protected GenericTileFluidPipe(BlockEntityType<?> tileEntityTypeIn, BlockPos pos, BlockState state) {
	super(tileEntityTypeIn, pos, state);
	for (Direction dir : Direction.values()) {
	    // The pipe stores nothing itself; this side handler routes anything inserted
	    // into the network.
	    handler[dir.ordinal()] = new ResourceHandler<>() {

		@Override
		public int size() {
		    return 1;
		}

		@Override
		public FluidResource getResource(int index) {
		    return FluidResource.EMPTY;
		}

		@Override
		public long getAmountAsLong(int index) {
		    return 0;
		}

		@Override
		public long getCapacityAsLong(int index, @SuppressWarnings("null") FluidResource resource) {
		    // Capacity is only a hint for callers; insert() decides what the pipe actually
		    // routes.
		    return 0;
		}

		@Override
		public boolean isValid(int index, @SuppressWarnings("null") FluidResource resource) {
		    return true;
		}

		@Override
		public int insert(int index, @SuppressWarnings("null") FluidResource resource, int amount, TransactionContext context) {
		    Level llevel = level;
		    if (llevel == null || amount <= 0 || resource.isEmpty())
			return 0;
		    return getNetwork()
			    .emit(resource.toStack(amount),
				    Lists.newArrayList(llevel.getBlockEntity(new BlockPos(worldPosition.getX(),
					    worldPosition.getY(), worldPosition.getZ()).relative(dir))),
				    false)
			    .getAmount();
		}

		@Override
		public int extract(int index, @SuppressWarnings("null") FluidResource resource, int amount, TransactionContext context) {
		    return 0;
		}
	    };
	}
    }

    @Override
    public FluidNetwork createNetworkFromNetworks(Set<FluidNetwork> fluidNetworks) {
	return new FluidNetwork(fluidNetworks);
    }

    @Override
    public FluidNetwork createNetworkFromConductors(Set<GenericTileFluidPipe> genericTileFluidPipes) {
	return new FluidNetwork(genericTileFluidPipes);
    }

    @Override
    public double getMaxTransfer() {
	return getCableType().getMaxTransfer();
    }

    @Override
    public void destroyViolently() {

    }
}
