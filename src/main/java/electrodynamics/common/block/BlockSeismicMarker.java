package electrodynamics.common.block;

import java.util.stream.Stream;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import electrodynamics.common.tile.machines.quarry.TileSeismicMarker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import voltaic.common.block.voxelshapes.VoxelShapeProvider;
import voltaic.prefab.block.GenericMachineBlock;

public class BlockSeismicMarker extends GenericMachineBlock {

    private static final VoxelShapeProvider AABB = VoxelShapeProvider.createOmni(
	    //
	    Stream.of(
		    //
		    Block.box(4, 0, 4, 12, 1, 12),
		    //
		    Block.box(6, 1, 6, 10, 8, 10),
		    //
		    Block.box(6, 9, 6, 7, 11, 7),
		    //
		    Block.box(9, 9, 6, 10, 11, 7),
		    //
		    Block.box(9, 9, 9, 10, 11, 10),
		    //
		    Block.box(6, 9, 9, 7, 11, 10),
		    //
		    Block.box(5, 11, 5, 11, 12, 11),
		    //
		    Block.box(5, 8, 5, 11, 9, 11),
		    //
		    Block.box(7, 9, 7, 9, 11, 9)
	    //
	    ).reduce(Shapes::or).get());

    public BlockSeismicMarker(ResourceLocation id) {
	super(TileSeismicMarker::new, AABB, id);
    }

    @Override
    public boolean canConnectRedstone(BlockState state, BlockGetter world, BlockPos pos,
	    @Nullable Direction direction) {
	return true;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader reader, BlockPos pos) {
	return canSupportCenter(reader, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess,
	    BlockPos currentPos, Direction dir, BlockPos facingPos, BlockState facingState, RandomSource random) {
	return dir == Direction.DOWN && !canSurvive(state, level, currentPos) ? Blocks.AIR.defaultBlockState()
		: super.updateShape(state, level, tickAccess, currentPos, dir, facingPos, facingState, random);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
	throw new UnsupportedOperationException("Need to implement CODEC");
    }

}
