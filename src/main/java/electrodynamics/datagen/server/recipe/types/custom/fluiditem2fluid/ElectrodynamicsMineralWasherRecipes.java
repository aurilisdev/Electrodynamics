package electrodynamics.datagen.server.recipe.types.custom.fluiditem2fluid;

import electrodynamics.Electrodynamics;
import electrodynamics.common.fluid.subtype.SubtypeRoyalMineralFluid;
import electrodynamics.common.fluid.subtype.SubtypeSulfateFluid;
import electrodynamics.common.recipe.categories.fluiditem2fluid.specificmachines.MineralWasherRecipe;
import electrodynamics.registers.ElectrodynamicsFluids;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.worldgen.BootstrapContextAccess;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import voltaic.common.tags.VoltaicTags;
import voltaic.datagen.utils.server.recipe.AbstractRecipeGenerator;
import voltaic.datagen.utils.server.recipe.builders.BaseRecipeBuilder;
import voltaic.datagen.utils.server.recipe.builders.FluidItem2FluidBuilder;

public class ElectrodynamicsMineralWasherRecipes extends AbstractRecipeGenerator {

    public static double MINERALWASHER_USAGE_PER_TICK = 400.0;
    public static int MINERALWASHER_REQUIRED_TICKS = 200;

    public final String modID;

    public ElectrodynamicsMineralWasherRecipes(String modID) {
	this.modID = modID;
    }

    public ElectrodynamicsMineralWasherRecipes() {
	this(Electrodynamics.ID);
    }

    @Override
    public void addRecipes(RecipeOutput output, BootstrapContextAccess registries) {
	newRecipe(new FluidStack(Fluids.LAVA, 1500), 0, 200, 400.0, "lava_from_magma_block", modID, registries)
		.addFluidTagInput(FluidTags.LAVA, 1000).addItemStackInput(new ItemStack(Items.MAGMA_BLOCK))
		.save(output);
	for (SubtypeSulfateFluid fluid : SubtypeSulfateFluid.values()) {
	    newRecipe(new FluidStack(ElectrodynamicsFluids.FLUIDS_SULFATE.getValue(fluid), 1000), 0, 200, 400.0,
		    "sulfate_" + fluid.name(), modID, registries).addItemTagInput(fluid.source, 1)
		    .addFluidTagInput(VoltaicTags.Fluids.SULFURIC_ACID, 1000).save(output);
	}
	for (SubtypeRoyalMineralFluid fluid : SubtypeRoyalMineralFluid.values()) {
	    newRecipe(new FluidStack(ElectrodynamicsFluids.FLUIDS_ROYALMINERAL.getValue(fluid), 4000), 0, 200, 400.0,
		    "royalmineral_" + fluid.name(), modID, registries).addItemTagInput(fluid.source, 1)
		    .addFluidTagInput(VoltaicTags.Fluids.AQUA_REGIA, 1000).save(output);
	}
    }

    public FluidItem2FluidBuilder<MineralWasherRecipe> newRecipe(FluidStack stack, float xp, int ticks,
	    double usagePerTick, String name, String group, BootstrapContextAccess registries) {
	return new FluidItem2FluidBuilder<>(MineralWasherRecipe::new, stack,
		BaseRecipeBuilder.RecipeCategory.FLUID_ITEM_2_FLUID, modID, "mineral_washer/" + name, group, xp, ticks,
		usagePerTick, registries);
    }

}
