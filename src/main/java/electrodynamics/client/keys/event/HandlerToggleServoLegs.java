package electrodynamics.client.keys.event;

import electrodynamics.client.keys.KeyBinds;
import electrodynamics.common.packet.types.server.PacketToggleOnServer;
import electrodynamics.common.packet.types.server.PacketToggleOnServer.Type;
import electrodynamics.registers.ElectrodynamicsItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import voltaic.client.event.AbstractKeyPressHandler;
import voltaic.prefab.utilities.ItemUtils;

public class HandlerToggleServoLegs extends AbstractKeyPressHandler {

    @Override
    public void handler(Key event, Minecraft minecraft) {
	Player player = minecraft.player;
	if (player == null)
	    return;

	if (KeyBinds.toggleServoLeggings.matches(event.getKey(), event.getScanCode())
		&& KeyBinds.toggleServoLeggings.isDown()) {
	    ItemStack legs = player.getItemBySlot(EquipmentSlot.LEGS);
	    if (ItemUtils.testItems(legs.getItem(), ElectrodynamicsItems.ITEM_SERVOLEGGINGS.get())
		    || ItemUtils.testItems(legs.getItem(), ElectrodynamicsItems.ITEM_COMBATLEGGINGS.get())) {
		ClientPacketDistributor.sendToServer(new PacketToggleOnServer(player.getUUID(), Type.SERVOLEGGINGS));
	    }
	}
    }

}
