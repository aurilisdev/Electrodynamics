package electrodynamics.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import electrodynamics.common.tile.pipelines.fluid.tank.GenericTileFluidTank;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentFluidHandlerSimple;
import voltaic.prefab.utilities.RenderingUtils;

public class RenderTankGeneric extends AbstractTileRenderer<GenericTileFluidTank> {

    private static final float MIN_X = 2.0F / 16.0F;
    private static final float MAX_X = 14.0F / 16.0F;
    private static final float MIN_Y = 2.001F / 16.0F;
    private static final float MAX_Y = 13.99F / 16.0F;
    private static final float MIN_Z = 2.0F / 16.0F;
    private static final float MAX_Z = 14.0F / 16.0F;

    public RenderTankGeneric(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(GenericTileFluidTank entity, float ticks, PoseStack stack, MultiBufferSource source, int light,
	    int overlay, Vec3 cameraPos) {
	ComponentFluidHandlerSimple tank = entity.requireComponent(IComponentType.FluidHandler);
	if (!tank.isEmpty() && tank.getFluidAmount() > 0) {
	    FluidStack fluid = tank.getFluid();
	    float yHeight = Mth.clamp((float) tank.getFluidAmount() / (float) tank.getCapacity(), MIN_Y + 0.065F,
		    MAX_Y);
	    AABB aabb = new AABB(MIN_X, MIN_Y, MIN_Z, MAX_X, yHeight, MAX_Z);
	    VertexConsumer builder = source.getBuffer(RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));
	    RenderingUtils.renderFluidBox(stack, Minecraft.getInstance(), builder, aabb, fluid, light, overlay,
		    RenderingUtils.ALL_FACES);
	}
    }

}
