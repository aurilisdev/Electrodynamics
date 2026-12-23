package electrodynamics.registers;

import java.util.List;

import electrodynamics.Electrodynamics;
import electrodynamics.common.block.subtype.SubtypeOre;
import electrodynamics.common.block.subtype.SubtypeOreDeepslate;
import electrodynamics.common.world.placement.ConfigScaledCount;
import electrodynamics.common.world.ruletests.RuleTestOre;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.HolderSet.Named;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers.AddFeaturesBiomeModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * MC 26.3 port: vanilla merged configured features and their configuration into
 * the FEATURE registry - a Feature is now a self-describing registry entry
 * (OreFeature is built from List<BlockReplacement>, see
 * BlockReplacement.replace) and PlacedFeature references a Holder<Feature>
 * directly. The CONFIGURED_FEATURE layer is gone; ore generation keeps the same
 * IDs, dual normal/deepslate targets via RuleTestOre, vein parameters,
 * placement heights, frequencies and biome selectors. The on-disk path changes
 * from worldgen/configured_feature/... to worldgen/feature/... - regenerate
 * datagen and do not ship both folders.
 */
public class ElectrodynamicsFeatures {

    /* FEATURES (was: CONFIGURED FEATURES) */

    public static final ResourceKey<Feature> ORE_ALUMINUM_FEATURE = feature("ore_aluminum");
    public static final ResourceKey<Feature> ORE_CHROMIUM_FEATURE = feature("ore_chromium");
    public static final ResourceKey<Feature> ORE_FLUORITE_FEATURE = feature("ore_fluorite");
    public static final ResourceKey<Feature> ORE_LEAD_FEATURE = feature("ore_lead");
    public static final ResourceKey<Feature> ORE_LITHIUM_FEATURE = feature("ore_lithium");
    public static final ResourceKey<Feature> ORE_MOLYBDENUM_FEATURE = feature("ore_molybdenum");
    public static final ResourceKey<Feature> ORE_MONAZITE_FEATURE = feature("ore_monazite");
    public static final ResourceKey<Feature> ORE_NITER_FEATURE = feature("ore_niter");
    public static final ResourceKey<Feature> ORE_SALT_FEATURE = feature("ore_salt");
    public static final ResourceKey<Feature> ORE_SILVER_FEATURE = feature("ore_silver");
    public static final ResourceKey<Feature> ORE_SULFUR_FEATURE = feature("ore_sulfur");
    public static final ResourceKey<Feature> ORE_SYLVITE_FEATURE = feature("ore_sylvite");
    public static final ResourceKey<Feature> ORE_TIN_FEATURE = feature("ore_tin");
    public static final ResourceKey<Feature> ORE_TITANIUM_FEATURE = feature("ore_titanium");
    public static final ResourceKey<Feature> ORE_THORIUM_FEATURE = feature("ore_thorium");
    public static final ResourceKey<Feature> ORE_URANIUM_FEATURE = feature("ore_uranium");
    public static final ResourceKey<Feature> ORE_VANADIUM_FEATURE = feature("ore_vanadium");

    public static void registerFeatures(BootstrapContext<Feature> context) {

	registerOre(context, ORE_ALUMINUM_FEATURE, SubtypeOre.aluminum, SubtypeOreDeepslate.aluminum);
	registerOre(context, ORE_CHROMIUM_FEATURE, SubtypeOre.chromium, SubtypeOreDeepslate.chromium);
	registerOre(context, ORE_FLUORITE_FEATURE, SubtypeOre.fluorite, SubtypeOreDeepslate.fluorite);
	registerOre(context, ORE_LEAD_FEATURE, SubtypeOre.lead, SubtypeOreDeepslate.lead);
	registerOre(context, ORE_LITHIUM_FEATURE, SubtypeOre.lithium, SubtypeOreDeepslate.lithium);
	registerOre(context, ORE_MOLYBDENUM_FEATURE, SubtypeOre.molybdenum, SubtypeOreDeepslate.molybdenum);
	registerOre(context, ORE_MONAZITE_FEATURE, SubtypeOre.monazite, SubtypeOreDeepslate.monazite);
	registerOre(context, ORE_NITER_FEATURE, SubtypeOre.niter, SubtypeOreDeepslate.niter);
	registerOre(context, ORE_SALT_FEATURE, SubtypeOre.salt, SubtypeOreDeepslate.salt);
	registerOre(context, ORE_SILVER_FEATURE, SubtypeOre.silver, SubtypeOreDeepslate.silver);
	registerOre(context, ORE_SULFUR_FEATURE, SubtypeOre.sulfur, SubtypeOreDeepslate.sulfur);
	registerOre(context, ORE_SYLVITE_FEATURE, SubtypeOre.sylvite, SubtypeOreDeepslate.sylvite);
	registerOre(context, ORE_TIN_FEATURE, SubtypeOre.tin, SubtypeOreDeepslate.tin);
	registerOre(context, ORE_TITANIUM_FEATURE, SubtypeOre.titanium, SubtypeOreDeepslate.titanium);
	registerOre(context, ORE_THORIUM_FEATURE, SubtypeOre.thorium, SubtypeOreDeepslate.thorium);
	registerOre(context, ORE_URANIUM_FEATURE, SubtypeOre.uranium, SubtypeOreDeepslate.uranium);
	registerOre(context, ORE_VANADIUM_FEATURE, SubtypeOre.vanadium, SubtypeOreDeepslate.vanadium);

    }

    private static ResourceKey<Feature> feature(String name) {
	return ResourceKey.create(Registries.FEATURE, Electrodynamics.rl(name));
    }

    private static void registerOre(BootstrapContext<Feature> context, ResourceKey<Feature> key, SubtypeOre ore,
	    SubtypeOreDeepslate deepOre) {
	context.register(key, new OreFeature(dualOre(ore, deepOre), ore.veinSize));
    }

    private static List<BlockReplacement> dualOre(SubtypeOre ore, SubtypeOreDeepslate deepOre) {
	return List.of(
		BlockReplacement.replace(new RuleTestOre(ore, null, BlockTags.STONE_ORE_REPLACEABLES),
			ElectrodynamicsBlocks.BLOCKS_ORE.getValue(ore).defaultBlockState()),
		BlockReplacement.replace(new RuleTestOre(null, deepOre, BlockTags.DEEPSLATE_ORE_REPLACEABLES),
			ElectrodynamicsBlocks.BLOCKS_DEEPSLATEORE.getValue(deepOre).defaultBlockState()));
    }

    /* PLACED FEATURES */

    public static final ResourceKey<PlacedFeature> ORE_ALUMINUM_PLACED = placed("ore_aluminum");
    public static final ResourceKey<PlacedFeature> ORE_CHROMIUM_PLACED = placed("ore_chromium");
    public static final ResourceKey<PlacedFeature> ORE_FLUORITE_PLACED = placed("ore_fluorite");
    public static final ResourceKey<PlacedFeature> ORE_LEAD_PLACED = placed("ore_lead");
    public static final ResourceKey<PlacedFeature> ORE_LITHIUM_PLACED = placed("ore_lithium");
    public static final ResourceKey<PlacedFeature> ORE_MOLYBDENUM_PLACED = placed("ore_molybdenum");
    public static final ResourceKey<PlacedFeature> ORE_MONAZITE_PLACED = placed("ore_monazite");
    public static final ResourceKey<PlacedFeature> ORE_NITER_PLACED = placed("ore_niter");
    public static final ResourceKey<PlacedFeature> ORE_SALT_PLACED = placed("ore_salt");
    public static final ResourceKey<PlacedFeature> ORE_SILVER_PLACED = placed("ore_silver");
    public static final ResourceKey<PlacedFeature> ORE_SULFUR_PLACED = placed("ore_sulfur");
    public static final ResourceKey<PlacedFeature> ORE_SYLVITE_PLACED = placed("ore_sylvite");
    public static final ResourceKey<PlacedFeature> ORE_TIN_PLACED = placed("ore_tin");
    public static final ResourceKey<PlacedFeature> ORE_TITANIUM_PLACED = placed("ore_titanium");
    public static final ResourceKey<PlacedFeature> ORE_THORIUM_PLACED = placed("ore_thorium");
    public static final ResourceKey<PlacedFeature> ORE_URANIUM_PLACED = placed("ore_uranium");
    public static final ResourceKey<PlacedFeature> ORE_VANADIUM_PLACED = placed("ore_vanadium");

    public static void registerPlaced(BootstrapContext<PlacedFeature> context) {

	HolderGetter<Feature> featureLookup = context.lookup(Registries.FEATURE);

	PlacementUtils.register(context, ORE_ALUMINUM_PLACED, featureLookup.getOrThrow(ORE_ALUMINUM_FEATURE),
		orePlacement(SubtypeOre.aluminum.veinsPerChunk, SubtypeOre.aluminum.minY, SubtypeOre.aluminum.maxY));
	PlacementUtils.register(context, ORE_CHROMIUM_PLACED, featureLookup.getOrThrow(ORE_CHROMIUM_FEATURE),
		orePlacement(SubtypeOre.chromium.veinsPerChunk, SubtypeOre.chromium.minY, SubtypeOre.chromium.maxY));
	PlacementUtils.register(context, ORE_FLUORITE_PLACED, featureLookup.getOrThrow(ORE_FLUORITE_FEATURE),
		orePlacement(SubtypeOre.fluorite.veinsPerChunk, SubtypeOre.fluorite.minY, SubtypeOre.fluorite.maxY));
	PlacementUtils.register(context, ORE_LEAD_PLACED, featureLookup.getOrThrow(ORE_LEAD_FEATURE),
		orePlacement(SubtypeOre.lead.veinsPerChunk, SubtypeOre.lead.minY, SubtypeOre.lead.maxY));
	PlacementUtils.register(context, ORE_LITHIUM_PLACED, featureLookup.getOrThrow(ORE_LITHIUM_FEATURE),
		orePlacement(SubtypeOre.lithium.veinsPerChunk, SubtypeOre.lithium.minY, SubtypeOre.lithium.maxY));
	PlacementUtils.register(context, ORE_MOLYBDENUM_PLACED, featureLookup.getOrThrow(ORE_MOLYBDENUM_FEATURE),
		orePlacement(SubtypeOre.molybdenum.veinsPerChunk, SubtypeOre.molybdenum.minY,
			SubtypeOre.molybdenum.maxY));
	PlacementUtils.register(context, ORE_MONAZITE_PLACED, featureLookup.getOrThrow(ORE_MONAZITE_FEATURE),
		orePlacement(SubtypeOre.monazite.veinsPerChunk, SubtypeOre.monazite.minY, SubtypeOre.monazite.maxY));
	PlacementUtils.register(context, ORE_NITER_PLACED, featureLookup.getOrThrow(ORE_NITER_FEATURE),
		orePlacement(SubtypeOre.niter.veinsPerChunk, SubtypeOre.niter.minY, SubtypeOre.niter.maxY));
	PlacementUtils.register(context, ORE_SALT_PLACED, featureLookup.getOrThrow(ORE_SALT_FEATURE),
		orePlacement(SubtypeOre.salt.veinsPerChunk, SubtypeOre.salt.minY, SubtypeOre.salt.maxY));
	PlacementUtils.register(context, ORE_SILVER_PLACED, featureLookup.getOrThrow(ORE_SILVER_FEATURE),
		orePlacement(SubtypeOre.silver.veinsPerChunk, SubtypeOre.silver.minY, SubtypeOre.silver.maxY));
	PlacementUtils.register(context, ORE_SULFUR_PLACED, featureLookup.getOrThrow(ORE_SULFUR_FEATURE),
		orePlacement(SubtypeOre.sulfur.veinsPerChunk, SubtypeOre.sulfur.minY, SubtypeOre.sulfur.maxY));
	PlacementUtils.register(context, ORE_SYLVITE_PLACED, featureLookup.getOrThrow(ORE_SYLVITE_FEATURE),
		orePlacement(SubtypeOre.sylvite.veinsPerChunk, SubtypeOre.sylvite.minY, SubtypeOre.sylvite.maxY));
	PlacementUtils.register(context, ORE_TIN_PLACED, featureLookup.getOrThrow(ORE_TIN_FEATURE),
		orePlacement(SubtypeOre.tin.veinsPerChunk, SubtypeOre.tin.minY, SubtypeOre.tin.maxY));
	PlacementUtils.register(context, ORE_TITANIUM_PLACED, featureLookup.getOrThrow(ORE_TITANIUM_FEATURE),
		orePlacement(SubtypeOre.titanium.veinsPerChunk, SubtypeOre.titanium.minY, SubtypeOre.titanium.maxY));
	PlacementUtils.register(context, ORE_THORIUM_PLACED, featureLookup.getOrThrow(ORE_THORIUM_FEATURE),
		orePlacement(SubtypeOre.thorium.veinsPerChunk, SubtypeOre.thorium.minY, SubtypeOre.thorium.maxY));
	PlacementUtils.register(context, ORE_URANIUM_PLACED, featureLookup.getOrThrow(ORE_URANIUM_FEATURE),
		orePlacement(SubtypeOre.uranium.veinsPerChunk, SubtypeOre.uranium.minY, SubtypeOre.uranium.maxY));
	PlacementUtils.register(context, ORE_VANADIUM_PLACED, featureLookup.getOrThrow(ORE_VANADIUM_FEATURE),
		orePlacement(SubtypeOre.vanadium.veinsPerChunk, SubtypeOre.vanadium.minY, SubtypeOre.vanadium.maxY));

    }

    private static ResourceKey<PlacedFeature> placed(String name) {
	return ResourceKey.create(Registries.PLACED_FEATURE, Electrodynamics.rl(name));
    }

    private static List<PlacementModifier> orePlacement(int count, int minY, int maxY) {
	return List.of(ConfigScaledCount.of(count), InSquarePlacement.spread(),
		HeightRangePlacement.uniform(VerticalAnchor.absolute(minY), VerticalAnchor.absolute(maxY)),
		BiomeFilter.biome());
    }

    /* BIOME MODIFIER */

    public static final ResourceKey<BiomeModifier> ORE_ALUMINUM_MODIFIER = modifier("ore_aluminum");
    public static final ResourceKey<BiomeModifier> ORE_CHROMIUM_MODIFIER = modifier("ore_chromium");
    public static final ResourceKey<BiomeModifier> ORE_FLUORITE_MODIFIER = modifier("ore_fluorite");
    public static final ResourceKey<BiomeModifier> ORE_LEAD_MODIFIER = modifier("ore_lead");
    public static final ResourceKey<BiomeModifier> ORE_LITHIUM_MODIFIER = modifier("ore_lithium");
    public static final ResourceKey<BiomeModifier> ORE_MOLYBDENUM_MODIFIER = modifier("ore_molybdenum");
    public static final ResourceKey<BiomeModifier> ORE_MONAZITE_MODIFIER = modifier("ore_monazite");
    public static final ResourceKey<BiomeModifier> ORE_NITER_MODIFIER = modifier("ore_niter");
    public static final ResourceKey<BiomeModifier> ORE_SALT_MODIFIER = modifier("ore_salt");
    public static final ResourceKey<BiomeModifier> ORE_SILVER_MODIFIER = modifier("ore_silver");
    public static final ResourceKey<BiomeModifier> ORE_SULFUR_MODIFIER = modifier("ore_sulfur");
    public static final ResourceKey<BiomeModifier> ORE_SYLVITE_MODIFIER = modifier("ore_sylvite");
    public static final ResourceKey<BiomeModifier> ORE_TIN_MODIFIER = modifier("ore_tin");
    public static final ResourceKey<BiomeModifier> ORE_TITANIUM_MODIFIER = modifier("ore_titanium");
    public static final ResourceKey<BiomeModifier> ORE_THORIUM_MODIFIER = modifier("ore_thorium");
    public static final ResourceKey<BiomeModifier> ORE_URANIUM_MODIFIER = modifier("ore_uranium");
    public static final ResourceKey<BiomeModifier> ORE_VANADIUM_MODIFIER = modifier("ore_vanadium");

    public static void registerModifiers(BootstrapContext<BiomeModifier> context) {

	HolderGetter<Biome> biomeLookup = context.lookup(Registries.BIOME);
	HolderGetter<PlacedFeature> placedLookup = context.lookup(Registries.PLACED_FEATURE);

	Named<Biome> overworld = biomeLookup.getOrThrow(BiomeTags.IS_OVERWORLD);

	context.register(ORE_ALUMINUM_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_ALUMINUM_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_CHROMIUM_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_CHROMIUM_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_FLUORITE_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_FLUORITE_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_LEAD_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_LEAD_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_LITHIUM_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_LITHIUM_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_MOLYBDENUM_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_MOLYBDENUM_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_MONAZITE_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_MONAZITE_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_NITER_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_NITER_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_SALT_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_SALT_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_SILVER_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_SILVER_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_SULFUR_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_SULFUR_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_SYLVITE_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_SYLVITE_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_TIN_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_TIN_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_TITANIUM_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_TITANIUM_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_THORIUM_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_THORIUM_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_URANIUM_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_URANIUM_PLACED)), Decoration.UNDERGROUND_ORES));
	context.register(ORE_VANADIUM_MODIFIER, new AddFeaturesBiomeModifier(overworld,
		HolderSet.direct(placedLookup.getOrThrow(ORE_VANADIUM_PLACED)), Decoration.UNDERGROUND_ORES));
    }

    private static ResourceKey<BiomeModifier> modifier(String name) {
	return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, Electrodynamics.rl(name));
    }

}
