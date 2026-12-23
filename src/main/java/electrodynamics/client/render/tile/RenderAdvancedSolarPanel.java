package electrodynamics.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;

import electrodynamics.client.ElectrodynamicsClientRegister;
import electrodynamics.common.tile.electricitygrid.generators.TileAdvancedSolarPanel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderAdvancedSolarPanel extends AbstractTileRenderer<TileAdvancedSolarPanel> {

    public RenderAdvancedSolarPanel(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public AABB getRenderBoundingBox(@SuppressWarnings("null")     TileAdvancedSolarPanel blockEntity) {
	return new AABB(blockEntity.getBlockPos()).inflate(1);
    }

    @Override
    public void render(TileAdvancedSolarPanel solarPanel, float partialTicks, PoseStack matrixStackIn,
	    GeometryBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	Level level = solarPanel.getLevel();
	if (level == null)
	    return;

	matrixStackIn.translate(0.5, 2, 0.5);

	matrixStackIn.rotate(MathUtils.rotVectorQuaternionDeg(90, MathUtils.YP));
	// matrixStackIn.mulPose(new Quaternion(new Vector3f(0, 1, 0), 90, true));

	// MC 26.1 removed Level#getDayTime(); the mod-24000 gameTime is the same day
	// time.
	long time = level.getLevelData().getGameTime() % 24000L;

	if (time < 13000 || time > 23000) {
	    solarPanel.currentRotation.setValue(solarPanel.currentRotation.getValue()
		    + (time / 24000.0 * Math.PI * 2 - Math.PI / 2.0 - solarPanel.currentRotation.getValue()) / 40.0);
	}

	matrixStackIn
		.rotate(MathUtils.rotVectorQuaternionDeg((float) -solarPanel.currentRotation.getValue(), MathUtils.XP));
	// matrixStackIn.mulPose(new Quaternion(new Vector3f(1, 0, 0), (float)
	// -solarPanel.currentRotation.getValue(), false));

	matrixStackIn.scale(2, 2, 2);

	SimpleModelWrapper ibakedmodel = minecraft().getModelManager()
		.getStandaloneModel(ElectrodynamicsClientRegister.MODEL_ADVSOLARTOP);

	RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		combinedOverlayIn);
    }

}
