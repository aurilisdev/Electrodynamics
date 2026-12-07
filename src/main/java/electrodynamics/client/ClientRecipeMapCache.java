package electrodynamics.client;

import electrodynamics.Electrodynamics;
import electrodynamics.prefab.utilities.RecipeUtils;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

/**
 * MC 1.21.4: {@code ClientLevel.recipeAccess()} returns a
 * {@code ClientRecipeContainer}, never a {@code RecipeManager}, so
 * {@link RecipeUtils#getAllRecipes} cannot enumerate recipes on the client via
 * the level. NeoForge posts {@link RecipesReceivedEvent} with the synced
 * {@link RecipeMap} whenever the server sends its recipe cache - JEI's own
 * start observer reacts to the same event, so this listener runs at HIGHEST
 * priority to guarantee the cache is populated before JEI registers recipes.
 */
@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = Electrodynamics.ID, value = Dist.CLIENT)
public class ClientRecipeMapCache {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRecipesReceived(RecipesReceivedEvent event) {
	RecipeUtils.setClientRecipeMap(event.getRecipeMap());
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
	RecipeUtils.setClientRecipeMap(RecipeMap.EMPTY);
    }
}