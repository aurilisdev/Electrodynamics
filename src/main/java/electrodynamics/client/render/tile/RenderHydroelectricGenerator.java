package electrodynamics.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;

import electrodynamics.client.ElectrodynamicsClientRegister;
import electrodynamics.common.tile.electricitygrid.generators.TileHydroelectricGenerator;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderHydroelectricGenerator extends AbstractTileRenderer<TileHydroelectricGenerator> {

    public RenderHydroelectricGenerator(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileHydroelectricGenerator tileEntityIn, float partialTicks, PoseStack matrixStackIn,
	    GeometryBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	SimpleModelWrapper ibakedmodel = minecraft().getModelManager()
		.getStandaloneModel(ElectrodynamicsClientRegister.MODEL_HYDROELECTRICGENERATORBLADES);
	RenderingUtils.prepareRotationalTileModel(tileEntityIn, matrixStackIn);
	float partial = (float) (partialTicks * tileEntityIn.rotationSpeed);
	matrixStackIn
		.rotate(MathUtils.rotQuaternionDeg((float) (-(tileEntityIn.savedTickRotation + partial) * 5f), 0, 0));
	RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		combinedOverlayIn);
    }

    @Override
    public AABB getRenderBoundingBox(@SuppressWarnings("null")     TileHydroelectricGenerator blockEntity) {
	Direction facing = blockEntity.getFacing();
	return super.getRenderBoundingBox(blockEntity).expandTowards(facing.getStepX(), facing.getStepY(),
		facing.getStepZ());
    }
}
