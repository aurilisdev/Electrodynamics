package electrodynamics.datagen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import electrodynamics.Electrodynamics;
import electrodynamics.common.block.subtype.SubtypeWire;
import electrodynamics.datagen.client.ElectrodynamicsBlockModelsProvider;
import electrodynamics.datagen.client.ElectrodynamicsBlockStateProvider;
import electrodynamics.datagen.client.ElectrodynamicsItemModelsProvider;
import electrodynamics.datagen.client.ElectrodynamicsLangKeyProvider;
import electrodynamics.datagen.client.ElectrodynamicsSoundProvider;
import electrodynamics.datagen.server.CoalGeneratorFuelSourceProvider;
import electrodynamics.datagen.server.CombustionChamberFuelSourceProvider;
import electrodynamics.datagen.server.ElectrodynamicsAdvancementProvider;
import electrodynamics.datagen.server.ElectrodynamicsLootTablesProvider;
import electrodynamics.datagen.server.ElectrodynamicsMultiblockProvider;
import electrodynamics.datagen.server.GasCollectorChromoCardsProvider;
import electrodynamics.datagen.server.ThermoelectricGenHeatSourceProvider;
import electrodynamics.datagen.server.radiation.ElectrodynamicsRadiationShieldingProvider;
import electrodynamics.datagen.server.radiation.ElectrodynamicsRadioactiveBlocksProvider;
import electrodynamics.datagen.server.radiation.ElectrodynamicsRadioactiveItemsProvider;
import electrodynamics.datagen.server.recipe.ElectrodynamicsRecipeProvider;
import electrodynamics.datagen.server.tags.ElectrodynamicsTagsProvider;
import electrodynamics.registers.ElectrodynamicsDamageTypes;
import electrodynamics.registers.ElectrodynamicsFeatures;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import voltaic.api.network.cable.type.IWire;
import voltaic.datagen.utils.client.BaseLangKeyProvider;

@EventBusSubscriber(modid = Electrodynamics.ID, value = Dist.CLIENT)
public class DataGenerators {

    public static final HashMap<IWire.IWireClass, HashSet<SubtypeWire>> WIRES = new HashMap<>();

    static {
	for (SubtypeWire wire : SubtypeWire.values()) {
	    HashSet<SubtypeWire> wireSet = WIRES.getOrDefault(wire.getWireClass(), new HashSet<>());
	    wireSet.add(wire);
	    WIRES.put(wire.getWireClass(), wireSet);
	}
    }

    public static Optional<SubtypeWire> getWire(IWire.IWireMaterial conductor,
	    SubtypeWire.InsulationMaterial insulation, SubtypeWire.WireClass wireClass, SubtypeWire.WireColor color) {
	var wires = WIRES.get(wireClass);
	if (wires == null)
	    return Optional.empty();
	return wires.stream().filter(wire -> wire.getWireMaterial() == conductor && wire.getInsulation() == insulation
		&& wire.getWireClass() == wireClass && wire.getWireColor() == color).findFirst();
    }

    public static SubtypeWire[] getWires(IWire.IWireMaterial[] conductors, SubtypeWire.InsulationMaterial insulation,
	    SubtypeWire.WireClass wireClass, SubtypeWire.WireColor... colors) {
	List<SubtypeWire> wires = new ArrayList<>();
	for (IWire.IWireMaterial conductor : conductors) {
	    for (SubtypeWire.WireColor color : colors)
		getWire(conductor, insulation, wireClass, color).ifPresent(wires::add);
	}
	return wires.toArray(SubtypeWire[]::new);
    }

    /**
     * MC 26.3 port (mirrors voltaic.datagen.DataGenerators): registry entries that
     * used to go through a local DatapackBuiltinEntriesProvider +
     * RegistrySetBuilder are now contributed to the shared datagen pipeline via
     * GatherDataRegistryEntriesEvent on the mod bus. The gatherer routes each
     * registry to the right layer automatically. Only the mods passed with '--mod'
     * at runtime get their entries generated.
     *
     * Recipes hang off the recipe(...) hook (RecipeProvider is no longer a
     * DataProvider) and block loot tables off the lootTable(...) hook with the
     * BLOCK param set.
     */
    @SubscribeEvent
    public static void gatherDataRegistryEntries(GatherDataRegistryEntriesEvent event) {

	event.add(Registries.DAMAGE_TYPE, ElectrodynamicsDamageTypes::registerTypes)
		//
		.add(Registries.FEATURE, ElectrodynamicsFeatures::registerFeatures)
		//
		.add(Registries.PLACED_FEATURE, ElectrodynamicsFeatures::registerPlaced)
		//
		.add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ElectrodynamicsFeatures::registerModifiers)
		//
		.lootTable(new LootTableProvider.SubProviderEntry(ElectrodynamicsLootTablesProvider::new,
			LootContextParamSets.BLOCK))
		//
		.recipe(ElectrodynamicsRecipeProvider::new);
    }

    /**
     * MC 26.3: event.getLookupProvider() is gone; the reloadable lookup chain
     * resolves the world registries too, so this one future covers the tag,
     * advancement and multiblock providers. DataGenComponents.bindDefaultComponents
     * is no longer needed - like Voltaic's port, the gatherer pipeline binds item
     * defaults itself; if "Components not bound yet" ever resurfaces during
     * runData, re-wrap this future instead of the old getLookupProvider() one.
     */
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
	// MC 26.4: providers are registered through factory lambdas; each factory
	// receives
	// the mod-bound PackOutput, so no output is held here any more. The reloadable
	// lookup
	// chain resolves the world registries too, so this one future covers the tag,
	// advancement and multiblock providers.
	CompletableFuture<HolderLookup.Provider> lookupProvider = event.registries();

	// --- server data (generated from the same clientData run) ---

	event.addProvider(output -> new CombustionChamberFuelSourceProvider(output));
	event.addProvider(output -> new CoalGeneratorFuelSourceProvider(output));
	event.addProvider(output -> new ThermoelectricGenHeatSourceProvider(output));
	event.addProvider(output -> new GasCollectorChromoCardsProvider(output));
	event.addProvider(output -> new ElectrodynamicsRadioactiveBlocksProvider(output));
	event.addProvider(output -> new ElectrodynamicsRadioactiveItemsProvider(output));
	event.addProvider(output -> new ElectrodynamicsRadiationShieldingProvider(output));

	ElectrodynamicsTagsProvider.addTagProviders(event, lookupProvider);
	event.addProvider(output -> new ElectrodynamicsAdvancementProvider(output, lookupProvider));
	event.addProvider(output -> new ElectrodynamicsMultiblockProvider(output, lookupProvider));

	// --- client assets ---

	event.addProvider(output -> new ElectrodynamicsBlockStateProvider(output));
	event.addProvider(output -> new ElectrodynamicsBlockModelsProvider(output));
	event.addProvider(output -> new ElectrodynamicsItemModelsProvider(output));
	event.addProvider(output -> new ElectrodynamicsLangKeyProvider(output, BaseLangKeyProvider.Locale.EN_US));
	event.addProvider(output -> new ElectrodynamicsSoundProvider(output));
    }

}