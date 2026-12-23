package electrodynamics.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;

import electrodynamics.common.tile.machines.TileMineralWasher;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.data.AtlasIds;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import voltaic.client.misc.FluidClientInfo;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentFluidHandlerMulti;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentProcessor;
import voltaic.prefab.utilities.math.Color;

public class RenderMineralWasher extends AbstractTileRenderer<TileMineralWasher> {

    public RenderMineralWasher(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileMineralWasher tile, float partialTicks, PoseStack matrix, GeometryBufferSource bufferIn,
	    int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	Level level = level();
	if (level == null)
	    return;

	ItemStack stack = tile.<ComponentInventory>requireComponent(IComponentType.Inventory).getInputsForProcessor(0)
		.get(0);
	if (stack.isEmpty())
	    return;

	Direction dir = tile.getFacing();

	matrix.pushPose();

	double scale = 12;

	matrix.translate(0.5 + dir.getStepX() / scale, stack.getItem() instanceof BlockItem ? 0.48 : 0.39,
		0.5 + dir.getStepZ() / scale);

	matrix.scale(0.35f, 0.35f, 0.35f);

	matrix.scale(0.3f, 0.3f, 0.3f);

	matrix.translate(0, -0.2, 0);

	renderItem(stack, ItemDisplayContext.NONE, combinedLightIn, combinedOverlayIn, matrix, bufferIn,
		tile.getLevel(), 0);

	matrix.popPose();

	ComponentFluidHandlerMulti multi = tile.requireComponent(IComponentType.FluidHandler);

	FluidStack fluid = multi.getFluidInTank(0, true);

	if (!tile.<ComponentProcessor>requireComponent(IComponentType.Processor).isActive(0) || fluid.isEmpty()
		|| level.getRandom().nextDouble() > 0.15)
	    return;

	matrix.pushPose();

	// MC 26.1 moved fluid still-texture/tint lookups out of
	// IClientFluidTypeExtensions;
	// FluidClientInfo resolves them through the registered FluidModel instead.
	TextureAtlasSprite sp = minecraft().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS)
		.getSprite(FluidClientInfo.getStillTexture(fluid.getFluid()));

	int color = new Color(FluidClientInfo.getTintColor(fluid)).multiply(Color.fromABGR(sp.getPixelARGB(1,
		level.getRandom().nextIntBetweenInclusive(0, 15), level.getRandom().nextIntBetweenInclusive(0, 15))))
		.color();

	BlockPos pos = tile.getBlockPos();
	RandomSource rand = level.getRandom();

	for (int i = 0; i < 2; i++) {
	    double x = 0.5 + rand.nextDouble() * 0.4 - 0.2;
	    double y = 0.5 + rand.nextDouble() * 0.3 - 0.15;
	    double z = 0.5 + rand.nextDouble() * 0.4 - 0.2;
	    level.addParticle(new DustParticleOptions(color, 1), pos.getX() + x, pos.getY() + y, pos.getZ() + z,
		    rand.nextDouble() * 0.2 - 0.1, rand.nextDouble() * 0.2 - 0.1, rand.nextDouble() * 0.2 - 0.1);
	}

	matrix.popPose();

    }

    @Override
    public AABB getRenderBoundingBox(@SuppressWarnings("null")     TileMineralWasher blockEntity) {
	return super.getRenderBoundingBox(blockEntity).inflate(1);
    }
}
