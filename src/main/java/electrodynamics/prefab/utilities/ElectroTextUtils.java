package electrodynamics.prefab.utilities;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import electrodynamics.Electrodynamics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import voltaic.api.item.IItemElectric;

public class ElectroTextUtils {

    public static final String GUI_BASE = "gui";
    public static final String TOOLTIP_BASE = "tooltip";
    public static final String JEI_BASE = "jei";
    public static final String GUIDEBOOK_BASE = "guidebook";
    public static final String MESSAGE_BASE = "chat";
    public static final String JEI_INFO_ITEM = "info.item";
    public static final String JEI_INFO_FLUID = "info.fluid";
    public static final String BLOCK_BASE = "block";
    public static final String GAS_BASE = "gas";
    public static final String ADVANCEMENT_BASE = "advancement";
    public static final String DIMENSION = "dimension";
    public static final String CREATIVE_TAB = "creativetab";

    public static MutableComponent tooltip(String key, Object... additional) {
	return translated(TOOLTIP_BASE, key, additional);
    }

    /**
     * 1.21.5 hands tooltips out as a {@code Consumer<Component>} instead of a list,
     * while Volt's battery helper still collects into one. Bridging here keeps the
     * emitted line in its original position and every call site a single line,
     * without changing an API that is already verified for 1.21.5 in Volt.
     */
    public static void addBatteryTooltip(ItemStack stack, Item.TooltipContext context, Consumer<Component> tooltips) {
	List<Component> lines = new ArrayList<>();
	IItemElectric.addBatteryTooltip(stack, context, lines);
	lines.forEach(tooltips::accept);
    }

    /**
     * Display name of an item. 1.21.4 removed {@code Item.getDescription()}; names
     * are data-driven and read off a stack.
     */
    public static Component itemName(Item item) {
	return new ItemStack(item).getHoverName();
    }

    public static MutableComponent guidebook(String key, Object... additional) {
	return translated(GUIDEBOOK_BASE, key, additional);
    }

    public static MutableComponent gui(String key, Object... additional) {
	return translated(GUI_BASE, key, additional);
    }

    public static MutableComponent chatMessage(String key, Object... additional) {
	return translated(MESSAGE_BASE, key, additional);
    }

    public static MutableComponent jeiTranslated(String key, Object... additional) {
	return Component.translatable(JEI_BASE + "." + key, additional);
    }

    public static MutableComponent jeiItemTranslated(String key, Object... additional) {
	return jeiTranslated(JEI_INFO_ITEM + "." + key, additional);
    }

    public static MutableComponent jeiFluidTranslated(String key, Object... additional) {
	return jeiTranslated(JEI_INFO_FLUID + "." + key, additional);
    }

    public static MutableComponent block(String key, Object... additional) {
	return translated(BLOCK_BASE, key, additional);
    }

    public static MutableComponent gas(String key, Object... additional) {
	return translated(GAS_BASE, key, additional);
    }

    public static MutableComponent advancement(String key, Object... additional) {
	return translated(ADVANCEMENT_BASE, key, additional);
    }

    public static MutableComponent dimension(String key, Object... additional) {
	return translated(DIMENSION, key, additional);
    }

    public static MutableComponent dimension(ResourceKey<Level> level, Object... additional) {
	return dimension(level.identifier().getPath(), additional);
    }

    public static MutableComponent creativeTab(String key, Object... additional) {
	return translated(CREATIVE_TAB, key, additional);
    }

    public static MutableComponent translated(String base, String key, Object... additional) {
	return Component.translatable(base + "." + Electrodynamics.ID + "." + key, additional);
    }

    public static boolean guiExists(String key) {
	return translationExists(GUI_BASE, key);
    }

    public static boolean tooltipExists(String key) {
	return translationExists(TOOLTIP_BASE, key);
    }

    public static boolean dimensionExistst(String key) {
	return translationExists(DIMENSION, key);
    }

    public static boolean dimensionExists(ResourceKey<Level> level) {
	return dimensionExistst(level.identifier().getPath());
    }

    public static boolean translationExists(String base, String key) {
	return Language.getInstance().has(base + "." + Electrodynamics.ID + "." + key);
    }

}
