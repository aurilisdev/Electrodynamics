package electrodynamics.datagen.server.recipe;

import electrodynamics.datagen.server.recipe.types.custom.ElectrodynamicsChemicalReactorRecipes;
import electrodynamics.datagen.server.recipe.types.custom.fluid2fluid.ElectrodynamicsElectrolosisChamberRecipes;
import electrodynamics.datagen.server.recipe.types.custom.fluid2gas.ElectrodynamicsElectrolyticSeparatorRecipes;
import electrodynamics.datagen.server.recipe.types.custom.fluid2item.ElectrodynamicsChemicalCrystallizerRecipes;
import electrodynamics.datagen.server.recipe.types.custom.fluiditem2fluid.ElectrodynamicsChemicalMixerRecipes;
import electrodynamics.datagen.server.recipe.types.custom.fluiditem2fluid.ElectrodynamicsFermentationPlantRecipes;
import electrodynamics.datagen.server.recipe.types.custom.fluiditem2fluid.ElectrodynamicsMineralWasherRecipes;
import electrodynamics.datagen.server.recipe.types.custom.item2item.ElectrodynamicsEnergizedAlloyerRecipes;
import electrodynamics.datagen.server.recipe.types.custom.item2item.ElectrodynamicsLatheRecipes;
import electrodynamics.datagen.server.recipe.types.custom.item2item.ElectrodynamicsMineralCrusherRecipes;
import electrodynamics.datagen.server.recipe.types.custom.item2item.ElectrodynamicsMineralGrinderRecipes;
import electrodynamics.datagen.server.recipe.types.custom.item2item.ElectrodynamicsOxidationFurnaceRecipes;
import electrodynamics.datagen.server.recipe.types.custom.item2item.ElectrodynamicsReinforcedAlloyerRecipes;
import electrodynamics.datagen.server.recipe.types.custom.item2item.ElectrodynamicsWireMillRecipes;
import electrodynamics.datagen.server.recipe.types.vanilla.ElectrodynamicsCraftingTableRecipes;
import electrodynamics.datagen.server.recipe.types.vanilla.ElectrodynamicsSmeltingRecipes;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Recipe;
import voltaic.datagen.utils.server.recipe.BaseRecipeProvider;

/**
 * MC 26.3 port.
 *
 * RecipeProvider.Runner is gone and providers are no longer DataProviders - the
 * datapack registry gatherer builds this one via .recipe(...) with the recipe
 * and advancement bootstrap contexts, wired in
 * electrodynamics.datagen.DataGenerators. The generator list lives directly in
 * addRecipes(), exactly like Voltaic's port (VoltaicRecipeProvider).
 */
public class ElectrodynamicsRecipeProvider extends BaseRecipeProvider {

    public ElectrodynamicsRecipeProvider(BootstrapContext<Recipe<?>> recipes,
	    BootstrapContext<Advancement> advancements) {
	super(recipes, advancements);
    }

    @Override
    public void addRecipes() {
	generators.add(new ElectrodynamicsCraftingTableRecipes());
	generators.add(new ElectrodynamicsSmeltingRecipes());
	generators.add(new ElectrodynamicsElectrolyticSeparatorRecipes());
	generators.add(new ElectrodynamicsChemicalCrystallizerRecipes());
	generators.add(new ElectrodynamicsMineralWasherRecipes());
	generators.add(new ElectrodynamicsFermentationPlantRecipes());
	generators.add(new ElectrodynamicsChemicalMixerRecipes());
	generators.add(new ElectrodynamicsEnergizedAlloyerRecipes());
	generators.add(new ElectrodynamicsLatheRecipes());
	generators.add(new ElectrodynamicsMineralCrusherRecipes());
	generators.add(new ElectrodynamicsMineralGrinderRecipes());
	generators.add(new ElectrodynamicsOxidationFurnaceRecipes());
	generators.add(new ElectrodynamicsReinforcedAlloyerRecipes());
	generators.add(new ElectrodynamicsWireMillRecipes());
	generators.add(new ElectrodynamicsChemicalReactorRecipes());
	generators.add(new ElectrodynamicsElectrolosisChamberRecipes());
    }
}