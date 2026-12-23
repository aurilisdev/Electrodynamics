package electrodynamics.client.event.levelstage;

import java.util.HashMap;
import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.Gizmos.TemporaryCollection;
import net.minecraft.world.phys.AABB;
import voltaic.client.event.AbstractLevelStageHandler;

public class HandlerMarkerLines extends AbstractLevelStageHandler {

    public static final HandlerMarkerLines INSTANCE = new HandlerMarkerLines();

    private final HashMap<BlockPos, List<AABB>> markerLines = new HashMap<>();

    @Override
    public boolean shouldRender() {
	return true; // 1.21.8: stage gating moved to per-subclass event subscription (see
		     // ElectrodynamicsClientEvents + PORTING_NOTES_1.21.8.md)
    }

    @Override
    public void render(Camera camera, Frustum frustum, LevelRenderer renderer, PoseStack stack,
	    Matrix4f projectionMatrix, Minecraft minecraft, int renderTick, DeltaTracker deltaTracker) {

	// MC 26.2: MultiBufferSource/BufferSource is removed and the level stage event
	// no longer
	// exposes a submit collector, so marker volumes are drawn through the per-frame
	// gizmo
	// pipeline instead. The old beacon-sheet solid-colour box becomes a stroked and
	// filled
	// cuboid in the same red; exact beam blending is not expressible with gizmos.
	// Gizmos are
	// world-space, dropping the old camera-relative pose translation.
	try (TemporaryCollection _ = renderer.collectPerFrameRenderThreadGizmos()) {
	    markerLines.forEach((pos, list) -> list
		    .forEach(aabb -> Gizmos.cuboid(aabb, GizmoStyle.strokeAndFill(0xFFFF0000, 2.0F, 0x66FF0000))));
	}
    }

    @Override
    public void clear() {
	markerLines.clear();
    }

    public static boolean containsLines(BlockPos pos) {
	return INSTANCE.markerLines.containsKey(pos);
    }

    public static void addLines(BlockPos pos, List<AABB> lines) {
	INSTANCE.markerLines.put(pos, lines);
    }

    public static void removeLines(BlockPos pos) {
	INSTANCE.markerLines.remove(pos);
    }

}
