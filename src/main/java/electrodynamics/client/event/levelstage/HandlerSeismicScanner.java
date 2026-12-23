package electrodynamics.client.event.levelstage;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map.Entry;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.AABB;
import voltaic.client.event.AbstractLevelStageHandler;

public class HandlerSeismicScanner extends AbstractLevelStageHandler {

    public static final HandlerSeismicScanner INSTANCE = new HandlerSeismicScanner();

    private final HashMap<BlockPos, Long> pingedBlocks = new HashMap<>();

    @Override
    public boolean shouldRender() {
	return true; // 1.21.8: stage gating moved to per-subclass event subscription (see
		     // ElectrodynamicsClientEvents + PORTING_NOTES_1.21.8.md)
    }

    @Override
    public void render(Camera camera, Frustum frustum, LevelRenderer renderer, PoseStack stack,
	    Matrix4f projectionMatrix, Minecraft minecraft, int renderTick, DeltaTracker deltaTracker) {
	ClientLevel level = minecraft.level;
	if (level == null)
	    return;

	// MC 26.2: MultiBufferSource/BufferSource and ShapeRenderer are removed and the
	// level
	// stage event no longer exposes a submit collector, so pinged blocks are drawn
	// through
	// the per-frame gizmo pipeline instead. Gizmos are world-space, which drops the
	// old
	// camera-relative pose translation; they are collected here and submitted by
	// LevelRenderer (one frame later at worst).
	try (var _ = renderer.collectPerFrameRenderThreadGizmos()) {
	    Iterator<Entry<BlockPos, Long>> it = pingedBlocks.entrySet().iterator();
	    while (it.hasNext()) {
		Entry<BlockPos, Long> entry = it.next();
		AABB box = new AABB(entry.getKey());
		Gizmos.cuboid(box, GizmoStyle.stroke(ARGB.colorFromFloat(1.0F, 1.0F, 1.0F, 1.0F), 1.0F));

		if (System.currentTimeMillis() - entry.getValue() > 10000
			|| level.getBlockState(entry.getKey()).isAir()) {
		    it.remove();
		}
	    }
	}
    }

    @Override
    public void clear() {
	pingedBlocks.clear();
    }

    public static void addBlock(BlockPos pos) {
	INSTANCE.pingedBlocks.put(pos, System.currentTimeMillis());
    }

}
