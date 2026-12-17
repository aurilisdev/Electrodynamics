package electrodynamics.common.item.gear.armor.types;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import electrodynamics.Electrodynamics;
import electrodynamics.registers.ElectrodynamicsArmorMaterials;
import electrodynamics.registers.ElectrodynamicsCreativeTabs;
import electrodynamics.registers.ElectrodynamicsFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.fluid.FluidStackComponent;
import voltaic.common.item.gear.ItemVoltaicArmor;
import voltaic.common.tags.VoltaicTags;
import voltaic.prefab.utilities.VoltaicTextUtils;
import voltaic.registers.VoltaicDataComponentTypes;

public class ItemHydraulicBoots extends ItemVoltaicArmor {

    public static final EnumMap<ArmorType, Integer> DEFENSE_MAP = Util.make(new EnumMap<>(ArmorType.class), map -> {
	map.put(ArmorType.HELMET, 0);
	map.put(ArmorType.CHESTPLATE, 0);
	map.put(ArmorType.LEGGINGS, 0);
	map.put(ArmorType.BOOTS, 1);
    });
    public static final int MAX_CAPACITY = 2000;

    public static final Identifier TEXTURE_LOCATION = Electrodynamics
	    .rl("textures/model/armor/hydraulicboots.png");

    public ItemHydraulicBoots(String name) {
	// MC 1.21.4: items need their registry key on the properties for description
	// and model lookups
	super(ElectrodynamicsArmorMaterials.HYDRAULIC_BOOTS, ArmorType.BOOTS,
		new Item.Properties().stacksTo(1).setId(ResourceKey.create(Registries.ITEM, Electrodynamics.rl(name))),
		ElectrodynamicsCreativeTabs.MAIN);
    }

    @Override
    public void addCreativeModeItems(CreativeModeTab tab, List<ItemStack> items) {

	super.addCreativeModeItems(tab, items);

	ItemStack full = new ItemStack(this);

	// MC 1.21.9+: ItemAccess.forStack(...).getCapability(...) hands the fluid handler a copy of the
	// stack (ItemResource.toStack()), so setFluid never mutated `full`; it then collided with the empty
	// entry from super under NeoForge 21.11's duplicate creative-tab check. Set the fluid component
	// directly, exactly as RestrictedFluidHandlerItemStack.setFluid does, mirroring ItemCompositeArmor.
	full.set(VoltaicDataComponentTypes.FLUID_STACK,
		new FluidStackComponent(new FluidStack(ElectrodynamicsFluids.FLUID_HYDRAULIC, MAX_CAPACITY)));

	items.add(full);

    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
	    Consumer<Component> tooltip, TooltipFlag flagIn) {

	if (Capabilities.Fluid.ITEM == null) {

	    super.appendHoverText(stack, context, display, tooltip, flagIn);

	    return;

	}

	// ItemAccess.forStack throws on empty stacks; the old stack.getCapability tolerated them
	ResourceHandler<FluidResource> handler = stack.isEmpty() ? null
		: ItemAccess.forStack(stack).getCapability(Capabilities.Fluid.ITEM);

	if (handler == null) {

	    super.appendHoverText(stack, context, display, tooltip, flagIn);

	    return;

	}

	tooltip.accept(
		VoltaicTextUtils.ratio(ChatFormatter.formatFluidMilibuckets((int) handler.getAmountAsLong(0)),
			ChatFormatter.formatFluidMilibuckets(MAX_CAPACITY)).withStyle(ChatFormatting.GRAY));

	super.appendHoverText(stack, context, display, tooltip, flagIn);
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity,
	    Consumer<Item> onBroken) {
	return 0;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
	return staticIsBarVisible(stack);
    }

    protected static boolean staticIsBarVisible(ItemStack stack) {

	ResourceHandler<FluidResource> handler = stack.isEmpty() ? null
		: ItemAccess.forStack(stack).getCapability(Capabilities.Fluid.ITEM);

	if (handler == null)
	    return false;

	return !handler.getResource(0).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
	return staticGetBarWidth(stack);
    }

    protected static int staticGetBarWidth(ItemStack stack) {

	ResourceHandler<FluidResource> handler = stack.isEmpty() ? null
		: ItemAccess.forStack(stack).getCapability(Capabilities.Fluid.ITEM);

	if (handler == null)
	    return 13;

	// The tank is a single slot; capacity does not depend on the stored resource
	long capacity = handler.getCapacityAsLong(0, FluidResource.EMPTY);

	return (int) (13.0 * handler.getAmountAsLong(0) / capacity);

    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
	return !oldStack.is(newStack.getItem());
    }

    public static Predicate<FluidStack> getPredicate() {
	return fluid -> fluid.getFluid().builtInRegistryHolder().is(VoltaicTags.Fluids.HYDRAULIC_FLUID);
    }

    /*
     * public enum HydraulicBoots implements ICustomArmor { HYDRAULIC_BOOTS;
     * 
     * @Override public SoundEvent getEquipSound() { return
     * SoundEvents.ARMOR_EQUIP_IRON; }
     * 
     * @Override public String getName() { return References.ID +
     * ":hydraulic_boots"; }
     * 
     * @Override public float getToughness() { return 0.0F; }
     * 
     * @Override public float getKnockbackResistance() { return 0.0F; }
     * 
     * @Override public int getDurabilityForType(Type pType) { return 100; }
     * 
     * @Override public int getDefenseForType(Type pType) { return 1; }
     * 
     * }
     */

}
