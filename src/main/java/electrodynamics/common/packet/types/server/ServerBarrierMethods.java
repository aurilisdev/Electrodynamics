package electrodynamics.common.packet.types.server;

import java.util.UUID;

import electrodynamics.common.item.gear.armor.types.ItemNightVisionGoggles;
import electrodynamics.common.packet.NetworkHandler;
import electrodynamics.common.tile.electricitygrid.generators.TileCreativePowerSource;
import electrodynamics.registers.ElectrodynamicsItems;
import electrodynamics.registers.ElectrodynamicsSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import voltaic.api.item.IItemElectric;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.IPropertyHolderTile;
import voltaic.prefab.utilities.ItemUtils;
import voltaic.registers.VoltaicDataComponentTypes;

public class ServerBarrierMethods {

    public static void handleJetpackFlightServer(Level level, UUID playerId, boolean bool, double prevDeltaY) {
	ServerLevel serverLevel = (ServerLevel) level;
	Player player = serverLevel.getPlayerByUUID(playerId);
	if (player == null)
	    return;

	ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
	if (ItemUtils.testItems(chest.getItem(), ElectrodynamicsItems.ITEM_JETPACK.get())
		|| ItemUtils.testItems(chest.getItem(), ElectrodynamicsItems.ITEM_COMBATCHESTPLATE.get())) {
	    chest.set(VoltaicDataComponentTypes.USED, bool);
	    chest.set(VoltaicDataComponentTypes.HURT, false);
	    chest.set(VoltaicDataComponentTypes.DELTA_Y, prevDeltaY);
	}
    }

    public static void handleModeSwitchServer(Level level, UUID playerId, PacketModeSwitchServer.Mode mode) {
	ServerLevel serverLevel = (ServerLevel) level;
	ServerPlayer serverPlayer = (ServerPlayer) serverLevel.getPlayerByUUID(playerId);
	if (serverPlayer == null)
	    return;

	switch (mode) {
	case JETPACK:
	    ItemStack chest = serverPlayer.getItemBySlot(EquipmentSlot.CHEST);
	    if (ItemUtils.testItems(chest.getItem(), ElectrodynamicsItems.ITEM_JETPACK.get())
		    || ItemUtils.testItems(chest.getItem(), ElectrodynamicsItems.ITEM_COMBATCHESTPLATE.get())) {
		int curMode = chest.getOrDefault(VoltaicDataComponentTypes.MODE, 0);
		if (curMode < 3) {
		    curMode++;
		} else {
		    curMode = 0;
		}
		chest.set(VoltaicDataComponentTypes.MODE, curMode);
		playNotifySound(serverPlayer, ElectrodynamicsSounds.SOUND_JETPACKSWITCHMODE);
	    }
	    break;
	case SERVOLEGS:
	    ItemStack legs = serverPlayer.getItemBySlot(EquipmentSlot.LEGS);
	    if (ItemUtils.testItems(legs.getItem(), ElectrodynamicsItems.ITEM_SERVOLEGGINGS.get())
		    || ItemUtils.testItems(legs.getItem(), ElectrodynamicsItems.ITEM_COMBATLEGGINGS.get())) {
		int curMode = legs.getOrDefault(VoltaicDataComponentTypes.MODE, 0);
		if (curMode < 2) {
		    curMode++;
		} else {
		    curMode = 0;
		}
		legs.set(VoltaicDataComponentTypes.MODE, curMode);
		playNotifySound(serverPlayer, ElectrodynamicsSounds.SOUND_HYDRAULICBOOTS);
	    }
	    break;
	default:
	    break;
	}
    }

    public static void handlePlayerInformation(String name, String message) {
	NetworkHandler.playerInformation.put(name, message);
    }

    public static void handlePacketPowerSetting(int voltage, int power, BlockPos pos, Level level) {
	ServerLevel serverLevel = (ServerLevel) level;
	TileCreativePowerSource tile = (TileCreativePowerSource) serverLevel.getBlockEntity(pos);
	if (tile == null)
	    return;

	tile.voltage.setValue(voltage);
	tile.power.setValue(power);
    }

    public static void handleSendUpdatePropertiesServer(Level level, BlockPos tilePos, CompoundTag data, int index) {
	ServerLevel serverLevel = (ServerLevel) level;
	BlockEntity tile = serverLevel.getBlockEntity(tilePos);
	if (tile instanceof IPropertyHolderTile holder) {
	    holder.getPropertyManager().loadDataFromClient(serverLevel, index, data);
	}
    }

    public static void handleSwapBattery(Level level, UUID playerId) {
	ServerLevel serverLevel = (ServerLevel) level;
	Player player = serverLevel.getPlayerByUUID(playerId);
	if (player == null)
	    return;

	ItemStack handItem = player.getItemInHand(InteractionHand.MAIN_HAND);
	if (!handItem.isEmpty() && handItem.getItem() instanceof IItemElectric electric) {
	    electric.swapBatteryPackFirstItem(handItem, player);
	}
    }

    public static void handleToogleOnServer(Level level, UUID playerId, PacketToggleOnServer.Type type) {
	ServerLevel serverLevel = (ServerLevel) level;
	Player player = serverLevel.getPlayerByUUID(playerId);
	if (player == null)
	    return;

	switch (type) {
	case NVGS:
	    ItemStack playerHead = player.getItemBySlot(EquipmentSlot.HEAD);
	    if (ItemUtils.testItems(playerHead.getItem(), ElectrodynamicsItems.ITEM_NIGHTVISIONGOGGLES.get())
		    || ItemUtils.testItems(playerHead.getItem(), ElectrodynamicsItems.ITEM_COMBATHELMET.get())) {
		playerHead.set(VoltaicDataComponentTypes.ON,
			!playerHead.getOrDefault(VoltaicDataComponentTypes.ON, false));
		if (((IItemElectric) playerHead.getItem())
			.getJoulesStored(playerHead) >= ItemNightVisionGoggles.JOULES_PER_TICK) {
		    if (playerHead.getOrDefault(VoltaicDataComponentTypes.ON, false)) {
			playNotifySound(player, ElectrodynamicsSounds.SOUND_NIGHTVISIONGOGGLESON);
		    } else {
			playNotifySound(player, ElectrodynamicsSounds.SOUND_NIGHTVISIONGOGGLESOFF);
		    }
		}
	    }
	    break;
	case SERVOLEGGINGS:
	    ItemStack playerLegs = player.getItemBySlot(EquipmentSlot.LEGS);
	    if (ItemUtils.testItems(playerLegs.getItem(), ElectrodynamicsItems.ITEM_SERVOLEGGINGS.get())
		    || ItemUtils.testItems(playerLegs.getItem(), ElectrodynamicsItems.ITEM_COMBATLEGGINGS.get())) {
		playerLegs.set(VoltaicDataComponentTypes.ON,
			!playerLegs.getOrDefault(VoltaicDataComponentTypes.ON, false));
		playNotifySound(player, ElectrodynamicsSounds.SOUND_JETPACKSWITCHMODE);
	    }
	    break;
	default:
	    break;
	}
    }

    public static void handleUpdateCarriedItemServer(Level level, ItemStack carriedItem, BlockPos tilePos,
	    UUID playerId) {
	ServerLevel serverLevel = (ServerLevel) level;
	GenericTile tile = (GenericTile) serverLevel.getBlockEntity(tilePos);
	if (tile != null) {
	    tile.updateCarriedItemInContainer(carriedItem, playerId);
	}
    }

    public static void handleSeismicScanner(Level level, UUID playerId, PacketSeismicScanner.Type mode, int scannerMode,
	    int hand) {
	ServerLevel serverLevel = (ServerLevel) level;

	Player player = serverLevel.getPlayerByUUID(playerId);
	if (player == null)
	    return;
	ItemStack stack = player.getItemInHand(InteractionHand.values()[hand]);

	if (stack.isEmpty())
	    return;

	switch (mode) {

	case manualping:
	    stack.set(VoltaicDataComponentTypes.USED, true);

	    break;
	case switchsonarmode:
	    stack.set(VoltaicDataComponentTypes.ENUM, scannerMode);

	    break;

	}

    }

    // MC 1.21.9 removed Player#playNotifySound; deliver the positional sound packet
    // to just this player so only they hear the feedback, as before.
    private static void playNotifySound(Player player, Holder<SoundEvent> sound) {
	// The packet handlers look the player up by UUID, which hands back a Player;
	// on the server that is always a ServerPlayer.
	if (player instanceof ServerPlayer serverPlayer) {
	    serverPlayer.connection.send(new ClientboundSoundPacket(sound, SoundSource.PLAYERS, serverPlayer.getX(),
		    serverPlayer.getY(), serverPlayer.getZ(), 1.0F, 1.0F, serverPlayer.level().getRandom().nextLong()));
	}
    }
}
