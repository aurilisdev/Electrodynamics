package electrodynamics.client.render.itemdecorators;

import electrodynamics.common.item.gear.tools.electric.utils.ItemRailgun;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.fluids.FluidStack;
import voltaic.api.fluid.FluidStackComponent;
import voltaic.api.screen.ITexture;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.Color;
import voltaic.registers.VoltaicDataComponentTypes;

public class ItemDecoratorRailgun implements IItemDecorator {
    @Override
    public boolean render(GuiGraphics guiGraphics, Font font, ItemStack stack, int x, int y) {

	FluidStack fluid = stack.getOrDefault(VoltaicDataComponentTypes.FLUID_STACK.get(),
		FluidStackComponent.EMPTY).fluid;

	if (fluid.isEmpty() || fluid.getAmount() == ItemRailgun.CAPACITY)
	    return false;

	int blackBoxHeight = 1;

	if (!stack.isBarVisible()) {
	    y += 1;
	    blackBoxHeight = 2;
	}

	RenderingUtils.setShaderColor(new Color(0, 0, 0, 255));
	ResourceLocation location = ITexture.Textures.WHITE.getLocation();
	guiGraphics.blit(RenderType.GUI_TEXTURED, location, x + 2, y + 12, 0, 0, 13, blackBoxHeight, 16, 16);
	RenderingUtils.setShaderColor(new Color(0, 255, 0, 255));

	int width = (int) (13 * ((double) fluid.getAmount() / (double) ItemRailgun.CAPACITY));
	guiGraphics.blit(RenderType.GUI_TEXTURED, location, x + 2, y + 12, 0, 0, width, 1, 16, 16);
	RenderingUtils.resetShaderColor();

	return false;
    }
}
