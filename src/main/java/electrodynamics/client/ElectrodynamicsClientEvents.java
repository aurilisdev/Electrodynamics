package electrodynamics.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;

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
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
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
	// MC 1.21.11 removed the camera, culling frustum, render tick and delta tracker
	// from RenderLevelStageEvent, and the event pose stack may be null for some
	// stages. The camera now comes from the game renderer; the culling frustum is
	// rebuilt with the same view-rotation and projection matrices vanilla uses in
	// GameRenderer#renderLevel, widened to the options FOV * 1.5 (the maximum fov
	// modifier clamp, also covering the fixed 90 FO of panoramic mode) so it can
	// never be narrower than the render frustum and cull on-screen geometry. The
	// render tick passes the world game time and the delta tracker the frame
	// tracker; no current handler reads either parameter.
	PoseStack poseStack = event.getPoseStack();
	if (poseStack == null)
		return;
	Minecraft minecraft = Minecraft.getInstance();
	Camera camera = minecraft.gameRenderer.getMainCamera();
	Frustum frustum = new Frustum(new Matrix4f().rotation(camera.rotation().conjugate(new Quaternionf())),
			minecraft.gameRenderer
					.getProjectionMatrix(Math.max(minecraft.options.fov().get().floatValue() * 1.5F, 90.0F)));
	Vec3 cameraPosition = camera.position();
	frustum.prepare(cameraPosition.x, cameraPosition.y, cameraPosition.z);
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
		handler.render(camera, frustum, event.getLevelRenderer(), poseStack,
			event.getModelViewMatrix(), minecraft, (int) event.getLevelRenderState().gameTime,
			minecraft.getDeltaTracker());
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