package electrodynamics.common.item.gear.tools;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.fluid.FluidStackComponent;
import voltaic.api.fluid.RestrictedFluidHandlerItemStack;
import voltaic.api.inventory.InventoryTickConsumer;
import voltaic.common.item.ItemVoltaic;
import voltaic.prefab.utilities.VoltaicTextUtils;
import voltaic.registers.VoltaicDataComponentTypes;

public class ItemCanister extends ItemVoltaic {

    public static final int MAX_FLUID_CAPACITY = 5000;

    public static final List<InventoryTickConsumer> INVENTORY_TICK_CONSUMERS = new ArrayList<>();

    public ItemCanister(Item.Properties properties, Holder<CreativeModeTab> creativeTab) {
	super(properties, creativeTab);
    }

    @Override
    public void addCreativeModeItems(CreativeModeTab group, List<ItemStack> items) {

	items.add(new ItemStack(this));

	if (Capabilities.Fluid.ITEM == null)
	    return;

	BuiltInRegistries.FLUID.stream().forEach(fluid -> {
	    if (fluid.isSame(Fluids.EMPTY))
		return;
	    ItemStack temp = new ItemStack(this);

	    // MC 1.21.9+: ItemAccess.forStack(...).getCapability(...) hands the handler a copy of the stack
	    // (ItemResource.toStack()), so setFluid never mutated `temp`; every fluid variant collapsed to an
	    // identical empty canister and tripped NeoForge 21.11's duplicate creative-tab check. Set the
	    // fluid component directly, exactly as RestrictedFluidHandlerItemStack.setFluid does.
	    temp.set(VoltaicDataComponentTypes.FLUID_STACK,
		    new FluidStackComponent(new FluidStack(fluid, MAX_FLUID_CAPACITY)));

	    items.add(temp);
	});

    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, @Nullable EquipmentSlot slot) {
	super.inventoryTick(stack, world, entity, slot);
	INVENTORY_TICK_CONSUMERS.forEach(consumer -> consumer.apply(stack, world, entity, slot));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
	    Consumer<Component> tooltip, TooltipFlag flagIn) {
	if (Capabilities.Fluid.ITEM == null) {

	    super.appendHoverText(stack, context, display, tooltip, flagIn);

	    return;
	}
	// ItemAccess.forStack throws on empty stacks; the old stack.getCapability tolerated them
	ResourceHandler<FluidResource> handler = stack.isEmpty() ? null
		: ItemAccess.forStack(stack).getCapability(Capabilities.Fluid.ITEM);

	if (handler == null) {
	    super.appendHoverText(stack, context, display, tooltip, flagIn);

	    return;
	}

	RestrictedFluidHandlerItemStack restricted = (RestrictedFluidHandlerItemStack) handler;

	if (!restricted.getFluid().isEmpty()) {
	    tooltip.accept(restricted.getFluid().getFluidType().getDescription().copy().withStyle(ChatFormatting.GRAY));
	}
	tooltip.accept(
		VoltaicTextUtils
			.ratio(ChatFormatter.formatFluidMilibuckets((int) restricted.getAmountAsLong(0)),
				ChatFormatter.formatFluidMilibuckets(MAX_FLUID_CAPACITY))
			.withStyle(ChatFormatting.DARK_GRAY));

	super.appendHoverText(stack, context, display, tooltip, flagIn);
    }

    @Override
    public int getBarWidth(ItemStack stack) {

	ResourceHandler<FluidResource> handler = stack.isEmpty() ? null
		: ItemAccess.forStack(stack).getCapability(Capabilities.Fluid.ITEM);

	if (handler == null)
	    return 13;

	// The canister is a single-slot tank; capacity does not depend on the stored resource
	long capacity = handler.getCapacityAsLong(0, FluidResource.EMPTY);

	return (int) (13.0 * handler.getAmountAsLong(0) / capacity);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {

	ResourceHandler<FluidResource> handler = stack.isEmpty() ? null
		: ItemAccess.forStack(stack).getCapability(Capabilities.Fluid.ITEM);

	if (handler == null)
	    return false;

	return !handler.getResource(0).isEmpty();

    }

    @Override
    public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
	useCanister(worldIn, playerIn, handIn);
	return InteractionResult.PASS;
    }

    public void useCanister(Level world, Player player, InteractionHand hand) {

	ItemStack stack = player.getItemInHand(hand);

	HitResult trace = getPlayerPOVHitResult(world, player, net.minecraft.world.level.ClipContext.Fluid.ANY);

	if (world.isClientSide() || trace.getType() == Type.MISS || trace.getType() == Type.ENTITY)
	    return;

	BlockHitResult blockTrace = (BlockHitResult) trace;

	BlockPos pos = blockTrace.getBlockPos();

	BlockState state = world.getBlockState(pos);

	if (!state.getFluidState().isSource() || state.getFluidState().isEmpty())
	    return;

	ResourceHandler<FluidResource> handler = ItemAccess.forStack(stack).getCapability(Capabilities.Fluid.ITEM);

	if (handler == null)
	    return;

	// MC 1.21.9+: simulate-then-execute collapses into one root transaction that is only
	// committed when the full source amount was accepted; an uncommitted close rolls back.
	int accepted;
	try (Transaction transaction = Transaction.openRoot()) {
	    accepted = handler.insert(FluidResource.of(state.getFluidState().getType()), 1000, transaction);
	    if (accepted >= 1000)
		transaction.commit();
	}

	if (accepted < 1000)
	    return;

	world.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());

	world.playSound(null, player.blockPosition(), SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 1, 1);
    }

}
