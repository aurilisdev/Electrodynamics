package electrodynamics.common.item.gear.tools;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import electrodynamics.prefab.utilities.ElectroTextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.api.gas.Gas;
import voltaic.api.gas.GasHandlerItemStack;
import voltaic.api.gas.GasStack;
import voltaic.api.gas.IGasHandlerItem;
import voltaic.api.inventory.InventoryTickConsumer;
import voltaic.common.item.ItemVoltaic;
import voltaic.prefab.utilities.VoltaicTextUtils;
import voltaic.registers.VoltaicCapabilities;
import voltaic.registers.VoltaicGases;

public class ItemPortableCylinder extends ItemVoltaic {

    public static final int MAX_GAS_CAPCITY = 5000;

    public static final int MAX_TEMPERATURE = 1000;
    public static final int MAX_PRESSURE = 1000;

    public static final List<InventoryTickConsumer> INVENTORY_TICK_CONSUMERS = new ArrayList<>();

    public ItemPortableCylinder(Properties properties, Holder<CreativeModeTab> creativeTab) {
	super(properties, creativeTab);
    }

    @Override
    public void addCreativeModeItems(CreativeModeTab group, List<ItemStack> items) {

	items.add(new ItemStack(this));

	VoltaicGases.GAS_REGISTRY.stream().forEach(gas -> {
	    if (gas.isEmpty())
		return;
	    ItemStack temp = new ItemStack(this);

	    IGasHandlerItem handler = temp.getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM);

	    if (handler == null)
		return;

	    GasHandlerItemStack cap = (GasHandlerItemStack) handler;

	    cap.setGas(new GasStack(gas, MAX_GAS_CAPCITY,
		    gas.getCondensationTemp() >= Gas.ROOM_TEMPERATURE ? gas.getCondensationTemp() + 1
			    : Gas.ROOM_TEMPERATURE,
		    Gas.PRESSURE_AT_SEA_LEVEL));

	    items.add(temp);
	});

    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, @Nullable EquipmentSlot slot) {
	super.inventoryTick(stack, world, entity, slot);
	INVENTORY_TICK_CONSUMERS.forEach(consumer -> consumer.apply(stack, world, entity, slot));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
	    Consumer<Component> tooltips, TooltipFlag isAdvanced) {

	IGasHandlerItem handler = stack.getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM);

	if (handler == null) {
	    super.appendHoverText(stack, context, display, tooltips, isAdvanced);
	    return;
	}

	GasStack gas = handler.getGasInTank(0);
	if (gas.isEmpty()) {
	    tooltips.accept(VoltaicTextUtils
		    .ratio(Component.literal("0"), ChatFormatter.formatFluidMilibuckets(MAX_GAS_CAPCITY))
		    .withStyle(ChatFormatting.DARK_GRAY));
	} else {
	    tooltips.accept(gas.getGas().getDescription().copy().withStyle(ChatFormatting.GRAY));
	    tooltips.accept(
		    VoltaicTextUtils
			    .ratio(ChatFormatter.formatFluidMilibuckets(gas.getAmount()),
				    ChatFormatter.formatFluidMilibuckets(MAX_GAS_CAPCITY))
			    .withStyle(ChatFormatting.DARK_GRAY));
	    tooltips.accept(ChatFormatter.getChatDisplayShort(gas.getTemperature(), DisplayUnits.TEMPERATURE_KELVIN)
		    .withStyle(ChatFormatting.DARK_GRAY));
	    tooltips.accept(ChatFormatter.getChatDisplayShort(gas.getPressure(), DisplayUnits.PRESSURE_ATM)
		    .withStyle(ChatFormatting.DARK_GRAY));
	}
	if (Minecraft.getInstance().hasShiftDown()) {
	    tooltips.accept(ElectroTextUtils
		    .tooltip("maxpressure", ChatFormatter.getChatDisplayShort(MAX_PRESSURE, DisplayUnits.PRESSURE_ATM))
		    .withStyle(ChatFormatting.GRAY));
	    tooltips.accept(ElectroTextUtils
		    .tooltip("maxtemperature",
			    ChatFormatter.getChatDisplayShort(MAX_TEMPERATURE, DisplayUnits.TEMPERATURE_KELVIN))
		    .withStyle(ChatFormatting.GRAY));
	}
	super.appendHoverText(stack, context, display, tooltips, isAdvanced);
    }

    @Override
    public int getBarWidth(ItemStack stack) {

	IGasHandlerItem handler = stack.getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM);

	if (handler == null)
	    return 13;

	return (int) (13.0 * handler.getGasInTank(0).getAmount() / handler.getTankCapacity(0));

    }

    @Override
    public boolean isBarVisible(ItemStack stack) {

	IGasHandlerItem handler = stack.getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM);

	if (handler == null)
	    return false;

	return !handler.getGasInTank(0).isEmpty();

    }

}
