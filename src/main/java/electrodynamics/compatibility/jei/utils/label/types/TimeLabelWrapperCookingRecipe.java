package electrodynamics.compatibility.jei.utils.label.types;

import java.util.function.DoubleSupplier;

import electrodynamics.prefab.utilities.RecipeUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.compatibility.jei.recipecategories.AbstractRecipeCategory;
import voltaic.compatibility.jei.utils.label.AbstractLabelWrapper;
import voltaic.prefab.utilities.math.Color;

public class TimeLabelWrapperCookingRecipe extends AbstractLabelWrapper {

    private final DoubleSupplier timeModifier;

    public TimeLabelWrapperCookingRecipe(int xPos, int yPos, DoubleSupplier timeModifier) {
	super(Color.JEI_TEXT_GRAY, yPos, xPos, true);
	this.timeModifier = timeModifier;
    }

    @Override
    public Component getComponent(AbstractRecipeCategory<?> category, Object recipe) {
	double ticks = RecipeUtils.getDefaultCookTicks((AbstractCookingRecipe) recipe)
		* timeModifier.getAsDouble();
	return ChatFormatter.getChatDisplayShort(ticks / 20.0, DisplayUnits.TIME_SECONDS);
    }

}
