package electrodynamics.common.packet.types.client;

import java.util.HashMap;
import java.util.Map;

import electrodynamics.common.packet.NetworkHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketSetClientCoalGenFuels implements CustomPacketPayload {

    public static final Identifier PACKET_SETCLIENTCOALGENFUELS_PACKETID = NetworkHandler
	    .id("packetsetclientcoalgenfuels");
    public static final Type<PacketSetClientCoalGenFuels> TYPE = new Type<>(PACKET_SETCLIENTCOALGENFUELS_PACKETID);
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetClientCoalGenFuels> CODEC = new StreamCodec<>() {

	// MC 26.3: entries now carry the server-resolved burn time next to the stack,
	// since clients cannot resolve COOKING_FUEL providers without a loot context.
	@Override
	public void encode(@SuppressWarnings("null") RegistryFriendlyByteBuf buf, @SuppressWarnings("null") PacketSetClientCoalGenFuels packet) {
	    buf.writeInt(packet.fuels.size());
	    for (Map.Entry<Item, Integer> entry : packet.fuels.entrySet()) {
		ItemStack.STREAM_CODEC.encode(buf, new ItemStack(entry.getKey()));
		buf.writeInt(entry.getValue());
	    }
	}

	@Override
	public PacketSetClientCoalGenFuels decode(@SuppressWarnings("null") RegistryFriendlyByteBuf buf) {
	    int count = buf.readInt();
	    HashMap<Item, Integer> fuels = new HashMap<>();
	    for (int i = 0; i < count; i++) {
		fuels.put(ItemStack.STREAM_CODEC.decode(buf).getItem(), buf.readInt());
	    }
	    return new PacketSetClientCoalGenFuels(fuels);
	}
    };
    private final Map<Item, Integer> fuels;

    public PacketSetClientCoalGenFuels(Map<Item, Integer> fuels) {
	this.fuels = fuels;
    }

    public static void handle(PacketSetClientCoalGenFuels message, IPayloadContext context) {
	ClientBarrierMethods.handlerClientCoalGenFuels(message.fuels);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
	return TYPE;
    }
}
