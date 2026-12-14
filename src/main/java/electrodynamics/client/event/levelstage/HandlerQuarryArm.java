package electrodynamics.client.event.levelstage;

import java.util.HashMap;
import java.util.Objects;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Pair;

import electrodynamics.client.ElectrodynamicsClientRegister;
import electrodynamics.common.item.subtype.SubtypeDrillHead;
import electrodynamics.prefab.utilities.object.QuarryArmDataHolder;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.data.AtlasIds;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import voltaic.client.VoltaicClientRegister;
import voltaic.client.event.AbstractLevelStageHandler;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.Color;
import voltaic.prefab.utilities.math.MathUtils;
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

	MultiBufferSource.BufferSource buffer = minecraft.renderBuffers().bufferSource();
	Vec3 camPos = camera.position();

	TextureAtlasSprite armTexture = ElectrodynamicsClientRegister
		.getSprite(ElectrodynamicsClientRegister.TEXTURE_QUARRYARM);
	float u0Frame = armTexture.getU0();
	float u1Frame = armTexture.getU1();
	float v0Frame = armTexture.getV0();
	float v1Frame = armTexture.getV1();
	Color colorFrame = new Color(armTexture.getPixelRGBA(0, 10, 10));

	TextureAtlasSprite darkArmTexture = ElectrodynamicsClientRegister
		.getSprite(ElectrodynamicsClientRegister.TEXTURE_QUARRYARM_DARK);
	float u0FrameDark = darkArmTexture.getU0();
	float u1FrameDark = darkArmTexture.getU1();
	float v0FrameDark = darkArmTexture.getV0();
	float v1FrameDark = darkArmTexture.getV1();
	Color colorFrameDark = new Color(armTexture.getPixelRGBA(0, 10, 10));

	TextureAtlasSprite titaniumTexture = minecraft.getAtlasManager()
		.getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(SubtypeDrillHead.titanium.blockTextureLoc);
	float u0Titanium = titaniumTexture.getU0();
	float u1Titanium = titaniumTexture.getU1();
	float v0Titanium = titaniumTexture.getV0();
	float v1Titanium = titaniumTexture.getV1();
	Color colorTitanium = new Color(armTexture.getPixelRGBA(0, 10, 10));

	TextureAtlasSprite whiteTexture = VoltaicClientRegister.whiteSprite();
	float u0White = whiteTexture.getU0();
	float u1White = whiteTexture.getU1();
	float v0White = whiteTexture.getV0();
	float v1White = whiteTexture.getV1();

	VertexConsumer armBuilder = buffer.getBuffer(Sheets.solidBlockSheet());

	stack.pushPose();
	stack.translate(-camPos.x, -camPos.y, -camPos.z);
	armsToRender.forEach((pos, data) -> {
	    data.lightParts().forEach(pair -> {
		PrecisionVector vec = pair.getFirst();
		AABB aabb = vec.shiftRemainder(pair.getSecond());
		if (!frustum.isVisible(vec.shiftWhole(aabb)))
		    return;
		stack.pushPose();
		stack.translate(vec.x, vec.y, vec.z);
		RenderingUtils.renderFilledBoxNoOverlay(stack, armBuilder, aabb, colorFrame.rFloat(),
			colorFrame.gFloat(), colorFrame.bFloat(), colorFrame.aFloat(), u0Frame, v0Frame, u1Frame,
			v1Frame, LevelRenderer.getLightColor(level, new BlockPos(vec.x, vec.y, vec.z)),
			RenderingUtils.ALL_FACES);
		stack.popPose();
	    });
	    data.darkParts().forEach(pair -> {
		PrecisionVector vec = pair.getFirst();
		AABB aabb = vec.shiftRemainder(pair.getSecond());
		if (!frustum.isVisible(vec.shiftWhole(aabb)))
		    return;
		stack.pushPose();
		stack.translate(vec.x, vec.y, vec.z);
		RenderingUtils.renderFilledBoxNoOverlay(stack, armBuilder, aabb, colorFrameDark.rFloat(),
			colorFrameDark.gFloat(), colorFrameDark.bFloat(), colorFrameDark.aFloat(), u0FrameDark,
			v0FrameDark, u1FrameDark, v1FrameDark,
			LevelRenderer.getLightColor(level, new BlockPos(vec.x, vec.y, vec.z)),
			RenderingUtils.ALL_FACES);
		stack.popPose();
	    });
	    data.titaniumParts().forEach(pair -> {
		PrecisionVector vec = pair.getFirst();
		AABB aabb = vec.shiftRemainder(pair.getSecond());
		if (!frustum.isVisible(vec.shiftWhole(aabb)))
		    return;
		stack.pushPose();
		stack.translate(vec.x, vec.y, vec.z);
		RenderingUtils.renderFilledBoxNoOverlay(stack, armBuilder, aabb, colorTitanium.rFloat(),
			colorTitanium.gFloat(), colorTitanium.bFloat(), colorTitanium.aFloat(), u0Titanium, v0Titanium,
			u1Titanium, v1Titanium, LevelRenderer.getLightColor(level, new BlockPos(vec.x, vec.y, vec.z)),
			RenderingUtils.ALL_FACES);
		stack.popPose();
	    });
	    SubtypeDrillHead headType = data.headType();
	    if (headType != null) {
		Pair<PrecisionVector, AABB> drillHead = Objects.requireNonNull(data.drillHead());
		// Should never be null if headType isnt null. ^^^^
		PrecisionVector vec = drillHead.getFirst();
		AABB aabb = vec.shiftRemainder(drillHead.getSecond());
		if (!frustum.isVisible(vec.shiftWhole(aabb)))
		    return;

		TextureAtlasSprite headText = minecraft.getAtlasManager()
			.getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(headType.blockTextureLoc);
		float u0Head = headText.getU0();
		float u1Head = headText.getU1();
		float v0Head = headText.getV0();
		float v1Head = headText.getV1();
		Color colorHead = new Color(armTexture.getPixelRGBA(0, 10, 10));
		stack.pushPose();
		stack.translate(vec.x, vec.y, vec.z);
		if (data.running()) {
		    float speed = (float) Math.max(data.speed(), 5.0);
		    float progress = data.progress();
		    if (speed >= 4.0) {
			progress = Math.abs(level.getGameTime() % 5);
		    }
		    float degrees = 360.0F * (progress / speed);
		    stack.translate(vec.remX + 0.5, 0, vec.remZ + 0.5);
		    stack.mulPose(MathUtils.rotQuaternionDeg(0, degrees, 0));
		    // stack.mulPose(new Quaternion(0, degrees, 0, true));
		    stack.translate(-vec.remX - 0.5, 0, -vec.remZ - 0.5);
		}
		RenderingUtils.renderFilledBoxNoOverlay(stack, armBuilder, aabb, colorHead.rFloat(), colorHead.gFloat(),
			colorHead.bFloat(), colorHead.aFloat(), u0Head, v0Head, u1Head, v1Head,
			LevelRenderer.getLightColor(level, new BlockPos(vec.x, vec.y, vec.z)),
			RenderingUtils.ALL_FACES);
		stack.popPose();
	    }

	});

	buffer.endBatch(Sheets.solidBlockSheet());

	armsToRender.forEach((pos, data) -> {
	    SimpleModelWrapper wheelStill = Minecraft.getInstance().getModelManager()
		    .getStandaloneModel(ElectrodynamicsClientRegister.MODEL_QUARRYWHEEL_STILL);
	    SimpleModelWrapper wheelRot = Minecraft.getInstance().getModelManager()
		    .getStandaloneModel(ElectrodynamicsClientRegister.MODEL_QUARRYWHEEL_ROT);

	    stack.pushPose();

	    PrecisionVector vec = data.leftWheel().vector();
	    stack.translate(vec.totX(), vec.totY(), vec.totZ());
	    stack.mulPose(MathUtils.rotQuaternionDeg(0, data.leftWheel().yAxisRotation(), 0));
	    // stack.mulPose(new Quaternion(0, data.leftWheel().yAxisRotation(), 0, true));

	    RenderingUtils.renderModel(wheelStill, ChunkSectionLayer.SOLID, stack, buffer,
		    LevelRenderer.getLightColor(level, new BlockPos(vec.x, vec.y, vec.z)), OverlayTexture.NO_OVERLAY);

	    stack.pushPose();
	    stack.translate(0.0, 0.0625, 0.0);
	    stack.mulPose(
		    MathUtils.rotQuaternionDeg(data.leftWheel().xAxisRotation(), 0, data.leftWheel().zAxisRotation()));
	    // stack.mulPose(new Quaternion(data.leftWheel().xAxisRotation(), 0,
	    // data.leftWheel().zAxisRotation(), true));
	    stack.translate(0.0, -0.0625, 0.0);

	    RenderingUtils.renderModel(wheelRot, ChunkSectionLayer.SOLID, stack, buffer,
		    LevelRenderer.getLightColor(level, new BlockPos(vec.x, vec.y, vec.z)), OverlayTexture.NO_OVERLAY);

	    stack.popPose();

	    stack.popPose();

	    stack.pushPose();

	    vec = data.rightWheel().vector();
	    stack.translate(vec.totX(), vec.totY(), vec.totZ());
	    stack.mulPose(MathUtils.rotQuaternionDeg(0, data.rightWheel().yAxisRotation(), 0));
	    // stack.mulPose(new Quaternion(0, data.rightWheel().yAxisRotation(), 0, true));

	    RenderingUtils.renderModel(wheelStill, ChunkSectionLayer.SOLID, stack, buffer,
		    LevelRenderer.getLightColor(level, new BlockPos(vec.x, vec.y, vec.z)), OverlayTexture.NO_OVERLAY);

	    stack.pushPose();
	    stack.translate(0.0, 0.0625, 0.0);
	    stack.mulPose(MathUtils.rotQuaternionDeg(data.rightWheel().xAxisRotation(), 0,
		    data.rightWheel().zAxisRotation()));
	    // stack.mulPose(new Quaternion(data.rightWheel().xAxisRotation(), 0,
	    // data.rightWheel().zAxisRotation(), true));
	    stack.translate(0.0, -0.0625, 0.0);

	    RenderingUtils.renderModel(wheelRot, ChunkSectionLayer.SOLID, stack, buffer,
		    LevelRenderer.getLightColor(level, new BlockPos(vec.x, vec.y, vec.z)), OverlayTexture.NO_OVERLAY);

	    stack.popPose();

	    stack.popPose();

	    stack.pushPose();

	    vec = data.bottomWheel().vector();
	    stack.translate(vec.totX(), vec.totY(), vec.totZ());
	    stack.mulPose(MathUtils.rotQuaternionDeg(0, data.bottomWheel().yAxisRotation(), 0));
	    // stack.mulPose(new Quaternion(0, data.bottomWheel().yAxisRotation(), 0,
	    // true));

	    RenderingUtils.renderModel(wheelStill, ChunkSectionLayer.SOLID, stack, buffer,
		    LevelRenderer.getLightColor(level, new BlockPos(vec.x, vec.y, vec.z)), OverlayTexture.NO_OVERLAY);

	    stack.pushPose();
	    stack.translate(0.0, 0.0625, 0.0);
	    stack.mulPose(MathUtils.rotQuaternionDeg(data.bottomWheel().xAxisRotation(), 0,
		    data.bottomWheel().zAxisRotation()));
	    // stack.mulPose(new Quaternion(data.bottomWheel().xAxisRotation(), 0,
	    // data.bottomWheel().zAxisRotation(), true));
	    stack.translate(0.0, -0.0625, 0.0);

	    RenderingUtils.renderModel(wheelRot, ChunkSectionLayer.SOLID, stack, buffer,
		    LevelRenderer.getLightColor(level, new BlockPos(vec.x, vec.y, vec.z)), OverlayTexture.NO_OVERLAY);

	    stack.popPose();

	    stack.popPose();

	    stack.pushPose();

	    vec = data.topWheel().vector();
	    stack.translate(vec.totX(), vec.totY(), vec.totZ());
	    stack.mulPose(MathUtils.rotQuaternionDeg(0, data.topWheel().yAxisRotation(), 0));
	    // stack.mulPose(new Quaternion(0, data.topWheel().yAxisRotation(), 0, true));

	    RenderingUtils.renderModel(wheelStill, ChunkSectionLayer.SOLID, stack, buffer,
		    LevelRenderer.getLightColor(level, new BlockPos(vec.x, vec.y, vec.z)), OverlayTexture.NO_OVERLAY);

	    stack.pushPose();
	    stack.translate(0.0, 0.0625, 0.0);
	    stack.mulPose(
		    MathUtils.rotQuaternionDeg(data.topWheel().xAxisRotation(), 0, data.topWheel().zAxisRotation()));
	    // stack.mulPose(new Quaternion(data.topWheel().xAxisRotation(), 0,
	    // data.topWheel().zAxisRotation(), true));
	    stack.translate(0.0, -0.0625, 0.0);

	    RenderingUtils.renderModel(wheelRot, ChunkSectionLayer.SOLID, stack, buffer,
		    LevelRenderer.getLightColor(level, new BlockPos(vec.x, vec.y, vec.z)), OverlayTexture.NO_OVERLAY);

	    stack.popPose();

	    stack.popPose();
	});

	VertexConsumer lineBuilder = buffer.getBuffer(RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));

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

	    if (frustum.isVisible(beam.move(start))) {
		stack.pushPose();
		stack.translate(start.getX(), start.getY(), start.getZ());
		RenderingUtils.renderFilledBoxNoOverlay(stack, lineBuilder, beam, 1.0F, 0, 0, alpha, u0White, v0White,
			u1White, v1White, 255, RenderingUtils.ALL_FACES);
		stack.popPose();
	    }

	    deltaX = farCorner.getX() - start.getX();
	    deltaZ = farCorner.getZ() - start.getZ();
	    beam = new AABB(0.4375, 0.5625, 0.4375, deltaX * data.signs()[1] + 0.5625, 0.6875,
		    deltaZ * data.signs()[1] + 0.5625);

	    if (frustum.isVisible(beam.move(start))) {
		stack.pushPose();
		stack.translate(start.getX(), start.getY(), start.getZ());
		RenderingUtils.renderFilledBoxNoOverlay(stack, lineBuilder, beam, 1.0F, 0, 0, alpha, u0White, v0White,
			u1White, v1White, 255, RenderingUtils.ALL_FACES);
		stack.popPose();
	    }

	    deltaX = end.getX() - nearCorner.getX();
	    deltaZ = end.getZ() - nearCorner.getZ();
	    beam = new AABB(0.4375, 0.5625, 0.4375, deltaX * data.signs()[2] + 0.5625, 0.6875,
		    deltaZ * data.signs()[2] + 0.5625);

	    if (frustum.isVisible(beam.move(end))) {
		stack.pushPose();
		stack.translate(end.getX(), end.getY(), end.getZ());
		RenderingUtils.renderFilledBoxNoOverlay(stack, lineBuilder, beam, 1.0F, 0, 0, alpha, u0White, v0White,
			u1White, v1White, 255, RenderingUtils.ALL_FACES);
		stack.popPose();
	    }

	    deltaX = end.getX() - farCorner.getX();
	    deltaZ = end.getZ() - farCorner.getZ();
	    beam = new AABB(0.4375, 0.5625, 0.4375, deltaX * data.signs()[3] + 0.5625, 0.6875,
		    deltaZ * data.signs()[3] + 0.5625);

	    if (frustum.isVisible(beam.move(end))) {
		stack.pushPose();
		stack.translate(end.getX(), end.getY(), end.getZ());
		RenderingUtils.renderFilledBoxNoOverlay(stack, lineBuilder, beam, 1.0F, 0, 0, alpha, u0White, v0White,
			u1White, v1White, 255, RenderingUtils.ALL_FACES);
		stack.popPose();
	    }

	});

	buffer.endBatch(RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));

	stack.popPose();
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
