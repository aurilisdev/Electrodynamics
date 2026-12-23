package electrodynamics.compatibility.jei.recipecategories.utils.psuedorecipes;

import java.util.Arrays;
import java.util.HashSet;

import electrodynamics.common.reloadlistener.GasCollectorChromoCardsRegister;
import electrodynamics.compatibility.jei.recipecategories.utils.psuedorecipes.types.PsuedoFluid2GasRecipe;
import electrodynamics.compatibility.jei.recipecategories.utils.psuedorecipes.types.PsuedoGas2FluidRecipe;
import electrodynamics.compatibility.jei.recipecategories.utils.psuedorecipes.types.PsuedoGasCollectorRecipe;
import electrodynamics.registers.ElectrodynamicsItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import voltaic.api.gas.Gas;
import voltaic.api.gas.GasAction;
import voltaic.api.gas.GasStack;
import voltaic.api.gas.IGasHandlerItem;
import voltaic.registers.VoltaicCapabilities;
import voltaic.registers.VoltaicGases;

public class ElectrodynamicsPsuedoRecipes {

    public static final HashSet<PsuedoFluid2GasRecipe> EVAPORATION_RECIPES = new HashSet<>();
    public static final HashSet<PsuedoGas2FluidRecipe> CONDENSATION_RECIPES = new HashSet<>();

    public static final HashSet<PsuedoGasCollectorRecipe> GAS_COLLECTOR_RECIPES = new HashSet<>();

    public static void initRecipes() {

	EVAPORATION_RECIPES.clear();
	CONDENSATION_RECIPES.clear();

	for (Gas gas : VoltaicGases.GAS_REGISTRY.stream().toList()) {

	    if (gas.isEmpty() || gas.getCondensedFluid() == Fluids.EMPTY) {
		continue;
	    }

	    ItemStack inputCylinder = new ItemStack(ElectrodynamicsItems.ITEM_PORTABLECYLINDER.get());

	    IGasHandlerItem inputHandler = inputCylinder.getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM);
	    if (inputHandler == null)
		return;

	    inputHandler.fill(new GasStack(gas, 1000, gas.getCondensationTemp() + 1, Gas.PRESSURE_AT_SEA_LEVEL),
		    GasAction.EXECUTE);

	    ItemStack outputBucket = new ItemStack(
		    BuiltInRegistries.ITEM.getOrThrow(gas.getCondensedFluid().getBucket()).value());

	    // MC 1.21.9+: item fluid handlers resolve through ItemAccess; the committed
	    // transaction mutates outputBucket in place, so there is no getContainer() to
	    // reassign.
	    ResourceHandler<FluidResource> outputHandler = ItemAccess.forStack(outputBucket)
		    .getCapability(Capabilities.Fluid.ITEM);
	    if (outputHandler == null)
		continue;

	    try (Transaction transaction = Transaction.openRoot()) {
		outputHandler.insert(FluidResource.of(gas.getCondensedFluid()), 1000, transaction);
		transaction.commit();
	    }

	    CONDENSATION_RECIPES
		    .add(new PsuedoGas2FluidRecipe(Arrays.asList(new GasStack(gas, 1000, gas.getCondensationTemp(), 1)),
			    new FluidStack(gas.getCondensedFluid(), 1000), inputCylinder, outputBucket));

	}

	VoltaicGases.MAPPED_GASSES.forEach((fluid, gas) -> {

	    if (fluid.value() == Fluids.EMPTY)
		return;

	    ItemStack inputBucket = new ItemStack(BuiltInRegistries.ITEM.getOrThrow(fluid.value().getBucket()).value());

	    ResourceHandler<FluidResource> inputHandler = ItemAccess.forStack(inputBucket)
		    .getCapability(Capabilities.Fluid.ITEM);

	    if (inputHandler != null) {

		try (Transaction transaction = Transaction.openRoot()) {
		    inputHandler.insert(FluidResource.of(fluid), 1000, transaction);
		    transaction.commit();
		}

	    }

	    ItemStack outputCylinder = new ItemStack(ElectrodynamicsItems.ITEM_PORTABLECYLINDER.get());

	    IGasHandlerItem outputHandler = outputCylinder
		    .getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM);
	    if (outputHandler != null) {
		outputHandler.fill(new GasStack(gas, 1000, gas.getCondensationTemp() + 1, Gas.PRESSURE_AT_SEA_LEVEL),
			GasAction.EXECUTE);
		outputCylinder = outputHandler.getContainer();
	    }

	    EVAPORATION_RECIPES.add(new PsuedoFluid2GasRecipe(Arrays.asList(new FluidStack(fluid, 1000)),
		    new GasStack(gas, 1000, gas.getCondensationTemp(), 1), inputBucket, outputCylinder));

	});

	GasCollectorChromoCardsRegister.INSTANCE.getEntries().forEach((item, result) -> {
	    GAS_COLLECTOR_RECIPES.add(new PsuedoGasCollectorRecipe(new ItemStack(item), result));
	});

    }

}
