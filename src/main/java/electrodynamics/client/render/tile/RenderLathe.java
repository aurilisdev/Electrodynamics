package electrodynamics.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;

import electrodynamics.client.ElectrodynamicsClientRegister;
import electrodynamics.common.tile.machines.TileLathe;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentProcessor;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderLathe extends AbstractTileRenderer<TileLathe> {

    public RenderLathe(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileLathe tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferIn,
	    int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {

	poseStack.pushPose();

	RenderingUtils.prepareRotationalTileModel(tile, poseStack);

	poseStack.translate(0f, 1.0 / 16.0, 0f);

	double progress = Math.sin(0.05 * Math.PI * partialTicks);

	float progressDegrees = 0.0F;

	if (tile.<ComponentProcessor>requireComponent(IComponentType.Processor).isActive(0)) {

	    progressDegrees = 360.0f * (float) progress;

	}

	poseStack.mulPose(MathUtils.rotVectorQuaternionDeg(progressDegrees, MathUtils.YP));
	// matrixStackIn.mulPose(new Quaternion(new Vector3f(0.0F, 1.0F, 0.0F),
	// progressDegrees, true));

	SimpleModelWrapper lathe = minecraft().getModelManager()
		.getStandaloneModel(ElectrodynamicsClientRegister.MODEL_LATHESHAFT);

	RenderingUtils.renderModel(lathe, ChunkSectionLayer.SOLID, poseStack, bufferIn, combinedLightIn,
		combinedOverlayIn);

	poseStack.popPose();

	ItemStack stack = tile.<ComponentInventory>requireComponent(IComponentType.Inventory).getInputsForProcessor(0)
		.get(0);

	if (stack.isEmpty())
	    return;

	poseStack.pushPose();

	if (stack.getItem() instanceof BlockItem) {

	    poseStack.translate(0.5f, 0.66f, 0.5f);
	    poseStack.scale(0.5f, 0.5f, 0.5f);

	} else {

	    poseStack.translate(0.5f, 0.71f, 0.5f);
	    poseStack.scale(0.35f, 0.35f, 0.35f);

	}

	poseStack.mulPose(MathUtils.rotVectorQuaternionDeg(progressDegrees, MathUtils.YP));
	// matrixStackIn.mulPose(new Quaternion(new Vector3f(0.0F, 1.0F, 0.0F),
	// progressDegrees, true));

	renderItem(stack, ItemDisplayContext.GROUND, combinedLightIn, combinedOverlayIn, poseStack, bufferIn,
		tile.getLevel(), 0);

	poseStack.popPose();
    }

}
