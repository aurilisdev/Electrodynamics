package electrodynamics.client;

import java.util.ArrayList;
import java.util.List;

import electrodynamics.Electrodynamics;
import electrodynamics.client.event.guipost.HandlerArmorData;
import electrodynamics.client.event.guipost.HandlerRailgunTemperature;
import electrodynamics.client.event.levelstage.HandlerMarkerLines;
import electrodynamics.client.event.levelstage.HandlerQuarryArm;
import electrodynamics.client.event.levelstage.HandlerSeismicScanner;
import electrodynamics.client.keys.event.HandlerModeSwitchJetpack;
import electrodynamics.client.keys.event.HandlerModeSwitchServoLegs;
import electrodynamics.client.keys.event.HandlerSwapBattery;
import electrodynamics.client.keys.event.HandlerToggleNVGoggles;
import electrodynamics.client.keys.event.HandlerToggleServoLegs;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import voltaic.client.event.AbstractKeyPressHandler;
import voltaic.client.event.AbstractLevelStageHandler;
import voltaic.client.event.AbstractPostGuiOverlayHandler;

@EventBusSubscriber(modid = Electrodynamics.ID, value = { Dist.CLIENT })
public class ElectrodynamicsClientEvents {

    private static final List<AbstractKeyPressHandler> KEY_PRESS_HANDLERS = new ArrayList<>();
    private static final List<AbstractLevelStageHandler> LEVEL_STAGE_RENDER_HANDLERS = new ArrayList<>();
    private static final List<AbstractPostGuiOverlayHandler> POST_GUI_OVERLAY_HANDLERS = new ArrayList<>();

    public static void init() {
	KEY_PRESS_HANDLERS.add(new HandlerToggleNVGoggles());
	KEY_PRESS_HANDLERS.add(new HandlerToggleServoLegs());
	KEY_PRESS_HANDLERS.add(new HandlerModeSwitchServoLegs());
	KEY_PRESS_HANDLERS.add(new HandlerModeSwitchJetpack());
	KEY_PRESS_HANDLERS.add(new HandlerSwapBattery());

	LEVEL_STAGE_RENDER_HANDLERS.add(HandlerQuarryArm.INSTANCE);
	LEVEL_STAGE_RENDER_HANDLERS.add(HandlerMarkerLines.INSTANCE);
	LEVEL_STAGE_RENDER_HANDLERS.add(HandlerSeismicScanner.INSTANCE);

	POST_GUI_OVERLAY_HANDLERS.add(new HandlerRailgunTemperature());
	POST_GUI_OVERLAY_HANDLERS.add(new HandlerArmorData());
	// POST_GUI_OVERLAY_HANDLERS.add(new HandlerJetpackMode());
    }

    @SubscribeEvent
    public static void handlerGuiOverlays(RenderGuiEvent.Post event) {
	POST_GUI_OVERLAY_HANDLERS.forEach(handler -> handler.renderToScreen(event.getGuiGraphics(),
		event.getPartialTick(), Minecraft.getInstance()));
    }

    // 1.21.8: RenderLevelStageEvent became abstract and lost getStage(); each
    // render stage is now its
    // own event subclass (AfterTranslucentBlocks, AfterTripwireBlocks, ...). Stage
    // gating therefore moved
    // from shouldRender(Stage) into per-subclass subscription: each handler is
    // invoked only at the stage
    // it previously targeted. HandlerQuarryArm rendered at
    // AFTER_TRANSLUCENT_BLOCKS; HandlerMarkerLines
    // and HandlerSeismicScanner both rendered at AFTER_TRIPWIRE_BLOCKS. See
    // PORTING_NOTES_1.21.8.md.
    @SubscribeEvent
    public static void handleRenderAfterTranslucentBlocks(RenderLevelStageEvent.AfterTranslucentBlocks event) {
	renderLevelStage(event, HandlerQuarryArm.INSTANCE);
    }

    @SubscribeEvent
    public static void handleRenderAfterTripwireBlocks(RenderLevelStageEvent.AfterTripwireBlocks event) {
	renderLevelStage(event, HandlerMarkerLines.INSTANCE, HandlerSeismicScanner.INSTANCE);
    }

    private static void renderLevelStage(RenderLevelStageEvent event, AbstractLevelStageHandler... handlers) {
	for (AbstractLevelStageHandler handler : handlers) {
	    if (handler.shouldRender()) {
		// TODO(1.21.8-open-question): RenderLevelStageEvent.getProjectionMatrix() was
		// removed in
		// 1.21.8; only getModelViewMatrix() remains on the event. These level-stage
		// handlers draw
		// through the event PoseStack and do not consume this matrix directly, so the
		// substitution is
		// expected to preserve behaviour, but visual parity is unverified (a fresh
		// world has no quarry
		// arm or seismic scanner to exercise it). See PORTING_NOTES_1.21.8.md
		// §Electrodynamics.
		handler.render(event.getCamera(), event.getFrustum(), event.getLevelRenderer(), event.getPoseStack(),
			event.getModelViewMatrix(), Minecraft.getInstance(), event.getRenderTick(),
			event.getPartialTick());
	    }
	}
    }

    @SubscribeEvent
    public static void wipeRenderHashes(ClientPlayerNetworkEvent.LoggingOut event) {
	Player player = event.getPlayer();
	if (player != null) {
	    LEVEL_STAGE_RENDER_HANDLERS.forEach(AbstractLevelStageHandler::clear);
	}
    }

    @SubscribeEvent
    public static void handleKeyPress(Key event) {
	KEY_PRESS_HANDLERS.forEach(handler -> handler.handler(event, Minecraft.getInstance()));
    }

}