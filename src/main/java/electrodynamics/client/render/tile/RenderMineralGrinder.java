package electrodynamics.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;

import electrodynamics.client.ElectrodynamicsClientRegister;
import electrodynamics.common.tile.machines.mineralgrinder.TileMineralGrinder;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.phys.Vec3;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentProcessor;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderMineralGrinder extends AbstractTileRenderer<TileMineralGrinder> {

    public RenderMineralGrinder(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileMineralGrinder tile, float partialTicks, PoseStack matrixStackIn, MultiBufferSource bufferIn,
	    int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {

	double progress = (tile.clientRunningTicks
		+ (tile.<ComponentProcessor>requireComponent(IComponentType.Processor).operatingTicks.getValue()[0] > 0
			? partialTicks
			: 0))
		* 10;

	SimpleModelWrapper ibakedmodel = minecraft().getModelManager()
		.getStandaloneModel(ElectrodynamicsClientRegister.MODEL_MINERALGRINDERWHEEL);

	matrixStackIn.pushPose();

	RenderingUtils.prepareRotationalTileModel(tile, matrixStackIn);
	matrixStackIn.translate(0.0, 7.0 / 16.0, 2.5 / 16.0);
	matrixStackIn.mulPose(MathUtils.rotQuaternionDeg((float) -progress, 0, 0));
	// matrixStackIn.mulPose(new Quaternion((float) -progress, 0, 0, true));
	RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		combinedOverlayIn);

	matrixStackIn.popPose();

	matrixStackIn.pushPose();

	RenderingUtils.prepareRotationalTileModel(tile, matrixStackIn);
	matrixStackIn.translate(0.0, 7.0 / 16.0, -2.5 / 16.0);
	matrixStackIn.mulPose(MathUtils.rotQuaternionDeg((float) progress, 0, 0));
	// matrixStackIn.mulPose(new Quaternion((float) progress, 0, 0, true));
	RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		combinedOverlayIn);

	matrixStackIn.popPose();

	matrixStackIn.pushPose();

	RenderingUtils.prepareRotationalTileModel(tile, matrixStackIn);
	matrixStackIn.translate(0, 1.0 / 16.0, 0);

	matrixStackIn.popPose();

    }
}
