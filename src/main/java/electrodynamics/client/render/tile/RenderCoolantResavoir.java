package electrodynamics.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import electrodynamics.common.tile.machines.quarry.TileCoolantResavoir;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentFluidHandlerSimple;
import voltaic.prefab.utilities.RenderingUtils;

public class RenderCoolantResavoir extends AbstractTileRenderer<TileCoolantResavoir> {

    private static final float MIN_X = 1.0F / 16.0F;
    private static final float MAX_X = 15.0F / 16.0F;
    private static final float MIN_Y = 1.001F / 16.0F;
    private static final float MAX_Y = 14.99F / 16.0F;
    private static final float MIN_Z = 1.0F / 16.0F;
    private static final float MAX_Z = 15.0F / 16.0F;

    public RenderCoolantResavoir(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileCoolantResavoir entity, float tick, PoseStack stack, MultiBufferSource source, int light,
	    int overlay, Vec3 cameraPos) {
	ComponentFluidHandlerSimple tank = entity.requireComponent(IComponentType.FluidHandler);
	if (!tank.isEmpty() && tank.getFluidAmount() > 0) {
	    FluidStack fluid = tank.getFluid();
	    float yHeight = Math.max(Math.min((float) tank.getFluidAmount() / (float) tank.getCapacity(), MAX_Y),
		    MIN_Y);
	    AABB aabb = new AABB(MIN_X, MIN_Y, MIN_Z, MAX_X, yHeight, MAX_Z);
	    VertexConsumer builder = source.getBuffer(RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));
	    RenderingUtils.renderFluidBox(stack, Minecraft.getInstance(), builder, aabb, fluid, light, overlay,
		    RenderingUtils.ALL_FACES);
	}
    }

}
