package electrodynamics.common.tile.pipelines.fluid;

import electrodynamics.common.block.subtype.SubtypeMachine;
import electrodynamics.common.inventory.container.tile.ContainerFluidVoid;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentFluidHandlerSimple;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.tile.types.GenericMaterialTile;
import voltaic.prefab.utilities.BlockEntityUtils;

public class TileFluidVoid extends GenericMaterialTile {

    public static final int CAPACITY = 128000;

    public static final int INPUT_SLOT = 0;

    public TileFluidVoid(BlockPos worldPos, BlockState blockState) {
	super(ElectrodynamicsTiles.TILE_FLUIDVOID.get(), worldPos, blockState);
	addComponent(new ComponentTickable(this).tickServer(this::tickServer));

	addComponent(new ComponentFluidHandlerSimple(CAPACITY, this, "")
		.setInputDirections(BlockEntityUtils.MachineDirection.values()));
	addComponent(new ComponentInventory(this, ComponentInventory.InventoryBuilder.newInv().bucketInputs(1))
		// MC 1.21.9+: item capabilities resolve through ItemAccess, which rejects empty
		// stacks
		.valid((slot, stack, i) -> !stack.isEmpty()
			&& ItemAccess.forStack(stack).getCapability(Capabilities.Fluid.ITEM) != null));
	addComponent(new ComponentContainerProvider(SubtypeMachine.fluidvoid.tag(), this)
		.createMenu((id, player) -> new ContainerFluidVoid(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));
    }

    private void tickServer(Level level, ComponentTickable tick) {
	ComponentInventory inv = requireComponent(IComponentType.Inventory);

	ComponentFluidHandlerSimple simple = requireComponent(IComponentType.FluidHandler);

	simple.drain(simple.getFluidAmount(), false);

	ItemStack input = inv.getItem(INPUT_SLOT);

	if (input.isEmpty())
	    return;

	ResourceHandler<FluidResource> handler = ItemAccess.forStack(input).getCapability(Capabilities.Fluid.ITEM);

	if (handler == null)
	    return;

	// The void discards whatever the container holds; find it first because extract
	// needs a resource
	FluidResource contained = FluidResource.EMPTY;
	for (int j = 0; j < handler.size(); j++) {
	    FluidResource resource = handler.getResource(j);
	    if (!resource.isEmpty()) {
		contained = resource;
		break;
	    }
	}

	if (!contained.isEmpty()) {
	    try (Transaction transaction = Transaction.openRoot()) {
		handler.extract(contained, Integer.MAX_VALUE, transaction);
		transaction.commit();
	    }
	}

	inv.setItem(INPUT_SLOT, input); // the committed item access mutates the stack in place
    }

}
