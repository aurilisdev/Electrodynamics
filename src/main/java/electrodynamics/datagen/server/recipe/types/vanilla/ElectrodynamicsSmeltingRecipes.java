package electrodynamics.datagen.server.recipe.types.vanilla;

import java.util.function.Supplier;

import electrodynamics.Electrodynamics;
import electrodynamics.common.block.subtype.SubtypeGlass;
import electrodynamics.common.block.subtype.SubtypeOre;
import electrodynamics.common.item.subtype.SubtypeCeramic;
import electrodynamics.common.item.subtype.SubtypeDust;
import electrodynamics.common.item.subtype.SubtypeIngot;
import electrodynamics.registers.ElectrodynamicsItems;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.worldgen.BootstrapContextAccess;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.Tags;
import voltaic.common.tags.VoltaicTags;
import voltaic.datagen.utils.server.recipe.AbstractRecipeGenerator;
import voltaic.datagen.utils.server.recipe.CustomCookingRecipe;

public class ElectrodynamicsSmeltingRecipes extends AbstractRecipeGenerator {

    private static final String SMELTING_LOC = "smelting/";
    private static final String BLASTING_LOC = "blasting/";

    @Override
    public void addRecipes(RecipeOutput output, BootstrapContextAccess registries) {

	// MC 26.x: blasting recipes store the full cook time; the blast furnace applies the 2x speed
	// multiplier itself, so times are no longer halved here.

	for (SubtypeDust dust : SubtypeDust.values()) {

	    Supplier<Item> smeltedItem = dust.smeltedItem;
	    if (smeltedItem != null) {
		CustomCookingRecipe
			.smeltingRecipe(Electrodynamics.rl(SMELTING_LOC + dust.name() + "_ingot_from_dust"),
				Electrodynamics.ID, smeltedItem.get(), 0, dust.smeltTime, registries)
			//
			.input(dust.tag)
			//
			.save(output);

		CustomCookingRecipe
			.blastingRecipe(Electrodynamics.rl(BLASTING_LOC + dust.name() + "_ingot_from_dust"),
				Electrodynamics.ID, smeltedItem.get(), 0, dust.smeltTime, registries)
			//
			.input(dust.tag)
			//
			.save(output);
	    }

	}

	for (SubtypeOre ore : SubtypeOre.values()) {
	    Supplier<Item> smeltingItem = ore.smeltingItem;
	    if (smeltingItem != null) {
		CustomCookingRecipe.smeltingRecipe(Electrodynamics.rl(SMELTING_LOC + ore.name() + "_ingot_from_ore"),
			Electrodynamics.ID, smeltingItem.get(), (float) ore.smeltingXp, ore.smeltingTime, registries)
			//
			.input(ore.itemTag)
			//
			.save(output);

		CustomCookingRecipe
			.blastingRecipe(Electrodynamics.rl(BLASTING_LOC + ore.name() + "_ingot_from_ore"),
				Electrodynamics.ID, smeltingItem.get(), (float) ore.smeltingXp, ore.smeltingTime,
				registries)
			//
			.input(ore.itemTag)
			//
			.save(output);
	    }
	}

	// Coal Coke

	CustomCookingRecipe
		.smeltingRecipe(Electrodynamics.rl(SMELTING_LOC + "coal_coke"), Electrodynamics.ID,
			ElectrodynamicsItems.ITEM_COAL_COKE.get(), 0.1F, 200, registries)
		//
		.input(ItemTags.COALS)
		//
		.save(output);

	CustomCookingRecipe
		.blastingRecipe(Electrodynamics.rl(BLASTING_LOC + "coal_coke"), Electrodynamics.ID,
			ElectrodynamicsItems.ITEM_COAL_COKE.get(), 0.1F, 200, registries)
		//
		.input(ItemTags.COALS)
		//
		.save(output);

	CustomCookingRecipe
		.blastingRecipe(Electrodynamics.rl(BLASTING_LOC + "cooked_ceramic"), Electrodynamics.ID,
			ElectrodynamicsItems.ITEMS_CERAMIC.getValue(SubtypeCeramic.cooked), 0.1F, 600, registries)
		//
		.input(ElectrodynamicsItems.ITEMS_CERAMIC.getValue(SubtypeCeramic.wet))
		//
		.save(output);

	// Clear Glass

	CustomCookingRecipe
		.smeltingRecipe(Electrodynamics.rl(SMELTING_LOC + "clear_glass"), Electrodynamics.ID,
			ElectrodynamicsItems.ITEMS_CUSTOMGLASS.getValue(SubtypeGlass.clear), 0.1F, 200, registries)
		//
		.input(VoltaicTags.Items.DUST_SILICA)
		//
		.save(output);

	CustomCookingRecipe
		.blastingRecipe(Electrodynamics.rl(BLASTING_LOC + "clear_glass"), Electrodynamics.ID,
			ElectrodynamicsItems.ITEMS_CUSTOMGLASS.getValue(SubtypeGlass.clear), 0.1F, 200, registries)
		//
		.input(VoltaicTags.Items.DUST_SILICA)
		//
		.save(output);

	// Steel Ingot
	CustomCookingRecipe
		.blastingRecipe(Electrodynamics.rl(BLASTING_LOC + "steel_ingot_from_iron_ingot"), Electrodynamics.ID,
			ElectrodynamicsItems.ITEMS_INGOT.getValue(SubtypeIngot.steel), 0.1F, 200, registries)
		//
		.input(Tags.Items.INGOTS_IRON)
		//
		.save(output);

	// Tin Raw Ore

	CustomCookingRecipe
		.smeltingRecipe(Electrodynamics.rl(SMELTING_LOC + "tin_ingot_from_raw_ore"), Electrodynamics.ID,
			ElectrodynamicsItems.ITEMS_INGOT.getValue(SubtypeIngot.tin), 0.1F, 200, registries)
		//
		.input(VoltaicTags.Items.RAW_ORE_TIN)
		//
		.save(output);

	CustomCookingRecipe
		.blastingRecipe(Electrodynamics.rl(BLASTING_LOC + "tin_ingot_from_raw_ore"), Electrodynamics.ID,
			ElectrodynamicsItems.ITEMS_INGOT.getValue(SubtypeIngot.tin), 0.1F, 200, registries)
		//
		.input(VoltaicTags.Items.RAW_ORE_TIN)
		//
		.save(output);

	// Silver Raw Ore

	CustomCookingRecipe
		.smeltingRecipe(Electrodynamics.rl(SMELTING_LOC + "silver_ingot_from_raw_ore"), Electrodynamics.ID,
			ElectrodynamicsItems.ITEMS_INGOT.getValue(SubtypeIngot.silver), 0.7F, 200, registries)
		//
		.input(VoltaicTags.Items.RAW_ORE_SILVER)
		//
		.save(output);

	CustomCookingRecipe
		.blastingRecipe(Electrodynamics.rl(BLASTING_LOC + "silver_ingot_from_raw_ore"), Electrodynamics.ID,
			ElectrodynamicsItems.ITEMS_INGOT.getValue(SubtypeIngot.silver), 0.7F, 200, registries)
		//
		.input(VoltaicTags.Items.RAW_ORE_SILVER)
		//
		.save(output);

	// Lead Raw Ore

	CustomCookingRecipe
		.smeltingRecipe(Electrodynamics.rl(SMELTING_LOC + "lead_ingot_from_raw_ore"), Electrodynamics.ID,
			ElectrodynamicsItems.ITEMS_INGOT.getValue(SubtypeIngot.lead), 0.7F, 200, registries)
		//
		.input(VoltaicTags.Items.RAW_ORE_LEAD)
		//
		.save(output);

	CustomCookingRecipe
		.blastingRecipe(Electrodynamics.rl(BLASTING_LOC + "lead_ingot_from_raw_ore"), Electrodynamics.ID,
			ElectrodynamicsItems.ITEMS_INGOT.getValue(SubtypeIngot.lead), 0.7F, 200, registries)
		//
		.input(VoltaicTags.Items.RAW_ORE_LEAD)
		//
		.save(output);

    }

}
