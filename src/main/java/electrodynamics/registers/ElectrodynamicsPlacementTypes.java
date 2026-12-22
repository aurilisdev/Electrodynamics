// electrodynamics/registers/ElectrodynamicsPlacementTypes.java
package electrodynamics.registers;

import com.mojang.serialization.MapCodec;

import electrodynamics.Electrodynamics;
import electrodynamics.common.world.placement.ConfigScaledCount;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// MC 26.3: PLACEMENT_MODIFIER_TYPE now holds MapCodec entries directly (see vanilla's
// PlacementModifierTypes.bootstrap), not PlacementModifierType wrappers.
public class ElectrodynamicsPlacementTypes {
    public static final DeferredRegister<MapCodec<? extends PlacementModifier>> PLACEMENT_TYPES = DeferredRegister
	    .create(Registries.PLACEMENT_MODIFIER_TYPE, Electrodynamics.ID);

    public static final DeferredHolder<MapCodec<? extends PlacementModifier>, MapCodec<ConfigScaledCount>> CONFIG_SCALED_COUNT = PLACEMENT_TYPES
	    .register("config_scaled_count", () -> ConfigScaledCount.CODEC);

}
