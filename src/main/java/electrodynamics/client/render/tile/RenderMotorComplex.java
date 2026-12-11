package electrodynamics.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;

import electrodynamics.client.ElectrodynamicsClientRegister;
import electrodynamics.common.tile.machines.quarry.TileMotorComplex;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderMotorComplex extends AbstractTileRenderer<TileMotorComplex> {

    public RenderMotorComplex(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileMotorComplex tile, float ticks, PoseStack stack, MultiBufferSource source, int light,
	    int overlay, Vec3 cameraPos) {

	stack.pushPose();

	Direction facing = tile.getFacing();
	float clientTicks = tile.<ComponentTickable>requireComponent(IComponentType.Tickable).getTicks();
	float progressDegrees = 0.0F;

	if (tile.isPowered.getValue()) {
	    progressDegrees = 360.0f * (float) Math.sin(clientTicks / tile.speed.getValue());
	}

	SimpleModelWrapper shaft = minecraft().getModelManager()
		.getStandaloneModel(ElectrodynamicsClientRegister.MODEL_MOTORCOMPLEXROTOR);

	switch (facing) {
	case EAST -> {
	    stack.translate(0.5, 0.5, 0.5);
	    stack.mulPose(MathUtils.rotVectorQuaternionDeg(progressDegrees, MathUtils.XN));
	    // stack.mulPose(new Quaternion(new Vector3f(-1.0F, 0.0F, 0.0F),
	    // progressDegrees, true));
	}
	case WEST -> {
	    stack.translate(0.9375, 0.5, 0.5);
	    stack.mulPose(MathUtils.rotVectorQuaternionDeg(progressDegrees, MathUtils.XP));
	    // stack.mulPose(new Quaternion(new Vector3f(1.0F, 0.0F, 0.0F), progressDegrees,
	    // true));
	}
	case SOUTH -> {
	    stack.translate(0.5, 0.5, 0.0625);
	    stack.mulPose(MathUtils.rotVectorQuaternionDeg(90, MathUtils.YP));
	    stack.mulPose(MathUtils.rotVectorQuaternionDeg(progressDegrees, MathUtils.XP));
	    // stack.mulPose(new Quaternion(new Vector3f(0, 1F, 0), 90, true));
	    // stack.mulPose(new Quaternion(new Vector3f(1.0F, 0.0F, 0.0F), progressDegrees,
	    // true));
	}
	case NORTH -> {
	    stack.translate(0.5, 0.5, 0.5);
	    stack.mulPose(MathUtils.rotVectorQuaternionDeg(90, MathUtils.YP));
	    stack.mulPose(MathUtils.rotVectorQuaternionDeg(progressDegrees, MathUtils.XN));
	    // stack.mulPose(new Quaternion(new Vector3f(0, 1F, 0), 90, true));
	    // stack.mulPose(new Quaternion(new Vector3f(-1.0F, 0.0F, 0.0F),
	    // progressDegrees, true));
	}
	default -> {
	}
	}

	RenderingUtils.renderModel(shaft, ChunkSectionLayer.SOLID, stack, source, light, overlay);

	stack.popPose();
    }

}
