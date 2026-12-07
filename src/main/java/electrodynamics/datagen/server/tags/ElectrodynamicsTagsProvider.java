package electrodynamics.datagen.server.tags;

import java.util.concurrent.CompletableFuture;

import electrodynamics.datagen.server.tags.types.ElectrodynamicsBlockTagsProvider;
import electrodynamics.datagen.server.tags.types.ElectrodynamicsDamageTagsProvider;
import electrodynamics.datagen.server.tags.types.ElectrodynamicsFluidTagsProvider;
import electrodynamics.datagen.server.tags.types.ElectrodynamicsGasTagsProvider;
import electrodynamics.datagen.server.tags.types.ElectrodynamicsItemTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class ElectrodynamicsTagsProvider {

    // 1.21.4: must go through the event's addProvider(T). DataGenerator.addProvider
    // still
    // requires the leading boolean and is not what GatherDataEvent exposes. The
    // ExistingFileHelper parameter is gone along with the helper itself.
    public static void addTagProviders(GatherDataEvent.Client event, PackOutput output,
	    CompletableFuture<HolderLookup.Provider> lookupProvider) {
	ElectrodynamicsBlockTagsProvider blockProvider = new ElectrodynamicsBlockTagsProvider(output, lookupProvider);
	event.addProvider(blockProvider);
	event.addProvider(new ElectrodynamicsItemTagsProvider(output, lookupProvider, blockProvider));
	event.addProvider(new ElectrodynamicsFluidTagsProvider(output, lookupProvider));
	event.addProvider(new ElectrodynamicsGasTagsProvider(output, lookupProvider));
	event.addProvider(new ElectrodynamicsDamageTagsProvider(output, lookupProvider));
    }

}
