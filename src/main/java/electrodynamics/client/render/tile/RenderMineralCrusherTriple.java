package electrodynamics.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;

import electrodynamics.client.ElectrodynamicsClientRegister;
import electrodynamics.common.tile.machines.mineralcrusher.TileMineralCrusherTriple;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.Direction;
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

public class RenderMineralCrusherTriple extends AbstractTileRenderer<TileMineralCrusherTriple> {

    public RenderMineralCrusherTriple(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileMineralCrusherTriple tile, float partialTicks, PoseStack matrixStackIn,
	    MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {

	matrixStackIn.pushPose();

	RenderingUtils.prepareRotationalTileModel(tile, matrixStackIn);

	matrixStackIn.translate(0, 1.0 / 16.0, 0);

	double ticks = (tile.clientRunningTicks
		+ (tile.<ComponentProcessor>requireComponent(IComponentType.Processor).isAnyActive() ? partialTicks
			: 0))
		% 20;

	double progress = ticks < 10.010392739868964 ? Math.sin(0.05 * Math.PI * ticks)
		: (Math.sin(0.29 * Math.PI * ticks) + 1) / 1.3;

	matrixStackIn.translate(0, progress / 8.0 - 1 / 8.0, 0);

	SimpleModelWrapper ibakedmodel = minecraft().getModelManager()
		.getStandaloneModel(ElectrodynamicsClientRegister.MODEL_MINERALCRUSHERTRIPLEHANDLE);

	RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		combinedOverlayIn);

	matrixStackIn.popPose();

	ComponentInventory inv = tile.requireComponent(IComponentType.Inventory);

	ItemStack stack = inv.getInputsForProcessor(1).get(0);

	Direction dir = tile.getFacing();

	if (!stack.isEmpty()) {

	    matrixStackIn.pushPose();

	    double scale = stack.getItem() instanceof BlockItem ? 5.3 : 8.0;

	    matrixStackIn.translate(0.5 + dir.getStepX() / scale, stack.getItem() instanceof BlockItem ? 0.48 : 0.39,
		    0.5 + dir.getStepZ() / scale);

	    matrixStackIn.scale(0.35f, 0.35f, 0.35f);

	    if (!(stack.getItem() instanceof BlockItem)) {

		matrixStackIn.mulPose(MathUtils.rotVectorQuaternionDeg(90, MathUtils.XN));
		// matrixStackIn.mulPose(Vector3f.XN.rotationDegrees(90));

	    } else {

		matrixStackIn.scale(0.3f, 0.3f, 0.3f);
		matrixStackIn.translate(0, -0.5, 0);

	    }

	    renderItem(stack, ItemDisplayContext.NONE, combinedLightIn, combinedOverlayIn, matrixStackIn, bufferIn,
		    tile.getLevel(), 0);

	    matrixStackIn.popPose();
	}

	stack = inv.getInputsForProcessor(0).get(0);

	if (!stack.isEmpty()) {

	    matrixStackIn.pushPose();

	    double scale = stack.getItem() instanceof BlockItem ? 5.3 : 8.0;

	    matrixStackIn.translate(0.5 + dir.getStepX() / scale - (dir.getStepZ() != 0 ? 0.14 : 0),
		    stack.getItem() instanceof BlockItem ? 0.48 : 0.39,
		    0.5 + dir.getStepZ() / scale - (dir.getStepX() != 0 ? 0.14 : 0));

	    matrixStackIn.scale(0.35f, 0.35f, 0.35f);

	    if (!(stack.getItem() instanceof BlockItem)) {

		matrixStackIn.mulPose(MathUtils.rotVectorQuaternionDeg(90, MathUtils.XN));
		// matrixStackIn.mulPose(Vector3f.XN.rotationDegrees(90));

	    } else {

		matrixStackIn.scale(0.3f, 0.3f, 0.3f);
		matrixStackIn.translate(0, -0.5, 0);

	    }

	    renderItem(stack, ItemDisplayContext.NONE, combinedLightIn, combinedOverlayIn, matrixStackIn, bufferIn,
		    tile.getLevel(), 0);

	    matrixStackIn.popPose();

	}

	stack = inv.getInputsForProcessor(2).get(0);

	if (!stack.isEmpty()) {

	    matrixStackIn.pushPose();

	    double scale = stack.getItem() instanceof BlockItem ? 5.3 : 8.0;

	    matrixStackIn.translate(0.5 + dir.getStepX() / scale + (dir.getStepZ() != 0 ? 0.14 : 0),
		    stack.getItem() instanceof BlockItem ? 0.48 : 0.39,
		    0.5 + dir.getStepZ() / scale + (dir.getStepX() != 0 ? 0.14 : 0));

	    matrixStackIn.scale(0.35f, 0.35f, 0.35f);

	    if (!(stack.getItem() instanceof BlockItem)) {

		matrixStackIn.mulPose(MathUtils.rotVectorQuaternionDeg(90, MathUtils.XN));
		// matrixStackIn.mulPose(Vector3f.XN.rotationDegrees(90));

	    } else {

		matrixStackIn.scale(0.3f, 0.3f, 0.3f);
		matrixStackIn.translate(0, -0.5, 0);

	    }

	    renderItem(stack, ItemDisplayContext.NONE, combinedLightIn, combinedOverlayIn, matrixStackIn, bufferIn,
		    tile.getLevel(), 0);

	    matrixStackIn.popPose();
	}
    }
}
