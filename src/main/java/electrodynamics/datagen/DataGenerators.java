package electrodynamics.datagen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import voltaic.api.network.cable.type.IWire;
import voltaic.datagen.utils.client.BaseLangKeyProvider;
import voltaic.datagen.utils.server.DataGenComponents;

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
     * MC 1.21.4 split datagen into GatherDataEvent.Client / GatherDataEvent.Server
     * and replaced the Gradle "data" run with clientData / serverData. Split
     * generation is supported but discouraged (two runs, two output folders), so
     * Electrodynamics - like Voltaic - generates BOTH client assets and server data
     * from one clientData run via GatherDataEvent.Client.
     *
     * Consequences of the split applied here: - event.includeClient() /
     * event.includeServer() were removed; the run type alone decides what runs, so
     * the two if-blocks collapsed into one. - event.getExistingFileHelper() was
     * removed together with net.neoforged.neoforge.common.data.ExistingFileHelper;
     * no helper is threaded in. - addProvider no longer takes a leading boolean
     * "enabled" flag. - the listener is registered on the client dist only, since
     * it hangs off GatherDataEvent.Client.
     */
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
	DataGenerator generator = event.getGenerator();

	PackOutput output = generator.getPackOutput();

	// MC 26.1: bind default data components before any provider runs, so the
	// new ItemStack(...) constructions in the recipe providers do not hit
	// "Components not bound yet" (Holder.Reference#components() is null until
	// bound; pure datagen never loads server resources).
	CompletableFuture<HolderLookup.Provider> lookupProvider = DataGenComponents.bindDefaultComponents(
		event.getLookupProvider());

	// --- server data (now generated from the same clientData run) ---

	event.addProvider(new LootTableProvider(output, Collections.emptySet(),
		List.of(new LootTableProvider.SubProviderEntry(ElectrodynamicsLootTablesProvider::new,
			LootContextParamSets.BLOCK)),
		lookupProvider));

	event.addProvider(new CombustionChamberFuelSourceProvider(output));
	event.addProvider(new CoalGeneratorFuelSourceProvider(output));
	event.addProvider(new ThermoelectricGenHeatSourceProvider(output));
	event.addProvider(new GasCollectorChromoCardsProvider(output));
	event.addProvider(new ElectrodynamicsRadioactiveBlocksProvider(output));
	event.addProvider(new ElectrodynamicsRadioactiveItemsProvider(output));
	event.addProvider(new ElectrodynamicsRadiationShieldingProvider(output));

	DatapackBuiltinEntriesProvider datapacks = new DatapackBuiltinEntriesProvider(output, lookupProvider,
		new RegistrySetBuilder()
			//
			.add(Registries.DAMAGE_TYPE, ElectrodynamicsDamageTypes::registerTypes)
			//
			.add(Registries.CONFIGURED_FEATURE, ElectrodynamicsFeatures::registerConfigured)
			//
			.add(Registries.PLACED_FEATURE, ElectrodynamicsFeatures::registerPlaced)
			//
			.add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ElectrodynamicsFeatures::registerModifiers)
		//
		, Set.of(Electrodynamics.ID));

	event.addProvider(datapacks);
	ElectrodynamicsTagsProvider.addTagProviders(event, output, datapacks.getRegistryProvider());
	event.addProvider(new ElectrodynamicsRecipeProvider(output, lookupProvider));
	event.addProvider(new ElectrodynamicsAdvancementProvider(output, datapacks.getRegistryProvider()));
	event.addProvider(new ElectrodynamicsMultiblockProvider(output, datapacks.getRegistryProvider()));

	// --- client assets ---

	event.addProvider(new ElectrodynamicsBlockStateProvider(output));
	event.addProvider(new ElectrodynamicsBlockModelsProvider(output));
	event.addProvider(new ElectrodynamicsItemModelsProvider(output));
	event.addProvider(new ElectrodynamicsLangKeyProvider(output, BaseLangKeyProvider.Locale.EN_US));
	event.addProvider(new ElectrodynamicsSoundProvider(output));
    }

}
