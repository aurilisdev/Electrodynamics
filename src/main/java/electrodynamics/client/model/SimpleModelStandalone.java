package electrodynamics.client.model;

import javax.annotation.Nonnull;

import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.client.model.standalone.UnbakedStandaloneModel;

/**
 * Standalone-model unbaker for the plain {@link SimpleModelWrapper} geometry
 * that Electrodynamics draws on top of tile entities (battery-box shells,
 * mixer/crusher handles, quarry wheels, ...).
 *
 * <p>
 * MC 1.21.5 removed {@code StandaloneModelBaker}:
 * {@code ModelEvent.RegisterStandalone} now takes an
 * {@link UnbakedStandaloneModel} that declares its own dependencies and returns
 * whatever it bakes, mirroring how vanilla bakes block models. Each model file
 * here is an ordinary (parented) block model with no block-state variants, so
 * it is baked once with the identity rotation - exactly as Volt's
 * {@code CableModelLoader} bakes its un-rotated {@code none} sub model. The
 * {@link StandaloneModelKey} under which the result is registered and looked up
 * carries the same id, so identity matching between registration and lookup is
 * preserved.
 */
public record SimpleModelStandalone(ResourceLocation modelId) implements UnbakedStandaloneModel<SimpleModelWrapper> {

    @Override
    public SimpleModelWrapper bake(@Nonnull ModelBaker baker) {
	return SimpleModelWrapper.bake(baker, modelId, BlockModelRotation.X0_Y0);
    }

    @Override
    public void resolveDependencies(@Nonnull Resolver resolver) {
	resolver.markDependency(modelId);
    }
}