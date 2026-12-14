package electrodynamics.client.screen.tile;

import electrodynamics.common.inventory.container.tile.ContainerLathe;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ScreenLathe extends ScreenProcessorO2O<ContainerLathe> {

    public ScreenLathe(ContainerLathe container, Inventory playerInventory, Component title) {
	super(container, playerInventory, title);
    }
}
