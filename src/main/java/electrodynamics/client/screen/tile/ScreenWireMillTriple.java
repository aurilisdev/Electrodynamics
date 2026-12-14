package electrodynamics.client.screen.tile;

import electrodynamics.common.inventory.container.tile.ContainerWireMillTriple;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ScreenWireMillTriple extends ScreenProcessorO2OTriple<ContainerWireMillTriple> {

    public ScreenWireMillTriple(ContainerWireMillTriple container, Inventory playerInventory, Component title) {
	super(container, playerInventory, title);
    }
}
