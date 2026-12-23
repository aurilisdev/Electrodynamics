package electrodynamics.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import electrodynamics.client.render.RecordedBuffers;
import electrodynamics.common.entity.projectile.types.EntityMetalRod;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import voltaic.client.VoltaicClientRegister;
import voltaic.prefab.utilities.RenderingUtils;

public class RenderMetalRod extends EntityRenderer<EntityMetalRod, RenderMetalRod.RenderMetalRodState> {

    public static final float[] STEEL_COLOR = { 134.0F / 255.0F, 134.0F / 255.0F, 134.0F / 255.0F };
    public static final float[] STAINLESS_COLOR = { 211.0F / 255.0F, 218.0F / 255.0F, 218.0F / 255.0F };
    public static final float[] HSLA_COLOR = { 191.0F / 255.0F, 211.0F / 255.0F, 228.0F / 255.0F };

    public static final AABB ROD = new AABB(0.0625, 0.46875, 0.46875, 0.9375, 0.53125, 0.53125);

    public static class RenderMetalRodState extends EntityRenderState {
	public float xRot;
	public float yRot;
	public int number;
    }

    public RenderMetalRod(Context renderManager) {
	super(renderManager);
    }

    @Override
    public RenderMetalRodState createRenderState() {
	return new RenderMetalRodState();
    }

    @Override
    public void extractRenderState(@SuppressWarnings("null")     EntityMetalRod entity, @SuppressWarnings("null")     RenderMetalRodState state, float partialTick) {
	super.extractRenderState(entity, state, partialTick);
	state.xRot = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
	state.yRot = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
	state.number = entity.getNumber();
    }

    @Override
    public void submit(@SuppressWarnings("null")     RenderMetalRodState state, PoseStack matrixStack, SubmitNodeCollector collector,
	    CameraRenderState camera) {
	// MC 1.21.11 replaced render(...) with submit(...); the super call keeps the
	// vanilla leash and name-tag handling that used to happen around the old hook.
	super.submit(state, matrixStack, collector, camera);

	matrixStack.pushPose();

	TextureAtlasSprite sprite = VoltaicClientRegister.whiteSprite();

	matrixStack.rotate(Axis.YP.rotationDegrees(state.yRot - 90.0F));
	matrixStack.rotate(Axis.ZP.rotationDegrees(state.xRot));

	matrixStack.translate(-0.5, -0.5, -0.5);

	// Electrodynamics.LOGGER.info("y: " + entity.yRotO);
	// Electrodynamics.LOGGER.info("y: " + entity.yRotO);

	// matrixStack.mulPose(MathUtils.rotVectorQuaternionDeg(90, MathUtils.ZP));

	// matrixStack.mulPose(new Quaternion(new Vector3f(0.0F, 1.0F, 0.0F), (float)
	// yaw, true));
	// matrixStack.mulPose(new Quaternion(new Vector3f(0.0F, 0.0F, 1.0F), (float)
	// pitch, true));
	// matrixStack.mulPose(new Quaternion(new Vector3f(0.0F, 0.0F, 1.0F), 90.0F,
	// true));

	float[] color = getColor(state.number);

	// RenderTypes.solid() was removed; entitySolid on the blocks atlas keeps the
	// white sprite's UVs valid, and the packed light now comes from the render
	// state.
	RenderType rodType = RenderTypes.entitySolid(TextureAtlas.LOCATION_BLOCKS);
	// MC 26.2: Minecraft#renderBuffers and BufferSource are removed; the box is
	// recorded
	// and replayed through the collector's custom geometry submit instead.
	RecordedBuffers buffers = new RecordedBuffers();
	RenderingUtils.renderFilledBoxNoOverlay(matrixStack, buffers.getBuffer(rodType), ROD, color[0], color[1],
		color[2], 1.0F, sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1(), state.lightCoords,
		RenderingUtils.ALL_FACES);
	buffers.submit(collector, matrixStack);
	// RenderingUtils.renderFilledBoxNoOverlay(matrixStack,
	// bufferIn.getBuffer(RenderTypes.lightning()), new AABB(0, 0, 0, 1, 1, 1),
	// color[0], color[1], color[2], 1.0F, sprite.getU0(), sprite.getV0(),
	// sprite.getU1(), sprite.getV1(), packedLightIn);

	matrixStack.popPose();
    }

    public Identifier getTextureLocation(EntityMetalRod entity) {
	return TextureAtlas.LOCATION_BLOCKS;
    }

    public static float[] getColor(int number) {
	return switch (number) {
	case 2 -> HSLA_COLOR;
	case 1 -> STAINLESS_COLOR;
	default -> STEEL_COLOR;
	};
    }

}
