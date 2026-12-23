package electrodynamics.prefab.utilities;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import electrodynamics.common.reloadlistener.CoalGeneratorFuelRegister;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;

/**
 * MC 26.3 removed {@code FuelValues} and {@code ItemStack#getBurnTime}. Burn
 * times now come from the item's {@link DataComponents#COOKING_FUEL} component,
 * resolved through the CONTEXT_INT_PROVIDER loot registry with a loot context -
 * the same path the vanilla furnace uses in
 * AbstractFurnaceBlockEntity#getBurnDuration.
 */
public final class ElectroFuels {

    private ElectroFuels() {
    }

    /**
     * Resolves the burn time of {@code stack} with normal-furnace semantics. The
     * block state matters because vanilla providers dispatch on the fast-cooking
     * condition (smoker/blast furnace); anything else yields the standard value.
     */
    public static int getBurnTicks(ServerLevel level, BlockPos pos, BlockState state, ItemStack stack) {
	return ResolvableInt.getFromItem(stack, DataComponents.COOKING_FUEL, CookingFuel::burnTime,
		furnaceLikeContext(level, pos, state), 0);
    }

    /**
     * Resolves burn times for every item in {@code items}; used when syncing the
     * coal generator fuel list to clients so the guidebook and JEI can display it.
     * Clients cannot build a real loot context (LootParams requires a ServerLevel),
     * so display values travel with the existing fuel-list sync packet instead.
     */
    public static Map<Item, Integer> resolveBurnTimes(ServerLevel level, Iterable<Item> items) {
	BlockState neutral = Blocks.STONE.defaultBlockState();
	Map<Item, Integer> result = new HashMap<>();
	for (Item item : items) {
	    result.put(item, getBurnTicks(level, BlockPos.ZERO, neutral, new ItemStack(item)));
	}
	return result;
    }

    /**
     * Display lookup for client code: prefers the server-synced value and falls
     * back to an inline constant when the sync has not arrived yet. Reference-based
     * providers cannot be resolved without a server context, so those read 0 until
     * synced.
     */
    public static int getDisplayBurnTicks(Item item) {
	Map<Item, Integer> synced = CoalGeneratorFuelRegister.INSTANCE.getClientBurnTicks();
	Integer ticks = synced.get(item);
	if (ticks != null) {
	    return ticks;
	}
	CookingFuel fuel = new ItemStack(item).get(DataComponents.COOKING_FUEL);
	return fuel != null && fuel.burnTime() instanceof ResolvableInt.Constant constant ? constant.value() : 0;
    }

    private static LootContext furnaceLikeContext(ServerLevel level, BlockPos pos, BlockState state) {
	return new LootContext.Builder(
		new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
			.withParameter(LootContextParams.BLOCK_STATE, state)
			.create(LootContextParamSets.COMMAND_COMPUTE_POSITION))
		.create(Optional.empty());
    }
}