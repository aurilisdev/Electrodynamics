package electrodynamics.prefab.screen.component;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import electrodynamics.common.tile.pipelines.fluid.TileFluidPipeFilter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import voltaic.client.misc.FluidClientInfo;
import voltaic.prefab.inventory.container.types.GenericContainerBlockEntity;
import voltaic.prefab.properties.variant.SingleProperty;
import voltaic.prefab.screen.GenericScreen;
import voltaic.prefab.screen.component.ScreenComponentGeneric;
import voltaic.prefab.screen.component.types.gauges.AbstractScreenComponentGauge;
import voltaic.prefab.utilities.math.Color;

public class ScreenComponentFluidFilter extends ScreenComponentGeneric {

    private final int index;

    public ScreenComponentFluidFilter(int x, int y, int index) {
	super(AbstractScreenComponentGauge.GaugeTextures.BACKGROUND_DEFAULT, x, y);
	this.index = index;
    }

    @Override
    public void renderBackground(GuiGraphicsExtractor graphics, int xAxis, int yAxis, int guiWidth, int guiHeight) {
	super.renderBackground(graphics, xAxis, yAxis, guiWidth, guiHeight);
	GenericScreen<?> screen = (GenericScreen<?>) requireScreen();
	TileFluidPipeFilter filter = getFilter(screen);
	if (filter == null)
	    return;
	FluidStack fluid = (FluidStack) filter.filteredFluids[index].getValue();
	if (!fluid.isEmpty()) {
	    // MC 26.1 moved fluid still-texture/tint lookups out of
	    // IClientFluidTypeExtensions;
	    // FluidClientInfo resolves them through the registered FluidModel instead.
	    Identifier fluidTexture = FluidClientInfo.getStillTexture(fluid.getFluid());
	    // MC 1.21.9 removed Minecraft#getTextureAtlas; the atlas manager replaces it.
	    TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS)
		    .getSprite(fluidTexture);
	    int scale = AbstractScreenComponentGauge.GaugeTextures.BACKGROUND_DEFAULT.textureHeight() - 2;
	    // MC 1.21.8 removed RenderSystem.setShaderColor and GuiGraphicsExtractor has no
	    // global
	    // tint state,
	    // so the fluid tint goes through the colour-taking blitSprite overload per
	    // blit.
	    int tint = new Color(FluidClientInfo.getTintColor(fluid)).color();
	    for (int i = 0; i < 16; i += 16) {
		for (int j = 0; j < scale; j += 16) {
		    int drawWidth = Math.min(texture.textureWidth() - 2 - i, 16);
		    int drawHeight = Math.min(scale - j, 16);
		    int drawX = guiWidth + xLocation + 1;
		    int drawY = guiHeight + yLocation - 1 + texture.textureHeight()
			    - Math.min(scale - j, texture.textureHeight());
		    graphics.blitSprite(GuiPipeline.TEXTURED, sprite, drawX, drawY, drawWidth, drawHeight, tint);
		}
	    }
	}
	AbstractScreenComponentGauge.GaugeTextures texture = AbstractScreenComponentGauge.GaugeTextures.LEVEL_DEFAULT;
	graphics.blit(GuiPipeline.TEXTURED, texture.getLocation(), guiWidth + xLocation, guiHeight + yLocation,
		texture.textureU(), 0, texture.textureWidth(), texture.textureHeight(), texture.imageWidth(),
		texture.imageHeight());
    }

    @Override
    public void renderForeground(GuiGraphicsExtractor graphics, int xAxis, int yAxis, int guiWidth, int guiHeight) {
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
	tooltips.add(Component.translatable(fluid.getDescriptionId()).getVisualOrderText());
	graphics.setTooltipForNextFrame(screen.getFontRenderer(), tooltips, xAxis + guiWidth, yAxis + guiHeight);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
	if (!isActiveAndVisible() || !isValidClick(event.button()) || !isInClickRegion(event.x(), event.y()))
	    return false;
	onMouseClick(event.x(), event.y());
	return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
	if (!isValidClick(event.button()))
	    return false;
	onMouseRelease(event.x(), event.y());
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
	    if (!Minecraft.getInstance().hasShiftDown())
		return;
	    property.setValue(FluidStack.EMPTY);
	    Minecraft.getInstance().getSoundManager().play(
		    SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BUCKET_EMPTY)));
	    return;
	}
	ResourceHandler<FluidResource> handler = ItemAccess.forStack(holding).getCapability(Capabilities.Fluid.ITEM);
	if (handler == null || handler.size() == 0)
	    return;
	// MC 1.21.9+: drain(MAX, simulate) only queried what the item held; reading the
	// handler directly is the non-mutating equivalent and needs no transaction.
	FluidStack taken = FluidStack.EMPTY;
	for (int i = 0; i < handler.size() && taken.isEmpty(); i++) {
	    long amount = handler.getAmountAsLong(i);
	    if (amount <= 0)
		continue;
	    FluidResource resource = handler.getResource(i);
	    if (!resource.isEmpty())
		taken = resource.toStack((int) amount);
	}
	if (taken.isEmpty())
	    return;
	property.setValue(taken);
	Minecraft.getInstance().getSoundManager()
		.play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BUCKET_FILL)));
    }

    private static @Nullable TileFluidPipeFilter getFilter(GenericScreen<?> screen) {
	if (!(screen.getMenu() instanceof GenericContainerBlockEntity<?> container))
	    return null;
	return container.getSafeHost().orElse(null) instanceof TileFluidPipeFilter filter ? filter : null;
    }
}