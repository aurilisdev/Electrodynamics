package electrodynamics.client.keys.event;

import electrodynamics.client.keys.KeyBinds;
import electrodynamics.common.packet.types.server.PacketModeSwitchServer;
import electrodynamics.common.packet.types.server.PacketModeSwitchServer.Mode;
import electrodynamics.registers.ElectrodynamicsItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import voltaic.client.event.AbstractKeyPressHandler;
import voltaic.prefab.utilities.ItemUtils;

public class HandlerModeSwitchServoLegs extends AbstractKeyPressHandler {

    @Override
    public void handler(Key event, Minecraft minecraft) {
	Player player = minecraft.player;
	if (player == null)
	    return;

	if (KeyBinds.switchServoLeggingsMode.matches(event.getKey(), event.getScanCode())
		&& KeyBinds.switchServoLeggingsMode.isDown()) {
	    ItemStack legs = player.getItemBySlot(EquipmentSlot.LEGS);
	    if (ItemUtils.testItems(legs.getItem(), ElectrodynamicsItems.ITEM_SERVOLEGGINGS.get())
		    || ItemUtils.testItems(legs.getItem(), ElectrodynamicsItems.ITEM_COMBATLEGGINGS.get())) {
		ClientPacketDistributor.sendToServer(new PacketModeSwitchServer(player.getUUID(), Mode.SERVOLEGS));
	    }
	}
    }

}
