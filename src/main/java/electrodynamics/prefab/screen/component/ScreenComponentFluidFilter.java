package electrodynamics.prefab.screen.component;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.mojang.blaze3d.systems.RenderSystem;

import electrodynamics.common.tile.pipelines.fluid.TileFluidPipeFilter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import voltaic.prefab.inventory.container.types.GenericContainerBlockEntity;
import voltaic.prefab.properties.variant.SingleProperty;
import voltaic.prefab.screen.GenericScreen;
import voltaic.prefab.screen.component.ScreenComponentGeneric;
import voltaic.prefab.screen.component.types.gauges.AbstractScreenComponentGauge;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.Color;

public class ScreenComponentFluidFilter extends ScreenComponentGeneric {

    private final int index;

    public ScreenComponentFluidFilter(int x, int y, int index) {
	super(AbstractScreenComponentGauge.GaugeTextures.BACKGROUND_DEFAULT, x, y);
	this.index = index;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int xAxis, int yAxis, int guiWidth, int guiHeight) {
	super.renderBackground(graphics, xAxis, yAxis, guiWidth, guiHeight);
	GenericScreen<?> screen = (GenericScreen<?>) requireScreen();
	TileFluidPipeFilter filter = getFilter(screen);
	if (filter == null)
	    return;
	FluidStack fluid = (FluidStack) filter.filteredFluids[index].getValue();
	if (!fluid.isEmpty()) {
	    ResourceLocation fluidTexture = IClientFluidTypeExtensions.of(fluid.getFluid()).getStillTexture();
	    if (fluidTexture != null) {
		TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
			.apply(fluidTexture);
		RenderingUtils.bindTexture(sprite.atlasLocation());
		int scale = AbstractScreenComponentGauge.GaugeTextures.BACKGROUND_DEFAULT.textureHeight() - 2;
		RenderingUtils
			.setShaderColor(new Color(IClientFluidTypeExtensions.of(fluid.getFluid()).getTintColor(fluid)));
		for (int i = 0; i < 16; i += 16) {
		    for (int j = 0; j < scale; j += 16) {
			int drawWidth = Math.min(texture.textureWidth() - 2 - i, 16);
			int drawHeight = Math.min(scale - j, 16);
			int drawX = guiWidth + xLocation + 1;
			int drawY = guiHeight + yLocation - 1 + texture.textureHeight()
				- Math.min(scale - j, texture.textureHeight());
			graphics.blitSprite(RenderType.GUI_TEXTURED, sprite, drawX, drawY, drawWidth, drawHeight);
		    }
		}
		RenderSystem.setShaderColor(1, 1, 1, 1);
	    }
	}
	AbstractScreenComponentGauge.GaugeTextures texture = AbstractScreenComponentGauge.GaugeTextures.LEVEL_DEFAULT;
	graphics.blit(RenderType.GUI_TEXTURED, texture.getLocation(), guiWidth + xLocation, guiHeight + yLocation,
		texture.textureU(), 0, texture.textureWidth(), texture.textureHeight(), texture.imageWidth(),
		texture.imageHeight());
    }

    @Override
    public void renderForeground(GuiGraphics graphics, int xAxis, int yAxis, int guiWidth, int guiHeight) {
	if (!isPointInRegion(xLocation, yLocation, xAxis, yAxis, texture.textureWidth(), texture.textureHeight()))
	    return;
	GenericScreen<?> screen = (GenericScreen<?>) requireScreen();
	TileFluidPipeFilter filter = getFilter(screen);
	if (filter == null)
	    return;
	FluidStack fluid = (FluidStack) filter.filteredFluids[index].getValue();
	if (fluid.isEmpty())
	    return;
	List<FormattedCharSequence> tooltips = new ArrayList<>();
	tooltips.add(Component.translatable(fluid.getFluidType().getDescriptionId()).getVisualOrderText());
	graphics.renderTooltip(screen.getFontRenderer(), tooltips, xAxis, yAxis);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
	if (!isActiveAndVisible() || !isValidClick(button) || !isInClickRegion(mouseX, mouseY))
	    return false;
	onMouseClick(mouseX, mouseY);
	return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
	if (!isValidClick(button))
	    return false;
	onMouseRelease(mouseX, mouseY);
	return true;
    }

    @Override
    public void onMouseClick(double mouseX, double mouseY) {
	GenericScreen<?> screen = (GenericScreen<?>) requireScreen();
	TileFluidPipeFilter filter = getFilter(screen);
	if (filter == null)
	    return;
	SingleProperty<FluidStack> property = filter.filteredFluids[index];
	ItemStack holding = screen.getMenu().getCarried();
	if (holding.isEmpty()) {
	    if (!Screen.hasShiftDown())
		return;
	    property.setValue(FluidStack.EMPTY);
	    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BUCKET_EMPTY, 1.0F));
	    return;
	}
	IFluidHandlerItem handler = holding.getCapability(Capabilities.FluidHandler.ITEM);
	if (handler == null)
	    return;
	FluidStack taken = handler.drain(Integer.MAX_VALUE, FluidAction.SIMULATE);
	if (taken.isEmpty())
	    return;
	property.setValue(taken);
	Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BUCKET_FILL, 1.0F));
    }

    private static @Nullable TileFluidPipeFilter getFilter(GenericScreen<?> screen) {
	if (!(screen.getMenu() instanceof GenericContainerBlockEntity<?> container))
	    return null;
	return container.getSafeHost().filter(TileFluidPipeFilter.class::isInstance)
		.map(TileFluidPipeFilter.class::cast).orElse(null);
    }
}