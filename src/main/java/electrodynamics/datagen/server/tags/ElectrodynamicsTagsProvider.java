package electrodynamics.datagen.server.tags;

import java.util.concurrent.CompletableFuture;

import electrodynamics.datagen.server.tags.types.ElectrodynamicsBlockTagsProvider;
import electrodynamics.datagen.server.tags.types.ElectrodynamicsDamageTagsProvider;
import electrodynamics.datagen.server.tags.types.ElectrodynamicsFluidTagsProvider;
import electrodynamics.datagen.server.tags.types.ElectrodynamicsGasTagsProvider;
import electrodynamics.datagen.server.tags.types.ElectrodynamicsItemTagsProvider;
import net.minecraft.core.HolderLookup;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class ElectrodynamicsTagsProvider {

    // MC 26.4: addProvider takes a Factory lambda that receives the mod-bound
    // PackOutput,
    // so no shared output is held here and the ExistingFileHelper era stays gone.
    public static void addTagProviders(GatherDataEvent.Client event,
	    CompletableFuture<HolderLookup.Provider> lookupProvider) {
	event.addProvider(tagOutput -> new ElectrodynamicsBlockTagsProvider(tagOutput, lookupProvider));
	event.addProvider(tagOutput -> new ElectrodynamicsItemTagsProvider(tagOutput, lookupProvider));
	event.addProvider(tagOutput -> new ElectrodynamicsFluidTagsProvider(tagOutput, lookupProvider));
	event.addProvider(tagOutput -> new ElectrodynamicsGasTagsProvider(tagOutput, lookupProvider));
	event.addProvider(tagOutput -> new ElectrodynamicsDamageTagsProvider(tagOutput, lookupProvider));
    }

}