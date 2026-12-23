package electrodynamics.common.item.gear.tools.electric;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import electrodynamics.common.inventory.container.item.ContainerSeismicScanner;
import electrodynamics.common.packet.types.client.PacketAddClientRenderInfo;
import electrodynamics.prefab.utilities.ElectroTextUtils;
import electrodynamics.registers.ElectrodynamicsItems;
import electrodynamics.registers.ElectrodynamicsSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.api.item.CapabilityItemStackHandler;
import voltaic.prefab.inventory.container.types.GenericContainerItem;
import voltaic.prefab.item.ElectricItemProperties;
import voltaic.prefab.item.ItemElectric;
import voltaic.prefab.utilities.WorldUtils;
import voltaic.prefab.utilities.object.Location;
import voltaic.registers.VoltaicDataComponentTypes;

public class ItemSeismicScanner extends ItemElectric {

    private static final Component CONTAINER_TITLE = Component.translatable("container.seismicscanner");

    public static final int SLOT_COUNT = 4;
    public static final int RADUIS_BLOCKS = 20;
    public static final int COOLDOWN = 200;
    public static final int JOULES_PER_SCAN = 1000;

    public static final int PATTERN_PER_SCAN = 5;
    public static final int PATTERN_USES = 20;

    public static final double FULL_PATTERN = PATTERN_PER_SCAN * PATTERN_USES;

    public static final String PLAY_LOC = "player";
    public static final String BLOCK_LOC = "block";

    public ItemSeismicScanner(ElectricItemProperties properties, Holder<CreativeModeTab> creativeTab) {
	super(properties, creativeTab, item -> ElectrodynamicsItems.ITEM_BATTERY.get());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
	    Consumer<Component> tooltips, TooltipFlag flag) {
	super.appendHoverText(stack, context, display, tooltips, flag);
	tooltips.accept(ElectroTextUtils
		.tooltip("seismicscanner.range",
			stack.getOrDefault(VoltaicDataComponentTypes.RANGE.get(), 1) * RADUIS_BLOCKS)
		.withStyle(ChatFormatting.YELLOW));
	int cooldown = stack.getOrDefault(VoltaicDataComponentTypes.TIMER, 0);
	if (cooldown > 0) {
	    tooltips.accept(ElectroTextUtils
		    .tooltip("seismicscanner.cooldown", ChatFormatter.getChatDisplay(cooldown, DisplayUnits.TIME_TICKS))
		    .withStyle(ChatFormatting.BOLD, ChatFormatting.RED));
	}

    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
	Player player = context.getPlayer();
	if (context.getLevel().isClientSide() || player == null || !player.isShiftKeyDown())
	    return super.onItemUseFirst(stack, context);

	BlockState state = context.getLevel().getBlockState(context.getClickedPos());

	if (state.isAir()) {
	    stack.remove(VoltaicDataComponentTypes.BLOCK);
	    stack.remove(VoltaicDataComponentTypes.PATTERN_INTEGRITY);
	} else {
	    stack.set(VoltaicDataComponentTypes.BLOCK, state.getBlock());
	    stack.set(VoltaicDataComponentTypes.PATTERN_INTEGRITY, FULL_PATTERN);
	}

	return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult use(final Level world, Player player, InteractionHand hand) {
	if (!world.isClientSide() && !player.isShiftKeyDown()) {
	    player.openMenu(getMenuProvider(world, player, player.getItemInHand(hand), hand));
	}
	return super.use(world, player, hand);
    }

    public MenuProvider getMenuProvider(Level world, Player player, ItemStack stack, InteractionHand hand) {
	return new SimpleMenuProvider((id, inv, play) -> {
	    // MC 1.21.9+: item capabilities resolve through ItemAccess, which rejects empty
	    // stacks
	    CapabilityItemStackHandler handler = stack.isEmpty() ? null
		    : (CapabilityItemStackHandler) ItemAccess.forStack(stack).getCapability(Capabilities.Item.ITEM);
	    if (handler == null) {
		handler = new CapabilityItemStackHandler(SLOT_COUNT, stack);
	    }
	    return new ContainerSeismicScanner(id, player.getInventory(), handler, GenericContainerItem.makeData(hand));
	}, CONTAINER_TITLE);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, @Nullable EquipmentSlot slot) {
	if (!world.isClientSide()) {

	    int time = stack.getOrDefault(VoltaicDataComponentTypes.TIMER, 0);

	    if (time <= 0) {
		if (stack.getOrDefault(VoltaicDataComponentTypes.USED, false)) {

		    performScan(world, stack, entity);
		    stack.remove(VoltaicDataComponentTypes.USED);
		} else if (ScannerMode.values()[stack.getOrDefault(VoltaicDataComponentTypes.ENUM,
			0)] == ScannerMode.ACTIVE) {
		    performScan(world, stack, entity);
		}
	    } else {
		stack.set(VoltaicDataComponentTypes.TIMER, time - 1);
	    }
	}
	super.inventoryTick(stack, world, entity, slot);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
	return !oldStack.is(newStack.getItem());
    }

    public static void performScan(Level world, ItemStack stack, Entity entity) {

	ItemSeismicScanner seismic = (ItemSeismicScanner) stack.getItem();

	boolean isTimerUp = stack.getOrDefault(VoltaicDataComponentTypes.TIMER, 0) <= 0;
	boolean isPowered = seismic.getJoulesStored(stack) >= JOULES_PER_SCAN;

	if (!isTimerUp || !isPowered)
	    return;

	Block pattern = stack.getOrDefault(VoltaicDataComponentTypes.BLOCK, Blocks.AIR);
	double patternIntegrity = stack.getOrDefault(VoltaicDataComponentTypes.PATTERN_INTEGRITY, 0.0);

	Block toScanFor = Blocks.AIR;

	if (pattern == Blocks.AIR || patternIntegrity < PATTERN_PER_SCAN) {
	    // MC 1.21.9+: item capabilities resolve through ItemAccess, which rejects empty
	    // stacks
	    ResourceHandler<ItemResource> handler = stack.isEmpty() ? null
		    : ItemAccess.forStack(stack).getCapability(Capabilities.Item.ITEM);
	    if (handler != null && handler.size() > 0) {
		ItemResource oreResource = handler.getResource(0);
		if (!oreResource.isEmpty() && oreResource.getItem() instanceof BlockItem blockItem) {
		    toScanFor = blockItem.getBlock();
		}
	    }

	} else {

	    toScanFor = pattern;
	    patternIntegrity -= PATTERN_PER_SCAN;
	    if (patternIntegrity <= 0) {
		stack.remove(VoltaicDataComponentTypes.BLOCK);
		stack.remove(VoltaicDataComponentTypes.PATTERN_INTEGRITY);
	    } else {
		stack.set(VoltaicDataComponentTypes.PATTERN_INTEGRITY, patternIntegrity);
	    }

	}

	if (toScanFor == Blocks.AIR) {
	    stack.remove(VoltaicDataComponentTypes.BLOCK);
	    stack.remove(VoltaicDataComponentTypes.PATTERN_INTEGRITY);
	    return;
	}

	seismic.extractPower(stack, JOULES_PER_SCAN, false);

	stack.set(VoltaicDataComponentTypes.TIMER, COOLDOWN);

	world.playSound(null, entity.blockPosition(), ElectrodynamicsSounds.SOUND_SEISMICSCANNER.get(),
		SoundSource.PLAYERS, 1, 1);

	Location playerPos = new Location(entity.getOnPos());
	Location blockPos = new Location(WorldUtils.getClosestBlockToCenter(world, playerPos.toBlockPos(),
		RADUIS_BLOCKS * stack.getOrDefault(VoltaicDataComponentTypes.RANGE, 1), toScanFor));
	stack.set(VoltaicDataComponentTypes.LOCATION_1, playerPos);
	stack.set(VoltaicDataComponentTypes.LOCATION_2, blockPos);
	PacketDistributor.sendToPlayer((ServerPlayer) entity,
		new PacketAddClientRenderInfo(entity.getUUID(), blockPos.toBlockPos()));

    }

    public static enum ScannerMode {
	PASSIVE,
	ACTIVE;
    }

}
