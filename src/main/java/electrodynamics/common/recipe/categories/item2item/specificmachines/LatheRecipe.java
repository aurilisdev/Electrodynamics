package electrodynamics.common.recipe.categories.item2item.specificmachines;

import java.util.List;

import electrodynamics.registers.ElectrodynamicsRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import voltaic.common.recipe.VoltaicRecipe;
import voltaic.common.recipe.categories.item2item.Item2ItemRecipe;
import voltaic.common.recipe.recipeutils.CountableIngredient;
import voltaic.common.recipe.recipeutils.ProbableFluid;
import voltaic.common.recipe.recipeutils.ProbableGas;
import voltaic.common.recipe.recipeutils.ProbableItem;

public class LatheRecipe extends Item2ItemRecipe {

    public static final String RECIPE_GROUP = "lathe_recipe";

    public LatheRecipe(String group, List<CountableIngredient> inputs, ItemStack output, double experience, int ticks,
	    double usagePerTick, List<ProbableItem> itemBiproducts, List<ProbableFluid> fluidBiproducts,
	    List<ProbableGas> gasBiproducts) {
	super(group, inputs, output, experience, ticks, usagePerTick, itemBiproducts, fluidBiproducts, gasBiproducts);
    }

    @Override
    public RecipeSerializer<? extends Recipe<VoltaicRecipe>> getSerializer() {
	return ElectrodynamicsRecipes.LATHE_SERIALIZER.get();
    }

    @Override
    public RecipeType<? extends Recipe<VoltaicRecipe>> getType() {
	return ElectrodynamicsRecipes.LATHE_TYPE.get();
    }

}
