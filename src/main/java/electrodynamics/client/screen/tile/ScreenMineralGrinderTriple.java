package electrodynamics.client.screen.tile;

import electrodynamics.common.inventory.container.tile.ContainerMineralGrinderTriple;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ScreenMineralGrinderTriple extends ScreenProcessorO2OTriple<ContainerMineralGrinderTriple> {

    public ScreenMineralGrinderTriple(ContainerMineralGrinderTriple container, Inventory playerInventory,
	    Component title) {
	super(container, playerInventory, title);
    }
}
