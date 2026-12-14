package electrodynamics.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import electrodynamics.common.tile.electricitygrid.generators.TileCombustionChamber;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentFluidHandlerMulti;
import voltaic.prefab.utilities.RenderingUtils;

public class RenderCombustionChamber extends AbstractTileRenderer<TileCombustionChamber> {

    public RenderCombustionChamber(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileCombustionChamber tileEntityIn, float partialTicks, PoseStack matrixStackIn,
	    MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	matrixStackIn.pushPose();
	FluidStack fuel = tileEntityIn.<ComponentFluidHandlerMulti>requireComponent(IComponentType.FluidHandler)
		.getFluidInTank(0, true);
	float prog = fuel.getAmount() / (float) TileCombustionChamber.TANK_CAPACITY;
	if (prog > 0) {

	    Direction facing = tileEntityIn.getFacing();
	    AABB box;
	    if (facing == Direction.EAST || facing == Direction.WEST) {
		box = new AABB(7.0D / 16.0D, 12.0D / 16.0D, 6.0D / 16.0D, 10.0D / 16.0D, 14.0D / 16.0D, 11.0D / 16.0D);
	    } else {
		box = new AABB(6.0D / 16.0D, 12.0D / 16.0D, 7.0D / 16.0D, 11.0D / 16.0D, 14.0D / 16.0D, 10.0D / 16.0D);
	    }

	    VertexConsumer builder = bufferIn.getBuffer(RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));
	    RenderingUtils.renderFluidBox(matrixStackIn, Minecraft.getInstance(), builder, box, fuel, combinedLightIn,
		    combinedOverlayIn, RenderingUtils.ALL_FACES);
	}
	matrixStackIn.popPose();
    }

}
