package electrodynamics.prefab.screen.component;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import electrodynamics.common.tile.pipelines.gas.TileGasPipeFilter;
import electrodynamics.registers.ElectrodynamicsSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import voltaic.api.gas.GasAction;
import voltaic.api.gas.GasStack;
import voltaic.api.gas.IGasHandlerItem;
import voltaic.prefab.inventory.container.types.GenericContainerBlockEntity;
import voltaic.prefab.properties.variant.SingleProperty;
import voltaic.prefab.screen.GenericScreen;
import voltaic.prefab.screen.component.ScreenComponentGeneric;
import voltaic.prefab.screen.component.types.gauges.ScreenComponentGasGauge;
import voltaic.registers.VoltaicCapabilities;

public class ScreenComponentGasFilter extends ScreenComponentGeneric {

    private final int index;

    public ScreenComponentGasFilter(int x, int y, int index) {
	super(ScreenComponentGasGauge.GasGaugeTextures.BACKGROUND_DEFAULT, x, y);
	this.index = index;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int xAxis, int yAxis, int guiWidth, int guiHeight) {
	super.renderBackground(graphics, xAxis, yAxis, guiWidth, guiHeight);
	if (!(gui instanceof GenericScreen<?> screen))
	    return;
	TileGasPipeFilter filter = getFilter(screen);
	if (filter == null)
	    return;
	SingleProperty<GasStack> property = filter.filteredGases[index];
	if (!property.getValue().isEmpty())
	    ScreenComponentGasGauge.renderMercuryTexture(graphics, guiWidth + xLocation + 1, guiHeight + yLocation + 1,
		    1);
	ScreenComponentGasGauge.GasGaugeTextures texture = ScreenComponentGasGauge.GasGaugeTextures.LEVEL_DEFAULT;
	graphics.blit(RenderPipelines.GUI_TEXTURED, texture.getLocation(), guiWidth + xLocation, guiHeight + yLocation,
		texture.textureU(), texture.textureV(), texture.textureWidth(), texture.textureHeight(),
		texture.imageWidth(), texture.imageHeight());
    }

    @Override
    public void renderForeground(GuiGraphics graphics, int xAxis, int yAxis, int guiWidth, int guiHeight) {
	if (!isPointInRegion(xLocation, yLocation, xAxis, yAxis, texture.textureWidth(), texture.textureHeight())
		|| !(gui instanceof GenericScreen<?> screen))
	    return;
	TileGasPipeFilter filter = getFilter(screen);
	if (filter == null)
	    return;
	GasStack gas = (GasStack) filter.filteredGases[index].getValue();
	if (gas.isEmpty())
	    return;
	List<FormattedCharSequence> tooltips = new ArrayList<>();
	tooltips.add(gas.getGas().getDescription().getVisualOrderText());
	graphics.setTooltipForNextFrame(screen.getFontRenderer(), tooltips, xAxis, yAxis);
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
	if (!(gui instanceof GenericScreen<?> screen))
	    return;
	TileGasPipeFilter filter = getFilter(screen);
	if (filter == null)
	    return;
	SingleProperty<GasStack> property = filter.filteredGases[index];
	ItemStack holding = screen.getMenu().getCarried();
	if (holding.isEmpty()) {
	    if (!Minecraft.getInstance().hasShiftDown())
		return;
	    property.setValue(GasStack.EMPTY);
	    playPressureReleaseSound();
	    return;
	}
	IGasHandlerItem handler = holding.getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM);
	if (handler == null)
	    return;
	GasStack taken = handler.drain(Integer.MAX_VALUE, GasAction.SIMULATE);
	if (taken.isEmpty())
	    return;
	property.setValue(taken);
	playPressureReleaseSound();
    }

    private static @Nullable TileGasPipeFilter getFilter(GenericScreen<?> screen) {
	if (!(screen.getMenu() instanceof GenericContainerBlockEntity<?> container))
	    return null;
	return container.getSafeHost().filter(TileGasPipeFilter.class::isInstance).map(TileGasPipeFilter.class::cast)
		.orElse(null);
    }

    private static void playPressureReleaseSound() {
	Minecraft.getInstance().getSoundManager()
		.play(SimpleSoundInstance.forUI(ElectrodynamicsSounds.SOUND_PRESSURERELEASE.get(), 1.0F));
    }
}