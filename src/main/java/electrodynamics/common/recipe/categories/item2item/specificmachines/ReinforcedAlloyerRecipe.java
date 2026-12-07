package electrodynamics.common.recipe.categories.item2item.specificmachines;

import java.util.List;

import electrodynamics.Electrodynamics;
import electrodynamics.registers.ElectrodynamicsRecipes;
import net.minecraft.resources.ResourceLocation;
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

public class ReinforcedAlloyerRecipe extends Item2ItemRecipe {

    public static final String RECIPE_GROUP = "reinforced_alloyer_recipe";
    public static final ResourceLocation RECIPE_ID = Electrodynamics.rl(RECIPE_GROUP);

    public ReinforcedAlloyerRecipe(String group, List<CountableIngredient> inputs, ItemStack output, double experience,
	    int ticks, double usagePerTick, List<ProbableItem> itemBiproducts, List<ProbableFluid> fluidBiproducts,
	    List<ProbableGas> gasBiproducts) {
	super(group, inputs, output, experience, ticks, usagePerTick, itemBiproducts, fluidBiproducts, gasBiproducts);
    }

    @Override
    public RecipeSerializer<? extends Recipe<VoltaicRecipe>> getSerializer() {
	return ElectrodynamicsRecipes.REINFORCED_ALLOYER_SERIALIZER.get();
    }

    @Override
    public RecipeType<? extends Recipe<VoltaicRecipe>> getType() {
	return ElectrodynamicsRecipes.REINFORCED_ALLOYER_TYPE.get();
    }

}
