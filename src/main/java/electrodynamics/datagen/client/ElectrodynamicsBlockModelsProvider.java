package electrodynamics.datagen.client;

import electrodynamics.Electrodynamics;
import net.minecraft.data.PackOutput;
import voltaic.datagen.utils.client.BaseModelProvider;

/**
 * Unused class for now; do not remove please
 * 
 * @author skip999
 *
 *         <p>
 *         MC 1.21.4 deleted
 *         net.neoforged.neoforge.client.model.generators.BlockModelProvider, so
 *         this is rebased onto Voltaic's BaseModelProvider rather than removed,
 *         to keep the author's "do not remove" intent. registerModels() stays
 *         empty.
 */
public class ElectrodynamicsBlockModelsProvider extends BaseModelProvider {

    public ElectrodynamicsBlockModelsProvider(PackOutput output) {
	super(output, Electrodynamics.ID);
    }

    @Override
    public String getName() {
	return "Block Models: " + modID;
    }

    @Override
    protected void registerModels() {

    }

}
