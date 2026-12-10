package electrodynamics.common.blockitem;

import java.util.HashSet;
import java.util.function.Consumer;

import electrodynamics.common.block.connect.BlockWire;
import electrodynamics.prefab.utilities.ElectroTextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.common.blockitem.BlockItemDescriptable;

public class BlockItemWire extends BlockItemDescriptable {

    private static HashSet<BlockItemWire> WIRES = new HashSet<>();

    private final BlockWire wire;

    public BlockItemWire(BlockWire wire, Properties builder, Holder<CreativeModeTab> creativeTab) {
	super(wire, builder, creativeTab);
	this.wire = wire;
	WIRES.add(this);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
	    Consumer<Component> tooltip, TooltipFlag flagIn) {
	super.appendHoverText(stack, context, display, tooltip, flagIn);
	tooltip.accept(ElectroTextUtils.tooltip("itemwire.resistance", ChatFormatter
		.getChatDisplayShort(wire.wire.getResistance(), DisplayUnits.RESISTANCE).withStyle(ChatFormatting.GRAY))
		.withStyle(ChatFormatting.DARK_GRAY));
	tooltip.accept(ElectroTextUtils.tooltip("itemwire.maxamps", ChatFormatter
		.getChatDisplayShort(wire.wire.getAmpacity(), DisplayUnits.AMPERE).withStyle(ChatFormatting.GRAY))
		.withStyle(ChatFormatting.DARK_GRAY));
	if (wire.wire.getInsulation().shockVoltage() == 0) {
	    tooltip.accept(ElectroTextUtils.tooltip("itemwire.info.uninsulated").withStyle(ChatFormatting.GRAY));
	} else {
	    tooltip.accept(
		    ElectroTextUtils
			    .tooltip("itemwire.info.insulationrating",
				    ChatFormatter.getChatDisplayShort(wire.wire.getInsulation().shockVoltage(),
					    DisplayUnits.VOLTAGE).withStyle(ChatFormatting.GRAY))
			    .withStyle(ChatFormatting.DARK_GRAY));
	}
	if (wire.wire.getInsulation().fireproof()) {
	    ElectroTextUtils.tooltip("itemwire.info.fireproof").withStyle(ChatFormatting.GRAY);
	}
	if (wire.wire.getWireClass().conductsRedstone()) {
	    ElectroTextUtils.tooltip("itemwire.info.redstone").withStyle(ChatFormatting.GRAY);
	}
    }

// PARKED: RegisterColorHandlersEvent.Item was removed in NeoForge 21.4 (MC 1.21.4).
// Replaced data-driven: the wire item ClientItem definitions carry constant
// minecraft:tint sources (white on layer 0, the wire colour on layer 1), written
// by ElectrodynamicsItemModelsProvider#tintWireLayer1 at datagen time.
//    @EventBusSubscriber(value = Dist.CLIENT, modid = Electrodynamics.ID)
//    private static class ColorHandler {

//	@SubscribeEvent
//	public static void registerColoredBlocks(RegisterColorHandlersEvent.Item event) {
//	    WIRES.forEach(item -> event.register((stack, index) -> {
//		if (index == 1)
//		    return item.wire.wire.getWireColor().getColor().color();
//		return Color.WHITE.color();
//	    }, item));
//	}

//    }
}
