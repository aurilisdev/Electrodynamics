package electrodynamics.client;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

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
    // render stage is now its own event subclass. Stage gating therefore moved
    // from shouldRender(Stage) into per-subclass subscription: each handler is
    // invoked only at the stage it previously targeted. HandlerQuarryArm rendered at
    // AFTER_TRANSLUCENT_BLOCKS; HandlerMarkerLines and HandlerSeismicScanner both
    // rendered at AFTER_TRIPWIRE_BLOCKS. See PORTING_NOTES_1.21.8.md.
    // MC 26.1: the tripwire stage was dropped; AfterTranslucentParticles is the next
    // stage after translucent blocks, keeping the original handler order.
    @SubscribeEvent
    public static void handleRenderAfterTranslucentBlocks(RenderLevelStageEvent.AfterTranslucentBlocks event) {
	renderLevelStage(event, HandlerQuarryArm.INSTANCE);
    }

    @SubscribeEvent
    public static void handleRenderAfterTripwireBlocks(RenderLevelStageEvent.AfterTranslucentParticles event) {
	renderLevelStage(event, HandlerMarkerLines.INSTANCE, HandlerSeismicScanner.INSTANCE);
    }

    private static void renderLevelStage(RenderLevelStageEvent event, AbstractLevelStageHandler... handlers) {
	// MC 1.21.11 removed the camera, culling frustum, render tick and delta tracker
	// from RenderLevelStageEvent, and the event pose stack may be null for some
	// stages. The camera now comes from the game renderer; the culling frustum is
	// rebuilt with the same view-rotation matrix vanilla uses in
	// GameRenderer#renderLevel. MC 26.1: GameRenderer#getProjectionMatrix is gone,
	// but the render state carries the frame's actual projection matrix, which is
	// exactly what the frustum needs (no options-FOV widening required). The render
	// tick passes the world game time and the delta tracker the frame tracker; no
	// current handler reads either parameter.
	PoseStack poseStack = event.getPoseStack();
	if (poseStack == null)
		return;
	Minecraft minecraft = Minecraft.getInstance();
	Camera camera = minecraft.gameRenderer.getMainCamera();
	Frustum frustum = new Frustum(new Matrix4f().rotation(camera.rotation().conjugate(new Quaternionf())),
			new Matrix4f(event.getLevelRenderState().cameraRenderState.projectionMatrix));
	Vec3 cameraPosition = camera.position();
	frustum.prepare(cameraPosition.x, cameraPosition.y, cameraPosition.z);
	for (AbstractLevelStageHandler handler : handlers) {
	    if (handler.shouldRender()) {
		// Handlers draw through the event PoseStack; visual parity of the level-stage
		// overlays remains unverified in-game (see PORTING_NOTES_26.1.md handover).
		// MC 26.1: getModelViewMatrix() returns the immutable Matrix4fc; the handler
		// contract takes a mutable Matrix4f, so copy the snapshot.
		handler.render(camera, frustum, event.getLevelRenderer(), poseStack,
			new Matrix4f(event.getModelViewMatrix()), minecraft,
			(int) event.getLevelRenderState().gameTime, minecraft.getDeltaTracker());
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