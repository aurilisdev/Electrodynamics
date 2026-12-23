package electrodynamics.datagen.server.tags.types;

import java.util.concurrent.CompletableFuture;

import electrodynamics.datagen.server.tags.ValueTagAppender;
import electrodynamics.registers.ElectrodynamicsGases;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.TagKey;
import voltaic.api.gas.Gas;
import voltaic.common.tags.VoltaicTags;
import voltaic.registers.VoltaicGases;

public class ElectrodynamicsGasTagsProvider extends TagsProvider<Gas> {

    // MC 26.4: TagsProvider lost its modId parameter; the factory-bound PackOutput
    // carries ownership.
    public ElectrodynamicsGasTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
	super(output, VoltaicGases.GAS_REGISTRY_KEY, lookupProvider);
    }

    @Override
    protected ValueTagAppender<Gas> tag(TagKey<Gas> tag) {
	return new ValueTagAppender<>(super.tag(tag), gas -> VoltaicGases.GAS_REGISTRY.getResourceKey(gas)
		.orElseThrow(() -> new IllegalStateException("Gas is not registered: " + gas)));
    }

    @Override
    protected void addTags(Provider pProvider) {
	tag(VoltaicTags.Gases.HYDROGEN).add(ElectrodynamicsGases.HYDROGEN.value());
	tag(VoltaicTags.Gases.OXYGEN).add(ElectrodynamicsGases.OXYGEN.value());
	tag(VoltaicTags.Gases.STEAM).add(ElectrodynamicsGases.STEAM.value());
	tag(VoltaicTags.Gases.NITROGEN).add(ElectrodynamicsGases.NITROGEN.value());
	tag(VoltaicTags.Gases.ARGON).add(ElectrodynamicsGases.ARGON.value());
	tag(VoltaicTags.Gases.CARBON_DIOXIDE).add(ElectrodynamicsGases.CARBON_DIOXIDE.value());
	tag(VoltaicTags.Gases.SULFUR_DIOXIDE).add(ElectrodynamicsGases.SULFUR_DIOXIDE.value());
	tag(VoltaicTags.Gases.AMMONIA).add(ElectrodynamicsGases.AMMONIA.value());

	tag(VoltaicTags.Gases.IS_CORROSIVE).add(ElectrodynamicsGases.SULFUR_DIOXIDE.value());
    }

}
