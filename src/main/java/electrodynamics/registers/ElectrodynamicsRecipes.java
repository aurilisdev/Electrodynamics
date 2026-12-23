package electrodynamics.registers;

import electrodynamics.Electrodynamics;
import electrodynamics.common.recipe.categories.chemicalreactor.ChemicalReactorRecipe;
import electrodynamics.common.recipe.categories.chemicalreactor.ChemicalReactorRecipeSerializer;
import electrodynamics.common.recipe.categories.fluid2fluid.specificmachines.ElectrolosisChamberRecipe;
import electrodynamics.common.recipe.categories.fluid2gas.specificmachines.ElectrolyticSeparatorRecipe;
import electrodynamics.common.recipe.categories.fluid2item.specificmachines.ChemicalCrystalizerRecipe;
import electrodynamics.common.recipe.categories.fluiditem2fluid.specificmachines.ChemicalMixerRecipe;
import electrodynamics.common.recipe.categories.fluiditem2fluid.specificmachines.FermentationPlantRecipe;
import electrodynamics.common.recipe.categories.fluiditem2fluid.specificmachines.MineralWasherRecipe;
import electrodynamics.common.recipe.categories.item2item.specificmachines.EnergizedAlloyerRecipe;
import electrodynamics.common.recipe.categories.item2item.specificmachines.LatheRecipe;
import electrodynamics.common.recipe.categories.item2item.specificmachines.MineralCrusherRecipe;
import electrodynamics.common.recipe.categories.item2item.specificmachines.MineralGrinderRecipe;
import electrodynamics.common.recipe.categories.item2item.specificmachines.OxidationFurnaceRecipe;
import electrodynamics.common.recipe.categories.item2item.specificmachines.ReinforcedAlloyerRecipe;
import electrodynamics.common.recipe.categories.item2item.specificmachines.WireMillRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import voltaic.common.recipe.VoltaicRecipeType;
import voltaic.common.recipe.categories.fluid2fluid.Fluid2FluidRecipeSerializer;
import voltaic.common.recipe.categories.fluid2gas.Fluid2GasRecipeSerializer;
import voltaic.common.recipe.categories.fluid2item.Fluid2ItemRecipeSerializer;
import voltaic.common.recipe.categories.fluiditem2fluid.FluidItem2FluidRecipeSerializer;
import voltaic.common.recipe.categories.item2item.Item2ItemRecipeSerializer;

public class ElectrodynamicsRecipes {

    // Deferred Register
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZER = DeferredRegister
	    .create(Registries.RECIPE_SERIALIZER, Electrodynamics.ID);

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE,
	    Electrodynamics.ID);

    /* RECIPE TYPES */

    // Item2Item
    public static final DeferredHolder<RecipeType<?>, RecipeType<WireMillRecipe>> WIRE_MILL_TYPE = RECIPE_TYPES
	    .register(WireMillRecipe.RECIPE_GROUP, VoltaicRecipeType::new);
    public static final DeferredHolder<RecipeType<?>, RecipeType<MineralGrinderRecipe>> MINERAL_GRINDER_TYPE = RECIPE_TYPES
	    .register(MineralGrinderRecipe.RECIPE_GROUP, VoltaicRecipeType::new);
    public static final DeferredHolder<RecipeType<?>, RecipeType<MineralCrusherRecipe>> MINERAL_CRUSHER_TYPE = RECIPE_TYPES
	    .register(MineralCrusherRecipe.RECIPE_GROUP, VoltaicRecipeType::new);
    public static final DeferredHolder<RecipeType<?>, RecipeType<LatheRecipe>> LATHE_TYPE = RECIPE_TYPES
	    .register(LatheRecipe.RECIPE_GROUP, VoltaicRecipeType::new);
    public static final DeferredHolder<RecipeType<?>, RecipeType<OxidationFurnaceRecipe>> OXIDATION_FURNACE_TYPE = RECIPE_TYPES
	    .register(OxidationFurnaceRecipe.RECIPE_GROUP, VoltaicRecipeType::new);
    public static final DeferredHolder<RecipeType<?>, RecipeType<EnergizedAlloyerRecipe>> ENERGIZED_ALLOYER_TYPE = RECIPE_TYPES
	    .register(EnergizedAlloyerRecipe.RECIPE_GROUP, VoltaicRecipeType::new);
    public static final DeferredHolder<RecipeType<?>, RecipeType<ReinforcedAlloyerRecipe>> REINFORCED_ALLOYER_TYPE = RECIPE_TYPES
	    .register(ReinforcedAlloyerRecipe.RECIPE_GROUP, VoltaicRecipeType::new);

    // FluidItem2Fluid
    public static final DeferredHolder<RecipeType<?>, RecipeType<ChemicalMixerRecipe>> CHEMICAL_MIXER_TYPE = RECIPE_TYPES
	    .register(ChemicalMixerRecipe.RECIPE_GROUP, VoltaicRecipeType::new);
    public static final DeferredHolder<RecipeType<?>, RecipeType<FermentationPlantRecipe>> FERMENTATION_PLANT_TYPE = RECIPE_TYPES
	    .register(FermentationPlantRecipe.RECIPE_GROUP, VoltaicRecipeType::new);
    public static final DeferredHolder<RecipeType<?>, RecipeType<MineralWasherRecipe>> MINERAL_WASHER_TYPE = RECIPE_TYPES
	    .register(MineralWasherRecipe.RECIPE_GROUP, VoltaicRecipeType::new);

    // Fluid2Item
    public static final DeferredHolder<RecipeType<?>, RecipeType<ChemicalCrystalizerRecipe>> CHEMICAL_CRYSTALIZER_TYPE = RECIPE_TYPES
	    .register(ChemicalCrystalizerRecipe.RECIPE_GROUP, VoltaicRecipeType::new);

    // Fluid2Gas
    public static final DeferredHolder<RecipeType<?>, RecipeType<ElectrolyticSeparatorRecipe>> ELECTROLYTIC_SEPERATOR_TYPE = RECIPE_TYPES
	    .register(ElectrolyticSeparatorRecipe.RECIPE_GROUP, VoltaicRecipeType::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<ChemicalReactorRecipe>> CHEMICAL_REACTOR_TYPE = RECIPE_TYPES
	    .register(ChemicalReactorRecipe.RECIPE_GROUP, VoltaicRecipeType::new);

    // Fluid2Fluid

    public static final DeferredHolder<RecipeType<?>, RecipeType<ElectrolosisChamberRecipe>> ELECTROLOSIS_CHAMBER_TYPE = RECIPE_TYPES
	    .register(ElectrolosisChamberRecipe.RECIPE_GROUP, VoltaicRecipeType::new);

    /* SERIALIZERS */

    // Item2Item
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<WireMillRecipe>> WIRE_MILL_SERIALIZER = RECIPE_SERIALIZER
	    .register(WireMillRecipe.RECIPE_GROUP,
		    () -> new Item2ItemRecipeSerializer<WireMillRecipe>(WireMillRecipe::new).toSerializer());
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MineralGrinderRecipe>> MINERAL_GRINDER_SERIALIZER = RECIPE_SERIALIZER
	    .register(MineralGrinderRecipe.RECIPE_GROUP,
		    () -> new Item2ItemRecipeSerializer<MineralGrinderRecipe>(MineralGrinderRecipe::new)
			    .toSerializer());
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MineralCrusherRecipe>> MINERAL_CRUSHER_SERIALIZER = RECIPE_SERIALIZER
	    .register(MineralCrusherRecipe.RECIPE_GROUP,
		    () -> new Item2ItemRecipeSerializer<MineralCrusherRecipe>(MineralCrusherRecipe::new)
			    .toSerializer());
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<LatheRecipe>> LATHE_SERIALIZER = RECIPE_SERIALIZER
	    .register(LatheRecipe.RECIPE_GROUP,
		    () -> new Item2ItemRecipeSerializer<LatheRecipe>(LatheRecipe::new).toSerializer());
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<OxidationFurnaceRecipe>> OXIDATION_FURNACE_SERIALIZER = RECIPE_SERIALIZER
	    .register(OxidationFurnaceRecipe.RECIPE_GROUP,
		    () -> new Item2ItemRecipeSerializer<OxidationFurnaceRecipe>(OxidationFurnaceRecipe::new)
			    .toSerializer());
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<EnergizedAlloyerRecipe>> ENERGIZED_ALLOYER_SERIALIZER = RECIPE_SERIALIZER
	    .register(EnergizedAlloyerRecipe.RECIPE_GROUP,
		    () -> new Item2ItemRecipeSerializer<EnergizedAlloyerRecipe>(EnergizedAlloyerRecipe::new)
			    .toSerializer());
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ReinforcedAlloyerRecipe>> REINFORCED_ALLOYER_SERIALIZER = RECIPE_SERIALIZER
	    .register(ReinforcedAlloyerRecipe.RECIPE_GROUP,
		    () -> new Item2ItemRecipeSerializer<ReinforcedAlloyerRecipe>(ReinforcedAlloyerRecipe::new)
			    .toSerializer());

    // FluidItem2Fluid
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ChemicalMixerRecipe>> CHEMICAL_MIXER_SERIALIZER = RECIPE_SERIALIZER
	    .register(ChemicalMixerRecipe.RECIPE_GROUP,
		    () -> new FluidItem2FluidRecipeSerializer<ChemicalMixerRecipe>(ChemicalMixerRecipe::new)
			    .toSerializer());
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FermentationPlantRecipe>> FERMENTATION_PLANT_SERIALIZER = RECIPE_SERIALIZER
	    .register(FermentationPlantRecipe.RECIPE_GROUP,
		    () -> new FluidItem2FluidRecipeSerializer<FermentationPlantRecipe>(FermentationPlantRecipe::new)
			    .toSerializer());
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MineralWasherRecipe>> MINERAL_WASHER_SERIALIZER = RECIPE_SERIALIZER
	    .register(MineralWasherRecipe.RECIPE_GROUP,
		    () -> new FluidItem2FluidRecipeSerializer<MineralWasherRecipe>(MineralWasherRecipe::new)
			    .toSerializer());

    // Fluid2Item
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ChemicalCrystalizerRecipe>> CHEMICAL_CRYSTALIZER_SERIALIZER = RECIPE_SERIALIZER
	    .register(ChemicalCrystalizerRecipe.RECIPE_GROUP,
		    () -> new Fluid2ItemRecipeSerializer<ChemicalCrystalizerRecipe>(ChemicalCrystalizerRecipe::new)
			    .toSerializer());

    // Fluid2Gas
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ElectrolyticSeparatorRecipe>> ELECTROLYTIC_SEPARATOR_SERIALIZER = RECIPE_SERIALIZER
	    .register(ElectrolyticSeparatorRecipe.RECIPE_GROUP,
		    () -> new Fluid2GasRecipeSerializer<ElectrolyticSeparatorRecipe>(ElectrolyticSeparatorRecipe::new)
			    .toSerializer());

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ChemicalReactorRecipe>> CHEMICAL_REACTOR_SERIALIZER = RECIPE_SERIALIZER
	    .register(ChemicalReactorRecipe.RECIPE_GROUP, () -> new ChemicalReactorRecipeSerializer().toSerializer());

    // Fluid2Fluid

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ElectrolosisChamberRecipe>> ELECTROLOSIS_CHAMBER_SERIALIZER = RECIPE_SERIALIZER
	    .register(ElectrolosisChamberRecipe.RECIPE_GROUP,
		    () -> new Fluid2FluidRecipeSerializer<ElectrolosisChamberRecipe>(ElectrolosisChamberRecipe::new)
			    .toSerializer());

    /* Functional Methods */

}
