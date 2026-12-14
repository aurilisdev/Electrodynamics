package electrodynamics.client.screen.tile;

import electrodynamics.common.inventory.container.tile.ContainerMineralCrusherDouble;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ScreenMineralCrusherDouble extends ScreenProcessorO2ODouble<ContainerMineralCrusherDouble> {

    public ScreenMineralCrusherDouble(ContainerMineralCrusherDouble container, Inventory playerInventory,
	    Component title) {
	super(container, playerInventory, title);
    }
}
