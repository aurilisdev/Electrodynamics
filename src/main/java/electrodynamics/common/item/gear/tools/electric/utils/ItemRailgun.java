package electrodynamics.common.item.gear.tools.electric.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import electrodynamics.prefab.utilities.ElectroTextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.neoforge.fluids.FluidStack;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.api.fluid.FluidStackComponent;
import voltaic.api.item.IItemTemperate;
import voltaic.common.tags.VoltaicTags;
import voltaic.prefab.item.ElectricItemProperties;
import voltaic.prefab.item.ItemElectric;
import voltaic.prefab.item.TemperateItemProperties;
import voltaic.prefab.utilities.VoltaicTextUtils;
import voltaic.prefab.utilities.math.Color;
import voltaic.registers.VoltaicDataComponentTypes;

public abstract class ItemRailgun extends ItemElectric implements IItemTemperate {

    private static final List<ItemRailgun> ITEMS = new ArrayList<>();

    public static final Color[] HEAT_COLORS = { new Color(183, 183, 183, 255), new Color(102, 0, 0, 255),
	    new Color(152, 1, 0, 255), new Color(204, 0, 1, 255), new Color(253, 51, 1, 255),
	    new Color(255, 102, 51, 255), new Color(254, 154, 100, 255), new Color(255, 203, 102, 255),
	    new Color(254, 204, 50, 255), new Color(255, 255, 101, 255), new Color(255, 255, 153, 255) };

    public static final int CAPACITY = 5000;

    private final TemperateItemProperties temperateProperties = new TemperateItemProperties();
    private double overheatTemperature = 0;
    private double tempThreshold = 0;
    private double tempPerTick = 0;

    public ItemRailgun(ElectricItemProperties properties, Holder<CreativeModeTab> creativeTab,
	    double overheatTemperature, double tempThreshold, double tempPerTick, Function<Item, Item> getBatteryItem) {
	super(properties, creativeTab, getBatteryItem);
	this.overheatTemperature = overheatTemperature;
	this.tempThreshold = tempThreshold;
	this.tempPerTick = tempPerTick;
	ITEMS.add(this);
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {

    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
	    Consumer<Component> tooltip, TooltipFlag flagIn) {
	super.appendHoverText(stack, context, display, tooltip, flagIn);
	tooltip.accept(ElectroTextUtils.tooltip("railguntemp", ChatFormatter
		.getChatDisplayShort(IItemTemperate.getTemperature(stack), DisplayUnits.TEMPERATURE_CELCIUS))
		.withStyle(ChatFormatting.YELLOW));
	tooltip.accept(ElectroTextUtils
		.tooltip("railgunmaxtemp",
			ChatFormatter.getChatDisplayShort(overheatTemperature, DisplayUnits.TEMPERATURE_CELCIUS))
		.withStyle(ChatFormatting.YELLOW));
	if (IItemTemperate.getTemperature(stack) >= getOverheatTemp()) {
	    tooltip.accept(
		    ElectroTextUtils.tooltip("railgunoverheat").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
	}
	FluidStack fluid = stack.getOrDefault(VoltaicDataComponentTypes.FLUID_STACK.get(),
		FluidStackComponent.EMPTY).fluid;
	tooltip.accept(VoltaicTextUtils.ratio(ChatFormatter.formatFluidMilibuckets(fluid.getAmount()),
		ChatFormatter.formatFluidMilibuckets(CAPACITY)).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void addCreativeModeItems(CreativeModeTab group, List<ItemStack> items) {
	List<ItemStack> superItems = new ArrayList<>();
	super.addCreativeModeItems(group, superItems);
	for (ItemStack stack : superItems) {
	    if (stack.getItem() instanceof ItemRailgun) {
		IItemTemperate.setTemperature(stack, 0);
	    }
	}
	items.addAll(superItems);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, @Nullable EquipmentSlot slot) {
	super.inventoryTick(stack, world, entity, slot);
	((ItemRailgun) stack.getItem()).loseHeat(stack, tempPerTick, 0.0, false);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
	return !oldStack.is(newStack.getItem());
    }

    public double getMaxTemp() {
	return overheatTemperature;
    }

    public double getOverheatTemp() {
	return overheatTemperature * tempThreshold;
    }

    @Override
    public TemperateItemProperties getTemperteProperties() {
	return temperateProperties;
    }

    public static Predicate<FluidStack> getPredicate() {
	return fluid -> fluid.getFluid().builtInRegistryHolder().is(VoltaicTags.Fluids.AMMONIA);
    }

// PARKED: RegisterColorHandlersEvent.Item was removed in NeoForge 21.4 (MC 1.21.4).
// Item tinting is now data-driven via net.minecraft.client.color.item.ItemTintSource;
// per-layer (index) tints have no direct equivalent. Redesign needed: custom
// ItemTintSource + client item model wiring + runtime verification.
//    @EventBusSubscriber(value = Dist.CLIENT, modid = Electrodynamics.ID)
//    private static class ColorHandler {

//	@SubscribeEvent
//	public static void registerColoredBlocks(RegisterColorHandlersEvent.Item event) {
//	    ITEMS.forEach(item -> event.register((stack, index) -> {

//		if (index != 1)
//		    return Color.WHITE.color();

//		double currHeat = IItemTemperate.getTemperature(stack);

//		if (currHeat <= 0)
//		    return HEAT_COLORS[0].color();

//		double maxHeat = item.getMaxTemp();

//		if (currHeat >= maxHeat)
//		    return HEAT_COLORS[HEAT_COLORS.length - 1].color();

//		double amtPerTier = maxHeat / (HEAT_COLORS.length - 1);

//		int threshold = (int) (currHeat / amtPerTier);

//		double amtNextTier = (currHeat - amtPerTier * threshold) / amtPerTier;

//		return HEAT_COLORS[threshold].blend(HEAT_COLORS[threshold + 1], amtNextTier).color();

//	    }, item));
//	}

//    }
}