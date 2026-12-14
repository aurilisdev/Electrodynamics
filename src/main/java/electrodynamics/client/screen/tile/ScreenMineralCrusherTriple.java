package electrodynamics.client.screen.tile;

import electrodynamics.common.inventory.container.tile.ContainerMineralCrusherTriple;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ScreenMineralCrusherTriple extends ScreenProcessorO2OTriple<ContainerMineralCrusherTriple> {

    public ScreenMineralCrusherTriple(ContainerMineralCrusherTriple container, Inventory playerInventory,
	    Component title) {
	super(container, playerInventory, title);
    }
}
