package electrodynamics.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;

import electrodynamics.client.ElectrodynamicsClientRegister;
import electrodynamics.common.tile.electricitygrid.generators.TileWindmill;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderWindmill extends AbstractTileRenderer<TileWindmill> {

    public RenderWindmill(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileWindmill tileEntityIn, float partialTicks, PoseStack matrixStackIn,
	    GeometryBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	SimpleModelWrapper ibakedmodel = minecraft().getModelManager()
		.getStandaloneModel(ElectrodynamicsClientRegister.MODEL_WINDMILLBLADES);
	RenderingUtils.prepareRotationalTileModel(tileEntityIn, matrixStackIn);
	matrixStackIn.translate(0, 22.0 / 16.0, 0);
	float partial = (float) (partialTicks * tileEntityIn.rotationSpeed
		* (tileEntityIn.directionFlag.getValue() ? 1 : -1));

	matrixStackIn.rotate(MathUtils.rotQuaternionDeg(
		(float) ((tileEntityIn.savedTickRotation + partial) * tileEntityIn.generating.getValue() * 1.5), 0, 0));
	RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		combinedOverlayIn);
    }

    @Override
    public AABB getRenderBoundingBox(@SuppressWarnings("null")     TileWindmill blockEntity) {
	return super.getRenderBoundingBox(blockEntity).expandTowards(0, 1.5, 0);
    }
}
