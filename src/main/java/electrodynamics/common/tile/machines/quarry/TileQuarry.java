package electrodynamics.common.tile.machines.quarry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.UUID;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

import electrodynamics.client.event.levelstage.HandlerQuarryArm;
import electrodynamics.common.block.BlockFrame;
import electrodynamics.common.block.states.ElectrodynamicsBlockStates;
import electrodynamics.common.block.subtype.SubtypeMachine;
import electrodynamics.common.inventory.container.tile.ContainerQuarry;
import electrodynamics.common.item.ItemDrillHead;
import electrodynamics.common.item.subtype.SubtypeDrillHead;
import electrodynamics.common.settings.ElectrodynamicsConfig;
import electrodynamics.prefab.utilities.ElectroNbtUtils;
import electrodynamics.registers.ElectrodynamicsBlocks;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import voltaic.api.tile.IPlayerStorable;
import voltaic.common.block.states.VoltaicBlockStates;
import voltaic.common.item.ItemUpgrade;
import voltaic.common.item.subtype.SubtypeItemUpgrade;
import voltaic.prefab.block.GenericMachineBlock;
import voltaic.prefab.properties.types.PropertyTypes;
import voltaic.prefab.properties.variant.ListProperty;
import voltaic.prefab.properties.variant.SingleProperty;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.BlockEntityUtils;
import voltaic.prefab.utilities.ItemUtils;
import voltaic.registers.VoltaicCapabilities;
import voltaic.registers.VoltaicDataComponentTypes;

/**
 * Loosely based on Quarry concept from Buildcraft with aspects of Extra
 * Utilities's Ender Quarry
 * 
 * @author skip999
 *
 */
public class TileQuarry extends GenericTile implements IPlayerStorable {

    private static final int CAPACITY = 10000;
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final int CLEAR_SKIP = Math
	    .max(Math.min(ElectrodynamicsConfig.INSTANCE.CLEARING_AIR_SKIP.get(), 128), 0);

    public static final int DRILL_HEAD_INDEX = 0;

    private @Nullable UUID placedBy = null;

    /* FRAME PARAMETERS */

    public final SingleProperty<Boolean> hasCoolantResavoir = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "hascoolantresavoir", false));
    public final SingleProperty<Boolean> hasMotorComplex = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "hasmotorcomplex", false));
    public final SingleProperty<Boolean> hasSeismicRelay = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "hasseismicrelay", false));
    public final SingleProperty<Boolean> hasRing = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "hasring", false));

    private @Nullable TileMotorComplex complex = null;
    private @Nullable TileCoolantResavoir resavoir = null;
    private @Nullable TileSeismicRelay relay = null;

    private boolean hasBottomStrip = false;
    private boolean hasTopStrip = false;
    private boolean hasLeftStrip = false;
    private boolean hasRightStrip = false;

    private @Nullable BlockPos currPos = null;
    private @Nullable BlockPos prevPos = null;

    private boolean prevIsCorner = false;

    private boolean lastIsCorner = false;

    private final HashMap<BlockPos, BlockState> brokenFrames = new HashMap<>();
    private final HashSet<BlockPos> repairedFrames = new HashSet<>();

    public final ListProperty<BlockPos> corners = property(new ListProperty<>(getPropertyManager(),
	    PropertyTypes.BLOCK_POS_LIST, "corners", List.of(BlockEntityUtils.OUT_OF_REACH,
		    BlockEntityUtils.OUT_OF_REACH, BlockEntityUtils.OUT_OF_REACH, BlockEntityUtils.OUT_OF_REACH)));
    public final SingleProperty<Boolean> cornerOnRight = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "corneronright", false));

    private boolean hasHandledDecay = false;

    public final SingleProperty<Boolean> isAreaCleared = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "areaClear", false));

    private int heightShiftCA = 0;
    private int widthShiftCA = 0;
    private int tickDelayCA = 0;

    private int widthShiftCR = 0;

    /* MINING PARAMETERS */

    // want these seperate to prevent potential mixups
    private int lengthShiftMiner = 0;
    private int heightShiftMiner = 1;
    private int widthShiftMiner = 0;
    private int tickDelayMiner = 0;

    public final SingleProperty<BlockPos> miningPos = property(new SingleProperty<>(getPropertyManager(),
	    PropertyTypes.BLOCK_POS, "miningpos", BlockEntityUtils.OUT_OF_REACH));
    public final SingleProperty<BlockPos> prevMiningPos = property(new SingleProperty<>(getPropertyManager(),
	    PropertyTypes.BLOCK_POS, "prevminingpos", BlockEntityUtils.OUT_OF_REACH));

    public final SingleProperty<Boolean> isFinished = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "isfinished", false));

    private boolean widthReverse = false;
    private boolean lengthReverse = false;

    public final SingleProperty<Double> quarryPowerUsage = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.DOUBLE, "quarrypowerusage", 0.0));
    public final SingleProperty<Double> setupPowerUsage = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.DOUBLE, "setuppowerusage", 0.0));
    public final SingleProperty<Boolean> isPowered = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "ispowered", false));
    public final SingleProperty<Boolean> hasHead = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "hashead", false));
    public final SingleProperty<Integer> currHead = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.INTEGER, "headtype", -1));

    public final SingleProperty<Boolean> hasItemVoid = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "hasitemvoid", false));
    public final SingleProperty<Integer> fortuneLevel = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.INTEGER, "fortunelevel", 0));
    public final SingleProperty<Integer> silkTouchLevel = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.INTEGER, "silktouchlevel", 0));
    public final SingleProperty<Integer> unbreakingLevel = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.INTEGER, "unbreakinglevel", 0));

    // these values are used to deal with client tick desync and provide more
    // complex information
    // on how the quarry should be rendered
    public final SingleProperty<Integer> speed = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.INTEGER, "speed", 0));
    public final SingleProperty<Integer> progressCounter = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.INTEGER, "progresscounter", 0));
    public final SingleProperty<Boolean> running = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "isrunning", false));
    public final SingleProperty<Boolean> isTryingToMineFrame = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "istryingtomineframe", false));

    private int widthShiftMaintainMining = 0;
    private boolean cont = false;

    // Client Parameters
    private @Nullable QuarryRenderManger renderHandler = null;

    public TileQuarry(BlockPos pos, BlockState state) {
	super(ElectrodynamicsTiles.TILE_QUARRY.get(), pos, state);

	addComponent(new ComponentTickable(this).tickServer(this::tickServer).tickClient(this::tickClient));
	addComponent(new ComponentElectrodynamic(this, false, true)
		.setInputDirections(BlockEntityUtils.MachineDirection.BOTTOM)
		.voltage(VoltaicCapabilities.DEFAULT_VOLTAGE * 2)
		.maxJoules(ElectrodynamicsConfig.INSTANCE.QUARRY_USAGE_PER_TICK.get() * CAPACITY));
	addComponent(new ComponentInventory(this,
		ComponentInventory.InventoryBuilder.newInv().inputs(7).outputs(9).upgrades(3))
		.validUpgrades(ContainerQuarry.VALID_UPGRADES).valid(machineValidator())
		.setSlotsByDirection(BlockEntityUtils.MachineDirection.FRONT, 0, 7, 8, 9, 10, 11, 12, 13, 14, 15));
	addComponent(new ComponentContainerProvider(SubtypeMachine.quarry.tag(), this)
		.createMenu((id, player) -> new ContainerQuarry(id, player, requireComponent(IComponentType.Inventory),
			getCoordsArray())));
    }

    private void tickServer(Level level, ComponentTickable tick) {
	if (isFinished.getValue()) {
	    running.setValue(false);
	    if (!hasHandledDecay) {
		handleFramesDecay(level);
		hasHandledDecay = true;
	    }
	    return;
	}
	TileMotorComplex complex = this.complex;
	TileCoolantResavoir resavoir = this.resavoir;
	TileSeismicRelay relay = this.relay;
	speed.setValue(complex == null ? 0 : complex.speed.getValue() + tickDelayMiner);
	BlockPos pos = getBlockPos();
	if (GenericMachineBlock.IPLAYERSTORABLE_MAP.containsKey(pos)) {
	    setPlayer(GenericMachineBlock.IPLAYERSTORABLE_MAP.get(pos));
	    GenericMachineBlock.IPLAYERSTORABLE_MAP.remove(pos);
	}

	// check surrounding components every 5 ticks
	if ((tick.getTicks() + 1) % 5 == 0) {
	    checkComponents(level);
	}

	// return if the quarry still does not have components
	if (!hasSeismicRelay.getValue()) {
	    running.setValue(false);
	    if (hasCorners() && !hasHandledDecay && isAreaCleared.getValue()) {
		handleFramesDecay(level);
	    }
	    return;
	}

	// return if the quarry still does not have components
	if (!hasSeismicRelay.getValue()) {
	    running.setValue(false);
	    return;
	}

	// if the quarry can still mine and doesn't have a ring, remedy that
	if (!hasRing.getValue() && tick.getTicks() % (3 + tickDelayCA) == 0 && !isFinished.getValue()) {
	    if (isAreaCleared.getValue()) {
		checkRing(level);
	    } else {
		clearArea(level);
	    }
	}

	// if the quarry still doesn't have a ring return
	if (!hasRing.getValue()) {
	    running.setValue(false);
	    return;
	}

	// clean the ring for obstructions
	if (tick.getTicks() % 4 == 0) {
	    cleanRing(level);
	}
	// if frames were broken purposefully repair them
	if (!brokenFrames.isEmpty()) {
	    handleBrokenFrames(level);
	}
	// set the tile data for the repaired frames
	if (!repairedFrames.isEmpty()) {
	    handleRepairedFrames(level);
	}

	// if the quarry components are invalid, return
	if (complex == null || resavoir == null || relay == null) {
	    running.setValue(false);
	    return;
	}

	// remove blocks from the mined area
	if (tick.getTicks() % 4 == 0 && ElectrodynamicsConfig.INSTANCE.MAINTAIN_MINING_AREA.get()) {
	    maintainMiningArea(level);
	}

	boolean shouldFail = false;
	ComponentElectrodynamic electro = requireComponent(IComponentType.Electrodynamic);

	isPowered.setValue(electro.getJoulesStored() >= quarryPowerUsage.getValue());

	// if there isn't enough power don't do anything
	if (!isPowered.getValue()) {
	    running.setValue(false);
	    shouldFail = true;
	}

	// if the motor complex is in an invalid state return
	if (!complex.isPowered.getValue() || complex.speed.getValue() <= 0) {
	    running.setValue(false);
	    shouldFail = true;
	}

	int fluidUse = (int) (complex.powerMultiplier.getValue()
		* ElectrodynamicsConfig.INSTANCE.QUARRY_WATERUSAGE_PER_BLOCK.get());
	ComponentInventory inv = requireComponent(IComponentType.Inventory);
	if (inv.getItem(DRILL_HEAD_INDEX).getItem() instanceof ItemDrillHead head) {
	    hasHead.setValue(true);
	    writeHeadType(head.head);
	} else {
	    hasHead.setValue(false);
	    writeHeadType(null);
	    running.setValue(false);
	}

	if (shouldFail)
	    return;

	if (!inv.areOutputsEmpty() || !resavoir.hasEnoughFluid(fluidUse) || !hasHead.getValue()) {
	    running.setValue(false);
	    return;
	}

	running.setValue(true);
	progressCounter.setValue(progressCounter.getValue() + 1);

	if (progressCounter.getValue() < speed.getValue())
	    return;

	// if there is no room for mined blocks, the fluid resavoir doesn't have enough
	// fluid, or there isn't a drill head, return

	progressCounter.setValue(0);

	if (canMineIfFrame(level, level.getBlockState(miningPos.getValue()), miningPos.getValue())) {
	    isTryingToMineFrame.setValue(true);
	    return;
	}
	isTryingToMineFrame.setValue(false);

	resavoir.drainFluid(fluidUse);
	BlockPos cornerStart = corners.getValue().get(3);
	BlockPos cornerEnd = corners.getValue().get(0);
	int deltaW = (int) Math.signum(cornerStart.getX() - cornerEnd.getX());
	int deltaL = (int) Math.signum(cornerStart.getZ() - cornerEnd.getZ());
	int width = cornerStart.getX() - cornerEnd.getX() - 2 * deltaW;
	int length = cornerStart.getZ() - cornerEnd.getZ() - 2 * deltaL;
	// if we have the quarry mine the current block on the next tick, it
	// deals with the issue of the client pos always being one tick behind
	// the server's
	cont = true;
	if (!miningPos.getValue().equals(BlockEntityUtils.OUT_OF_REACH)) {
	    BlockState miningState = level.getBlockState(miningPos.getValue());
	    float strength = miningState.getDestroySpeed(level, miningPos.getValue());
	    if (!skipBlock(level, miningState) && strength >= 0) {
		cont = mineBlock(level, miningPos.getValue(), miningState, strength, level, inv.getItem(0), inv,
			getPlayer((ServerLevel) level));
	    }
	}
	prevMiningPos.setValue(
		new BlockPos(miningPos.getValue().getX(), miningPos.getValue().getY(), miningPos.getValue().getZ()));

	miningPos.setValue(new BlockPos(cornerStart.getX() - widthShiftMiner - deltaW,
		cornerStart.getY() - heightShiftMiner, cornerStart.getZ() - lengthShiftMiner - deltaL));

	BlockState state = level.getBlockState(miningPos.getValue());
	boolean shouldSkip = true;

	// if the mined block shouldn't be skipped then don't skip it
	if (!cont)
	    return;
	// loop until either the mining skip limit is reached or a non-skipable block is
	// found
	while (shouldSkip) {
	    if (miningPos.getValue().getY() <= level.getMinY()) {
		heightShiftMiner = 1;
		isFinished.setValue(true);
		progressCounter.setValue(0);
		running.setValue(false);
		break;
	    }
	    if (lengthReverse ? lengthShiftMiner == 0 : lengthShiftMiner == length) {
		lengthReverse = !lengthReverse;
		if (widthReverse ? widthShiftMiner == 0 : widthShiftMiner == width) {
		    widthReverse = !widthReverse;
		    heightShiftMiner++;
		} else if (widthReverse) {
		    widthShiftMiner -= deltaW;
		} else {
		    widthShiftMiner += deltaW;
		}
	    } else if (lengthReverse) {
		lengthShiftMiner -= deltaL;
	    } else {
		lengthShiftMiner += deltaL;
	    }
	    miningPos.setValue(new BlockPos(cornerStart.getX() - widthShiftMiner - deltaW,
		    cornerStart.getY() - heightShiftMiner, cornerStart.getZ() - lengthShiftMiner - deltaL));
	    state = level.getBlockState(miningPos.getValue());
	    shouldSkip = skipBlock(level, state);
	}
	float strength = state.getDestroySpeed(level, miningPos.getValue());
	tickDelayMiner = (int) strength;
	if (!shouldSkip && strength >= 0) {
	    electro.joules(electro.getJoulesStored() - quarryPowerUsage.getValue());
	}
	if (shouldSkip) {
	    if (lengthReverse ? lengthShiftMiner == 0 : lengthShiftMiner == length) {
		lengthReverse = !lengthReverse;
		if (widthReverse ? widthShiftMiner == 0 : widthShiftMiner == width) {
		    widthReverse = !widthReverse;
		    heightShiftMiner++;
		    if (miningPos.getValue().getY() <= level.getMinY()) {
			heightShiftMiner = 1;
			isFinished.setValue(true);
			progressCounter.setValue(0);
			running.setValue(false);
		    }
		} else if (widthReverse) {
		    widthShiftMiner -= deltaW;
		} else {
		    widthShiftMiner += deltaW;
		}
	    } else if (lengthReverse) {
		lengthShiftMiner -= deltaL;
	    } else {
		lengthShiftMiner += deltaL;
	    }
	}

    }

    public void addBrokenFrame(BlockPos frame, BlockState frameState) {
	brokenFrames.put(frame, frameState);
    }

    /**
     * Looks for obstructions that have been placed in the previously mined area If
     * one is found, the mining position is set to that position
     */
    private void maintainMiningArea(Level level) {
	BlockPos cornerStart = corners.getValue().get(3);
	BlockPos cornerEnd = corners.getValue().get(0);
	int deltaW = (int) Math.signum(cornerStart.getX() - cornerEnd.getX());
	int deltaL = (int) Math.signum(cornerStart.getZ() - cornerEnd.getZ());
	int width = cornerStart.getX() - cornerEnd.getX() - 2 * deltaW;
	int length = cornerStart.getZ() - cornerEnd.getZ();
	BlockPos startPos = new BlockPos(cornerStart.getX() - widthShiftMaintainMining - deltaW, cornerStart.getY(),
		cornerStart.getZ() - deltaL);
	BlockPos endPos = new BlockPos(cornerStart.getX() - widthShiftMaintainMining - deltaW,
		miningPos.getValue().getY() + 1, cornerStart.getZ() - length + deltaL);
	Iterator<BlockPos> positions = BlockPos.betweenClosedStream(startPos, endPos).iterator();
	BlockPos pos;
	while (positions.hasNext()) {
	    pos = positions.next();
	    BlockState state = level.getBlockState(pos);
	    if (!skipBlock(level, state)) {
		int newWidthShift = -1 * (pos.getX() - (cornerStart.getX() - deltaW));
		int newLengthShift = -1 * (pos.getZ() - (cornerStart.getZ() - deltaL));
		widthShiftMiner = newWidthShift;
		lengthShiftMiner = newLengthShift;
		widthShiftMaintainMining = 0;
		heightShiftMiner = startPos.getY() - pos.getY() - 1;
		prevMiningPos.setValue(new BlockPos(miningPos.getValue().getX(), miningPos.getValue().getY(),
			miningPos.getValue().getZ()));
		miningPos.setValue(pos);
		widthReverse = false;
		lengthReverse = false;
		progressCounter.setValue(0);
		return;
	    }
	}

	if (widthShiftMaintainMining == width) {
	    widthShiftMaintainMining = 0;
	} else {
	    widthShiftMaintainMining += deltaW;
	}

    }

    /**
     * clears obstructions from the inside of the frame ring
     */
    private void cleanRing(Level level) {
	BlockPos cornerStart = corners.getValue().get(3);
	BlockPos cornerEnd = corners.getValue().get(0);
	int deltaW = (int) Math.signum(cornerStart.getX() - cornerEnd.getX());
	int deltaL = (int) Math.signum(cornerStart.getZ() - cornerEnd.getZ());
	int width = cornerStart.getX() - cornerEnd.getX() - 2 * deltaW;
	int length = cornerStart.getZ() - cornerEnd.getZ();
	BlockPos startPos = new BlockPos(cornerStart.getX() - widthShiftCR - deltaW, cornerStart.getY(),
		cornerStart.getZ() - deltaL);
	BlockPos endPos = new BlockPos(cornerStart.getX() - widthShiftCR - deltaW, cornerStart.getY(),
		cornerStart.getZ() - length + deltaL);
	Stream<BlockPos> positions = BlockPos.betweenClosedStream(startPos, endPos);
	positions.forEach(pos -> {
	    BlockState state = level.getBlockState(pos);
	    if (!skipBlock(level, state)) {
		boolean canMine = level.destroyBlock(pos, false, getPlayer((ServerLevel) level))
			|| ElectrodynamicsConfig.INSTANCE.BYPASS_CLAIMS.get();
		if (canMine) {
		    level.setBlockAndUpdate(pos, AIR);
		    state.getSoundsAsHolder(level).flatMap(set -> set.value().breakSound())
			    .ifPresent(sound -> level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.5F, 1.0F));
		}
	    }
	});
	if (widthShiftCR == width) {
	    widthShiftCR = 0;
	} else {
	    widthShiftCR += deltaW;
	}
    }

    /**
     * MC 1.21.4: vanilla Enchantment constants are ResourceKeys now, so a registry
     * lookup yields the Holder.
     */
    private static Holder<Enchantment> enchantHolder(Level level, ResourceKey<Enchantment> key) {
	return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(key).orElseThrow();
    }

    private boolean mineBlock(Level level, BlockPos pos, BlockState state, float strength, Level world,
	    ItemStack drillHead, ComponentInventory inv, @Nullable Player player) {
	BlockEntity blockEntity = world.getBlockEntity(pos);
	// TODO make this work with custom mining tiers
	ItemStack pickaxe = new ItemStack(Items.NETHERITE_PICKAXE);
	if (silkTouchLevel.getValue() > 0) {
	    pickaxe.enchant(enchantHolder(level, Enchantments.SILK_TOUCH), silkTouchLevel.getValue());
	} else if (fortuneLevel.getValue() > 0) {
	    pickaxe.enchant(enchantHolder(level, Enchantments.FORTUNE), fortuneLevel.getValue());
	}
	int xp = 0;
	if (world instanceof ServerLevel serverLevel) {
	    int baseXp = state.getExpDrop(world, pos, blockEntity, null, pickaxe);
	    xp = EnchantmentHelper.processBlockExperience(serverLevel, pickaxe, baseXp);
	}
	boolean sucess = world.destroyBlock(pos, false, player);
	if (sucess) {
	    if (xp > 0) {
		for (ItemStack upgrade : inv.getUpgradeContents()) {
		    if (!upgrade.isEmpty()
			    && ((ItemUpgrade) upgrade.getItem()).subtype == SubtypeItemUpgrade.experience) {
			upgrade.set(VoltaicDataComponentTypes.XP,
				upgrade.getOrDefault(VoltaicDataComponentTypes.XP, 0.0) + xp);
			inv.setChanged();
			break;
		    }
		}
	    }
	    SubtypeDrillHead head = ((ItemDrillHead) drillHead.getItem()).head;
	    if (!head.isUnbreakable) {
		int durabilityUsed = (int) (Math.ceil(strength) / (unbreakingLevel.getValue() + 1.0F));
		if (drillHead.getDamageValue() + durabilityUsed >= drillHead.getMaxDamage()) {
		    world.playSound(null, getBlockPos(), SoundEvents.ITEM_BREAK.value(), SoundSource.BLOCKS, 1.0F,
			    1.0F);
		    drillHead.shrink(1);
		} else {
		    drillHead.setDamageValue(drillHead.getDamageValue() + durabilityUsed);
		}
	    }
	    List<ItemStack> lootItems = Block.getDrops(state, (ServerLevel) world, pos, null, null, pickaxe);
	    List<ItemStack> voidItemStacks = inv.getInputContents().subList(1, inv.getInputContents().size());
	    List<Item> voidItems = new ArrayList<>();
	    voidItemStacks.forEach(h -> voidItems.add(h.getItem()));
	    List<ItemStack> items = new ArrayList<>();

	    if (hasItemVoid.getValue()) {
		lootItems.forEach(lootItem -> {
		    if (!voidItems.contains(lootItem.getItem())) {
			items.add(lootItem);
		    }
		});
	    } else {
		items.addAll(lootItems);
	    }

	    int max = inv.getOutputStartIndex() + inv.getOutputContents().size();

	    for (ItemStack item : items) {

		for (int i = inv.getOutputStartIndex(); i < max; i++) {

		    ItemStack contained = inv.getItem(i);

		    int room = contained.getMaxStackSize() - contained.getCount();

		    int amtAccepted = Math.min(room, item.getCount());

		    if (amtAccepted == 0) {
			continue;
		    }

		    if (contained.isEmpty()) {

			inv.setItem(i, new ItemStack(item.getItem(), amtAccepted));

			item.shrink(amtAccepted);

		    } else if (ItemUtils.testItems(item.getItem(), contained.getItem())) {

			contained.grow(amtAccepted);

			item.shrink(amtAccepted);

			inv.setChanged();

		    }
		    if (item.isEmpty()) {
			break;
		    }
		}

	    }

	    state.getSoundsAsHolder(level).flatMap(set -> set.value().breakSound())
		    .ifPresent(sound -> world.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F));
	}
	return sucess;
    }

    // responsible for clearing initial obstructions from the mining area
    private void clearArea(Level level) {
	ComponentElectrodynamic electro = requireComponent(IComponentType.Electrodynamic);
	setupPowerUsage.setValue(ElectrodynamicsConfig.INSTANCE.QUARRY_USAGE_PER_TICK.get());
	isPowered.setValue(electro.getJoulesStored() >= setupPowerUsage.getValue());
	if (hasCorners() && isPowered.getValue()) {
	    BlockPos start = corners.getValue().get(3);
	    BlockPos end = corners.getValue().get(0);
	    int width = start.getX() - end.getX();
	    int height = start.getZ() - end.getZ();
	    int deltaW = (int) Math.signum(width);
	    int deltaH = (int) Math.signum(height);
	    BlockPos checkPos = new BlockPos(start.getX() - widthShiftCA, start.getY(), start.getZ() - heightShiftCA);
	    BlockState state = level.getBlockState(checkPos);
	    if (canMineIfFrame(level, state, checkPos)) {
		isTryingToMineFrame.setValue(true);
		return;
	    }
	    isTryingToMineFrame.setValue(true);
	    float strength = state.getDestroySpeed(level, checkPos);
	    int blockSkip = 0;
	    while (skipBlock(level, state) && blockSkip < CLEAR_SKIP) {
		if (heightShiftCA == height) {
		    heightShiftCA = 0;
		    if (widthShiftCA == width) {
			isAreaCleared.setValue(true);
			widthShiftCA = 0;
			tickDelayCA = 0;
			return;
		    }
		    widthShiftCA += deltaW;
		} else {
		    heightShiftCA += deltaH;
		}
		checkPos = new BlockPos(start.getX() - widthShiftCA, start.getY(), start.getZ() - heightShiftCA);
		state = level.getBlockState(checkPos);
		blockSkip++;
	    }
	    if (strength >= 0 && electro.getJoulesStored() >= setupPowerUsage.getValue() * strength) {
		boolean sucess = false;
		if (!skipBlock(level, state)) {
		    tickDelayCA = (int) Math.ceil(strength / 5.0F);
		    electro.joules(electro.getJoulesStored() - setupPowerUsage.getValue() * strength);
		    sucess = level.destroyBlock(checkPos, false, getPlayer((ServerLevel) level));
		    if (sucess) {
			// MC 26.4: checkPos is reassigned above, so the lambda needs an
			// effectively-final copy.
			final BlockPos soundPos = checkPos;
			state.getSoundsAsHolder(level).flatMap(set -> set.value().breakSound()).ifPresent(
				sound -> level.playSound(null, soundPos, sound, SoundSource.BLOCKS, 1.0F, 1.0F));
		    }
		}
		if (sucess) {
		    if (heightShiftCA == height) {
			heightShiftCA = 0;
			if (widthShiftCA == width) {
			    isAreaCleared.setValue(true);
			    widthShiftCA = 0;
			    tickDelayCA = 0;
			} else {
			    widthShiftCA += deltaW;
			}
		    } else {
			heightShiftCA += deltaH;
		    }
		}
	    }
	}
    }

    /**
     * Replaces all broken frames
     */
    private void handleBrokenFrames(Level level) {
	brokenFrames.forEach((pos, state) -> {
	    level.setBlockAndUpdate(pos, state);
	    level.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.5F, 1.0F);
	    repairedFrames.add(new BlockPos(pos.getX(), pos.getY(), pos.getZ()));
	});
	brokenFrames.clear();
	isChanged = true;
    }

    /**
     * Sets the quarry owner pos in the repaired frames
     */
    private void handleRepairedFrames(Level level) {
	Iterator<BlockPos> it = repairedFrames.iterator();
	BlockPos pos;
	BlockEntity entity;
	while (it.hasNext()) {
	    pos = it.next();
	    entity = level.getBlockEntity(pos);
	    if (entity != null && entity instanceof TileFrame frame) {
		frame.setQuarryPos(getBlockPos());
		it.remove();
	    }
	}
	isChanged = true;
    }

    private void checkRing(Level level) {
	ComponentElectrodynamic electro = requireComponent(IComponentType.Electrodynamic);
	if (electro.getJoulesStored() < ElectrodynamicsConfig.INSTANCE.QUARRY_USAGE_PER_TICK.get() && hasCorners())
	    return;
	electro.joules(electro.getJoulesStored() - ElectrodynamicsConfig.INSTANCE.QUARRY_USAGE_PER_TICK.get());
	BlockState cornerState = ElectrodynamicsBlocks.BLOCK_FRAME_CORNER.get().defaultBlockState()
		.setValue(VoltaicBlockStates.WATERLOGGED, false);
	BlockPos frontOfQuarry = corners.getValue().get(0);
	BlockPos foqFar = corners.getValue().get(1);
	BlockPos foqCorner = corners.getValue().get(2);
	BlockPos farCorner = corners.getValue().get(3);
	Direction facing = getFacing().getOpposite();
	if (prevPos != null) {
	    if (hasAllStrips()) {
		hasRing.setValue(true);
		prevPos = null;
		isFinished.setValue(false);
		heightShiftMiner = 1;
		widthShiftMiner = 0;
		lengthShiftMiner = 0;
		quarryPowerUsage.setValue(0.0);
		setupPowerUsage.setValue(0.0);
		BlockPos cornerStart = corners.getValue().get(3);
		BlockPos cornerEnd = corners.getValue().get(0);
		int deltaW = (int) Math.signum(cornerStart.getX() - cornerEnd.getX());
		int deltaL = (int) Math.signum(cornerStart.getZ() - cornerEnd.getZ());
		miningPos.setValue(new BlockPos(cornerStart.getX() - deltaW, cornerStart.getY() - heightShiftMiner,
			cornerStart.getZ() - deltaL));
		prevMiningPos.setValue(new BlockPos(miningPos.getValue().getX(), miningPos.getValue().getY(),
			miningPos.getValue().getZ()));
	    }
	}
	switch (facing) {
	case EAST:
	    if (!hasBottomStrip) {
		stripWithCorners(level, foqCorner, frontOfQuarry, foqCorner.getZ(), frontOfQuarry.getZ(),
			Direction.SOUTH, Direction.EAST, cornerState, false, false);
		return;
	    }
	    if (!hasTopStrip) {
		stripWithCorners(level, farCorner, foqFar, farCorner.getZ(), foqFar.getZ(), Direction.SOUTH,
			Direction.WEST, cornerState, false, true);
		return;
	    }
	    if (!hasLeftStrip) {
		strip(level, foqCorner, farCorner.getX(), Direction.EAST, Direction.SOUTH, true, true);
		return;
	    }
	    if (!hasRightStrip) {
		strip(level, frontOfQuarry, foqFar.getX(), Direction.EAST, Direction.NORTH, true, false);
	    }
	    break;
	case WEST:
	    if (!hasBottomStrip) {
		stripWithCorners(level, foqCorner, frontOfQuarry, foqCorner.getZ(), frontOfQuarry.getZ(),
			Direction.NORTH, Direction.WEST, cornerState, false, false);
		return;
	    }
	    if (!hasTopStrip) {
		stripWithCorners(level, farCorner, foqFar, foqCorner.getZ(), frontOfQuarry.getZ(), Direction.NORTH,
			Direction.EAST, cornerState, false, true);
		return;
	    }
	    if (!hasLeftStrip) {
		strip(level, foqCorner, farCorner.getX(), Direction.WEST, Direction.NORTH, true, true);
		return;
	    }
	    if (!hasRightStrip) {
		strip(level, frontOfQuarry, foqFar.getX(), Direction.WEST, Direction.SOUTH, true, false);
	    }
	    break;
	case SOUTH:
	    if (!hasBottomStrip) {
		stripWithCorners(level, foqCorner, frontOfQuarry, foqCorner.getX(), frontOfQuarry.getX(),
			Direction.WEST, Direction.SOUTH, cornerState, true, false);
		return;
	    }
	    if (!hasTopStrip) {
		stripWithCorners(level, farCorner, foqFar, farCorner.getX(), foqFar.getX(), Direction.WEST,
			Direction.NORTH, cornerState, true, true);
		return;
	    }
	    if (!hasLeftStrip) {
		strip(level, foqCorner, farCorner.getZ(), Direction.SOUTH, Direction.WEST, false, true);
		return;
	    }
	    if (!hasRightStrip) {
		strip(level, frontOfQuarry, foqFar.getZ(), Direction.SOUTH, Direction.EAST, false, false);
	    }
	    break;
	case NORTH:
	    if (!hasBottomStrip) {
		stripWithCorners(level, foqCorner, frontOfQuarry, foqCorner.getX(), frontOfQuarry.getX(),
			Direction.EAST, Direction.NORTH, cornerState, true, false);
		return;
	    }
	    if (!hasTopStrip) {
		stripWithCorners(level, farCorner, foqFar, farCorner.getX(), foqFar.getX(), Direction.EAST,
			Direction.SOUTH, cornerState, true, true);
		return;
	    }
	    if (!hasLeftStrip) {
		strip(level, foqCorner, farCorner.getZ(), Direction.NORTH, Direction.EAST, false, true);
		return;
	    }
	    if (!hasRightStrip) {
		strip(level, frontOfQuarry, foqFar.getZ(), Direction.NORTH, Direction.WEST, false, false);
	    }
	    break;
	default:
	    break;
	}

    }

    private void stripWithCorners(Level level, BlockPos startPos, BlockPos endPos, int startCV, int endCV,
	    Direction relative, Direction frameFace, BlockState cornerState, boolean currPosX, boolean top) {
	BlockPos pCurrPos = currPos;
	if (pCurrPos == null) {
	    pCurrPos = currPos = startPos;
	}
	if (canMineIfFrame(level, level.getBlockState(pCurrPos), pCurrPos)) {
	    isTryingToMineFrame.setValue(true);
	    return;
	}
	isTryingToMineFrame.setValue(false);

	if ((currPosX ? pCurrPos.getX() : pCurrPos.getZ()) == startCV) {
	    level.setBlockAndUpdate(startPos, cornerState);
	    repairedFrames.add(startPos);
	    prevIsCorner = true;
	} else if ((currPosX ? pCurrPos.getX() : pCurrPos.getZ()) == endCV) {
	    level.setBlockAndUpdate(endPos, cornerState);
	    repairedFrames.add(endPos);
	    if (top) {
		hasTopStrip = true;
	    } else {
		hasBottomStrip = true;
	    }
	    prevPos = new BlockPos(pCurrPos.getX(), pCurrPos.getY(), pCurrPos.getZ());
	    prevIsCorner = true;
	    pCurrPos = currPos = null;
	    return;
	} else {
	    level.setBlockAndUpdate(pCurrPos, ElectrodynamicsBlocks.BLOCK_FRAME.get().defaultBlockState()
		    .setValue(VoltaicBlockStates.FACING, frameFace).setValue(VoltaicBlockStates.WATERLOGGED, false));
	    repairedFrames.add(pCurrPos);
	    prevIsCorner = false;
	}
	level.playSound(null, pCurrPos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.5F, 1.0F);
	prevPos = new BlockPos(pCurrPos.getX(), pCurrPos.getY(), pCurrPos.getZ());
	pCurrPos = currPos = pCurrPos.relative(cornerOnRight.getValue() ? relative.getOpposite() : relative);
    }

    private void strip(Level level, BlockPos startPos, int endCV, Direction relative, Direction frameFace,
	    boolean currPosX, boolean left) {
	BlockPos pCurrPos = currPos;
	if (pCurrPos == null) {
	    pCurrPos = currPos = startPos.relative(relative);
	}
	if (canMineIfFrame(level, level.getBlockState(pCurrPos), pCurrPos)) {
	    isTryingToMineFrame.setValue(true);
	    return;
	}
	isTryingToMineFrame.setValue(false);
	level.setBlockAndUpdate(pCurrPos,
		ElectrodynamicsBlocks.BLOCK_FRAME.get().defaultBlockState()
			.setValue(VoltaicBlockStates.FACING,
				cornerOnRight.getValue() ? frameFace.getOpposite() : frameFace)
			.setValue(VoltaicBlockStates.WATERLOGGED, false));
	repairedFrames.add(currPos);
	level.playSound(null, pCurrPos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.5F, 1.0F);
	prevPos = new BlockPos(pCurrPos.getX(), pCurrPos.getY(), pCurrPos.getZ());
	prevIsCorner = false;
	pCurrPos = currPos = pCurrPos.relative(relative);
	if ((currPosX ? pCurrPos.getX() : pCurrPos.getZ()) == endCV) {
	    pCurrPos = currPos = null;
	    if (left) {
		hasLeftStrip = true;
	    } else {
		hasRightStrip = true;
	    }
	}
    }

    private void checkComponents(Level level) {
	Direction facing = getFacing().getOpposite();
	BlockPos machinePos = getBlockPos();
	Direction left = facing.getCounterClockWise();
	Direction right = facing.getClockWise();
	BlockEntity leftEntity = level.getBlockEntity(machinePos.relative(left));
	BlockEntity rightEntity = level.getBlockEntity(machinePos.relative(right));
	BlockEntity aboveEntity = level.getBlockEntity(machinePos.above());

	// reformatted to allow for individual components to be missing

	if (leftEntity != null && leftEntity instanceof TileMotorComplex complexin && complexin.getFacing() == left) {
	    complex = complexin;
	    hasMotorComplex.setValue(true);
	} else if (rightEntity != null && rightEntity instanceof TileMotorComplex complexin
		&& complexin.getFacing() == right) {
	    complex = complexin;
	    hasMotorComplex.setValue(true);
	} else {
	    complex = null;
	    hasMotorComplex.setValue(false);
	}

	if (leftEntity != null && leftEntity instanceof TileSeismicRelay relayin
		&& relayin.getFacing() == facing.getOpposite()) {
	    corners.wipeList();
	    corners.addValues(relayin.markerLocs.getValue());
	    cornerOnRight.setValue(relayin.cornerOnRight);
	    relay = relayin;
	    hasSeismicRelay.setValue(true);
	} else if (rightEntity != null && rightEntity instanceof TileSeismicRelay relayin
		&& relayin.getFacing() == facing.getOpposite()) {
	    corners.wipeList();
	    corners.addValues(relayin.markerLocs.getValue());
	    cornerOnRight.setValue(relayin.cornerOnRight);
	    relay = relayin;
	    hasSeismicRelay.setValue(true);
	} else {
	    relay = null;
	    hasSeismicRelay.setValue(false);
	}

	if (aboveEntity != null && aboveEntity instanceof TileCoolantResavoir resavoirin) {
	    resavoir = resavoirin;
	    hasCoolantResavoir.setValue(true);
	} else {
	    resavoir = null;
	    hasCoolantResavoir.setValue(false);
	}

    }

    private boolean hasAllStrips() {
	return hasBottomStrip && hasTopStrip && hasLeftStrip && hasRightStrip;
    }

    public boolean hasCorners() {
	return corners.getValue().size() > 3;
    }

    private boolean skipBlock(Level level, BlockState state) {
	return state.isAir() || state.is(Blocks.BEDROCK) || miningPos.getValue().getY() == level.getMinY()
		|| state.getBlock() instanceof LiquidBlock || state.getBlock() instanceof BubbleColumnBlock;
    }

    private void tickClient(Level level, ComponentTickable tick) {
	QuarryRenderManger pRenderHandler = renderHandler;
	if (pRenderHandler == null) {
	    pRenderHandler = renderHandler = new QuarryRenderManger();
	}
	pRenderHandler.render(this);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
	super.saveAdditional(output);
	CompoundTag compound = new CompoundTag();
	CompoundTag data = new CompoundTag();

	data.putBoolean("bottomStrip", hasBottomStrip);
	data.putBoolean("topStrip", hasTopStrip);
	data.putBoolean("leftStrip", hasLeftStrip);
	data.putBoolean("rightStrip", hasRightStrip);

	BlockPos currPos = this.currPos;
	BlockPos prevPos = this.prevPos;
	if (currPos != null) {
	    data.putInt("currX", currPos.getX());
	    data.putInt("currY", currPos.getY());
	    data.putInt("currZ", currPos.getZ());
	}
	if (prevPos != null) {
	    data.putInt("prevX", prevPos.getX());
	    data.putInt("prevY", prevPos.getY());
	    data.putInt("prevZ", prevPos.getZ());
	}

	data.putBoolean("prevIsCorner", prevIsCorner);
	data.putBoolean("lastIsCorner", lastIsCorner);

	data.putBoolean("hasDecayed", hasHandledDecay);

	data.putInt("heightShiftCA", heightShiftCA);
	data.putInt("widthShiftCA", widthShiftCA);
	data.putInt("tickDelayCA", tickDelayCA);

	data.putInt("lengthShiftMiner", lengthShiftMiner);
	data.putInt("heightShiftMiner", heightShiftMiner);
	data.putInt("widthShiftMiner", widthShiftMiner);
	data.putInt("tickDelayMiner", tickDelayMiner);

	data.putBoolean("lengthReverse", lengthReverse);
	data.putBoolean("widthReverse", widthReverse);

	data.putInt("widthShiftCR", widthShiftCR);

	data.putInt("widthShiftMaintainMining", widthShiftMaintainMining);

	if (placedBy != null) {
	    // 1.21.5 removed CompoundTag#putUUID together with NbtUtils' UUID helpers. The
	    // old pair stored an
	    // IntArrayTag of four ints, so write exactly that and already-saved quarries
	    // keep loading.
	    data.put("placedBy", new IntArrayTag(UUIDUtil.uuidToIntArray(placedBy)));
	}

	data.putBoolean("continue", cont);
	int i = 0;
	for (Entry<BlockPos, BlockState> entry : brokenFrames.entrySet()) {
	    data.put("brokenframe" + i, ElectroNbtUtils.writeBlockPos(entry.getKey()));
	    BlockFrame.writeToNbt(data, "brokenstate" + i, entry.getValue());
	    i++;
	}
	data.putInt("brokenframecount", i);

	i = 0;
	for (BlockPos pos : repairedFrames) {
	    data.put("repairedframe" + i, ElectroNbtUtils.writeBlockPos(pos));
	    i++;
	}
	data.putInt("repairedframecount", i);

	compound.put("quarrydata", data);
	output.store(compound);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
	super.loadAdditional(input);
	CompoundTag compound = new CompoundTag();
	for (String key : input.keySet()) {
	    input.read(key, ExtraCodecs.NBT).ifPresent(nbt -> compound.put(key, nbt));
	}
	CompoundTag data = compound.getCompoundOrEmpty("quarrydata");

	hasBottomStrip = data.getBooleanOr("bottomStrip", false);
	hasTopStrip = data.getBooleanOr("topStrip", false);
	hasLeftStrip = data.getBooleanOr("leftStrip", false);
	hasRightStrip = data.getBooleanOr("rightStrip", false);

	if (data.contains("currX")) {
	    currPos = new BlockPos(data.getIntOr("currX", 0), data.getIntOr("currY", 0), data.getIntOr("currZ", 0));
	} else {
	    currPos = null;
	}

	if (data.contains("prevY")) {
	    prevPos = new BlockPos(data.getIntOr("prevX", 0), data.getIntOr("prevY", 0), data.getIntOr("prevZ", 0));
	} else {
	    prevPos = null;
	}

	prevIsCorner = data.getBooleanOr("prevIsCorner", false);
	lastIsCorner = data.getBooleanOr("lastIsCorner", false);

	hasHandledDecay = data.getBooleanOr("hasDecayed", false);

	heightShiftCA = data.getIntOr("heightShiftCA", 0);
	widthShiftCA = data.getIntOr("widthShiftCA", 0);
	tickDelayCA = data.getIntOr("tickDelayCA", 0);

	lengthShiftMiner = data.getIntOr("lengthShiftMiner", 0);
	heightShiftMiner = data.getIntOr("heightShiftMiner", 0);
	widthShiftMiner = data.getIntOr("widthShiftMiner", 0);
	tickDelayMiner = data.getIntOr("tickDelayMiner", 0);

	lengthReverse = data.getBooleanOr("lengthReverse", false);
	widthReverse = data.getBooleanOr("widthReverse", false);

	widthShiftCR = data.getIntOr("widthShiftCR", 0);

	widthShiftMaintainMining = data.getIntOr("widthShiftMaintainMining", 0);

	if (data.get("placedBy") instanceof IntArrayTag placedByTag) {
	    placedBy = UUIDUtil.uuidFromIntArray(placedByTag.getAsIntArray());
	}

	cont = data.getBooleanOr("continue", false);

	int brokenSize = data.getIntOr("brokenframecount", 0);
	for (int i = 0; i < brokenSize; i++) {
	    BlockPos pos = ElectroNbtUtils.readBlockPos(data, "brokenframe" + i).get();
	    BlockState state = BlockFrame.readFromNbt(data.getCompoundOrEmpty("brokenstate" + i));
	    brokenFrames.put(pos, state);
	}

	int repairSize = data.getIntOr("repairedframecount", 0);
	for (int i = 0; i < repairSize; i++) {
	    repairedFrames.add(ElectroNbtUtils.readBlockPos(data, "repairedframe" + i).get());
	}

	compound.remove("quarrydata");
    }

    @Override
    public void setRemoved() {
	Level level = this.level;
	if (level != null && level.isClientSide()) {
	    HandlerQuarryArm.removeRenderData(getBlockPos());
	}
	super.setRemoved();
    }

    @Override
    public void onBlockDestroyed(Level level) {
	if (level.isClientSide())
	    return;

	handleFramesDecayNoVarUpdate(level);
    }

    public void handleFramesDecay(Level level) {
	miningPos.setValue(BlockEntityUtils.OUT_OF_REACH);
	prevMiningPos.setValue(BlockEntityUtils.OUT_OF_REACH);
	hasHandledDecay = true;
	isAreaCleared.setValue(false);
	hasRing.setValue(false);
	hasBottomStrip = false;
	hasTopStrip = false;
	hasLeftStrip = false;
	hasRightStrip = false;
	lengthReverse = false;
	widthReverse = false;
	isFinished.setValue(true);
	isChanged = true;
	progressCounter.setValue(0);
	running.setValue(false);
	brokenFrames.clear();
	repairedFrames.clear();
	corners.wipeList();
	handleFramesDecayNoVarUpdate(level);
    }

    public void handleFramesDecayNoVarUpdate(Level level) {
	if (!hasCorners())
	    return;
	BlockPos frontOfQuarry = corners.getValue().get(0);
	BlockPos foqFar = corners.getValue().get(1);
	BlockPos foqCorner = corners.getValue().get(2);
	BlockPos farCorner = corners.getValue().get(3);
	for (BlockPos pos : corners.getValue()) {
	    level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
	}
	BlockPos.betweenClosedStream(foqCorner, frontOfQuarry).forEach(pos -> updateState(level, pos));
	BlockPos.betweenClosedStream(farCorner, foqFar).forEach(pos -> updateState(level, pos));
	BlockPos.betweenClosedStream(foqCorner, farCorner).forEach(pos -> updateState(level, pos));
	BlockPos.betweenClosedStream(frontOfQuarry, foqFar).forEach(pos -> updateState(level, pos));
    }

    private static void updateState(Level world, BlockPos pos) {
	BlockState state = world.getBlockState(pos);
	if (state.is(ElectrodynamicsBlocks.BLOCK_FRAME) || state.is(ElectrodynamicsBlocks.BLOCK_FRAME_CORNER)) {
	    world.setBlockAndUpdate(pos, state.setValue(ElectrodynamicsBlockStates.QUARRY_FRAME_DECAY, Boolean.TRUE));
	}
    }

    @Override
    public void setPlayer(LivingEntity player) {
	placedBy = player.getUUID();
    }

    @Override
    public @Nullable UUID getPlayerID() {
	return placedBy;
    }

    private @Nullable FakePlayer getPlayer(ServerLevel world) {
	UUID pPlacedBy = placedBy;
	if (pPlacedBy == null)
	    return null;
	Player player = world.getPlayerByUUID(pPlacedBy);
	if (player != null)
	    return FakePlayerFactory.get(world, player.getGameProfile());
	return null;
    }

    @Override
    public void onInventoryChange(ComponentInventory inv, int slot) {
	super.onInventoryChange(inv, slot);
	if (!inv.getUpgradeContents().isEmpty() && (slot >= inv.getUpgradeSlotStartIndex() || slot == -1)) {
	    double quarryPowerMultiplier = 1;
	    int silkTouchLevel = 0;
	    int fortuneLevel = 0;
	    int unbreakingLevel = 0;
	    boolean hasItemVoid = false;
	    for (ItemStack stack : inv.getUpgradeContents()) {
		if (!stack.isEmpty()) {
		    ItemUpgrade upgrade = (ItemUpgrade) stack.getItem();
		    for (int i = 0; i < stack.getCount(); i++) {
			switch (upgrade.subtype) {
			case itemvoid:
			    hasItemVoid = true;
			    if (quarryPowerMultiplier < 1) {
				quarryPowerMultiplier = 1;
			    }
			    break;
			case silktouch:
			    if (fortuneLevel == 0 && silkTouchLevel < 1) {
				silkTouchLevel++;
			    }
			    if (quarryPowerMultiplier < 1) {
				quarryPowerMultiplier = 1;
			    }
			    quarryPowerMultiplier = Math.min(quarryPowerMultiplier *= 4, CAPACITY / 10);
			    break;
			case fortune:
			    if (silkTouchLevel == 0 && fortuneLevel < 3) {
				fortuneLevel++;
			    }
			    if (quarryPowerMultiplier < 1) {
				quarryPowerMultiplier = 1;
			    }
			    quarryPowerMultiplier = Math.min(quarryPowerMultiplier *= 2, CAPACITY / 10);
			    break;
			case unbreaking:
			    if (quarryPowerMultiplier < 1) {
				quarryPowerMultiplier = 1;
			    }
			    if (unbreakingLevel < 3) {
				unbreakingLevel++;
			    }
			    quarryPowerMultiplier = Math.min(quarryPowerMultiplier *= 1.5, CAPACITY / 10);
			    break;
			default:
			    break;
			}
		    }
		}
	    }
	    this.hasItemVoid.setValue(hasItemVoid);
	    this.fortuneLevel.setValue(fortuneLevel);
	    this.silkTouchLevel.setValue(silkTouchLevel);
	    this.unbreakingLevel.setValue(unbreakingLevel);
	    quarryPowerUsage
		    .setValue(ElectrodynamicsConfig.INSTANCE.QUARRY_USAGE_PER_TICK.get() * quarryPowerMultiplier);
	}
    }

    private void writeHeadType(@Nullable SubtypeDrillHead head) {
	if (head == null) {
	    currHead.setValue(-1);
	} else {
	    currHead.setValue(head.ordinal());
	}
    }

    public @Nullable SubtypeDrillHead readHeadType() {
	return currHead.getValue() == -1 ? null : SubtypeDrillHead.values()[currHead.getValue()];
    }

    public @Nullable TileMotorComplex getMotorComplex(Level level) {
	Direction facing = getFacing().getOpposite();
	BlockEntity entity = level.getBlockEntity(getBlockPos().relative(facing.getClockWise()));
	if (entity != null && entity instanceof TileMotorComplex complex)
	    return complex;
	entity = level.getBlockEntity(getBlockPos().relative(facing.getCounterClockWise()));
	if (entity != null && entity instanceof TileMotorComplex complex)
	    return complex;
	return null;
    }

    public @Nullable TileCoolantResavoir getFluidResavoir(Level level) {
	BlockEntity entity = level.getBlockEntity(getBlockPos().offset(0, 1, 0));
	if (entity != null && entity instanceof TileCoolantResavoir resavoir)
	    return resavoir;
	return null;
    }

    public @Nullable TileSeismicRelay getSeismicRelay(Level level) {
	Direction facing = getFacing().getOpposite();
	BlockEntity entity = level.getBlockEntity(getBlockPos().relative(facing.getClockWise()));
	if (entity != null && entity instanceof TileSeismicRelay relay)
	    return relay;
	entity = level.getBlockEntity(getBlockPos().relative(facing.getCounterClockWise()));
	if (entity != null && entity instanceof TileSeismicRelay relay)
	    return relay;
	return null;
    }

    public boolean isMotorComplexPowered(Level level) {
	if (!level.isClientSide()) {
	    TileMotorComplex pComplex = complex;
	    return pComplex != null && pComplex.isPowered.getValue();
	}
	TileMotorComplex complex = getMotorComplex(level);
	if (complex == null)
	    return false;
	return complex.isPowered.getValue();
    }

    public boolean canMineIfFrame(Level level, BlockState state, BlockPos pos) {
	if (state.is(ElectrodynamicsBlocks.BLOCK_FRAME) || state.is(ElectrodynamicsBlocks.BLOCK_FRAME_CORNER)) {
	    BlockEntity entity = level.getBlockEntity(pos);
	    if (entity != null && entity instanceof TileFrame frame)
		return frame.ownerQuarryPos != null;
	}
	return false;
    }

    @Override
    public int getComparatorSignal(Level level) {
	return isFinished.getValue() ? 15 : 0;
    }

}
