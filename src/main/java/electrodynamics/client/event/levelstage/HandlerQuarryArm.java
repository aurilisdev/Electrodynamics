package electrodynamics.client.event.levelstage;

import java.util.HashMap;
import java.util.Objects;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;

import electrodynamics.client.ElectrodynamicsClientRegister;
import electrodynamics.common.item.subtype.SubtypeDrillHead;
import electrodynamics.prefab.utilities.object.QuarryArmDataHolder;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import voltaic.client.event.AbstractLevelStageHandler;
import voltaic.prefab.utilities.math.Color;
import voltaic.prefab.utilities.math.PrecisionVector;

public class HandlerQuarryArm extends AbstractLevelStageHandler {

    public static final HandlerQuarryArm INSTANCE = new HandlerQuarryArm();

    private final HashMap<BlockPos, QuarryArmDataHolder> armsToRender = new HashMap<>();

    @Override
    public boolean shouldRender() {
	return true; // 1.21.8: stage gating moved to per-subclass event subscription (see
		     // ElectrodynamicsClientEvents + PORTING_NOTES_1.21.8.md)
    }

    @Override
    public void render(Camera camera, Frustum frustum, LevelRenderer renderer, PoseStack stack,
	    Matrix4f projectionMatrix, Minecraft minecraft, int renderTick, DeltaTracker deltaTracker) {

	Level level = minecraft.level;
	if (level == null || armsToRender.isEmpty())
	    return;

	// MC 26.2: MultiBufferSource/BufferSource is removed and the level stage event
	// no longer
	// exposes a submit collector, so the arm overlay is drawn through the per-frame
	// gizmo
	// pipeline instead. Textured solid boxes degrade to coloured stroke-and-fill
	// cuboids and
	// the rotating wheel models become static placeholder cuboids; visual parity
	// was already
	// unverified for these overlays as of 26.1 (see PORTING_NOTES_26.1.md
	// handover). Gizmos
	// are world-space, dropping the old camera-relative pose translation. The
	// original code
	// sampled every part colour from the same arm-texture pixel, so one colour
	// feeds all
	// part groups here as well.
	Color colorFrame = new Color(ElectrodynamicsClientRegister
		.getSprite(ElectrodynamicsClientRegister.TEXTURE_QUARRYARM).getPixelARGB(0, 10, 10));

	try (var _ = renderer.collectPerFrameRenderThreadGizmos()) {

	    armsToRender.forEach((pos, data) -> {
		data.lightParts().forEach(pair -> partGizmo(frustum, pair, colorFrame));
		data.darkParts().forEach(pair -> partGizmo(frustum, pair, colorFrame));
		data.titaniumParts().forEach(pair -> partGizmo(frustum, pair, colorFrame));

		SubtypeDrillHead headType = data.headType();
		if (headType != null) {
		    Pair<PrecisionVector, AABB> drillHead = Objects.requireNonNull(data.drillHead());
		    // Should never be null if headType isnt null. ^^^^
		    PrecisionVector vec = drillHead.getFirst();
		    AABB aabb = vec.shiftRemainder(drillHead.getSecond());
		    if (!frustum.isVisible(vec.shiftWhole(aabb)))
			return;
		    // MC 26.2: the drill-head spin animation is not expressible as axis-aligned
		    // gizmos; the box is drawn without rotation.
		    Gizmos.cuboid(vec.shiftWhole(aabb), partStyle(argbOf(colorFrame)));
		}

		wheelGizmo(data.leftWheel().vector(), colorFrame);
		wheelGizmo(data.rightWheel().vector(), colorFrame);
		wheelGizmo(data.bottomWheel().vector(), colorFrame);
		wheelGizmo(data.topWheel().vector(), colorFrame);
	    });

	    armsToRender.forEach((pos, data) -> {
		BlockPos start = data.corners().get(0);
		BlockPos nearCorner = data.corners().get(1);
		BlockPos farCorner = data.corners().get(2);
		BlockPos end = data.corners().get(3);

		int time = 200;
		int cutoff = 180;
		int half = (time - cutoff) / 2;

		float alpha = level.getGameTime() % time;

		if (alpha < cutoff)
		    return;

		alpha = time - alpha;
		if (alpha <= half) {
		    alpha = alpha / half;
		} else {
		    alpha = alpha - half;
		    alpha = 1.0F - alpha / half;
		}
		double deltaX = nearCorner.getX() - start.getX();
		double deltaZ = nearCorner.getZ() - start.getZ();

		AABB beam = new AABB(0.4375, 0.5625, 0.4375, deltaX * data.signs()[0] + 0.5625, 0.6875,
			deltaZ * data.signs()[0] + 0.5625);

		beamGizmo(frustum, beam, start, alpha);

		deltaX = farCorner.getX() - start.getX();
		deltaZ = farCorner.getZ() - start.getZ();
		beam = new AABB(0.4375, 0.5625, 0.4375, deltaX * data.signs()[1] + 0.5625, 0.6875,
			deltaZ * data.signs()[1] + 0.5625);

		beamGizmo(frustum, beam, start, alpha);

		deltaX = end.getX() - nearCorner.getX();
		deltaZ = end.getZ() - nearCorner.getZ();
		beam = new AABB(0.4375, 0.5625, 0.4375, deltaX * data.signs()[2] + 0.5625, 0.6875,
			deltaZ * data.signs()[2] + 0.5625);

		beamGizmo(frustum, beam, end, alpha);

		deltaX = end.getX() - farCorner.getX();
		deltaZ = end.getZ() - farCorner.getZ();
		beam = new AABB(0.4375, 0.5625, 0.4375, deltaX * data.signs()[3] + 0.5625, 0.6875,
			deltaZ * data.signs()[3] + 0.5625);

		beamGizmo(frustum, beam, end, alpha);
	    });
	}
    }

    private static int argbOf(Color color) {
	return ARGB.color((int) (color.aFloat() * 255.0F), (int) (color.rFloat() * 255.0F),
		(int) (color.gFloat() * 255.0F), (int) (color.bFloat() * 255.0F));
    }

    private static GizmoStyle partStyle(int argb) {
	return GizmoStyle.strokeAndFill(argb, 1.5F, ARGB.multiplyAlpha(argb, 0.6F));
    }

    private static void partGizmo(Frustum frustum, Pair<PrecisionVector, AABB> pair, Color color) {
	PrecisionVector vec = pair.getFirst();
	AABB aabb = vec.shiftRemainder(pair.getSecond());
	AABB world = vec.shiftWhole(aabb);
	if (!frustum.isVisible(world))
	    return;
	Gizmos.cuboid(world, partStyle(argbOf(color)));
    }

    /**
     * MC 26.2: placeholder for the removed textured wheel models - a small static
     * cuboid at the wheel hub.
     */
    private static void wheelGizmo(PrecisionVector vec, Color color) {
	AABB box = new AABB(-0.5, -0.5, -0.5, 0.5, 0.5, 0.5).move(vec.totX(), vec.totY(), vec.totZ());
	Gizmos.cuboid(box, GizmoStyle.stroke(argbOf(color), 1.5F));
    }

    private static void beamGizmo(Frustum frustum, AABB beam, BlockPos corner, float alpha) {
	AABB world = beam.move(corner.getX(), corner.getY(), corner.getZ());
	if (!frustum.isVisible(world))
	    return;
	int stroke = ARGB.color((int) (alpha * 255.0F), 255, 0, 0);
	Gizmos.cuboid(world, GizmoStyle.strokeAndFill(stroke, 1.5F, ARGB.multiplyAlpha(0xFFFF0000, alpha * 0.6F)));
    }

    @Override
    public void clear() {
	armsToRender.clear();
    }

    public static void addRenderData(BlockPos pos, QuarryArmDataHolder data) {
	INSTANCE.armsToRender.put(pos, data);
    }

    public static void removeRenderData(BlockPos pos) {
	INSTANCE.armsToRender.remove(pos);
    }

}
