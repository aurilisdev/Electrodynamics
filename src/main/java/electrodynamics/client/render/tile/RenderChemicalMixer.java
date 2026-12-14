package electrodynamics.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import electrodynamics.client.ElectrodynamicsClientRegister;
import electrodynamics.common.tile.machines.TileChemicalMixer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import voltaic.api.fluid.PropertyFluidTank;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentFluidHandlerMulti;
import voltaic.prefab.tile.components.type.ComponentProcessor;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderChemicalMixer extends AbstractTileRenderer<TileChemicalMixer> {

    public RenderChemicalMixer(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileChemicalMixer tileEntityIn, float partialTicks, PoseStack matrixStackIn,
	    MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {

	matrixStackIn.pushPose();
	SimpleModelWrapper blades = minecraft().getModelManager()
		.getStandaloneModel(ElectrodynamicsClientRegister.MODEL_CHEMICALMIXERBLADES);
	matrixStackIn.translate(0.5, 7.0 / 16.0, 0.5);

	ComponentProcessor proc = tileEntityIn.requireComponent(IComponentType.Processor);

	float degrees = 0.0F;

	if (proc.isActive(0)) {
	    degrees = proc.operatingTicks.getValue()[0].floatValue()
		    / Math.max(proc.requiredTicks.getValue()[0].floatValue(), 1.0F) * 360.0F
		    * proc.operatingSpeed.getValue().floatValue() * 2.0F;
	}

	matrixStackIn.mulPose(MathUtils.rotQuaternionDeg(0, degrees, 0));
	// matrixStackIn.mulPose(new Quaternion(0, degrees, 0, true));
	RenderingUtils.renderModel(blades, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		combinedOverlayIn);
	matrixStackIn.popPose();

	matrixStackIn.pushPose();
	ComponentFluidHandlerMulti multi = tileEntityIn.requireComponent(IComponentType.FluidHandler);
	FluidStack fluid = null;
	for (PropertyFluidTank tank : multi.getInputTanks()) {
	    if (!tank.isEmpty()) {
		fluid = tank.getFluid();
		break;
	    }
	}
	if (fluid == null) {
	    for (PropertyFluidTank tank : multi.getOutputTanks()) {
		if (!tank.isEmpty()) {
		    fluid = tank.getFluid();
		    break;
		}
	    }
	}
	if (fluid != null) {
	    AABB box = new AABB(2.0D / 16.0D, 7.0D / 16.0D, 2.0D / 16.0D, 14.0D / 16.0D, 10.0D / 16.0D, 14.0D / 16.0D);
	    VertexConsumer builder = bufferIn.getBuffer(RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));
	    RenderingUtils.renderFluidBox(matrixStackIn, Minecraft.getInstance(), builder, box, fluid, combinedLightIn,
		    combinedOverlayIn, RenderingUtils.ALL_FACES);
	}
	matrixStackIn.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(TileChemicalMixer blockEntity) {
	return super.getRenderBoundingBox(blockEntity).inflate(1);
    }

}
