package electrodynamics.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;

import electrodynamics.client.ElectrodynamicsClientRegister;
import electrodynamics.common.tile.electricitygrid.batteries.TileCarbyneBatteryBox;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.world.phys.Vec3;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderCarbyneBatteryBox extends AbstractTileRenderer<TileCarbyneBatteryBox> {

    public RenderCarbyneBatteryBox(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileCarbyneBatteryBox tileEntityIn, float partialTicks, PoseStack matrixStackIn,
	    GeometryBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	SimpleModelWrapper ibakedmodel;
	ComponentElectrodynamic el = tileEntityIn.requireComponent(IComponentType.Electrodynamic);
	int stored = (int) (el.getJoulesStored() / el.getMaxJoulesStored() * 6);
	ibakedmodel = switch (stored) {
	case 0 ->
	    minecraft().getModelManager().getStandaloneModel(ElectrodynamicsClientRegister.MODEL_CARBYNEBATTERYBOX);
	case 1 ->
	    minecraft().getModelManager().getStandaloneModel(ElectrodynamicsClientRegister.MODEL_CARBYNEBATTERYBOX2);
	case 2 ->
	    minecraft().getModelManager().getStandaloneModel(ElectrodynamicsClientRegister.MODEL_CARBYNEBATTERYBOX3);
	case 3 ->
	    minecraft().getModelManager().getStandaloneModel(ElectrodynamicsClientRegister.MODEL_CARBYNEBATTERYBOX4);
	case 4 ->
	    minecraft().getModelManager().getStandaloneModel(ElectrodynamicsClientRegister.MODEL_CARBYNEBATTERYBOX5);
	case 5 ->
	    minecraft().getModelManager().getStandaloneModel(ElectrodynamicsClientRegister.MODEL_CARBYNEBATTERYBOX6);
	case 6 ->
	    minecraft().getModelManager().getStandaloneModel(ElectrodynamicsClientRegister.MODEL_CARBYNEBATTERYBOX7);
	default ->
	    minecraft().getModelManager().getStandaloneModel(ElectrodynamicsClientRegister.MODEL_CARBYNEBATTERYBOX);
	};

	switch (tileEntityIn.getFacing()) {
	case NORTH -> {
	    matrixStackIn.rotate(MathUtils.rotQuaternionDeg(0, 90, 0));
	    // matrixStackIn.mulPose(new Quaternion(0, 90, 0, true));
	    matrixStackIn.translate(-1, 0, 0);
	}
	case SOUTH -> {
	    matrixStackIn.rotate(MathUtils.rotQuaternionDeg(0, 270, 0));
	    // matrixStackIn.mulPose(new Quaternion(0, 270, 0, true));
	    matrixStackIn.translate(0, 0, -1);
	}
	case WEST -> {
	    matrixStackIn.rotate(MathUtils.rotQuaternionDeg(0, 180, 0));
	    // matrixStackIn.mulPose(new Quaternion(0, 180, 0, true));
	    matrixStackIn.translate(-1, 0, -1);
	}
	default -> {
	}
	}
	matrixStackIn.translate(0.5, 0.5, 0.5);
	RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		combinedOverlayIn);
    }
}
