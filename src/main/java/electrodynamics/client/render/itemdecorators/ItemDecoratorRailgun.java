package electrodynamics.client.render.itemdecorators;

import electrodynamics.common.item.gear.tools.electric.utils.ItemRailgun;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.fluids.FluidStack;
import voltaic.api.fluid.FluidStackComponent;
import voltaic.api.screen.ITexture;
import voltaic.prefab.utilities.math.Color;
import voltaic.registers.VoltaicDataComponentTypes;

public class ItemDecoratorRailgun implements IItemDecorator {
    @Override
    public boolean render(GuiGraphicsExtractor guiGraphics, Font font, ItemStack stack, int x, int y) {

	FluidStack fluid = stack.getOrDefault(VoltaicDataComponentTypes.FLUID_STACK.get(),
		FluidStackComponent.EMPTY).fluid;

	if (fluid.isEmpty() || fluid.getAmount() == ItemRailgun.CAPACITY)
	    return false;

	int blackBoxHeight = 1;

	if (!stack.isBarVisible()) {
	    y += 1;
	    blackBoxHeight = 2;
	}

	Identifier location = ITexture.Textures.WHITE.getLocation();
	guiGraphics.blit(RenderPipelines.GUI_TEXTURED, location, x + 2, y + 12, 0, 0, 13, blackBoxHeight, 16, 16,
		new Color(0, 0, 0, 255).color());

	int width = (int) (13 * ((double) fluid.getAmount() / (double) ItemRailgun.CAPACITY));
	guiGraphics.blit(RenderPipelines.GUI_TEXTURED, location, x + 2, y + 12, 0, 0, width, 1, 16, 16,
		new Color(0, 255, 0, 255).color());

	return false;
    }
}
