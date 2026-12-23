package electrodynamics.registers;

import com.mojang.serialization.MapCodec;

import electrodynamics.Electrodynamics;
import electrodynamics.common.world.ruletests.RuleTestOre;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ElectrodynamicsRuleTestTypes {

    public static final DeferredRegister<MapCodec<? extends RuleTest>> RULE_TEST_TYPES = DeferredRegister
	    .create(Registries.RULE_TEST_TYPE, Electrodynamics.ID);

    // MC 26.4: RuleTestType is gone; Registries.RULE_TEST_TYPE now holds bare
    // MapCodecs.
    public static final DeferredHolder<MapCodec<? extends RuleTest>, MapCodec<RuleTestOre>> TEST_CONFIG_ORESPAWN = RULE_TEST_TYPES
	    .register("configorespawn", () -> RuleTestOre.CODEC);

}