package electrodynamics.common.block;

import org.jspecify.annotations.Nullable;

import electrodynamics.common.tile.machines.quarry.TileLogisticalManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import voltaic.common.block.connect.AbstractConnectBlock;
import voltaic.common.block.connect.EnumConnectType;
import voltaic.prefab.block.GenericEntityBlockWaterloggable;
import voltaic.prefab.tile.types.IConnectTile;

/**
 * INVENTORY corresponds to a chest WIRE corresponds to a Quarry
 * 
 * @author skip999
 *
 */
public class BlockLogisticalManager extends GenericEntityBlockWaterloggable {

    protected final VoxelShape[] boundingBoxes = new VoxelShape[7];

    int maxValue = 0b1000000;
    protected VoxelShape[] shapestates = new VoxelShape[maxValue];

    public BlockLogisticalManager(Identifier id) {
	super(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5F).sound(BlockSoundSets.METAL).noOcclusion()
		.requiresCorrectToolForDrops().setId(ResourceKey.create(Registries.BLOCK, id)));
	generateBoundingBoxes(3);
    }

    public void generateBoundingBoxes(double radius) {
	double w = radius;
	double sm = 8 - w;
	double lg = 8 + w;
	// down
	boundingBoxes[0] = Block.box(sm, 0, sm, lg, lg, lg);
	// up
	boundingBoxes[1] = Block.box(sm, sm, sm, lg, 16, lg);
	// north
	boundingBoxes[2] = Block.box(sm, sm, 0, lg, lg, lg);
	// south
	boundingBoxes[3] = Block.box(sm, sm, sm, lg, lg, 16);
	// west
	boundingBoxes[4] = Block.box(0, sm, sm, lg, lg, lg);
	// east
	boundingBoxes[5] = Block.box(sm, sm, sm, 16, lg, lg);
	// center
	boundingBoxes[6] = Block.box(sm, sm, sm, lg, lg, lg);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {

	BlockEntity entity = level.getBlockEntity(pos);

	if (!(entity instanceof IConnectTile))
	    return Shapes.empty();

	EnumConnectType[] connections = ((IConnectTile) entity).readConnections();
	int hash = AbstractConnectBlock.hashPresentSides(connections);

	if (shapestates[hash] != null)
	    return shapestates[hash];

	VoxelShape shape = boundingBoxes[6];

	for (int i = 0; i < 6; i++) {
	    if (connections[i] == EnumConnectType.NONE) {
		continue;
	    }

	    shape = Shapes.join(shape, boundingBoxes[i], BooleanOp.OR);
	}
	shapestates[hash] = shape;
	if (shape == null)
	    return Shapes.empty();
	return shape;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
	return new TileLogisticalManager(pos, state);
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state) {
	return true;
    }

    @Override
    public void onPlace(BlockState newState, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
	super.onPlace(newState, level, pos, oldState, isMoving);
	if (level.isClientSide())
	    return;
	TileLogisticalManager tile = (TileLogisticalManager) level.getBlockEntity(pos);
	if (tile == null)
	    return;
	for (Direction dir : Direction.values()) {
	    if (TileLogisticalManager.isQuarry(pos.relative(dir), level)) {
		tile.writeConnection(dir, EnumConnectType.WIRE);
	    } else if (TileLogisticalManager.isValidInventory(pos.relative(dir), level, dir.getOpposite())) {
		tile.writeConnection(dir, EnumConnectType.INVENTORY);
	    }
	}
    }

    @Override
    protected BlockState updateShape(BlockState stateIn, LevelReader level, ScheduledTickAccess tickAccess,
	    BlockPos currentPos, Direction facing, BlockPos facingPos, BlockState facingState, RandomSource random) {
	stateIn = super.updateShape(stateIn, level, tickAccess, currentPos, facing, facingPos, facingState, random);
	TileLogisticalManager tile = (TileLogisticalManager) level.getBlockEntity(currentPos);
	EnumConnectType connection = EnumConnectType.NONE;
	if (tile == null)
	    return stateIn;
	if (TileLogisticalManager.isQuarry(facingPos, level)) {
	    connection = EnumConnectType.WIRE;
	} else if (TileLogisticalManager.isValidInventory(facingPos, level, facing.getOpposite())) {
	    connection = EnumConnectType.INVENTORY;
	}
	tile.writeConnection(facing, connection);
	return stateIn;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
	    @Nullable Orientation orientation, boolean movedByPiston) {
	super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
	if (level.isClientSide())
	    return;
	TileLogisticalManager tile = (TileLogisticalManager) level.getBlockEntity(pos);
	if (tile == null)
	    return;

	// MC 26.4: the changed neighbour's position no longer reaches this hook, so
	// every side is recomputed; untouched sides resolve to the same value.
	for (Direction dir : Direction.values()) {
	    BlockPos neighbor = pos.relative(dir);
	    EnumConnectType connection = EnumConnectType.NONE;
	    if (TileLogisticalManager.isQuarry(neighbor, level)) {
		connection = EnumConnectType.WIRE;
	    } else if (TileLogisticalManager.isValidInventory(neighbor, level, dir.getOpposite())) {
		connection = EnumConnectType.INVENTORY;
	    }
	    tile.writeConnection(dir, connection);
	}
    }

}
