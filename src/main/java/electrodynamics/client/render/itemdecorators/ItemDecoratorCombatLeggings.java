package electrodynamics.client.render.itemdecorators;

import electrodynamics.common.item.gear.armor.types.ItemCombatArmor;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;
import voltaic.api.gas.GasStack;
import voltaic.api.screen.ITexture;
import voltaic.prefab.utilities.math.Color;
import voltaic.registers.VoltaicDataComponentTypes;

public class ItemDecoratorCombatLeggings implements IItemDecorator {
    @Override
    public boolean render(GuiGraphicsExtractor guiGraphics, Font font, ItemStack stack, int x, int y) {
	GasStack gas = stack.getOrDefault(VoltaicDataComponentTypes.GAS_STACK.get(), GasStack.EMPTY);

	if (gas.isEmpty() || gas.getAmount() == ItemCombatArmor.LEGGINGS_CAPACITY)
	    return false;

	int blackBoxHeight = 1;

	if (!stack.isBarVisible()) {
	    y += 1;
	    blackBoxHeight = 2;
	}

	Identifier location = ITexture.Textures.WHITE.getLocation();
	guiGraphics.blit(RenderPipelines.GUI_TEXTURED, location, x + 2, y + 12, 0, 0, 13, blackBoxHeight, 16, 16,
		new Color(0, 0, 0, 255).color());

	int width = (int) (13 * ((double) gas.getAmount() / (double) ItemCombatArmor.LEGGINGS_CAPACITY));
	guiGraphics.blit(RenderPipelines.GUI_TEXTURED, location, x + 2, y + 12, 0, 0, width, 1, 16, 16,
		new Color(0, 255, 0, 255).color());
	return false;
    }
}
