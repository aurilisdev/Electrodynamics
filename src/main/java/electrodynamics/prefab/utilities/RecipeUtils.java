package electrodynamics.prefab.utilities;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * MC 1.21.4: {@code Level.getRecipeManager()} and
 * {@code RecipeManager.getAllRecipesFor(...)} no longer exist, so recipes of a
 * type are filtered from the manager obtained via {@code Level.recipeAccess()}
 * instead. Mirrors Voltaic's findRecipesbyType pattern.
 *
 * <p>
 * On the client {@code ClientLevel.recipeAccess()} returns a
 * {@code ClientRecipeContainer} which is not a {@code RecipeManager}, so
 * client-side lookups use the synced {@link RecipeMap} captured by
 * {@link electrodynamics.client.ClientRecipeMapCache} from
 * {@code RecipesReceivedEvent} instead.
 */
public class RecipeUtils {

    /**
     * MC 26.x: blast furnaces and smokers apply a 2x cooking speed multiplier through the fuel's
     * {@code COOKING_FUEL} component, and blasting/smoking recipes store the full, unhalved cook
     * time. Returns the time a vanilla furnace, blast furnace or smoker would take for the recipe.
     */
    public static double getDefaultCookTicks(AbstractCookingRecipe recipe) {
	double ticks = recipe.cookingTime();
	if (recipe instanceof BlastingRecipe || recipe instanceof SmokingRecipe)
	    ticks /= 2.0;
	return ticks;
    }

    private static RecipeMap clientRecipeMap = RecipeMap.EMPTY;

    public static void setClientRecipeMap(RecipeMap map) {
	clientRecipeMap = map;
    }

    public static <T extends Recipe<?>> List<RecipeHolder<T>> getAllRecipes(Level level, RecipeType<T> type) {
	if (level.isClientSide()) {
	    RecipeType<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>> anyType = (RecipeType<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>>) (RecipeType<?>) type;
	    return List.copyOf(
		    (java.util.Collection<RecipeHolder<T>>) (java.util.Collection<?>) clientRecipeMap.byType(anyType));
	}

	List<RecipeHolder<T>> recipes = new ArrayList<>();
	if (!(level.recipeAccess() instanceof RecipeManager recipeManager))
	    return recipes;
	for (RecipeHolder<?> holder : recipeManager.getRecipes()) {
	    if (holder.value().getType() == type)
		recipes.add((RecipeHolder<T>) holder);
	}
	return recipes;
    }
}