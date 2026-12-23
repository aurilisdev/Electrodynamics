package electrodynamics.common.tile.pipelines.fluid;

import electrodynamics.common.block.subtype.SubtypeMachine;
import electrodynamics.common.inventory.container.tile.ContainerCreativeFluidSource;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import voltaic.api.fluid.PropertyFluidTank;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentFluidHandlerSimple;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.BlockEntityUtils;

public class TileCreativeFluidSource extends GenericTile {

    public TileCreativeFluidSource(BlockPos worldPos, BlockState blockState) {
	super(ElectrodynamicsTiles.TILE_CREATIVEFLUIDSOURCE.get(), worldPos, blockState);
	addComponent(new ComponentTickable(this).tickServer(this::tickServer));

	addComponent(new ComponentFluidHandlerSimple(128000, this, "")
		.setOutputDirections(BlockEntityUtils.MachineDirection.values()));
	addComponent(new ComponentInventory(this,
		ComponentInventory.InventoryBuilder.newInv().bucketInputs(1).bucketOutputs(1))
		// MC 1.21.9+: item capabilities resolve through ItemAccess, which rejects empty
		// stacks
		.valid((slot, stack, i) -> !stack.isEmpty()
			&& ItemAccess.forStack(stack).getCapability(Capabilities.Fluid.ITEM) != null));
	addComponent(new ComponentContainerProvider(SubtypeMachine.creativefluidsource.tag(), this)
		.createMenu((id, player) -> new ContainerCreativeFluidSource(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));
    }

    private void tickServer(Level level, ComponentTickable tick) {
	ComponentFluidHandlerSimple simple = (ComponentFluidHandlerSimple) requireComponent(
		IComponentType.FluidHandler);
	ComponentInventory inv = requireComponent(IComponentType.Inventory);

	ItemStack input = inv.getItem(0);
	ItemStack output = inv.getItem(1);

	simple.setFluid(new FluidStack(simple.getFluid().typeHolder(), simple.getCapacity()));

	if (!input.isEmpty()) {
	    // MC 1.21.9+: read the bucket's contents through ItemAccess instead of a
	    // simulated drain
	    ResourceHandler<FluidResource> handler = ItemAccess.forStack(input).getCapability(Capabilities.Fluid.ITEM);

	    if (handler != null && handler.size() > 0) {
		FluidResource resource = handler.getResource(0);
		if (!resource.isEmpty())
		    // MC 26.1: FluidResource#getHolder is gone; toStack carries the fluid
		    // and components over in one step.
		    simple.setFluid(resource.toStack(simple.getCapacity()));
	    }
	}

	if (!output.isEmpty()) {
	    ResourceHandler<FluidResource> handler = ItemAccess.forStack(output).getCapability(Capabilities.Fluid.ITEM);

	    if (handler != null && !simple.getFluid().isEmpty()) {
		FluidResource resource = FluidResource.of(simple.getFluid());
		try (Transaction transaction = Transaction.openRoot()) {
		    // A creative source never runs dry; the container's own capacity caps the
		    // insert
		    handler.insert(resource, simple.getFluidAmount(), transaction);
		    transaction.commit();
		}
		inv.setItem(1, output); // the committed item access mutates the stack in place
	    }
	}

	Direction facing = getFacing();

	for (Direction relative : simple.outputDirections) {
	    Direction direction = BlockEntityUtils.getRelativeSide(facing, relative.getOpposite());
	    BlockPos face = getBlockPos().relative(direction.getOpposite());
	    BlockEntity faceTile = level.getBlockEntity(face);

	    if (faceTile == null) {
		continue;
	    }

	    ResourceHandler<FluidResource> handler = level.getCapability(Capabilities.Fluid.BLOCK,
		    faceTile.getBlockPos(), faceTile.getBlockState(), faceTile, direction);

	    if (handler == null) {
		continue;
	    }

	    for (PropertyFluidTank fluidTank : simple.asArray()) {
		FluidStack fluid = fluidTank.getFluid();
		if (fluid.isEmpty())
		    continue;
		FluidResource resource = FluidResource.of(fluid);
		try (Transaction transaction = Transaction.openRoot()) {
		    handler.insert(resource, fluid.getAmount(), transaction);
		    transaction.commit();
		}
	    }
	}
    }

}
