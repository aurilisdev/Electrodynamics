package electrodynamics.datagen.server.recipe;

import java.util.concurrent.CompletableFuture;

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
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import voltaic.datagen.utils.server.recipe.BaseRecipeProvider;

/**
 * MC 1.21.4 port.
 *
 * RecipeProvider is no longer a DataProvider, so DataGenerators can no longer
 * hand it to DataGenerator.addProvider directly. RecipeProvider.Runner is the
 * DataProvider now: it owns the PackOutput and creates the real provider once
 * the registry lookup future completes. This mirrors NeoForge's own
 * NeoForgeRecipeProvider.Runner and Voltaic's port.
 *
 * The generator list moved into the inner provider, because it is the inner
 * provider that owns registries/output and therefore the
 * AbstractRecipeGenerator instances that need them.
 */
public class ElectrodynamicsRecipeProvider extends RecipeProvider.Runner {

    public ElectrodynamicsRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
	super(output, lookupProvider);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
	return new ElectrodynamicsRecipes(registries, output);
    }

    @Override
    public String getName() {
	return "Electrodynamics Recipes";
    }

    private static class ElectrodynamicsRecipes extends BaseRecipeProvider {

	protected ElectrodynamicsRecipes(HolderLookup.Provider registries, RecipeOutput output) {
	    super(registries, output);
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
}