package electrodynamics.registers;

import electrodynamics.Electrodynamics;
import electrodynamics.common.item.gear.armor.types.ItemCombatArmor;
import electrodynamics.common.item.gear.armor.types.ItemHydraulicBoots;
import electrodynamics.common.item.gear.armor.types.ItemJetpack;
import electrodynamics.common.item.gear.tools.ItemCanister;
import electrodynamics.common.item.gear.tools.ItemPortableCylinder;
import electrodynamics.common.item.gear.tools.electric.ItemElectricDrill;
import electrodynamics.common.item.gear.tools.electric.ItemSeismicScanner;
import electrodynamics.common.item.gear.tools.electric.utils.ItemRailgun;
import electrodynamics.common.tile.electricitygrid.batteries.TileBatteryBox;
// PARKED: Mekanism - no 1.21.4+ build available.
// import electrodynamics.compatibility.mekanism.MekanismHandler;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import voltaic.Voltaic;
import voltaic.api.fluid.RestrictedFluidHandlerItemStack;
import voltaic.api.gas.GasHandlerItemStack;
import voltaic.api.item.CapabilityItemStackHandler;
import voltaic.common.item.ItemUpgrade;
import voltaic.prefab.item.CapabilityForgeEnergyItem;
import voltaic.prefab.tile.GenericTile;
import voltaic.registers.VoltaicCapabilities;
import voltaic.registers.VoltaicDataComponentTypes;

@EventBusSubscriber(modid = Electrodynamics.ID)
public class ElectrodynamicsCapabilities {

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {

	/* ITEMS */
	// Electric items
	event.registerItem(Capabilities.EnergyStorage.ITEM,
		(itemStack, context) -> !Voltaic.isForgeEnergyEnabled() ? null
			: new CapabilityForgeEnergyItem(itemStack, true, true),
		ElectrodynamicsItems.ITEM_BATTERY.get(), ElectrodynamicsItems.ITEM_LITHIUMBATTERY.get(),
		ElectrodynamicsItems.ITEM_CARBYNEBATTERY.get(), ElectrodynamicsItems.ITEM_ELECTRICDRILL.get(),
		ElectrodynamicsItems.ITEM_ELECTRICCHAINSAW.get(), ElectrodynamicsItems.ITEM_ELECTRICBATON.get(),
		ElectrodynamicsItems.ITEM_KINETICRAILGUN.get(), ElectrodynamicsItems.ITEM_PLASMARAILGUN.get(),
		ElectrodynamicsItems.ITEM_SEISMICSCANNER.get(), ElectrodynamicsItems.ITEM_MECHANIZEDCROSSBOW.get(),
		ElectrodynamicsItems.ITEM_NIGHTVISIONGOGGLES.get(), ElectrodynamicsItems.ITEM_SERVOLEGGINGS.get(),
		ElectrodynamicsItems.ITEM_COMBATHELMET.get(), ElectrodynamicsItems.ITEM_COMBATLEGGINGS.get());

	// Electric Drill

	event.registerItem(Capabilities.ItemHandler.ITEM,
		(itemStack, context) -> new CapabilityItemStackHandler(ItemElectricDrill.SLOT_COUNT, itemStack)
			//
			.setOnChange(onChangeWrapper -> {
			    //
			    int fortune = 0;
			    boolean silkTouch = false;
			    double speedBoost = 1;

			    for (ItemStack content : onChangeWrapper.capability().getItems()) {
				if (!content.isEmpty() && content.getItem() instanceof ItemUpgrade upgrade
					&& upgrade.subtype.isEmpty) {
				    for (int i = 0; i < content.getCount(); i++) {

					switch (upgrade.subtype) {

					case basicspeed:
					    speedBoost = Math.min(speedBoost * 1.5, Math.pow(1.5, 3));
					    break;
					case advancedspeed:
					    speedBoost = Math.min(speedBoost * 2.25, Math.pow(2.25, 3));
					    break;
					case fortune:
					    if (!silkTouch) {
						fortune = Math.min(fortune + 1, 9);
					    }
					    break;
					case silktouch:
					    if (fortune == 0) {
						silkTouch = true;
					    }
					    break;
					default:
					    break;
					}
				    }
				}
			    }

			    final int finalFortune = fortune;
			    final boolean finalSilkTouch = silkTouch;

			    onChangeWrapper.levelAccess().execute((level, pos) -> {

				ItemStack stack = onChangeWrapper.owner();

				// MC 1.21.4: vanilla enchantment constants are ResourceKeys, resolve the Holder
				// via the registry
				Holder<Enchantment> fortuneEnchantment = level.registryAccess()
					.lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.FORTUNE).orElseThrow();

				EnchantmentHelper.updateEnchantments(stack,
					enchantments -> enchantments.set(fortuneEnchantment, 0));
				EnchantmentHelper.updateEnchantments(stack,
					enchantments -> enchantments.set(fortuneEnchantment, finalFortune));

				Holder<Enchantment> silkTouchEnchantment = level.registryAccess()
					.lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.SILK_TOUCH)
					.orElseThrow();

				EnchantmentHelper.updateEnchantments(stack,
					enchantments -> enchantments.set(silkTouchEnchantment, 0));
				EnchantmentHelper.updateEnchantments(stack,
					enchantments -> enchantments.set(silkTouchEnchantment, finalSilkTouch ? 1 : 0));

			    });

			    onChangeWrapper.owner().set(VoltaicDataComponentTypes.SPEED, speedBoost);

			    double multiplier = 1;

			    if (silkTouch) {
				multiplier += 3;
			    }

			    if (fortune > 0) {
				multiplier += fortune;
			    }

			    onChangeWrapper.owner().set(VoltaicDataComponentTypes.POWER_USAGE,
				    ItemElectricDrill.POWER_USAGE * multiplier);

			}),
		ElectrodynamicsItems.ITEM_ELECTRICDRILL.get());

	// Seismic Scanner

	event.registerItem(Capabilities.ItemHandler.ITEM,
		(itemStack, context) -> new CapabilityItemStackHandler(ItemSeismicScanner.SLOT_COUNT, itemStack)
			.setOnChange(wrapper -> {
			    int range = 1;

			    for (ItemStack content : wrapper.capability().getItems()) {
				if (!content.isEmpty() && content.getItem() instanceof ItemUpgrade upgrade
					&& upgrade.subtype.isEmpty) {
				    for (int i = 0; i < content.getCount(); i++) {

					switch (upgrade.subtype) {

					case range:
					    range = Math.min(4, range + 1);
					    break;
					default:
					    break;
					}
				    }
				}
			    }

			    wrapper.owner().set(VoltaicDataComponentTypes.RANGE, range);
			}),
		ElectrodynamicsItems.ITEM_SEISMICSCANNER.get());

	// Reinforced Cannister

	event.registerItem(Capabilities.FluidHandler.ITEM,
		(itemStack, context) -> new RestrictedFluidHandlerItemStack.SwapEmpty(itemStack, itemStack,
			ItemCanister.MAX_FLUID_CAPACITY),
		ElectrodynamicsItems.ITEM_CANISTERREINFORCED.get());

	// Portable Cylinder

	event.registerItem(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM,
		(itemStack, context) -> new GasHandlerItemStack(itemStack, ItemPortableCylinder.MAX_GAS_CAPCITY,
			ItemPortableCylinder.MAX_TEMPERATURE, ItemPortableCylinder.MAX_PRESSURE),
		ElectrodynamicsItems.ITEM_PORTABLECYLINDER.get());

	// Jetpack

	event.registerItem(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM, (itemStack,
		context) -> new GasHandlerItemStack(itemStack, ItemJetpack.MAX_CAPACITY, ItemJetpack.MAX_TEMPERATURE,
			ItemJetpack.MAX_PRESSURE).setPredicate(ItemJetpack.getGasValidator()),
		ElectrodynamicsItems.ITEM_JETPACK.get());

	// Hydraulic Boots

	event.registerItem(Capabilities.FluidHandler.ITEM,
		(itemStack, context) -> new RestrictedFluidHandlerItemStack(itemStack, ItemHydraulicBoots.MAX_CAPACITY)
			.setValidator(ItemHydraulicBoots.getPredicate()),
		ElectrodynamicsItems.ITEM_HYDRAULICBOOTS.get());

	// Combat Helmet

	event.registerItem(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM,
		(itemStack,
			context) -> new GasHandlerItemStack(itemStack, ItemCombatArmor.HELMET_CAPACITY,
				ItemCombatArmor.HELMET_MAX_TEMP, ItemCombatArmor.HELMET_MAX_PRESSURE)
				.setPredicate(ItemCombatArmor.getHelmetGasValidator()),
		ElectrodynamicsItems.ITEM_COMBATHELMET.get());

	// Combat Chestplate

	event.registerItem(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM, (itemStack,
		context) -> new GasHandlerItemStack(itemStack, ItemJetpack.MAX_CAPACITY, ItemJetpack.MAX_TEMPERATURE,
			ItemJetpack.MAX_PRESSURE).setPredicate(ItemJetpack.getGasValidator()),
		ElectrodynamicsItems.ITEM_COMBATCHESTPLATE.get());

	// Combat Leggings

	event.registerItem(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM,
		(itemStack,
			context) -> new GasHandlerItemStack(itemStack, ItemCombatArmor.LEGGINGS_CAPACITY,
				ItemCombatArmor.LEGGINGS_MAX_TEMP, ItemCombatArmor.LEGGINGS_MAX_PRESSURE)
				.setPredicate(ItemCombatArmor.getLeggingsGasValidator()),
		ElectrodynamicsItems.ITEM_COMBATLEGGINGS.get());

	// Combat Boots

	event.registerItem(Capabilities.FluidHandler.ITEM,
		(itemStack, context) -> new RestrictedFluidHandlerItemStack(itemStack, ItemHydraulicBoots.MAX_CAPACITY)
			.setValidator(ItemHydraulicBoots.getPredicate()),
		ElectrodynamicsItems.ITEM_COMBATBOOTS.get());

	// Railguns

	event.registerItem(Capabilities.FluidHandler.ITEM,
		(itemStack, context) -> new RestrictedFluidHandlerItemStack(itemStack, ItemRailgun.CAPACITY)
			.setValidator(ItemRailgun.getPredicate()),
		ElectrodynamicsItems.ITEM_KINETICRAILGUN.get());
	event.registerItem(Capabilities.FluidHandler.ITEM,
		(itemStack, context) -> new RestrictedFluidHandlerItemStack(itemStack, ItemRailgun.CAPACITY)
			.setValidator(ItemRailgun.getPredicate()),
		ElectrodynamicsItems.ITEM_PLASMARAILGUN.get());

	/* TILES */

	ElectrodynamicsTiles.BLOCK_ENTITY_TYPES.getEntries().forEach(entry -> {
	    event.registerBlockEntity(VoltaicCapabilities.CAPABILITY_ELECTRODYNAMIC_BLOCK,
		    (BlockEntityType<? extends GenericTile>) entry.get(), GenericTile::getElectrodynamicCapability);
	    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,
		    (BlockEntityType<? extends GenericTile>) entry.get(), GenericTile::getFluidHandlerCapability);
	    event.registerBlockEntity(VoltaicCapabilities.CAPABILITY_GASHANDLER_BLOCK,
		    (BlockEntityType<? extends GenericTile>) entry.get(), GenericTile::getGasHandlerCapability);
	    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
		    (BlockEntityType<? extends GenericTile>) entry.get(), GenericTile::getItemHandlerCapability);
	});

	event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ElectrodynamicsTiles.TILE_BATTERYBOX.get(),
		TileBatteryBox::getFECapability);
	event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ElectrodynamicsTiles.TILE_LITHIUMBATTERYBOX.get(),
		TileBatteryBox::getFECapability);
	event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ElectrodynamicsTiles.TILE_CARBYNEBATTERYBOX.get(),
		TileBatteryBox::getFECapability);

	// PARKED: Mekanism - no 1.21.4+ build available. Restored with the dependency.
	// if (ModList.get().isLoaded(Voltaic.MEKANISM_ID)) {
	// MekanismHandler.registerCapabilities(event);
	// }

    }

}
