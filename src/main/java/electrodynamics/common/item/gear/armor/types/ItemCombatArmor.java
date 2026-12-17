package electrodynamics.common.item.gear.armor.types;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import electrodynamics.Electrodynamics;
import electrodynamics.prefab.utilities.ElectroTextUtils;
import electrodynamics.registers.ElectrodynamicsArmorMaterials;
import electrodynamics.registers.ElectrodynamicsFluids;
import electrodynamics.registers.ElectrodynamicsGases;
import electrodynamics.registers.ElectrodynamicsItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.api.fluid.FluidStackComponent;
import voltaic.api.gas.Gas;
import voltaic.api.gas.GasAction;
import voltaic.api.gas.GasStack;
import voltaic.api.gas.IGasHandlerItem;
import voltaic.api.item.IItemElectric;
import voltaic.common.item.gear.ItemVoltaicArmor;
import voltaic.common.tags.VoltaicTags;
import voltaic.prefab.item.ElectricItemProperties;
import voltaic.prefab.utilities.VoltaicTextUtils;
import voltaic.registers.VoltaicCapabilities;
import voltaic.registers.VoltaicDataComponentTypes;

public class ItemCombatArmor extends ItemVoltaicArmor implements IItemElectric {

    public static final int HELMET_CAPACITY = 5000;
    public static final int HELMET_MAX_TEMP = Gas.ROOM_TEMPERATURE;
    public static final int HELMET_MAX_PRESSURE = Gas.PRESSURE_AT_SEA_LEVEL;

    public static final int LEGGINGS_CAPACITY = 5000;
    public static final int LEGGINGS_MAX_TEMP = 500;
    public static final int LEGGINGS_MAX_PRESSURE = 4;

    public static final EnumMap<ArmorType, Integer> DEFENSE_MAP = Util.make(new EnumMap<>(ArmorType.class), map -> {
	map.put(ArmorType.HELMET, 6);
	map.put(ArmorType.CHESTPLATE, 12);
	map.put(ArmorType.LEGGINGS, 16);
	map.put(ArmorType.BOOTS, 6);
    });

    public static final Identifier ARMOR_TEXTURE_LOCATION = Electrodynamics
	    .rl("textures/model/armor/combatarmor.png");

    private final ElectricItemProperties properties;

    public static final float OFFSET = 0.2F;

    public ItemCombatArmor(Properties properties, ArmorType type, Holder<CreativeModeTab> creativeTab) {
	super(ElectrodynamicsArmorMaterials.COMBAT_ARMOR, type, properties, creativeTab);
	switch (type) {
	case HELMET, LEGGINGS:
	    this.properties = (ElectricItemProperties) properties;
	    break;
	default:
	    this.properties = new ElectricItemProperties();
	    break;
	}
    }

    @Override
    public void addCreativeModeItems(CreativeModeTab tab, List<ItemStack> items) {
	switch (getEquipmentSlot()) {
	case HEAD:
	    ItemStack empty = new ItemStack(this);
	    IItemElectric.setEnergyStored(empty, 0);
	    items.add(empty);

	    ItemStack charged = new ItemStack(this);
	    IItemElectric.setEnergyStored(charged, getMaximumCapacity(charged));
	    charged.set(VoltaicDataComponentTypes.GAS_STACK, new GasStack(ElectrodynamicsGases.OXYGEN.value(),
		    HELMET_CAPACITY, Gas.ROOM_TEMPERATURE, Gas.PRESSURE_AT_SEA_LEVEL));
	    items.add(charged);
	    break;
	case CHEST:
	    items.add(new ItemStack(this));
	    ItemStack full = new ItemStack(this);

	    GasStack gas = new GasStack(ElectrodynamicsGases.HYDROGEN.value(), ItemJetpack.MAX_CAPACITY,
		    Gas.ROOM_TEMPERATURE, Gas.PRESSURE_AT_SEA_LEVEL);

	    IGasHandlerItem handler = full.getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM);

	    if (handler == null)
		return;

	    handler.fill(gas, GasAction.EXECUTE);

	    full.set(VoltaicDataComponentTypes.PLATES, 2);

	    items.add(full);
	    break;
	case LEGS:
	    empty = new ItemStack(this);
	    IItemElectric.setEnergyStored(empty, 0);
	    items.add(empty);

	    charged = new ItemStack(this);
	    IItemElectric.setEnergyStored(charged, getMaximumCapacity(charged));
	    charged.set(VoltaicDataComponentTypes.GAS_STACK, new GasStack(ElectrodynamicsGases.ARGON.value(),
		    LEGGINGS_CAPACITY, Gas.ROOM_TEMPERATURE, Gas.PRESSURE_AT_SEA_LEVEL));
	    items.add(charged);
	    break;
	case FEET:
	    items.add(new ItemStack(this));

	    full = new ItemStack(this);

	    // MC 1.21.9+: ItemAccess.forStack(...).getCapability(...) hands the handler a copy of the stack
	    // (ItemResource.toStack()), so setFluid never mutated `full`; it then collided with the empty entry
	    // added above under NeoForge 21.11's duplicate creative-tab check. Set the fluid component
	    // directly, exactly as RestrictedFluidHandlerItemStack.setFluid does (mirrors ItemHydraulicBoots).
	    full.set(VoltaicDataComponentTypes.FLUID_STACK, new FluidStackComponent(new FluidStack(
		        ElectrodynamicsFluids.FLUID_HYDRAULIC, ItemHydraulicBoots.MAX_CAPACITY)));

	    items.add(full);

	    break;
	default:
	    break;
	}

    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
	    Consumer<Component> tooltips, TooltipFlag flagin) {
	super.appendHoverText(stack, context, display, tooltips, flagin);
	switch (((ItemVoltaicArmor) stack.getItem()).getEquipmentSlot()) {
	case HEAD:
	    tooltips.accept(ElectroTextUtils.tooltip("item.electric.info",
		    VoltaicTextUtils
			    .ratio(ChatFormatter.getChatDisplayShort(getJoulesStored(stack), DisplayUnits.JOULES),
				    ChatFormatter.getChatDisplayShort(getMaximumCapacity(stack), DisplayUnits.JOULES))
			    .withStyle(ChatFormatting.GRAY))
		    .withStyle(ChatFormatting.DARK_GRAY));
	    tooltips.accept(ElectroTextUtils.tooltip("item.electric.voltage",
		    ChatFormatter.getChatDisplayShort(properties.receive.getVoltage(), DisplayUnits.VOLTAGE)
			    .withStyle(ChatFormatting.GRAY))
		    .withStyle(ChatFormatting.DARK_GRAY));
	    ElectroTextUtils.addBatteryTooltip(stack, context, tooltips);
	    if (stack.getOrDefault(VoltaicDataComponentTypes.ON, false)) {
		tooltips.accept(ElectroTextUtils.tooltip("nightvisiongoggles.status")
			.withStyle(ChatFormatting.DARK_GRAY)
			.append(ElectroTextUtils.tooltip("nightvisiongoggles.on").withStyle(ChatFormatting.GREEN)));
	    } else {
		tooltips.accept(ElectroTextUtils.tooltip("nightvisiongoggles.status")
			.withStyle(ChatFormatting.DARK_GRAY)
			.append(ElectroTextUtils.tooltip("nightvisiongoggles.off").withStyle(ChatFormatting.RED)));
	    }
	    GasStack gas = stack.getOrDefault(VoltaicDataComponentTypes.GAS_STACK.get(), GasStack.EMPTY);
	    tooltips.accept(
		    VoltaicTextUtils
			    .ratio(ChatFormatter.formatFluidMilibuckets(gas.getAmount()),
				    ChatFormatter.formatFluidMilibuckets(HELMET_CAPACITY))
			    .withStyle(ChatFormatting.GRAY));
	    if (Minecraft.getInstance().hasShiftDown()) {
		tooltips.accept(ElectroTextUtils
			.tooltip("maxpressure",
				ChatFormatter.getChatDisplayShort(HELMET_MAX_PRESSURE, DisplayUnits.PRESSURE_ATM))
			.withStyle(ChatFormatting.GRAY));
		tooltips.accept(ElectroTextUtils
			.tooltip("maxtemperature",
				ChatFormatter.getChatDisplayShort(HELMET_MAX_TEMP, DisplayUnits.TEMPERATURE_KELVIN))
			.withStyle(ChatFormatting.GRAY));
	    }
	    break;
	case CHEST:
	    ItemJetpack.staticAppendHoverText(stack, context, tooltips, flagin);
	    ItemCompositeArmor.staticAppendHoverText(stack, context, tooltips, flagin);
	    break;
	case LEGS:
	    tooltips.accept(ElectroTextUtils.tooltip("item.electric.info",
		    VoltaicTextUtils
			    .ratio(ChatFormatter.getChatDisplayShort(getJoulesStored(stack), DisplayUnits.JOULES),
				    ChatFormatter.getChatDisplayShort(getMaximumCapacity(stack), DisplayUnits.JOULES))
			    .withStyle(ChatFormatting.GRAY))
		    .withStyle(ChatFormatting.DARK_GRAY));
	    tooltips.accept(ElectroTextUtils.tooltip("item.electric.voltage",
		    ChatFormatter.getChatDisplayShort(properties.receive.getVoltage(), DisplayUnits.VOLTAGE)
			    .withStyle(ChatFormatting.GRAY))
		    .withStyle(ChatFormatting.DARK_GRAY));
	    ItemServoLeggings.staticAppendTooltips(stack, context, tooltips, flagin);
	    gas = stack.getOrDefault(VoltaicDataComponentTypes.GAS_STACK.get(), GasStack.EMPTY);
	    tooltips.accept(
		    VoltaicTextUtils
			    .ratio(ChatFormatter.formatFluidMilibuckets(gas.getAmount()),
				    ChatFormatter.formatFluidMilibuckets(HELMET_CAPACITY))
			    .withStyle(ChatFormatting.GRAY));
	    if (Minecraft.getInstance().hasShiftDown()) {
		tooltips.accept(ElectroTextUtils
			.tooltip("maxpressure",
				ChatFormatter.getChatDisplayShort(LEGGINGS_MAX_PRESSURE, DisplayUnits.PRESSURE_ATM))
			.withStyle(ChatFormatting.GRAY));
		tooltips.accept(ElectroTextUtils
			.tooltip("maxtemperature",
				ChatFormatter.getChatDisplayShort(LEGGINGS_MAX_TEMP, DisplayUnits.TEMPERATURE_KELVIN))
			.withStyle(ChatFormatting.GRAY));
	    }
	    break;
	case FEET:
	    if (Capabilities.Fluid.ITEM == null)
		return;
	    ResourceHandler<FluidResource> handler = stack.isEmpty() ? null
		    : ItemAccess.forStack(stack).getCapability(Capabilities.Fluid.ITEM);

	    if (handler == null)
		return;

	    tooltips.accept(VoltaicTextUtils
		    .ratio(ChatFormatter.formatFluidMilibuckets((int) handler.getAmountAsLong(0)),
			    ChatFormatter.formatFluidMilibuckets(ItemHydraulicBoots.MAX_CAPACITY))
		    .withStyle(ChatFormatting.GRAY));
	    break;
	default:
	    break;
	}
    }

    @Override
    public void onWearingTick(ItemStack stack, Level level, Player player, @Nullable EquipmentSlot slot) {
	super.onWearingTick(stack, level, player, slot);
	ItemCombatArmor combat = (ItemCombatArmor) stack.getItem();
	switch (combat.getEquipmentSlot()) {
	case HEAD:
	    ItemNightVisionGoggles.wearingTick(stack, level, player);

	    if (player.getAirSupply() < player.getMaxAirSupply()) {
		GasStack oxygen = stack.getOrDefault(VoltaicDataComponentTypes.GAS_STACK, GasStack.EMPTY);
		if (!oxygen.isEmpty()) {
		    oxygen.shrink(1);
		    stack.set(VoltaicDataComponentTypes.GAS_STACK.get(), oxygen);
		    player.setAirSupply(player.getMaxAirSupply());
		}
	    }
	    break;
	case CHEST:
	    ItemJetpack.wearingTick(stack, level, player, OFFSET, true);
	    ItemJetpack.glideTick(stack, level, player);
	    break;
	case LEGS:
	    ItemServoLeggings.wearingTick(stack, level, player);
	    break;
	default:
	    break;
	}
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
	ItemCombatArmor combat = (ItemCombatArmor) stack.getItem();
	return switch (combat.getEquipmentSlot()) {
	case HEAD, LEGS -> getJoulesStored(stack) < getMaximumCapacity(stack);
	case CHEST -> ItemJetpack.staticIsBarVisible(stack);
	case FEET -> ItemHydraulicBoots.staticIsBarVisible(stack);
	default -> false;
	};
    }

    @Override
    public int getBarWidth(ItemStack stack) {
	ItemCombatArmor combat = (ItemCombatArmor) stack.getItem();
	return switch (combat.getEquipmentSlot()) {
	case HEAD, LEGS -> (int) Math.round(13.0f * getJoulesStored(stack) / getMaximumCapacity(stack));
	case CHEST -> ItemJetpack.staticGetBarWidth(stack);
	case FEET -> ItemHydraulicBoots.staticGetBarWidth(stack);
	default -> 0;
	};
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity,
	    Consumer<Item> onBroken) {
	return 0;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
	return !oldStack.is(newStack.getItem());
    }

    @Override
    public ElectricItemProperties getElectricProperties() {
	return properties;
    }

    // 1.21.4: canElytraFly/elytraFlightTick hooks removed; chest gliding runs
    // through the
    // GLIDER component (added at registration) plus ItemJetpack.glideTick below.

    @Override
    public Item getDefaultStorageBattery() {
	return switch (getEquipmentSlot()) {
	case HEAD, LEGS -> ElectrodynamicsItems.ITEM_BATTERY.get();
	default -> Items.AIR;
	};
    }

    public static Predicate<GasStack> getHelmetGasValidator() {
	return gas -> gas.is(VoltaicTags.Gases.OXYGEN);
    }

    public static Predicate<GasStack> getLeggingsGasValidator() {
	return gas -> gas.is(VoltaicTags.Gases.ARGON);
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action,
	    Player player, SlotAccess access) {

	if (getEquipmentSlot() == EquipmentSlot.CHEST || getEquipmentSlot() == EquipmentSlot.FEET
		|| !IItemElectric.overrideOtherStackedOnMe(stack, other, slot, action, player, access))
	    return super.overrideOtherStackedOnMe(stack, other, slot, action, player, access);

	return true;

    }

    // 1.21.4: the legacy Item.getArmorTexture override is gone; the combat armor
    // texture is
    // bound via IClientItemExtensions.getArmorTexture registered in
    // ElectrodynamicsClientRegister.
}
