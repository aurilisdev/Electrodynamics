package electrodynamics.common.tile.machines.quarry;

import electrodynamics.common.item.ItemDrillHead;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import voltaic.client.model.block.modelproperties.ModelPropertyConnections;
import voltaic.common.block.connect.EnumConnectType;
import voltaic.prefab.properties.types.PropertyTypes;
import voltaic.prefab.properties.variant.SingleProperty;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.tile.types.IConnectTile;
import voltaic.prefab.utilities.Scheduler;

public class TileLogisticalManager extends GenericTile implements IConnectTile {

    private TileQuarry[] quarries = new TileQuarry[6];
    private BlockEntity[] inventories = new BlockEntity[6];

    // DUNSWE

    public static final int DOWN_MASK = 0b00000000000000000000000000001111;
    public static final int UP_MASK = 0b00000000000000000000000011110000;
    public static final int NORTH_MASK = 0b00000000000000000000111100000000;
    public static final int SOUTH_MASK = 0b00000000000000001111000000000000;
    public static final int WEST_MASK = 0b00000000000011110000000000000000;
    public static final int EAST_MASK = 0b00000000111100000000000000000000;

    public final SingleProperty<Integer> connections = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.INTEGER, "connections", 0)
		    .onChange((property, old) -> {
			requestModelDataUpdate();
			Level level = this.level;
			if (level == null)
			    return;

			if (level.isClientSide()) {
			    level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 8); //
			}
		    }).onTileLoaded(property -> requestModelDataUpdate()))
	    .setShouldUpdateOnChange();

    public TileLogisticalManager(BlockPos pos, BlockState state) {
	super(ElectrodynamicsTiles.TILE_LOGISTICALMANAGER.get(), pos, state);
	addComponent(new ComponentTickable(this).tickServer(this::tickServer));
    }

    private void tickServer(Level level, ComponentTickable tick) {
	for (int i = 0; i < 6; i++) {
	    BlockEntity inventory = inventories[i];
	    if (inventory == null) {
		continue;
	    }

	    ResourceHandler<ItemResource> invHandler = level.getCapability(Capabilities.Item.BLOCK,
		    inventory.getBlockPos(), inventory.getBlockState(), inventory, Direction.values()[i].getOpposite());
	    if (invHandler == null) {
		continue;
	    }

	    for (TileQuarry quarry : quarries) {
		if (quarry != null) {
		    manipulateItems(quarry.requireComponent(IComponentType.Inventory), invHandler);
		}
	    }

	}

    }

    @Override
    public void onNeighbourChanged(LevelReader reader, BlockPos neighbor, boolean blockStateTrigger) {
	if (reader instanceof Level level) {
	    if (level.isClientSide())
		return;
	    refreshConnections(level);
	}
    }

    @Override
    public void onPlace(Level level, BlockState oldState, boolean isMoving) {
	super.onPlace(level, oldState, isMoving);
	if (level.isClientSide())
	    return;
	refreshConnections(level);
    }

    public void refreshConnections(Level level) {
	quarries = new TileQuarry[6];
	inventories = new BlockEntity[6];
	for (Direction dir : Direction.values()) {
	    BlockEntity entity = level.getBlockEntity(getBlockPos().relative(dir));

	    if (entity == null) {
		continue;
	    }

	    if (entity instanceof TileQuarry quarry) {
		quarries[dir.ordinal()] = quarry;
	    } else if (level.getCapability(Capabilities.Item.BLOCK, entity.getBlockPos(), entity.getBlockState(),
		    entity, dir.getOpposite()) != null) {
		inventories[dir.ordinal()] = entity;
	    }

	}
    }

    @Override
    public void onLoad() {
	super.onLoad();
	Level level = this.level;
	if (level != null) {
	    Scheduler.schedule(1, () -> refreshConnections(level));
	}
    }

    private static void manipulateItems(ComponentInventory quarryInventory, ResourceHandler<ItemResource> handler) {

	if (quarryInventory.getItem(TileQuarry.DRILL_HEAD_INDEX).isEmpty()) {
	    restockDrillHead(quarryInventory, handler);
	}

	addItemsToInventory(quarryInventory, handler);

    }

    private static void restockDrillHead(ComponentInventory quarryInventory, ResourceHandler<ItemResource> handler) {

	for (int i = 0; i < handler.size(); i++) {

	    ItemResource resource = handler.getResource(i);

	    if (!resource.isEmpty() && resource.getItem() instanceof ItemDrillHead) {
		int amount = (int) handler.getAmountAsLong(i);
		quarryInventory.setItem(TileQuarry.DRILL_HEAD_INDEX, resource.toStack(amount));
		try (Transaction transaction = Transaction.openRoot()) {
		    handler.extract(i, resource, amount, transaction);
		    transaction.commit();
		}
		break;
	    }

	}

    }

    private static void addItemsToInventory(ComponentInventory quarryInventory, ResourceHandler<ItemResource> handler) {
	for (int i = 0; i < quarryInventory.outputs(); i++) {
	    int index = i + quarryInventory.getOutputStartIndex();
	    ItemStack mined = quarryInventory.getItem(index);
	    if (!mined.isEmpty()) {
		for (int j = 0;; j++) {
		    if (j >= handler.size() || mined.isEmpty()) {
			break;
		    }
		    // MC 1.21.9+: insert reports the amount taken, so the remainder is recomputed
		    // here
		    ItemResource resource = ItemResource.of(mined);
		    int amount = mined.getCount();
		    int inserted;
		    try (Transaction transaction = Transaction.openRoot()) {
			inserted = handler.insert(j, resource, amount, transaction);
			transaction.commit();
		    }
		    int remainder = amount - inserted;
		    mined = remainder <= 0 ? ItemStack.EMPTY : resource.toStack(remainder);
		    quarryInventory.setItem(index, mined);
		    quarryInventory.setChanged(index);
		    if (mined.isEmpty()) {
			break;
		    }
		}
	    }
	}

    }

    public static boolean isQuarry(BlockPos pos, LevelReader world) {
	BlockEntity entity = world.getBlockEntity(pos);
	return entity instanceof TileQuarry;
    }

    public static boolean isValidInventory(BlockPos pos, LevelReader world, Direction dir) {
	BlockEntity entity = world.getBlockEntity(pos);
	if (entity == null)
	    return false;

	Level level = entity.getLevel();
	if (level == null)
	    return false;

	if (level.getCapability(Capabilities.Item.BLOCK, entity.getBlockPos(), entity.getBlockState(), entity,
		dir) != null)
	    return true;

	return entity instanceof Container;
    }

    public EnumConnectType readConnection(Direction dir) {

	int connectionData = connections.getValue();

	if (connectionData == 0)
	    return EnumConnectType.NONE;

	int extracted = 0;
	switch (dir) {
	case DOWN:
	    extracted = connectionData & DOWN_MASK;
	    break;
	case UP:
	    extracted = connectionData & UP_MASK;
	    break;
	case NORTH:
	    extracted = connectionData & NORTH_MASK;
	    break;
	case SOUTH:
	    extracted = connectionData & SOUTH_MASK;
	    break;
	case WEST:
	    extracted = connectionData & WEST_MASK;
	    break;
	case EAST:
	    extracted = connectionData & EAST_MASK;
	    break;
	default:
	    break;
	}

	// return EnumConnectType.NONE;

	return EnumConnectType.values()[extracted >> dir.ordinal() * 4];

    }

    public void writeConnection(Direction dir, EnumConnectType connection) {

	int connectionData = connections.getValue();
	int masked = switch (dir) {
	case DOWN -> connectionData & ~DOWN_MASK;
	case UP -> connectionData & ~UP_MASK;
	case NORTH -> connectionData & ~NORTH_MASK;
	case SOUTH -> connectionData & ~SOUTH_MASK;
	case WEST -> connectionData & ~WEST_MASK;
	case EAST -> connectionData & ~EAST_MASK;
	default -> 0;
	};

	connections.setValue(masked | connection.ordinal() << dir.ordinal() * 4);
    }

    @Override
    public EnumConnectType[] readConnections() {
	EnumConnectType[] connections = new EnumConnectType[6];
	for (Direction dir : Direction.values()) {
	    connections[dir.ordinal()] = readConnection(dir);
	}
	return connections;
    }

    @Override
    public ModelData getModelData() {
	return ModelData.builder().with(ModelPropertyConnections.INSTANCE, this::readConnections).build();
    }

}
