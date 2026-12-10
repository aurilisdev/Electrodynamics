package electrodynamics.common.block;

import java.util.Collections;
import java.util.List;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import electrodynamics.common.block.states.ElectrodynamicsBlockStates;
import electrodynamics.common.tile.machines.quarry.TileFrame;
import electrodynamics.registers.ElectrodynamicsBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import voltaic.common.block.states.VoltaicBlockStates;

public class BlockFrame extends BaseEntityBlock {

    // The Hoe is the removal tool to help prevent accidentally breaking the frame
    private static final VoxelShape FRAME = Block.box(0, 0, 0, 16, 4, 16);
    private static final VoxelShape FRAME_CORNER = Shapes.or(Block.box(4.0D, 0.0D, 4.0D, 12.0D, 12.0D, 12.0D),
	    Block.box(0, 0, 0, 16, 4, 16));

    private final int type;

    public BlockFrame(int type, ResourceLocation id) {
	super(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5F).sound(SoundType.METAL).noOcclusion()
		.requiresCorrectToolForDrops().setId(ResourceKey.create(Registries.BLOCK, id)));
	registerDefaultState(stateDefinition.any()
		.setValue(ElectrodynamicsBlockStates.QUARRY_FRAME_DECAY, Boolean.FALSE)
		.setValue(VoltaicBlockStates.WATERLOGGED, false).setValue(VoltaicBlockStates.FACING, Direction.NORTH));
	this.type = type;
    }

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
	if (type == 0)
	    return FRAME;
	// room for future expansion
	if (type == 1)
	    return FRAME_CORNER;
	return super.getShape(pState, pLevel, pPos, pContext);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
	FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
	BlockState state = super.getStateForPlacement(context);
	if (state == null)
	    return null;

	return state.setValue(VoltaicBlockStates.WATERLOGGED, fluidstate.getType() == Fluids.WATER)
		.setValue(VoltaicBlockStates.FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
	return RenderShape.MODEL;
    }

    @Override
    public List<ItemStack> getDrops(BlockState pState,
	    net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
	return Collections.emptyList();
    }

    @Override
    public boolean isRandomlyTicking(BlockState pState) {
	return pState.getValue(ElectrodynamicsBlockStates.QUARRY_FRAME_DECAY);
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
	super.createBlockStateDefinition(builder);
	builder.add(ElectrodynamicsBlockStates.QUARRY_FRAME_DECAY);
	builder.add(VoltaicBlockStates.WATERLOGGED);
	builder.add(VoltaicBlockStates.FACING);
    }

    @Override
    public BlockState rotate(BlockState state, LevelAccessor world, BlockPos pos, Rotation direction) {
	return state;
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirrorIn) {
	return state;
    }

    @Override
    public void randomTick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
	pLevel.setBlockAndUpdate(pPos, Blocks.AIR.defaultBlockState());
    }

    @Override
    protected BlockState updateShape(BlockState stateIn, LevelReader level, ScheduledTickAccess tickAccess,
	    BlockPos currentPos, Direction facing, BlockPos facingPos, BlockState facingState, RandomSource random) {
	if (stateIn.getValue(VoltaicBlockStates.WATERLOGGED) == Boolean.TRUE) {
	    tickAccess.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
	}
	return super.updateShape(stateIn, level, tickAccess, currentPos, facing, facingPos, facingState, random);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
	return state.getValue(VoltaicBlockStates.WATERLOGGED) == Boolean.TRUE ? Fluids.WATER.getSource(false)
		: super.getFluidState(state);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
	return new TileFrame(pos, state);
    }

    // 1.21.5 removed Block#onRemove. The "a quarry frame is gone" notification now
    // lives in
    // TileFrame#preRemoveSideEffects, the last hook that still sees a valid block
    // entity.

    public static void writeToNbt(CompoundTag tag, String key, BlockState state) {
	CompoundTag data = new CompoundTag();

	data.putInt("facing", state.getValue(VoltaicBlockStates.FACING).ordinal());
	// data.putString("facing", state.getValue(VoltaicBlockStates.FACING).name());
	data.putBoolean("waterlogged", state.getValue(VoltaicBlockStates.WATERLOGGED));
	data.putBoolean("decay", state.getValue(ElectrodynamicsBlockStates.QUARRY_FRAME_DECAY));
	tag.put(key, data);
    }

    public static BlockState readFromNbt(CompoundTag tag) {
	BlockState state = ElectrodynamicsBlocks.BLOCK_FRAME.get().defaultBlockState();
	int dir = 0;
	// 1.21.5 removed CompoundTag#contains(key, type); inspect the tag instead. The
	// old literal 8 was
	// TAG_STRING, i.e. older saves stored the facing as a name rather than as an
	// ordinal.
	Tag facing = tag.get("facing");
	if (facing != null && facing.getId() == Tag.TAG_STRING) {
	    String name = tag.getStringOr("facing", "");
	    dir = switch (name) {
	    case "DOWN" -> 0;
	    case "UP" -> 1;
	    case "NORTH" -> 2;
	    case "SOUTH" -> 3;
	    case "WEST" -> 4;
	    default -> 5;
	    };
	} else {
	    dir = tag.getIntOr("facing", 0);
	}
	state.setValue(VoltaicBlockStates.FACING, Direction.values()[dir]);
	state.setValue(VoltaicBlockStates.WATERLOGGED, tag.getBooleanOr("waterlogged", false));
	state.setValue(ElectrodynamicsBlockStates.QUARRY_FRAME_DECAY, tag.getBooleanOr("decay", false));
	return state;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
	throw new UnsupportedOperationException("Need to implement CODEC");
    }

}
