package electrodynamics.common.block.chemicalreactor;

import java.util.Collections;
import java.util.List;

import electrodynamics.common.tile.machines.chemicalreactor.TileChemicalReactorDummy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import voltaic.common.block.voxelshapes.VoxelShapeProvider;
import voltaic.prefab.block.GenericMachineBlock;

/**
 * We have to do this because of how Mojank handles rendering
 */
public class BlockChemicalReactorExtra extends GenericMachineBlock {

    public final Location loc;

    public BlockChemicalReactorExtra(Location loc, ResourceLocation id) {
	super(TileChemicalReactorDummy::new, VoxelShapeProvider.DEFAULT, id);
	this.loc = loc;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
	return loc == Location.MIDDLE ? RenderShape.MODEL : super.getRenderShape(state);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
	return Collections.emptyList();
    }

    public static enum Location {
	MIDDLE(1),
	TOP(2);

	public final Vec3i offsetDownToParent;
	public final Vec3i offsetUpFromParent;

	private Location(int y) {
	    offsetDownToParent = new Vec3i(0, -y, 0);
	    offsetUpFromParent = new Vec3i(0, y, 0);
	}
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state,
	    boolean includeComponents) {
	// Picking the dummy middle/top sub-block should give the actual reactor below.
	BlockPos offset = pos.offset(loc.offsetDownToParent);
	return level.getBlockState(offset).getCloneItemStack(level, offset, includeComponents);
    }
}
