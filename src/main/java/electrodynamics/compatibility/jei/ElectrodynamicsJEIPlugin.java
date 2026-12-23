package electrodynamics.compatibility.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import electrodynamics.Electrodynamics;
import electrodynamics.client.screen.tile.ScreenChemicalCrystallizer;
import electrodynamics.client.screen.tile.ScreenChemicalMixer;
import electrodynamics.client.screen.tile.ScreenChemicalReactor;
import electrodynamics.client.screen.tile.ScreenElectricArcFurnace;
import electrodynamics.client.screen.tile.ScreenElectricArcFurnaceDouble;
import electrodynamics.client.screen.tile.ScreenElectricArcFurnaceTriple;
import electrodynamics.client.screen.tile.ScreenElectricFurnace;
import electrodynamics.client.screen.tile.ScreenElectricFurnaceDouble;
import electrodynamics.client.screen.tile.ScreenElectricFurnaceTriple;
import electrodynamics.client.screen.tile.ScreenElectrolosisChamber;
import electrodynamics.client.screen.tile.ScreenElectrolyticSeparator;
import electrodynamics.client.screen.tile.ScreenEnergizedAlloyer;
import electrodynamics.client.screen.tile.ScreenFermentationPlant;
import electrodynamics.client.screen.tile.ScreenGasCollector;
import electrodynamics.client.screen.tile.ScreenLathe;
import electrodynamics.client.screen.tile.ScreenMineralCrusher;
import electrodynamics.client.screen.tile.ScreenMineralCrusherDouble;
import electrodynamics.client.screen.tile.ScreenMineralCrusherTriple;
import electrodynamics.client.screen.tile.ScreenMineralGrinder;
import electrodynamics.client.screen.tile.ScreenMineralGrinderDouble;
import electrodynamics.client.screen.tile.ScreenMineralGrinderTriple;
import electrodynamics.client.screen.tile.ScreenMineralWasher;
import electrodynamics.client.screen.tile.ScreenOxidationFurnace;
import electrodynamics.client.screen.tile.ScreenReinforcedAlloyer;
import electrodynamics.client.screen.tile.ScreenThermoelectricManipulator;
import electrodynamics.client.screen.tile.ScreenWireMill;
import electrodynamics.client.screen.tile.ScreenWireMillDouble;
import electrodynamics.client.screen.tile.ScreenWireMillTriple;
import electrodynamics.common.block.subtype.SubtypeMachine;
import electrodynamics.common.reloadlistener.CombustionFuelRegister;
import electrodynamics.common.settings.ElectrodynamicsConfig;
import electrodynamics.common.tile.electricitygrid.generators.TileCoalGenerator;
import electrodynamics.compatibility.jei.recipecategories.fluid2fluid.specificmachines.ElectrolosisChamberRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.fluid2gas.specificmachines.ElectrolyticSeparatorRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.fluid2item.specificmachines.ChemicalCrystallizerRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.fluiditem2fluid.specificmachines.ChemicalMixerRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.fluiditem2fluid.specificmachines.FermentationPlantRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.fluiditem2fluid.specificmachines.MineralWasherRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.item2item.specificmachines.EnergizedAlloyerRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.item2item.specificmachines.LatheRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.item2item.specificmachines.MineralCrusherRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.item2item.specificmachines.MineralGrinderRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.item2item.specificmachines.OxidationFurnaceRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.item2item.specificmachines.ReinforcedAlloyerRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.item2item.specificmachines.WireMillRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.misc.ChemicalReactorRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.misc.GasCollectorRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.modfurnace.ElectricArcFurnaceRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.modfurnace.ElectricFurnaceRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.thermomanipulator.CondensingGasRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.thermomanipulator.EvaporatingFluidRecipeCategory;
import electrodynamics.compatibility.jei.recipecategories.utils.psuedorecipes.ElectrodynamicsPsuedoRecipes;
import electrodynamics.prefab.utilities.ElectroFuels;
import electrodynamics.prefab.utilities.ElectroTextUtils;
import electrodynamics.prefab.utilities.RecipeUtils;
import electrodynamics.prefab.utilities.object.CombustionFuelSource;
import electrodynamics.registers.ElectrodynamicsBlocks;
import electrodynamics.registers.ElectrodynamicsFluids;
import electrodynamics.registers.ElectrodynamicsGases;
import electrodynamics.registers.ElectrodynamicsItems;
import electrodynamics.registers.ElectrodynamicsRecipes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.registration.IExtraIngredientRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.api.gas.Gas;
import voltaic.api.gas.GasStack;
import voltaic.api.item.IItemElectric;
import voltaic.compatibility.jei.VoltaicJEIPlugin;
import voltaic.compatibility.jei.utils.ingredients.VoltaicJeiTypes;
import voltaic.registers.VoltaicGases;

@JeiPlugin
public class ElectrodynamicsJEIPlugin implements IModPlugin {

    public static final Identifier ID = Electrodynamics.rl("jei");

    private static final int FULL_FLUID_SQUARE = 1600;

    @Override
    public Identifier getPluginUid() {
	return ID;
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
	for (var entry : ElectrodynamicsItems.ITEMS.getEntries()) {
	    if (entry.get() instanceof IItemElectric) {
		VoltaicJEIPlugin.registerItemVariants(registration, entry.get());
	    }
	}
	VoltaicJEIPlugin.registerItemVariants(registration, ElectrodynamicsItems.ITEM_CANISTERREINFORCED.get());
	VoltaicJEIPlugin.registerItemVariants(registration, ElectrodynamicsItems.ITEM_PORTABLECYLINDER.get());
	VoltaicJEIPlugin.registerItemVariants(registration, ElectrodynamicsItems.ITEM_COMPOSITECHESTPLATE.get());
	VoltaicJEIPlugin.registerItemVariants(registration, ElectrodynamicsItems.ITEM_HYDRAULICBOOTS.get());
	VoltaicJEIPlugin.registerItemVariants(registration, ElectrodynamicsItems.ITEM_JETPACK.get());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
	registration.addCraftingStation(ElectricFurnaceRecipeCategory.RECIPE_TYPE,
		ElectricFurnaceRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(ElectricFurnaceRecipeCategory.RECIPE_TYPE,
		new ItemStack(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.electricfurnacedouble)));
	registration.addCraftingStation(ElectricFurnaceRecipeCategory.RECIPE_TYPE,
		new ItemStack(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.electricfurnacetriple)));
	registration.addCraftingStation(WireMillRecipeCategory.RECIPE_TYPE, WireMillRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(WireMillRecipeCategory.RECIPE_TYPE,
		new ItemStack(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.wiremilldouble)));
	registration.addCraftingStation(WireMillRecipeCategory.RECIPE_TYPE,
		new ItemStack(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.wiremilltriple)));
	registration.addCraftingStation(MineralCrusherRecipeCategory.RECIPE_TYPE,
		MineralCrusherRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(MineralCrusherRecipeCategory.RECIPE_TYPE,
		new ItemStack(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.mineralcrusherdouble)));
	registration.addCraftingStation(MineralCrusherRecipeCategory.RECIPE_TYPE,
		new ItemStack(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.mineralcrushertriple)));
	registration.addCraftingStation(MineralGrinderRecipeCategory.RECIPE_TYPE,
		MineralGrinderRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(MineralGrinderRecipeCategory.RECIPE_TYPE,
		new ItemStack(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.mineralgrinderdouble)));
	registration.addCraftingStation(MineralGrinderRecipeCategory.RECIPE_TYPE,
		new ItemStack(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.mineralgrindertriple)));
	registration.addCraftingStation(ElectricArcFurnaceRecipeCategory.RECIPE_TYPE,
		ElectricArcFurnaceRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(ElectricArcFurnaceRecipeCategory.RECIPE_TYPE,
		new ItemStack(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.electricarcfurnacedouble)));
	registration.addCraftingStation(ElectricArcFurnaceRecipeCategory.RECIPE_TYPE,
		new ItemStack(ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.electricarcfurnacetriple)));
	registration.addCraftingStation(OxidationFurnaceRecipeCategory.RECIPE_TYPE,
		OxidationFurnaceRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(EnergizedAlloyerRecipeCategory.RECIPE_TYPE,
		EnergizedAlloyerRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(LatheRecipeCategory.RECIPE_TYPE, LatheRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(MineralWasherRecipeCategory.RECIPE_TYPE,
		MineralWasherRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(ChemicalCrystallizerRecipeCategory.RECIPE_TYPE,
		ChemicalCrystallizerRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(ChemicalMixerRecipeCategory.RECIPE_TYPE,
		ChemicalMixerRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(FermentationPlantRecipeCategory.RECIPE_TYPE,
		FermentationPlantRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(ReinforcedAlloyerRecipeCategory.RECIPE_TYPE,
		ReinforcedAlloyerRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(ElectrolyticSeparatorRecipeCategory.RECIPE_TYPE,
		ElectrolyticSeparatorRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(CondensingGasRecipeCategory.RECIPE_TYPE,
		CondensingGasRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(CondensingGasRecipeCategory.RECIPE_TYPE,
		new ItemStack(ElectrodynamicsBlocks.BLOCK_ADVANCED_THERMOELECTRICMANIPULATOR.get()));
	registration.addCraftingStation(EvaporatingFluidRecipeCategory.RECIPE_TYPE,
		EvaporatingFluidRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(EvaporatingFluidRecipeCategory.RECIPE_TYPE,
		new ItemStack(ElectrodynamicsBlocks.BLOCK_ADVANCED_THERMOELECTRICMANIPULATOR.get()));
	registration.addCraftingStation(ChemicalReactorRecipeCategory.RECIPE_TYPE,
		ChemicalReactorRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(GasCollectorRecipeCategory.RECIPE_TYPE,
		GasCollectorRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(ElectrolosisChamberRecipeCategory.RECIPE_TYPE,
		ElectrolosisChamberRecipeCategory.INPUT_MACHINE);

    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
	Minecraft mc = Minecraft.getInstance();
	ClientLevel world = Objects.requireNonNull(mc.level);

	ElectrodynamicsPsuedoRecipes.initRecipes();

	// Electric Furnace
	registration.addRecipes(ElectricFurnaceRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, RecipeType.SMELTING).stream().map(RecipeHolder::value).toList());

	// Electric Arc Furnace
	registration.addRecipes(ElectricArcFurnaceRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, RecipeType.BLASTING).stream().map(RecipeHolder::value).toList());

	// Wire Mill
	registration.addRecipes(WireMillRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, ElectrodynamicsRecipes.WIRE_MILL_TYPE.get()).stream()
			.map(RecipeHolder::value).toList());

	// Mineral Crusher
	registration.addRecipes(MineralCrusherRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, ElectrodynamicsRecipes.MINERAL_CRUSHER_TYPE.get()).stream()
			.map(RecipeHolder::value).toList());

	// Mineral Grinder
	registration.addRecipes(MineralGrinderRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, ElectrodynamicsRecipes.MINERAL_GRINDER_TYPE.get()).stream()
			.map(RecipeHolder::value).toList());

	// Oxidation Furnace
	registration.addRecipes(OxidationFurnaceRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, ElectrodynamicsRecipes.OXIDATION_FURNACE_TYPE.get()).stream()
			.map(RecipeHolder::value).toList());

	// Energized Alloyer
	registration.addRecipes(EnergizedAlloyerRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, ElectrodynamicsRecipes.ENERGIZED_ALLOYER_TYPE.get()).stream()
			.map(RecipeHolder::value).toList());

	// Lathe
	registration.addRecipes(LatheRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, ElectrodynamicsRecipes.LATHE_TYPE.get()).stream()
			.map(RecipeHolder::value).toList());

	// Mineral Washer
	registration.addRecipes(MineralWasherRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, ElectrodynamicsRecipes.MINERAL_WASHER_TYPE.get()).stream()
			.map(RecipeHolder::value).toList());

	// Chemical Crystallizer
	registration.addRecipes(ChemicalCrystallizerRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, ElectrodynamicsRecipes.CHEMICAL_CRYSTALIZER_TYPE.get()).stream()
			.map(RecipeHolder::value).toList());

	// Chemical Mixer
	registration.addRecipes(ChemicalMixerRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, ElectrodynamicsRecipes.CHEMICAL_MIXER_TYPE.get()).stream()
			.map(RecipeHolder::value).toList());

	// Fermentation Chamber
	registration.addRecipes(FermentationPlantRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, ElectrodynamicsRecipes.FERMENTATION_PLANT_TYPE.get()).stream()
			.map(RecipeHolder::value).toList());

	// Reinforced Alloyer
	registration.addRecipes(ReinforcedAlloyerRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, ElectrodynamicsRecipes.REINFORCED_ALLOYER_TYPE.get()).stream()
			.map(RecipeHolder::value).toList());

	// Electrolytic Separator
	registration.addRecipes(ElectrolyticSeparatorRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, ElectrodynamicsRecipes.ELECTROLYTIC_SEPERATOR_TYPE.get()).stream()
			.map(RecipeHolder::value).toList());

	// Thermoelectric Manipulator Condensing
	registration.addRecipes(CondensingGasRecipeCategory.RECIPE_TYPE,
		new ArrayList<>(ElectrodynamicsPsuedoRecipes.CONDENSATION_RECIPES));

	// Thermoelectric Manipulator Evaporating
	registration.addRecipes(EvaporatingFluidRecipeCategory.RECIPE_TYPE,
		new ArrayList<>(ElectrodynamicsPsuedoRecipes.EVAPORATION_RECIPES));

	// Chemical Reactor
	registration.addRecipes(ChemicalReactorRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, ElectrodynamicsRecipes.CHEMICAL_REACTOR_TYPE.get()).stream()
			.map(RecipeHolder::value).toList());

	// Gas Collector
	registration.addRecipes(GasCollectorRecipeCategory.RECIPE_TYPE,
		new ArrayList<>(ElectrodynamicsPsuedoRecipes.GAS_COLLECTOR_RECIPES));

	// Electrolosis Chamber
	registration.addRecipes(ElectrolosisChamberRecipeCategory.RECIPE_TYPE,
		RecipeUtils.getAllRecipes(world, ElectrodynamicsRecipes.ELECTROLOSIS_CHAMBER_TYPE.get()).stream()
			.map(RecipeHolder::value).toList());

	electrodynamicsInfoTabs(registration);

    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {

	IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
	registration.addRecipeCategories(new ElectricFurnaceRecipeCategory(guiHelper));
	registration.addRecipeCategories(new ElectricArcFurnaceRecipeCategory(guiHelper));
	registration.addRecipeCategories(new WireMillRecipeCategory(guiHelper));
	registration.addRecipeCategories(new MineralGrinderRecipeCategory(guiHelper));
	registration.addRecipeCategories(new MineralCrusherRecipeCategory(guiHelper));
	registration.addRecipeCategories(new OxidationFurnaceRecipeCategory(guiHelper));
	registration.addRecipeCategories(new EnergizedAlloyerRecipeCategory(guiHelper));
	registration.addRecipeCategories(new LatheRecipeCategory(guiHelper));
	registration.addRecipeCategories(new MineralWasherRecipeCategory(guiHelper));
	registration.addRecipeCategories(new ChemicalCrystallizerRecipeCategory(guiHelper));
	registration.addRecipeCategories(new ChemicalMixerRecipeCategory(guiHelper));
	registration.addRecipeCategories(new FermentationPlantRecipeCategory(guiHelper));
	registration.addRecipeCategories(new ReinforcedAlloyerRecipeCategory(guiHelper));
	registration.addRecipeCategories(new ElectrolyticSeparatorRecipeCategory(guiHelper));
	registration.addRecipeCategories(new CondensingGasRecipeCategory(guiHelper));
	registration.addRecipeCategories(new EvaporatingFluidRecipeCategory(guiHelper));
	registration.addRecipeCategories(new ChemicalReactorRecipeCategory(guiHelper));
	registration.addRecipeCategories(new GasCollectorRecipeCategory(guiHelper));
	registration.addRecipeCategories(new ElectrolosisChamberRecipeCategory(guiHelper));

    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registry) {
	registry.addRecipeClickArea(ScreenElectricFurnace.class, 85, 35, 22, 15,
		ElectricFurnaceRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenElectricFurnaceDouble.class, 85, 25, 22, 35,
		ElectricFurnaceRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenElectricFurnaceTriple.class, 85, 25, 22, 55,
		ElectricFurnaceRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenElectricArcFurnace.class, 85, 35, 22, 15,
		ElectricArcFurnaceRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenElectricArcFurnaceDouble.class, 85, 25, 22, 35,
		ElectricArcFurnaceRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenElectricArcFurnaceTriple.class, 85, 25, 22, 55,
		ElectricArcFurnaceRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenChemicalMixer.class, 42, 31, 22, 15, ChemicalMixerRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenChemicalMixer.class, 97, 31, 22, 15, ChemicalMixerRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenFermentationPlant.class, 42, 31, 22, 15,
		FermentationPlantRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenFermentationPlant.class, 97, 31, 22, 15,
		FermentationPlantRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenMineralWasher.class, 42, 31, 22, 15, MineralWasherRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenMineralWasher.class, 97, 31, 22, 15, MineralWasherRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenChemicalCrystallizer.class, 42, 35, 64, 15,
		ChemicalCrystallizerRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenElectrolyticSeparator.class, 38, 30, 22, 15,
		ElectrolyticSeparatorRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenElectrolyticSeparator.class, 78, 30, 22, 15,
		ElectrolyticSeparatorRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenThermoelectricManipulator.class, 62, 19, 32, 47,
		CondensingGasRecipeCategory.RECIPE_TYPE, EvaporatingFluidRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenChemicalReactor.class, 66, 52, 22, 15,
		ChemicalReactorRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenGasCollector.class, 57, 34, 17, 17, GasCollectorRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenElectrolosisChamber.class, 56, 31, 64, 15,
		ElectrolosisChamberRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenLathe.class, 48, 35, 22, 15, LatheRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenWireMill.class, 48, 35, 22, 15, WireMillRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenWireMillDouble.class, 48, 25, 22, 35, WireMillRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenWireMillTriple.class, 48, 25, 22, 55, WireMillRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenMineralCrusher.class, 48, 35, 22, 15,
		MineralCrusherRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenMineralCrusherDouble.class, 48, 25, 22, 35,
		MineralCrusherRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenMineralCrusherTriple.class, 48, 25, 22, 55,
		MineralCrusherRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenMineralGrinder.class, 48, 35, 22, 15,
		MineralGrinderRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenMineralGrinderDouble.class, 48, 25, 22, 35,
		MineralGrinderRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenMineralGrinderTriple.class, 48, 25, 22, 55,
		MineralGrinderRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenOxidationFurnace.class, 48, 35, 22, 15,
		OxidationFurnaceRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenEnergizedAlloyer.class, 48, 35, 22, 15,
		EnergizedAlloyerRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenReinforcedAlloyer.class, 48, 35, 22, 15,
		ReinforcedAlloyerRecipeCategory.RECIPE_TYPE);
    }

    private static void electrodynamicsInfoTabs(IRecipeRegistration registration) {
	// Items
	for (Item item : TileCoalGenerator.getValidItems()) {
	    ItemStack fuelStack = new ItemStack(item);
	    // MC 26.3: FuelValues removed; burn times come from the server-synced
	    // COOKING_FUEL
	    // resolution (see ElectroFuels).
	    registration.addIngredientInfo(fuelStack, VanillaTypes.ITEM_STACK,
		    ElectroTextUtils.jeiItemTranslated("coalgeneratorfuelsource", ChatFormatter.getChatDisplayShort(
			    ElectroFuels.getDisplayBurnTicks(item) / 20.0, DisplayUnits.TIME_SECONDS)));
	}

	// Fluids
	for (CombustionFuelSource fuel : CombustionFuelRegister.INSTANCE.getFuels()) {
	    for (FluidStack fluid : fuel.getFuels()) {
		registration.addIngredientInfo(new FluidStack(fluid.typeHolder(), FULL_FLUID_SQUARE),
			NeoForgeTypes.FLUID_STACK,
			ElectroTextUtils.jeiFluidTranslated("combustionchamberfuel",
				ChatFormatter.getChatDisplayShort(fuel.getPowerMultiplier()
					* ElectrodynamicsConfig.INSTANCE.COMBUSTIONCHAMBER_JOULES_PER_TICK.get() * 20
					/ 1000.0, DisplayUnits.WATT),
				ChatFormatter.formatFluidMilibuckets(fluid.getAmount())));
	    }
	}

    }

    @Override
    public void registerAdvanced(IAdvancedRegistration registration) {

	// registration.addRecipeManagerPlugin(new RecipeManagerPluginCanister());

    }

    @Override
    public void registerExtraIngredients(IExtraIngredientRegistration registration) {
	List<FluidStack> fluids = new ArrayList<>();
	for (DeferredHolder<Fluid, ? extends Fluid> fluid : ElectrodynamicsFluids.FLUIDS.getEntries()) {
	    fluids.add(new FluidStack(fluid.get(), 1000));
	}
	registration.addExtraIngredients(NeoForgeTypes.FLUID_STACK, fluids);

	List<GasStack> gases = new ArrayList<>();
	for (DeferredHolder<Gas, ? extends Gas> gas : ElectrodynamicsGases.GASES.getEntries()) {
	    if (gas.get() == VoltaicGases.EMPTY.value()) {
		continue;
	    }

	    gases.add(new GasStack(gas.get(), 1000, Gas.ROOM_TEMPERATURE, Gas.PRESSURE_AT_SEA_LEVEL));
	}
	registration.addExtraIngredients(VoltaicJeiTypes.GAS_STACK, gases);
    }

}
