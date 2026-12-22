package electrodynamics.datagen.utils;

import java.util.ArrayList;
import java.util.List;

import com.mojang.datafixers.util.Pair;

import electrodynamics.common.recipe.categories.chemicalreactor.ChemicalReactorRecipe;
import net.minecraft.tags.TagKey;
import net.minecraft.data.worldgen.BootstrapContextAccess;
import net.minecraft.world.item.Item;
import net.minecraft.data.worldgen.BootstrapContextAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.data.worldgen.BootstrapContextAccess;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.data.worldgen.BootstrapContextAccess;
import net.neoforged.neoforge.fluids.FluidStack;
import voltaic.api.gas.Gas;
import voltaic.api.gas.GasStack;
import voltaic.common.recipe.recipeutils.CountableIngredient;
import voltaic.common.recipe.recipeutils.FluidIngredient;
import voltaic.common.recipe.recipeutils.GasIngredient;
import voltaic.datagen.utils.server.recipe.VoltaicRecipeIngredients;
import voltaic.datagen.utils.server.recipe.builders.BaseRecipeBuilder;

public class ChemicalReactorBuilder extends BaseRecipeBuilder<ChemicalReactorRecipe, ChemicalReactorBuilder> {

    private ItemStack itemOutput = ItemStack.EMPTY;
    private FluidStack fluidOutput = FluidStack.EMPTY;
    private GasStack gasOutput = GasStack.EMPTY;

    private final List<ItemStack> itemIngredients = new ArrayList<>();
    private final List<Pair<TagKey<Item>, Integer>> tagItemIngredients = new ArrayList<>();
    private final List<FluidStack> fluidIngredients = new ArrayList<>();
    private final List<Pair<TagKey<Fluid>, Integer>> tagFluidIngredients = new ArrayList<>();
    private final List<GasStack> gasIngredients = new ArrayList<>();
    private final List<Pair<TagKey<Gas>, GasIngWrapper>> tagGasIngredients = new ArrayList<>();

    public ChemicalReactorBuilder(RecipeCategory category, String parent, String name, String group, double experience,
	    int processTime, double usagePerTick, BootstrapContextAccess registries) {
	super(category, parent, name, group, experience, processTime, usagePerTick, registries);
    }

    public ChemicalReactorBuilder setItemOutput(ItemStack stack) {
	itemOutput = stack;
	return this;
    }

    public ChemicalReactorBuilder setFluidOutput(FluidStack stack) {
	fluidOutput = stack;
	return this;
    }

    public ChemicalReactorBuilder setGasOutput(GasStack stack) {
	gasOutput = stack;
	return this;
    }

    public ChemicalReactorBuilder addItemStackInput(ItemStack stack) {
	itemIngredients.add(stack);
	return this;
    }

    public ChemicalReactorBuilder addItemTagInput(TagKey<Item> tag, int count) {
	tagItemIngredients.add(Pair.of(tag, count));
	return this;
    }

    public ChemicalReactorBuilder addFluidStackInput(FluidStack stack) {
	fluidIngredients.add(stack);
	return this;
    }

    public ChemicalReactorBuilder addFluidTagInput(TagKey<Fluid> tag, int count) {
	tagFluidIngredients.add(Pair.of(tag, count));
	return this;
    }

    public ChemicalReactorBuilder addGasStackInput(GasStack stack) {
	gasIngredients.add(stack);
	return this;
    }

    public ChemicalReactorBuilder addGasTagInput(TagKey<Gas> tag, GasIngWrapper count) {
	tagGasIngredients.add(Pair.of(tag, count));
	return this;
    }

    @Override
    public ChemicalReactorRecipe makeRecipe() {
	List<CountableIngredient> itemIngs = new ArrayList<>();
	for (ItemStack item : itemIngredients) {
	    itemIngs.add(new CountableIngredient(item));
	}
	for (Pair<TagKey<Item>, Integer> pair : tagItemIngredients) {
	    itemIngs.add(new CountableIngredient(VoltaicRecipeIngredients.ofTag(pair.getFirst(), registries),
		    pair.getSecond()));
	}
	List<FluidIngredient> fluidIngs = new ArrayList<>();
	for (FluidStack fluid : fluidIngredients) {
	    fluidIngs.add(new FluidIngredient(fluid));
	}
	for (Pair<TagKey<Fluid>, Integer> pair : tagFluidIngredients) {
	    fluidIngs.add(new FluidIngredient(pair.getFirst(), pair.getSecond()));
	}
	List<GasIngredient> gasIngs = new ArrayList<>();
	for (GasStack gas : gasIngredients) {
	    gasIngs.add(new GasIngredient(gas));
	}
	for (Pair<TagKey<Gas>, GasIngWrapper> pair : tagGasIngredients) {
	    gasIngs.add(new GasIngredient(pair.getFirst(), pair.getSecond().amt(), pair.getSecond().temp(),
		    pair.getSecond().pressure()));
	}
	return new ChemicalReactorRecipe(group, itemIngs, fluidIngs, gasIngs, itemOutput, fluidOutput, gasOutput,
		experience, processTime, usagePerTick, itemBiproducts, fluidBiproducts, gasBiproducts);
    }

    // MC 26.1: BaseRecipeBuilder no longer declares getResult(); kept as a helper.
    public Item getResult() {
	return itemOutput.getItem();
    }
}
