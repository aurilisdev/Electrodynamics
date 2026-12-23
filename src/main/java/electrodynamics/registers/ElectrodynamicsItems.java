package electrodynamics.registers;

import java.util.ArrayList;
import java.util.List;

import electrodynamics.Electrodynamics;
import electrodynamics.common.block.subtype.SubtypeFluidPipe;
import electrodynamics.common.block.subtype.SubtypeGasPipe;
import electrodynamics.common.block.subtype.SubtypeGlass;
import electrodynamics.common.block.subtype.SubtypeMachine;
import electrodynamics.common.block.subtype.SubtypeOre;
import electrodynamics.common.block.subtype.SubtypeOreDeepslate;
import electrodynamics.common.block.subtype.SubtypeRawOreBlock;
import electrodynamics.common.block.subtype.SubtypeResourceBlock;
import electrodynamics.common.block.subtype.SubtypeWire;
import electrodynamics.common.blockitem.BlockItemFluidPipe;
import electrodynamics.common.blockitem.BlockItemGasPipe;
import electrodynamics.common.blockitem.BlockItemWire;
import electrodynamics.common.item.ItemCeramic;
import electrodynamics.common.item.ItemDrillHead;
import electrodynamics.common.item.gear.armor.types.ItemCombatArmor;
import electrodynamics.common.item.gear.armor.types.ItemCompositeArmor;
import electrodynamics.common.item.gear.armor.types.ItemHydraulicBoots;
import electrodynamics.common.item.gear.armor.types.ItemJetpack;
import electrodynamics.common.item.gear.armor.types.ItemNightVisionGoggles;
import electrodynamics.common.item.gear.armor.types.ItemRubberArmor;
import electrodynamics.common.item.gear.armor.types.ItemServoLeggings;
import electrodynamics.common.item.gear.tools.ItemCanister;
import electrodynamics.common.item.gear.tools.ItemMultimeter;
import electrodynamics.common.item.gear.tools.ItemPortableCylinder;
import electrodynamics.common.item.gear.tools.electric.ItemElectricBaton;
import electrodynamics.common.item.gear.tools.electric.ItemElectricChainsaw;
import electrodynamics.common.item.gear.tools.electric.ItemElectricDrill;
import electrodynamics.common.item.gear.tools.electric.ItemMechanizedCrossbow;
import electrodynamics.common.item.gear.tools.electric.ItemRailgunKinetic;
import electrodynamics.common.item.gear.tools.electric.ItemRailgunPlasma;
import electrodynamics.common.item.gear.tools.electric.ItemSeismicScanner;
import electrodynamics.common.item.subtype.SubtypeCeramic;
import electrodynamics.common.item.subtype.SubtypeChromotographyCard;
import electrodynamics.common.item.subtype.SubtypeCircuit;
import electrodynamics.common.item.subtype.SubtypeCrystal;
import electrodynamics.common.item.subtype.SubtypeDrillHead;
import electrodynamics.common.item.subtype.SubtypeDust;
import electrodynamics.common.item.subtype.SubtypeGear;
import electrodynamics.common.item.subtype.SubtypeImpureDust;
import electrodynamics.common.item.subtype.SubtypeIngot;
import electrodynamics.common.item.subtype.SubtypeNugget;
import electrodynamics.common.item.subtype.SubtypeOxide;
import electrodynamics.common.item.subtype.SubtypePlate;
import electrodynamics.common.item.subtype.SubtypeRawOre;
import electrodynamics.common.item.subtype.SubtypeRod;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import voltaic.Voltaic;
import voltaic.api.creativetab.CreativeTabSupplier;
import voltaic.api.registration.BulkDeferredHolder;
import voltaic.common.blockitem.BlockItemDescriptable;
import voltaic.common.item.ItemBoneMeal;
import voltaic.common.item.ItemVoltaic;
import voltaic.prefab.item.ElectricItemProperties;
import voltaic.prefab.item.ItemElectric;
import voltaic.prefab.utilities.object.TransferPack;

public class ElectrodynamicsItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Electrodynamics.ID);

    // MC 1.21.4: Item.Properties require the registry key for default description
    // id and model location.

    private static Item.Properties itemProps(String name) {

	return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Electrodynamics.rl(name)));

    }

    private static ElectricItemProperties electricProps(String name) {

	return (ElectricItemProperties) new ElectricItemProperties()

		.setId(ResourceKey.create(Registries.ITEM, Electrodynamics.rl(name)));

    }

    /* BLOCKS */
    public static final BulkDeferredHolder<Item, BlockItemDescriptable, SubtypeOre> ITEMS_ORE = new BulkDeferredHolder<>(
	    SubtypeOre.values(),
	    subtype -> ITEMS.register(subtype.tag(),
		    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCKS_ORE.getValue(subtype),
			    new Item.Properties(), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, BlockItemDescriptable, SubtypeOreDeepslate> ITEMS_DEEPSLATEORE = new BulkDeferredHolder<>(
	    SubtypeOreDeepslate.values(),
	    subtype -> ITEMS.register(subtype.tag(),
		    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCKS_DEEPSLATEORE.getValue(subtype),
			    new Item.Properties(), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, BlockItemDescriptable, SubtypeRawOreBlock> ITEMS_RAWOREBLOCK = new BulkDeferredHolder<>(
	    SubtypeRawOreBlock.values(),
	    subtype -> ITEMS.register(subtype.tag(),
		    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCKS_RAWORE.getValue(subtype),
			    new Item.Properties(), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, BlockItemDescriptable, SubtypeResourceBlock> ITEMS_RESOURCEBLOCK = new BulkDeferredHolder<>(
	    SubtypeResourceBlock.values(),
	    subtype -> ITEMS.register(subtype.tag(),
		    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCKS_RESOURCE.getValue(subtype),
			    new Item.Properties(), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, BlockItemDescriptable, SubtypeGlass> ITEMS_CUSTOMGLASS = new BulkDeferredHolder<>(
	    SubtypeGlass.values(),
	    subtype -> ITEMS.register(subtype.tag(),
		    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(subtype),
			    new Item.Properties(), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, BlockItemDescriptable, SubtypeMachine> ITEMS_MACHINE = new BulkDeferredHolder<>(
	    SubtypeMachine.values(), subtype -> {
		if (subtype == SubtypeMachine.downgradetransformer || subtype == SubtypeMachine.upgradetransformer
			|| subtype == SubtypeMachine.multimeterblock || subtype == SubtypeMachine.circuitbreaker
			|| subtype == SubtypeMachine.relay || subtype == SubtypeMachine.potentiometer
			|| subtype == SubtypeMachine.advanceddowngradetransformer
			|| subtype == SubtypeMachine.advancedupgradetransformer
			|| subtype == SubtypeMachine.circuitmonitor || subtype == SubtypeMachine.currentregulator)
		    return ITEMS.register(subtype.tag(),
			    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(subtype),
				    new Item.Properties(),
				    subtype.showInItemGroup() ? ElectrodynamicsCreativeTabs.GRID : null));
		return ITEMS.register(subtype.tag(),
			() -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(subtype),
				new Item.Properties(),
				subtype.showInItemGroup() ? ElectrodynamicsCreativeTabs.MAIN : null));

	    });

    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_CHEMICALREACTOR = ITEMS.register(
	    "chemicalreactor", () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCK_CHEMICALREACTOR.get(),
		    new Item.Properties().stacksTo(64), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_ROTARYUNIFIER = ITEMS.register("rotaryunifier",
	    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCK_ROTARYUNIFIER.get(), new Item.Properties(),
		    ElectrodynamicsCreativeTabs.MAIN) {
		@Override
		public boolean isAllowedInCreativeTab(CreativeModeTab tab) {
		    if (ModList.get().isLoaded(Voltaic.MEKANISM_ID))
			return super.isAllowedInCreativeTab(tab);
		    return false;
		}
	    });
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_STEELSCAFFOLD = ITEMS.register("steelscaffold",
	    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCK_STEELSCAFFOLDING.get(),
		    new Item.Properties().stacksTo(64), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_FRAME = ITEMS.register("frame",
	    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCK_FRAME.get(), new Item.Properties().stacksTo(64),
		    null));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_FRAMECORNER = ITEMS.register("framecorner",
	    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCK_FRAME_CORNER.get(),
		    new Item.Properties().stacksTo(64), null));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_LOGISTICALMANAGER = ITEMS.register(
	    "logisticalmanager", () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCK_LOGISTICALMANAGER.get(),
		    new Item.Properties(), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_SEISMICMARKER = ITEMS.register("seismicmarker",
	    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCK_SEISMICMARKER.get(), new Item.Properties(),
		    ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_COMPRESSOR = ITEMS.register("compressor",
	    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCK_COMPRESSOR.get(), new Item.Properties(),
		    ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_DECOMPRESSOR = ITEMS.register("decompressor",
	    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCK_DECOMPRESSOR.get(), new Item.Properties(),
		    ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_ADVANCEDCOMPRESSOR = ITEMS.register(
	    "advancedcompressor", () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCK_ADVANCEDCOMPRESSOR.get(),
		    new Item.Properties(), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_ADVANCEDDECOMPRESSOR = ITEMS.register(
	    "advanceddecompressor",
	    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCK_ADVANCEDDECOMPRESSOR.get(),
		    new Item.Properties(), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_THERMOELECTRIC_MANIPULATOR = ITEMS.register(
	    "thermoelectricmanipulator",
	    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCK_THERMOELECTRICMANIPULATOR.get(),
		    new Item.Properties(), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_ADVANCED_THERMOELECTRIC_MANIPULATOR = ITEMS
	    .register("advancedthermoelectricmanipulator",
		    () -> new BlockItemDescriptable(
			    ElectrodynamicsBlocks.BLOCK_ADVANCED_THERMOELECTRICMANIPULATOR.get(), new Item.Properties(),
			    ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_COMPRESSOR_ADDONTANK = ITEMS.register(
	    "compressoraddontank",
	    () -> new BlockItemDescriptable(ElectrodynamicsBlocks.BLOCK_COMPRESSOR_ADDONTANK.get(),
		    new Item.Properties(), ElectrodynamicsCreativeTabs.MAIN));
    public static final BulkDeferredHolder<Item, BlockItemWire, SubtypeWire> ITEMS_WIRE = new BulkDeferredHolder<>(
	    SubtypeWire.values(),
	    subtype -> ITEMS.register(subtype.tag(),
		    () -> new BlockItemWire(ElectrodynamicsBlocks.BLOCKS_WIRE.getValue(subtype), new Item.Properties(),
			    ElectrodynamicsCreativeTabs.GRID)));
    public static final BulkDeferredHolder<Item, BlockItemFluidPipe, SubtypeFluidPipe> ITEMS_PIPE = new BulkDeferredHolder<>(
	    SubtypeFluidPipe.values(),
	    subtype -> ITEMS.register(subtype.tag(),
		    () -> new BlockItemFluidPipe(ElectrodynamicsBlocks.BLOCKS_FLUIDPIPE.getValue(subtype),
			    new Item.Properties(), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, BlockItemGasPipe, SubtypeGasPipe> ITEMS_GASPIPE = new BulkDeferredHolder<>(
	    SubtypeGasPipe.values(),
	    subtype -> ITEMS.register(subtype.tag(),
		    () -> new BlockItemGasPipe(ElectrodynamicsBlocks.BLOCKS_GASPIPE.getValue(subtype),
			    new Item.Properties(), ElectrodynamicsCreativeTabs.MAIN)));

    /* ITEMS */

    public static final BulkDeferredHolder<Item, ItemVoltaic, SubtypeRawOre> ITEMS_RAWORE = new BulkDeferredHolder<>(
	    SubtypeRawOre.values(), subtype -> ITEMS.register(subtype.tag(),
		    () -> new ItemVoltaic(itemProps(subtype.tag()), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, ItemVoltaic, SubtypeIngot> ITEMS_INGOT = new BulkDeferredHolder<>(
	    SubtypeIngot.values(), subtype -> ITEMS.register(subtype.tag(),
		    () -> new ItemVoltaic(itemProps(subtype.tag()), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, ItemVoltaic, SubtypeNugget> ITEMS_NUGGET = new BulkDeferredHolder<>(
	    SubtypeNugget.values(), subtype -> ITEMS.register(subtype.tag(),
		    () -> new ItemVoltaic(itemProps(subtype.tag()), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, ItemVoltaic, SubtypeDust> ITEMS_DUST = new BulkDeferredHolder<>(
	    SubtypeDust.values(), subtype -> ITEMS.register(subtype.tag(),
		    () -> new ItemVoltaic(itemProps(subtype.tag()), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, ItemVoltaic, SubtypeImpureDust> ITEMS_IMPUREDUST = new BulkDeferredHolder<>(
	    SubtypeImpureDust.values(), subtype -> ITEMS.register(subtype.tag(),
		    () -> new ItemVoltaic(itemProps(subtype.tag()), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, ItemVoltaic, SubtypeCrystal> ITEMS_CRYSTAL = new BulkDeferredHolder<>(
	    SubtypeCrystal.values(), subtype -> ITEMS.register(subtype.tag(),
		    () -> new ItemVoltaic(itemProps(subtype.tag()), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, ItemVoltaic, SubtypeOxide> ITEMS_OXIDE = new BulkDeferredHolder<>(
	    SubtypeOxide.values(), subtype -> ITEMS.register(subtype.tag(),
		    () -> new ItemVoltaic(itemProps(subtype.tag()), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, ItemVoltaic, SubtypeGear> ITEMS_GEAR = new BulkDeferredHolder<>(
	    SubtypeGear.values(), subtype -> ITEMS.register(subtype.tag(),
		    () -> new ItemVoltaic(itemProps(subtype.tag()), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, ItemVoltaic, SubtypePlate> ITEMS_PLATE = new BulkDeferredHolder<>(
	    SubtypePlate.values(), subtype -> ITEMS.register(subtype.tag(),
		    () -> new ItemVoltaic(itemProps(subtype.tag()), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, ItemVoltaic, SubtypeCircuit> ITEMS_CIRCUIT = new BulkDeferredHolder<>(
	    SubtypeCircuit.values(), subtype -> ITEMS.register(subtype.tag(),
		    () -> new ItemVoltaic(itemProps(subtype.tag()), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, ItemVoltaic, SubtypeRod> ITEMS_ROD = new BulkDeferredHolder<>(
	    SubtypeRod.values(), subtype -> ITEMS.register(subtype.tag(),
		    () -> new ItemVoltaic(itemProps(subtype.tag()), ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, ItemVoltaic, SubtypeChromotographyCard> ITEMS_CHROMOTOGRAPHYCARD = new BulkDeferredHolder<>(
	    SubtypeChromotographyCard.values(), subtype -> ITEMS.register(subtype.tag(),
		    () -> new ItemVoltaic(itemProps(subtype.tag()), ElectrodynamicsCreativeTabs.MAIN)));
    // public static final BulkDeferredHolder<Item, ItemUpgrade, SubtypeItemUpgrade>
    // ITEMS_UPGRADE = new BulkDeferredHolder<>(SubtypeItemUpgrade.values(), subtype
    // -> ITEMS.register(subtype.tag(), () -> new ItemUpgrade(new Item.Properties(),
    // subtype, ElectrodynamicsCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, ItemCeramic, SubtypeCeramic> ITEMS_CERAMIC = new BulkDeferredHolder<>(
	    SubtypeCeramic.values(), subtype -> ITEMS.register(subtype.tag(), () -> new ItemCeramic(subtype)));
    public static final BulkDeferredHolder<Item, ItemDrillHead, SubtypeDrillHead> ITEMS_DRILLHEAD = new BulkDeferredHolder<>(
	    SubtypeDrillHead.values(), subtype -> ITEMS.register(subtype.tag(), () -> new ItemDrillHead(subtype)));

    public static final DeferredHolder<Item, ItemVoltaic> ITEM_COAL_COKE = ITEMS
	    .register("coalcoke",
		    () -> new ItemVoltaic(
			    itemProps("coalcoke").component(DataComponents.COOKING_FUEL,
				    new CookingFuel(new ResolvableInt.Constant(3200),
					    ResolvableFloat
						    .fromKey(ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER))),
			    ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemVoltaic> ITEM_SLAG = ITEMS.register("slag",
	    () -> new ItemVoltaic(itemProps("slag"), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemVoltaic> ITEM_SHEETPLASTIC = ITEMS.register("sheetplastic",
	    () -> new ItemVoltaic(itemProps("sheetplastic").stacksTo(64), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemVoltaic> ITEM_RAWCOMPOSITEPLATING = ITEMS.register(
	    "compositeplatingraw",
	    () -> new ItemVoltaic(itemProps("compositeplatingraw").stacksTo(64), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemVoltaic> ITEM_COMPOSITEPLATING = ITEMS.register("compositeplating",
	    () -> new ItemVoltaic(itemProps("compositeplating").stacksTo(64), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemBoneMeal> ITEM_MOLYBDENUMFERTILIZER = ITEMS.register(
	    "molybdenumfertilizer",
	    () -> new ItemBoneMeal(itemProps("molybdenumfertilizer").stacksTo(64), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemVoltaic> ITEM_INSULATION = ITEMS.register("insulation",
	    () -> new ItemVoltaic(itemProps("insulation"), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemVoltaic> ITEM_CERAMICINSULATION = ITEMS.register("insulationceramic",
	    () -> new ItemVoltaic(itemProps("insulationceramic"), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemVoltaic> ITEM_COIL = ITEMS.register("coil",
	    () -> new ItemVoltaic(itemProps("coil"), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemVoltaic> ITEM_LAMINATEDCOIL = ITEMS.register("laminatedcoil",
	    () -> new ItemVoltaic(itemProps("laminatedcoil"), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemVoltaic> ITEM_TITANIUM_COIL = ITEMS.register("titaniumheatcoil",
	    () -> new ItemVoltaic(itemProps("titaniumheatcoil"), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemVoltaic> ITEM_MOTOR = ITEMS.register("motor",
	    () -> new ItemVoltaic(itemProps("motor"), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemVoltaic> ITEM_SOLARPANELPLATE = ITEMS.register("solarpanelplate",
	    () -> new ItemVoltaic(itemProps("solarpanelplate"), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemVoltaic> ITEM_PLASTIC_FIBERS = ITEMS.register("plasticfibers",
	    () -> new ItemVoltaic(itemProps("plasticfibers").stacksTo(64), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemVoltaic> ITEM_MECHANICALVALVE = ITEMS.register("mechanicalvalve",
	    () -> new ItemVoltaic(itemProps("mechanicalvalve").stacksTo(64), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemVoltaic> ITEM_PRESSUREGAGE = ITEMS.register("pressuregauge",
	    () -> new ItemVoltaic(itemProps("pressuregauge").stacksTo(64), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemVoltaic> ITEM_FIBERGLASSSHEET = ITEMS.register("fiberglasssheet",
	    () -> new ItemVoltaic(itemProps("fiberglasssheet").stacksTo(64), ElectrodynamicsCreativeTabs.MAIN));

    public static final DeferredHolder<Item, ItemVoltaic> ITEM_BATTERY = ITEMS.register("battery",
	    () -> new ItemElectric(
		    (ElectricItemProperties) electricProps("battery").capacity(1666666.66667)
			    .extract(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120))
			    .receive(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120))
			    .setIsEnergyStorageOnly().stacksTo(1),
		    ElectrodynamicsCreativeTabs.MAIN, item -> Items.AIR));
    public static final DeferredHolder<Item, ItemElectric> ITEM_LITHIUMBATTERY = ITEMS.register("lithiumbattery",
	    () -> new ItemElectric(
		    (ElectricItemProperties) electricProps("lithiumbattery").capacity(4 * 1666666.66667)
			    .extract(TransferPack.joulesVoltage(4 * 1666666.66667 / (120.0 * 20.0), 240))
			    .receive(TransferPack.joulesVoltage(4 * 1666666.66667 / (120.0 * 20.0), 240))
			    .setIsEnergyStorageOnly().stacksTo(1),
		    ElectrodynamicsCreativeTabs.MAIN, item -> Items.AIR));
    public static final DeferredHolder<Item, ItemElectric> ITEM_CARBYNEBATTERY = ITEMS.register("carbynebattery",
	    () -> new ItemElectric(
		    (ElectricItemProperties) electricProps("carbynebattery").capacity(8 * 1666666.66667)
			    .extract(TransferPack.joulesVoltage(8 * 1666666.66667 / (120.0 * 20.0), 480))
			    .receive(TransferPack.joulesVoltage(8 * 1666666.66667 / (120.0 * 20.0), 480))
			    .setIsEnergyStorageOnly().stacksTo(1),
		    ElectrodynamicsCreativeTabs.MAIN, item -> Items.AIR));

    public static final DeferredHolder<Item, ItemMultimeter> ITEM_MULTIMETER = ITEMS.register("multimeter",
	    () -> new ItemMultimeter(itemProps("multimeter").stacksTo(1), ElectrodynamicsCreativeTabs.MAIN));

    public static final DeferredHolder<Item, ItemElectricDrill> ITEM_ELECTRICDRILL = ITEMS.register("electricdrill",
	    () -> new ItemElectricDrill(
		    (ElectricItemProperties) electricProps("electricdrill").capacity(1666666.66667)
			    .extract(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120))
			    .receive(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120)).stacksTo(1),
		    ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemElectricChainsaw> ITEM_ELECTRICCHAINSAW = ITEMS.register(
	    "electricchainsaw",
	    () -> new ItemElectricChainsaw(
		    (ElectricItemProperties) electricProps("electricchainsaw").capacity(1666666.66667)
			    .extract(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120))
			    .receive(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120)).stacksTo(1),
		    ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemElectricBaton> ITEM_ELECTRICBATON = ITEMS.register("electricbaton",
	    () -> new ItemElectricBaton(
		    (ElectricItemProperties) electricProps("electricbaton").capacity(1666666.66667 * 4)
			    .extract(TransferPack.joulesVoltage(4 * 1666666.66667 / (120.0 * 20.0), 240))
			    .receive(TransferPack.joulesVoltage(4 * 1666666.66667 / (120.0 * 20.0), 240)).stacksTo(1),
		    ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemRailgunKinetic> ITEM_KINETICRAILGUN = ITEMS
	    .register("railgunkinetic",
		    () -> new ItemRailgunKinetic((ElectricItemProperties) electricProps("railgunkinetic")
			    .capacity(1666666.66667 * 4).extract(TransferPack.joulesVoltage(4 * 1666666.66667, 240))
			    .receive(TransferPack.joulesVoltage(4 * 1666666.66667 / (120.0 * 20.0), 240)).stacksTo(1),
			    ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemRailgunPlasma> ITEM_PLASMARAILGUN = ITEMS
	    .register("railgunplasma",
		    () -> new ItemRailgunPlasma((ElectricItemProperties) electricProps("railgunplasma")
			    .capacity(1666666.66667 * 8).extract(TransferPack.joulesVoltage(8 * 1666666.66667, 480))
			    .receive(TransferPack.joulesVoltage(8 * 1666666.66667 / (120.0 * 20.0), 480)).stacksTo(1),
			    ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemSeismicScanner> ITEM_SEISMICSCANNER = ITEMS.register("seismicscanner",
	    () -> new ItemSeismicScanner(
		    (ElectricItemProperties) electricProps("seismicscanner").capacity(1666666.66667)
			    .extract(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120))
			    .receive(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120)).stacksTo(1),
		    ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemMechanizedCrossbow> ITEM_MECHANIZEDCROSSBOW = ITEMS.register(
	    "mechanizedcrossbow",
	    () -> new ItemMechanizedCrossbow(
		    (ElectricItemProperties) electricProps("mechanizedcrossbow").capacity(1666666.66667)
			    .extract(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120))
			    .receive(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120)).stacksTo(1),
		    ElectrodynamicsCreativeTabs.MAIN));

    public static final DeferredHolder<Item, ItemCompositeArmor> ITEM_COMPOSITEHELMET = ITEMS
	    .register("compositearmorhelmet", () -> new ItemCompositeArmor(ArmorType.HELMET, "compositearmorhelmet"));
    public static final DeferredHolder<Item, ItemCompositeArmor> ITEM_COMPOSITECHESTPLATE = ITEMS.register(
	    "compositearmorchestplate", () -> new ItemCompositeArmor(ArmorType.CHESTPLATE, "compositearmorchestplate"));
    public static final DeferredHolder<Item, ItemCompositeArmor> ITEM_COMPOSITELEGGINGS = ITEMS.register(
	    "compositearmorleggings", () -> new ItemCompositeArmor(ArmorType.LEGGINGS, "compositearmorleggings"));
    public static final DeferredHolder<Item, ItemCompositeArmor> ITEM_COMPOSITEBOOTS = ITEMS
	    .register("compositearmorboots", () -> new ItemCompositeArmor(ArmorType.BOOTS, "compositearmorboots"));

    public static final DeferredHolder<Item, ItemRubberArmor> ITEM_RUBBERBOOTS = ITEMS.register("rubberboots",
	    () -> new ItemRubberArmor(ArmorType.BOOTS, itemProps("rubberboots").stacksTo(1).durability(100000),
		    ElectrodynamicsCreativeTabs.MAIN));

    public static final DeferredHolder<Item, ItemNightVisionGoggles> ITEM_NIGHTVISIONGOGGLES = ITEMS.register(
	    "nightvisiongoggles",
	    () -> new ItemNightVisionGoggles(
		    (ElectricItemProperties) electricProps("nightvisiongoggles").capacity(1666666.66667)
			    .extract(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120))
			    .receive(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120)).stacksTo(1),
		    ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemHydraulicBoots> ITEM_HYDRAULICBOOTS = ITEMS.register("hydraulicboots",
	    () -> new ItemHydraulicBoots("hydraulicboots"));
    public static final DeferredHolder<Item, ItemJetpack> ITEM_JETPACK = ITEMS.register("jetpack",
	    () -> new ItemJetpack("jetpack"));
    public static final DeferredHolder<Item, ItemServoLeggings> ITEM_SERVOLEGGINGS = ITEMS.register("servoleggings",
	    () -> new ItemServoLeggings((ElectricItemProperties) electricProps("servoleggings").capacity(1666666.66667)
		    .extract(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120))
		    .receive(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120)).stacksTo(1)
		    .fireResistant(), ElectrodynamicsCreativeTabs.MAIN));

    public static final DeferredHolder<Item, ItemCombatArmor> ITEM_COMBATHELMET = ITEMS.register("combatarmorhelmet",
	    () -> new ItemCombatArmor(electricProps("combatarmorhelmet").capacity(1666666.66667)
		    .extract(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120))
		    .receive(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120)).stacksTo(1)
		    .fireResistant(), ArmorType.HELMET, ElectrodynamicsCreativeTabs.MAIN));
    // GLIDER marker: 1.21.4 replacement for the removed canElytraFly hook; the
    // combat chestplate
    // keeps its jetpack-style flight through ItemJetpack.glideTick + this
    // component.
    public static final DeferredHolder<Item, ItemCombatArmor> ITEM_COMBATCHESTPLATE = ITEMS
	    .register("combatarmorchestplate",
		    () -> new ItemCombatArmor(
			    itemProps("combatarmorchestplate").stacksTo(1).fireResistant()
				    .component(DataComponents.GLIDER, Unit.INSTANCE),
			    ArmorType.CHESTPLATE, ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemCombatArmor> ITEM_COMBATLEGGINGS = ITEMS.register(
	    "combatarmorleggings",
	    () -> new ItemCombatArmor(electricProps("combatarmorleggings").capacity(1666666.66667)
		    .extract(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120))
		    .receive(TransferPack.joulesVoltage(1666666.66667 / (120.0 * 20.0), 120)).stacksTo(1)
		    .fireResistant(), ArmorType.LEGGINGS, ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemCombatArmor> ITEM_COMBATBOOTS = ITEMS.register("combatarmorboots",
	    () -> new ItemCombatArmor(itemProps("combatarmorboots").stacksTo(1), ArmorType.BOOTS,
		    ElectrodynamicsCreativeTabs.MAIN));

    public static final DeferredHolder<Item, ItemCanister> ITEM_CANISTERREINFORCED = ITEMS.register(
	    "canisterreinforced",
	    () -> new ItemCanister(itemProps("canisterreinforced").stacksTo(1), ElectrodynamicsCreativeTabs.MAIN));
    public static final DeferredHolder<Item, ItemPortableCylinder> ITEM_PORTABLECYLINDER = ITEMS
	    .register("portablecylinder", () -> new ItemPortableCylinder(itemProps("portablecylinder").stacksTo(1),
		    ElectrodynamicsCreativeTabs.MAIN));

    @EventBusSubscriber(value = Dist.CLIENT, modid = Electrodynamics.ID)
    private static class ElectroCreativeRegistry {

	@SubscribeEvent
	public static void registerItems(BuildCreativeModeTabContentsEvent event) {

	    ITEMS.getEntries().forEach(reg -> {

		if (reg.get() instanceof CreativeTabSupplier supplier && supplier.hasCreativeTab()
			&& supplier.isAllowedInCreativeTab(event.getTab())) {
		    List<ItemStack> toAdd = new ArrayList<>();
		    supplier.addCreativeModeItems(event.getTab(), toAdd);
		    event.acceptAll(toAdd);
		}

	    });

	}

    }

}
