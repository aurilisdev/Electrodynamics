package electrodynamics.client.event.levelstage;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map.Entry;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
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

	MultiBufferSource.BufferSource buffer = minecraft.renderBuffers().bufferSource();
	VertexConsumer builder = buffer.getBuffer(RenderTypes.LINES);
	Vec3 camPos = camera.position();

	Iterator<Entry<BlockPos, Long>> it = pingedBlocks.entrySet().iterator();
	while (it.hasNext()) {
	    Entry<BlockPos, Long> entry = it.next();
	    AABB box = new AABB(entry.getKey());
	    stack.pushPose();
	    stack.translate(-camPos.x, -camPos.y, -camPos.z);
	    // MC 1.21.9 removed ShapeRenderer.renderLineBox; Block.box reproduces the same
// edges and the colour/width arguments replace the old float colour (width 1.0
// matches the old default of no explicit line width).
ShapeRenderer.renderShape(stack, builder,
        Block.box(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ), 0.0, 0.0, 0.0,
        ARGB.colorFromFloat(1.0F, 1.0F, 1.0F, 1.0F), 1.0F);
	    stack.popPose();

	    if (System.currentTimeMillis() - entry.getValue() > 10000 || level.getBlockState(entry.getKey()).isAir()) {
		it.remove();
	    }
	}
	buffer.endBatch(RenderTypes.LINES);
    }

    @Override
    public void clear() {
	pingedBlocks.clear();
    }

    public static void addBlock(BlockPos pos) {
	INSTANCE.pingedBlocks.put(pos, System.currentTimeMillis());
    }

}
