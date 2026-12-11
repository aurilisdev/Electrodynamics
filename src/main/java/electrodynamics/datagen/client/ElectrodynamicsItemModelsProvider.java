package electrodynamics.datagen.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import electrodynamics.Electrodynamics;
import electrodynamics.common.block.subtype.SubtypeFluidPipe;
import electrodynamics.common.block.subtype.SubtypeGasPipe;
import electrodynamics.common.block.subtype.SubtypeMachine;
import electrodynamics.common.block.subtype.SubtypeWire;
import electrodynamics.common.block.subtype.SubtypeWire.InsulationMaterial;
import electrodynamics.common.block.subtype.SubtypeWire.WireClass;
import electrodynamics.common.block.subtype.SubtypeWire.WireColor;
import electrodynamics.common.block.subtype.SubtypeWire.WireMaterial;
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
import electrodynamics.datagen.DataGenerators;
import electrodynamics.registers.ElectrodynamicsBlocks;
import electrodynamics.registers.ElectrodynamicsItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.material.Fluids;
import voltaic.datagen.utils.client.BaseItemModelsProvider;

public class ElectrodynamicsItemModelsProvider extends BaseItemModelsProvider {

    public ElectrodynamicsItemModelsProvider(PackOutput output) {
	super(output, Electrodynamics.ID);
	models.layeredBlockModels("chemicalreactoritem");
    }

    // 1.21.4: BaseModelProvider declares getName() abstract, so every provider must
    // supply one.
    @Override
    public String getName() {
	return "Item Models: " + modID;
    }

    @Override
    protected void registerModels() {

	layeredItem(ElectrodynamicsItems.ITEM_COAL_COKE, Parent.GENERATED, itemLoc("coalcoke"));
	layeredItem(ElectrodynamicsItems.ITEM_CERAMICINSULATION, Parent.GENERATED, itemLoc("insulationceramic"));
	layeredBuilder(ElectrodynamicsItems.ITEM_COIL.get(), Parent.GENERATED, itemLoc("coil")).transforms()
		.transform(ItemDisplayContext.GUI).scale(0.8F).end();
	layeredBuilder(ElectrodynamicsItems.ITEM_LAMINATEDCOIL.get(), Parent.GENERATED, itemLoc("laminatedcoil"))
		.transforms().transform(ItemDisplayContext.GUI).scale(0.8F).end();
	layeredItem(ElectrodynamicsItems.ITEM_INSULATION, Parent.GENERATED, itemLoc("insulation"));
	layeredItem(ElectrodynamicsItems.ITEM_MOLYBDENUMFERTILIZER, Parent.GENERATED, itemLoc("molybdenumfertilizer"));
	layeredItem(ElectrodynamicsItems.ITEM_MOTOR, Parent.GENERATED, itemLoc("motor"));
	layeredItem(ElectrodynamicsItems.ITEM_RAWCOMPOSITEPLATING, Parent.GENERATED, itemLoc("compositeplatingraw"));
	layeredItem(ElectrodynamicsItems.ITEM_SHEETPLASTIC, Parent.GENERATED, itemLoc("sheetplastic"));
	layeredItem(ElectrodynamicsItems.ITEM_SLAG, Parent.GENERATED, itemLoc("slag"));
	layeredBuilder(ElectrodynamicsItems.ITEM_SOLARPANELPLATE.get(), Parent.GENERATED, itemLoc("solarpanelplate"))
		.transforms().transform(ItemDisplayContext.GUI).scale(0.8F).end();
	layeredItem(ElectrodynamicsItems.ITEM_TITANIUM_COIL, Parent.GENERATED, itemLoc("titaniumheatcoil"));
	layeredItem(ElectrodynamicsItems.ITEM_PLASTIC_FIBERS, Parent.GENERATED, itemLoc("plasticfibers"));
	layeredItem(ElectrodynamicsItems.ITEM_MECHANICALVALVE, Parent.GENERATED, itemLoc("mechanicalvalve"));
	layeredItem(ElectrodynamicsItems.ITEM_PRESSUREGAGE, Parent.GENERATED, itemLoc("pressuregauge"));
	layeredItem(ElectrodynamicsItems.ITEM_FIBERGLASSSHEET, Parent.GENERATED, itemLoc("fiberglasssheet"));

	layeredItem(ElectrodynamicsItems.ITEM_COMBATHELMET, Parent.GENERATED, itemLoc("armor/combathelmet"));
	layeredItem(ElectrodynamicsItems.ITEM_COMBATCHESTPLATE, Parent.GENERATED, itemLoc("armor/combatchestplate"));
	layeredItem(ElectrodynamicsItems.ITEM_COMBATLEGGINGS, Parent.GENERATED, itemLoc("armor/combatleggings"));
	layeredItem(ElectrodynamicsItems.ITEM_COMBATBOOTS, Parent.GENERATED, itemLoc("armor/combatboots"));
	layeredItem(ElectrodynamicsItems.ITEM_COMPOSITEHELMET, Parent.GENERATED, itemLoc("armor/compositehelmet"));
	layeredItem(ElectrodynamicsItems.ITEM_COMPOSITECHESTPLATE, Parent.GENERATED,
		itemLoc("armor/compositechestplate"));
	layeredItem(ElectrodynamicsItems.ITEM_COMPOSITELEGGINGS, Parent.GENERATED, itemLoc("armor/compositeleggings"));
	layeredItem(ElectrodynamicsItems.ITEM_COMPOSITEBOOTS, Parent.GENERATED, itemLoc("armor/compositeboots"));
	layeredItem(ElectrodynamicsItems.ITEM_COMPOSITEPLATING, Parent.GENERATED, itemLoc("compositeplating"));
	layeredItem(ElectrodynamicsItems.ITEM_NIGHTVISIONGOGGLES, Parent.GENERATED,
		itemLoc("armor/nightvisiongoggles"));
	layeredItem(ElectrodynamicsItems.ITEM_JETPACK, Parent.GENERATED, itemLoc("armor/jetpack"));
	layeredItem(ElectrodynamicsItems.ITEM_SERVOLEGGINGS, Parent.GENERATED, itemLoc("armor/servoleggings"));
	layeredItem(ElectrodynamicsItems.ITEM_HYDRAULICBOOTS, Parent.GENERATED, itemLoc("armor/hydraulicboots"));
	layeredItem(ElectrodynamicsItems.ITEM_RUBBERBOOTS, Parent.GENERATED, itemLoc("armor/rubberboots"));

	// 1.21.4: DynamicFluidContainerModel tints by fluid unconditionally and its
	// apply_fluid_luminosity property defaults to true, so the old
	// .applyFluidLuminosity(true).applyTint(true) calls need no replacement.
	fluidContainer(getBucketModel(ElectrodynamicsItems.ITEM_CANISTERREINFORCED), Fluids.WATER)
		.texture("base", itemLoc("canisterreinforced/base"))
		.texture("fluid", itemLoc("canisterreinforced/fluid"));

	// 1.21.4: these four items have hand-authored element/block-style models in
	// src/main/resources. Without a ClientItem definition they get no baked model
	// and render as nothing - 1.21.1 did not need one.
	models.clientItem("logisticalmanager", models.getExistingFile(modLoc("item/logisticalmanager")));
	models.clientItem("railgunkinetic", models.getExistingFile(modLoc("item/railgunkinetic")));
	models.clientItem("railgunplasma", models.getExistingFile(modLoc("item/railgunplasma")));
	layeredBuilder(ElectrodynamicsItems.ITEM_MULTIMETER.get(), Parent.GENERATED, itemLoc("multimeter")).transforms()
		.transform(ItemDisplayContext.GUI).scale(0.9F).end();
	layeredBuilder(ElectrodynamicsItems.ITEM_SEISMICSCANNER.get(), Parent.GENERATED, itemLoc("seismicscanner"))
		.transforms().transform(ItemDisplayContext.GUI).scale(0.75F).end();
	layeredItem(ElectrodynamicsItems.ITEM_BATTERY, Parent.GENERATED, itemLoc("battery"));
	layeredItem(ElectrodynamicsItems.ITEM_LITHIUMBATTERY, Parent.GENERATED, itemLoc("lithiumbattery"));
	layeredItem(ElectrodynamicsItems.ITEM_CARBYNEBATTERY, Parent.GENERATED, itemLoc("carbynebattery"));
	layeredItem(ElectrodynamicsItems.ITEM_PORTABLECYLINDER, Parent.GENERATED, itemLoc("portablecylinder"));
	// TODO make this toggleable?
	toggleableItem(ElectrodynamicsItems.ITEM_ELECTRICBATON, "on", Parent.HANDHELD, Parent.HANDHELD,
		new ResourceLocation[] { itemLoc("tools/electricbaton") },
		new ResourceLocation[] { itemLoc("tools/electricbatonon") });
	toggleableItem(ElectrodynamicsItems.ITEM_ELECTRICCHAINSAW, "on", Parent.HANDHELD, Parent.HANDHELD,
		new ResourceLocation[] { itemLoc("tools/electricchainsaw") },
		new ResourceLocation[] { itemLoc("tools/electricchainsawon") });

	toggleableItem(ElectrodynamicsItems.ITEM_ELECTRICDRILL, "on", Parent.HANDHELD, Parent.HANDHELD,
		new ResourceLocation[] { itemLoc("tools/electricdrilloffbase"), itemLoc("tools/electricdrilloffhead") },
		new ResourceLocation[] { itemLoc("tools/electricdrillonbase"), itemLoc("tools/electricdrillonhead") });

	layeredBuilder(ElectrodynamicsItems.ITEM_MECHANIZEDCROSSBOW.get(), Parent.GENERATED,
		itemLoc("tools/mechanizedcrossbow")).transforms().transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
		.rotation(-90, 0, -60).translation(2F, 0.1F, -3F).scale(0.9F).end()
		.transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND).rotation(-90, 0, 30).translation(2, 0.1F, -3)
		.scale(0.9F).end().transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(-90, 0, -55)
		.translation(1.13F, 3.2F, 1.13F).scale(0.68F).end().transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
		.rotation(-90, 0, 35).translation(1.13F, 3.2F, 1.13F).scale(0.68F).end();

	for (SubtypeCeramic ceramic : SubtypeCeramic.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_CERAMIC.getValue(ceramic), Parent.GENERATED,
		    itemLoc("ceramic/" + ceramic.tag()));
	}

	for (SubtypeCircuit circuit : SubtypeCircuit.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_CIRCUIT.getValue(circuit), Parent.GENERATED,
		    itemLoc("circuit/" + circuit.tag()));
	}

	for (SubtypeCrystal crystal : SubtypeCrystal.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_CRYSTAL.getValue(crystal), Parent.GENERATED,
		    itemLoc("crystal/" + crystal.tag()));
	}

	for (SubtypeDrillHead drill : SubtypeDrillHead.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_DRILLHEAD.getValue(drill), Parent.GENERATED,
		    itemLoc("drillhead/drillhead"));
	}

	for (SubtypeDust dust : SubtypeDust.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_DUST.getValue(dust), Parent.GENERATED,
		    itemLoc("dust/" + dust.tag()));
	}

	for (SubtypeGear gear : SubtypeGear.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_GEAR.getValue(gear), Parent.GENERATED,
		    itemLoc("gear/" + gear.tag()));
	}

	for (SubtypeImpureDust impure : SubtypeImpureDust.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_IMPUREDUST.getValue(impure), Parent.GENERATED,
		    itemLoc("impuredust/" + impure.tag()));
	}

	for (SubtypeIngot ingot : SubtypeIngot.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_INGOT.getValue(ingot), Parent.GENERATED,
		    itemLoc("ingot/" + ingot.tag()));
	}

	/*
	 * for (SubtypeItemUpgrade upgrade : SubtypeItemUpgrade.values()) {
	 * layeredBuilder(ElectrodynamicsItems.ITEMS_UPGRADE.getValue(upgrade),
	 * Parent.GENERATED, itemLoc("upgrade/" +
	 * upgrade.tag())).transforms().transform(ItemDisplayContext.GUI).scale(0.8F).
	 * end(); }
	 */
	for (SubtypeNugget nugget : SubtypeNugget.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_NUGGET.getValue(nugget), Parent.GENERATED,
		    itemLoc("nugget/" + nugget.tag()));
	}

	for (SubtypeOxide oxide : SubtypeOxide.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_OXIDE.getValue(oxide), Parent.GENERATED,
		    itemLoc("oxide/" + oxide.tag()));
	}

	for (SubtypePlate plate : SubtypePlate.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_PLATE.getValue(plate), Parent.GENERATED,
		    itemLoc("plate/" + plate.tag()));
	}

	for (SubtypeRawOre raw : SubtypeRawOre.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_RAWORE.getValue(raw), Parent.GENERATED,
		    itemLoc("rawore/" + raw.tag()));
	}

	for (SubtypeRod rod : SubtypeRod.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_ROD.getValue(rod), Parent.GENERATED, itemLoc("rod/" + rod.tag()));
	}

	// bare
	for (SubtypeWire wire : DataGenerators.getWires(WireMaterial.values(), InsulationMaterial.BARE, WireClass.BARE,
		WireColor.NONE)) {
	    layeredBuilder(ElectrodynamicsItems.ITEMS_WIRE.getValue(wire), Parent.GENERATED,
		    itemLoc("wire/" + wire.tag())).transforms().transform(ItemDisplayContext.GUI).scale(0.7F).end();
	}

	// insulated
	for (SubtypeWire wire : DataGenerators.getWires(WireMaterial.values(), InsulationMaterial.WOOL,
		WireClass.INSULATED, WireColor.values())) {
	    layeredItem(ElectrodynamicsItems.ITEMS_WIRE.getValue(wire), Parent.GENERATED,
		    itemLoc("wire/wireinsulated" + wire.getWireMaterial().toString()),
		    itemLoc("wire/wireinsulatedcoil"));
	    tintWireLayer1(ElectrodynamicsItems.ITEMS_WIRE.getValue(wire), wire);
	}

	// logistical
	for (SubtypeWire wire : DataGenerators.getWires(WireMaterial.values(), InsulationMaterial.WOOL,
		WireClass.LOGISTICAL, WireColor.values())) {
	    layeredItem(ElectrodynamicsItems.ITEMS_WIRE.getValue(wire), Parent.GENERATED,
		    itemLoc("wire/wirelogistics" + wire.getWireMaterial().toString()),
		    itemLoc("wire/wirelogisticscoil"), itemLoc("wire/wirelogisticsredstone"));
	    tintWireLayer1(ElectrodynamicsItems.ITEMS_WIRE.getValue(wire), wire);
	}

	// ceramic
	for (SubtypeWire wire : DataGenerators.getWires(WireMaterial.values(), InsulationMaterial.CERAMIC,
		WireClass.CERAMIC, WireColor.values())) {
	    layeredItem(ElectrodynamicsItems.ITEMS_WIRE.getValue(wire), Parent.GENERATED,
		    itemLoc("wire/wireceramicinsulated" + wire.getWireMaterial().toString()),
		    itemLoc("wire/wireceramicinsulatedcolortips"), itemLoc("wire/wireceramicinsulatedcoil"));
	    tintWireLayer1(ElectrodynamicsItems.ITEMS_WIRE.getValue(wire), wire);
	}

	// highly insulated
	for (SubtypeWire wire : DataGenerators.getWires(WireMaterial.values(), InsulationMaterial.THICK_WOOL,
		WireClass.THICK, WireColor.values())) {
	    layeredItem(ElectrodynamicsItems.ITEMS_WIRE.getValue(wire), Parent.GENERATED,
		    itemLoc("wire/wirehighlyinsulated" + wire.getWireMaterial().toString()),
		    itemLoc("wire/wirehighlyinsulatedcoil"));
	    tintWireLayer1(ElectrodynamicsItems.ITEMS_WIRE.getValue(wire), wire);
	}

	for (SubtypeFluidPipe pipe : SubtypeFluidPipe.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_PIPE.getValue(pipe), Parent.GENERATED,
		    itemLoc("pipe/" + pipe.tag()));
	}

	for (SubtypeGasPipe pipe : SubtypeGasPipe.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_GASPIPE.getValue(pipe), Parent.GENERATED,
		    itemLoc("gaspipe/" + pipe.tag()));
	}

	for (SubtypeChromotographyCard card : SubtypeChromotographyCard.values()) {
	    layeredItem(ElectrodynamicsItems.ITEMS_CHROMOTOGRAPHYCARD.getValue(card), Parent.GENERATED,
		    itemLoc("chromotographycard/" + card.tag()));
	}

	simpleBlockItem(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.advancedsolarpanel),
		existingBlock(blockLoc("advancedsolarpanelitem"))).transforms()
		.transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(35, 45, 0).translation(0, 2.5F, 0)
		.scale(0.375F).end().transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND).rotation(35, 45, 0)
		.translation(0, 2.5F, 0).scale(0.375F).end().transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
		.rotation(0, 45, 0).scale(0.4F).end().transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
		.rotation(0, 225, 0).scale(0.4F).end().transform(ItemDisplayContext.GUI).rotation(30, 225, 0)
		.translation(0, -3F, 0).scale(0.265F).end();
	simpleBlockItem(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.hydroelectricgenerator),
		existingBlock(blockLoc("hydroelectricgeneratoritem"))).transforms().transform(ItemDisplayContext.GUI)
		.rotation(30, 225, 0).translation(1.85F, 1.0F, 0).scale(0.55F).end();
	simpleBlockItem(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.mineralcrusher),
		existingBlock(blockLoc("mineralcrusheritem")));
	simpleBlockItem(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.mineralcrusherdouble),
		existingBlock(blockLoc("mineralcrusherdoubleitem")));
	simpleBlockItem(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.mineralcrushertriple),
		existingBlock(blockLoc("mineralcrushertripleitem")));
	simpleBlockItem(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.mineralgrinder),
		existingBlock(blockLoc("mineralgrinderitem")));
	simpleBlockItem(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.mineralgrinderdouble),
		existingBlock(blockLoc("mineralgrinderdoubleitem")));
	simpleBlockItem(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.mineralgrindertriple),
		existingBlock(blockLoc("mineralgrindertripleitem")));
	simpleBlockItem(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.motorcomplex),
		existingBlock(blockLoc("motorcomplexitem")));
	simpleBlockItem(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.windmill),
		existingBlock(blockLoc("windmillitem")));
	simpleBlockItem(ElectrodynamicsBlocks.BLOCK_ADVANCEDCOMPRESSOR.get(),
		existingBlock(blockLoc("advancedcompressoritem"))).transforms().transform(ItemDisplayContext.GUI)
		.scale(0.3333F).rotation(30.0F, 225.0F, 0.0F).end();
	simpleBlockItem(ElectrodynamicsBlocks.BLOCK_ADVANCEDDECOMPRESSOR.get(),
		existingBlock(blockLoc("advanceddecompressoritem"))).transforms().transform(ItemDisplayContext.GUI)
		.rotation(30.0F, 225.0F, 0.0F).scale(0.3333F).end();
	simpleBlockItem(ElectrodynamicsBlocks.BLOCK_ADVANCED_THERMOELECTRICMANIPULATOR.get(),
		existingBlock(blockLoc("advancedthermoelectricmanipulatoritem"))).transforms()
		.transform(ItemDisplayContext.GUI).rotation(30.0F, 225.0F, 0.0F).scale(0.3333F).end();
	simpleBlockItem(ElectrodynamicsBlocks.BLOCK_CHEMICALREACTOR.get(),
		existingBlock(blockLoc("chemicalreactoritem"))).transforms().transform(ItemDisplayContext.GUI)
		.scale(0.3F).rotation(30.0F, 225.0F, 0.0F).end();

	simpleBlockItem(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.gaspipepump),
		existingBlock(blockLoc("gaspipepumpitem")));
	simpleBlockItem(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.fluidpipepump),
		existingBlock(blockLoc("fluidpipepumpitem")));

    }

    /**
     * 1.21.4 replacement for the parked {@code RegisterColorHandlersEvent.Item}
     * handler in {@code BlockItemWire}: MC tinted model layer <i>n</i> with the
     * colour the handler returned for index <i>n</i>. Wire items kept layer 0 white
     * and coloured the second texture (the coil/colour-tips) with the wire colour,
     * so the definition gets a constant-white tint at index 0 and a constant
     * wire-colour tint at index 1. Vanilla's {@code minecraft:constant} tint source
     * covers both; no custom {@code ItemTintSource} is needed.
     */
    private void tintWireLayer1(Item item, SubtypeWire wire) {
	if (wire.getWireColor() == WireColor.NONE)
	    return;
	JsonArray tints = new JsonArray();
	tints.add(constantTint(0xFFFFFF));
	tints.add(constantTint(wire.getWireColor().getColor().color() & 0xFFFFFF));
	models.clientItemTints(name(item), tints);
    }

    private static JsonObject constantTint(int rgb) {
	JsonObject tint = new JsonObject();
	tint.addProperty("type", "minecraft:constant");
	tint.addProperty("value", rgb);
	return tint;
    }

}
