package electrodynamics.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;

import electrodynamics.Electrodynamics;
import electrodynamics.client.render.RecordedBuffers;
import electrodynamics.common.entity.projectile.types.EntityEnergyBlast;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import voltaic.Voltaic;
import voltaic.prefab.utilities.RenderingUtils;

public class RenderEnergyBlast extends EntityRenderer<EntityEnergyBlast, RenderEnergyBlast.RenderEnergyBlastState> {

    public static class RenderEnergyBlastState extends EntityRenderState {
	public int tickCount;
	public long gameTime;
	public int distance;
	public float partialTick;
    }

    public RenderEnergyBlast(Context renderManager) {
	super(renderManager);
    }

    @Override
    public RenderEnergyBlastState createRenderState() {
	return new RenderEnergyBlastState();
    }

    @Override
    public void extractRenderState(@SuppressWarnings("null")     EntityEnergyBlast entity, @SuppressWarnings("null")     RenderEnergyBlastState state, float partialTick) {
	super.extractRenderState(entity, state, partialTick);
	state.partialTick = partialTick;
	state.tickCount = entity.tickCount;
	state.gameTime = entity.level().getGameTime();
	state.distance = entity.level().getRandom().nextIntBetweenInclusive(1, 10);
    }

    @Override
    public void submit(@SuppressWarnings("null")     RenderEnergyBlastState state, PoseStack matrixStack, SubmitNodeCollector collector,
	    CameraRenderState camera) {
	// MC 1.21.11 replaced render(...) with submit(...); the super call keeps the
	// vanilla leash and name-tag handling that used to happen around the old hook.
	super.submit(state, matrixStack, collector, camera);

	if (state.tickCount < 1)
	    return;

	/*
	 * int r = Electrodynamics.RANDOM.nextInt(0, 50); int g =
	 * Electrodynamics.RANDOM.nextInt(10, 40); int b =
	 * Electrodynamics.RANDOM.nextInt(60, 100);
	 * 
	 * matrixStack.pushPose(); float u0 = 0; float u1 = 1; float v0 = 0; float v1 =
	 * 1; int red = 235 - r; int green = 120 - g; int blue = 245 - b; int alpha =
	 * 255; matrixStack.translate(0.0D, 0.1F, 0.0D);
	 * matrixStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
	 * matrixStack.mulPose(MathUtils.rotVectorQuaternionDeg(180.0F, MathUtils.YP));
	 * //matrixStack.mulPose(Vector3f.YP.rotationDegrees(180.0F));
	 * matrixStack.scale(2.0F, 2.0F, 2.0F); VertexConsumer vertexconsumer =
	 * buffer.getBuffer(RenderTypes.beaconBeam(new Identifier(References.ID,
	 * "textures/custom/plasmaorb.png"), true)); PoseStack.Pose posestack$pose =
	 * matrixStack.last(); Matrix4f matrix4f = posestack$pose.pose(); Matrix3f
	 * matrix3f = posestack$pose.normal(); vertex(vertexconsumer, matrix4f,
	 * matrix3f, -0.5F, -0.25F, red, green, blue, alpha, u0, v1, packedLight);
	 * vertex(vertexconsumer, matrix4f, matrix3f, 0.5F, -0.25F, red, green, blue,
	 * alpha, u1, v1, packedLight); vertex(vertexconsumer, matrix4f, matrix3f, 0.5F,
	 * 0.75F, red, green, blue, alpha, u1, v0, packedLight); vertex(vertexconsumer,
	 * matrix4f, matrix3f, -0.5F, 0.75F, red, green, blue, alpha, u0, v0,
	 * packedLight); matrixStack.popPose();
	 */

	matrixStack.pushPose();

	// matrixStack.translate(0.5, 0.5, 0.5);

	int r = Voltaic.RANDOM.nextInt(0, 50);
	int g = Voltaic.RANDOM.nextInt(10, 40);
	int b = Voltaic.RANDOM.nextInt(60, 100);

	float red = (235 - r) / 256.0F;
	float green = (120 - g) / 256.0F;
	float blue = (245 - b) / 256.0F;
	float alpha = 0.1F;

	// MC 26.2: Minecraft#renderBuffers and BufferSource are removed; the stars are
	// recorded
	// and replayed through the collector's custom geometry submit instead.
	RecordedBuffers buffers = new RecordedBuffers();

	int distance = state.distance;

	long gameTime = state.gameTime;

	float scale = (float) Math.abs(Math.sin((gameTime + state.partialTick) / 40.0)) * 0.001f + 0.001f;
	matrixStack.scale(scale, scale, scale);

	RenderingUtils.renderStar(matrixStack, buffers, gameTime + state.partialTick, 250 / distance, red, green, blue,
		alpha, false);
	RenderingUtils.renderStar(matrixStack, buffers, gameTime + 20f + state.partialTick, 250 / distance, red, green,
		blue, alpha, false);
	RenderingUtils.renderStar(matrixStack, buffers, gameTime + 40f + state.partialTick, 250 / distance, red, green,
		blue, alpha, false);

	RenderingUtils.renderStar(matrixStack, buffers, gameTime + 60f + state.partialTick, 250 / distance, red, green,
		blue, alpha, false);

	buffers.submit(collector, matrixStack);

	matrixStack.popPose();
    }

    public Identifier getTextureLocation(EntityEnergyBlast entity) {
	return Electrodynamics.rl("custom/plasmaorb");
    }

}
