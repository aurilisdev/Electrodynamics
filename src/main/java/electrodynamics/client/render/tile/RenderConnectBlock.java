package electrodynamics.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.common.block.states.VoltaicBlockStates;
import voltaic.prefab.tile.types.GenericConnectTile;

public class RenderConnectBlock extends AbstractTileRenderer<GenericConnectTile> {

    public RenderConnectBlock(Context context) {
	super(context);
    }

    @Override
    public void render(GenericConnectTile tile, float partialTick, PoseStack poseStack,
	    GeometryBufferSource bufferSource, int packedLight, int packedOverlay, Vec3 cameraPos) {
	BlockState state = tile.getBlockState();

	if (!state.getValue(VoltaicBlockStates.HAS_SCAFFOLDING))
	    return;

	BlockState blockToRender;

	if (tile.isCamoAir()) {
	    blockToRender = tile.getScaffoldBlock();
	} else {
	    blockToRender = tile.getCamoBlock();
	}

	// MC 26.1: Minecraft#getBlockRenderer().renderSingleBlock is gone; the state's
	// baked
	// BlockStateModel is tessellated with vanilla's ModelBlockRenderer instead, the
	// same way BlockFeatureRenderer handles moving blocks. Per-quad layers pick the
	// render type, and the output goes into the recording buffer source the tile
	// renderer replays after extraction.
	ClientLevel level = level();
	if (level == null)
	    return;

	BlockStateModel model = minecraft().getModelManager().getBlockStateModelSet().get(blockToRender);
	ModelBlockRenderer tesselator = new ModelBlockRenderer(true, false, minecraft().getBlockColors());
	tesselator.tesselateBlock((x, y, z, quad, instance) -> {
	    VertexConsumer buffer = bufferSource.getBuffer(switch (quad.materialInfo().layer()) {
	    case SOLID -> RenderTypes.solidMovingBlock();
	    case CUTOUT -> RenderTypes.cutoutMovingBlock();
	    case TRANSLUCENT -> RenderTypes.translucentMovingBlock();
	    });
	    buffer.putBakedQuad(poseStack.last(), quad, instance);
	}, 0.0F, 0.0F, 0.0F, level, tile.getBlockPos(), blockToRender, model,
		blockToRender.getSeed(tile.getBlockPos()));

    }

}