package electrodynamics.client.guidebook.chapters;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import electrodynamics.common.item.subtype.SubtypeCeramic;
import electrodynamics.prefab.utilities.ElectroTextUtils;
import electrodynamics.registers.ElectrodynamicsItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import voltaic.client.guidebook.ScreenGuidebook;
import voltaic.client.guidebook.utils.components.Chapter;
import voltaic.client.guidebook.utils.components.Module;
import voltaic.client.guidebook.utils.pagedata.OnKeyPress;
import voltaic.client.guidebook.utils.pagedata.graphics.ItemWrapperObject;
import voltaic.client.guidebook.utils.pagedata.text.TextWrapperObject;
import voltaic.compatibility.jei.JeiBuffer;

public class ChapterArmor extends Chapter {

    private static final ItemWrapperObject LOGO = new ItemWrapperObject(7, 10, 32, 32, 32, 2.0F,
	    ElectrodynamicsItems.ITEM_COMPOSITEHELMET.get());

    public ChapterArmor(Module module) {
	super(module);
    }

    @Override
    public ItemWrapperObject getLogo() {
	return LOGO;
    }

    @Override
    public MutableComponent getTitle() {
	return ElectroTextUtils.guidebook("chapter.armor");
    }

    @Override
    public void addData() {

	// Jetpack
	pageData.add(new TextWrapperObject(ElectroTextUtils.itemName(ElectrodynamicsItems.ITEM_JETPACK.get()).copy()
		.withStyle(ChatFormatting.BOLD)).setCentered().setSeparateStart());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 10, 32, 32, 32, 2.0F,
		ElectrodynamicsItems.ITEM_JETPACK.get()).onTooltip((graphics, xAxis, yAxis, screen) -> {
		    if (JeiBuffer.isJeiInstalled()) {
			List<FormattedCharSequence> tooltips = new ArrayList<>();
			tooltips.add(ElectroTextUtils.tooltip("guidebookjeirecipe").withStyle(ChatFormatting.GRAY)
				.getVisualOrderText());
			graphics.setTooltipForNextFrame(screen.getFontRenderer(), tooltips, xAxis, yAxis);
		    }

		}).onKeyPress(new OnKeyPress() {

		    @Override
		    public void onKeyPress(int keyCode, int scanCode, int modifiers, int x, int y, int xAxis, int yAxis,
			    ScreenGuidebook screen) {

		    }

		    @Override
		    public @Nullable Object getJeiLookup() {
			return new ItemStack(ElectrodynamicsItems.ITEM_JETPACK.get());
		    }

		}));
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.armor.jetpack")).setSeparateStart());

	// Hydraulic Boots
	pageData.add(new TextWrapperObject(ElectroTextUtils.itemName(ElectrodynamicsItems.ITEM_HYDRAULICBOOTS.get())
		.copy().withStyle(ChatFormatting.BOLD)).setCentered().setNewPage());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 10, 32, 32, 32, 2.0F,
		ElectrodynamicsItems.ITEM_HYDRAULICBOOTS.get()).onTooltip((graphics, xAxis, yAxis, screen) -> {
		    if (JeiBuffer.isJeiInstalled()) {
			List<FormattedCharSequence> tooltips = new ArrayList<>();
			tooltips.add(ElectroTextUtils.tooltip("guidebookjeirecipe").withStyle(ChatFormatting.GRAY)
				.getVisualOrderText());
			graphics.setTooltipForNextFrame(screen.getFontRenderer(), tooltips, xAxis, yAxis);
		    }

		}).onKeyPress(new OnKeyPress() {

		    @Override
		    public void onKeyPress(int keyCode, int scanCode, int modifiers, int x, int y, int xAxis, int yAxis,
			    ScreenGuidebook screen) {

		    }

		    @Override
		    public @Nullable Object getJeiLookup() {
			return new ItemStack(ElectrodynamicsItems.ITEM_HYDRAULICBOOTS.get());
		    }

		}));
	pageData.add(
		new TextWrapperObject(ElectroTextUtils.guidebook("chapter.armor.hydraulicboots")).setSeparateStart());

	// Combat Helmet
	pageData.add(new TextWrapperObject(ElectroTextUtils.itemName(ElectrodynamicsItems.ITEM_COMBATHELMET.get())
		.copy().withStyle(ChatFormatting.BOLD)).setCentered().setNewPage());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 10, 32, 32, 32, 2.0F,
		ElectrodynamicsItems.ITEM_COMBATHELMET.get()).onTooltip((graphics, xAxis, yAxis, screen) -> {
		    if (JeiBuffer.isJeiInstalled()) {
			List<FormattedCharSequence> tooltips = new ArrayList<>();
			tooltips.add(ElectroTextUtils.tooltip("guidebookjeirecipe").withStyle(ChatFormatting.GRAY)
				.getVisualOrderText());
			graphics.setTooltipForNextFrame(screen.getFontRenderer(), tooltips, xAxis, yAxis);
		    }

		}).onKeyPress(new OnKeyPress() {

		    @Override
		    public void onKeyPress(int keyCode, int scanCode, int modifiers, int x, int y, int xAxis, int yAxis,
			    ScreenGuidebook screen) {

		    }

		    @Override
		    public @Nullable Object getJeiLookup() {
			return new ItemStack(ElectrodynamicsItems.ITEM_COMBATHELMET.get());
		    }

		}));
	pageData.add(
		new TextWrapperObject(ElectroTextUtils.guidebook("chapter.armor.combathelmet")).setSeparateStart());

	// Combat Chestplate
	pageData.add(new TextWrapperObject(ElectroTextUtils.itemName(ElectrodynamicsItems.ITEM_COMBATCHESTPLATE.get())
		.copy().withStyle(ChatFormatting.BOLD)).setCentered().setNewPage());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 10, 32, 32, 32, 2.0F,
		ElectrodynamicsItems.ITEM_COMBATCHESTPLATE.get()).onTooltip((graphics, xAxis, yAxis, screen) -> {
		    if (JeiBuffer.isJeiInstalled()) {
			List<FormattedCharSequence> tooltips = new ArrayList<>();
			tooltips.add(ElectroTextUtils.tooltip("guidebookjeirecipe").withStyle(ChatFormatting.GRAY)
				.getVisualOrderText());
			graphics.setTooltipForNextFrame(screen.getFontRenderer(), tooltips, xAxis, yAxis);
		    }

		}).onKeyPress(new OnKeyPress() {

		    @Override
		    public void onKeyPress(int keyCode, int scanCode, int modifiers, int x, int y, int xAxis, int yAxis,
			    ScreenGuidebook screen) {

		    }

		    @Override
		    public @Nullable Object getJeiLookup() {
			return new ItemStack(ElectrodynamicsItems.ITEM_COMBATCHESTPLATE.get());
		    }

		}));
	pageData.add(
		new TextWrapperObject(ElectroTextUtils.guidebook("chapter.armor.combatchestplate")).setSeparateStart());

	// Combat Leggings
	pageData.add(new TextWrapperObject(ElectroTextUtils.itemName(ElectrodynamicsItems.ITEM_COMBATLEGGINGS.get())
		.copy().withStyle(ChatFormatting.BOLD)).setCentered().setNewPage());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 10, 32, 32, 32, 2.0F,
		ElectrodynamicsItems.ITEM_COMBATLEGGINGS.get()).onTooltip((graphics, xAxis, yAxis, screen) -> {
		    if (JeiBuffer.isJeiInstalled()) {
			List<FormattedCharSequence> tooltips = new ArrayList<>();
			tooltips.add(ElectroTextUtils.tooltip("guidebookjeirecipe").withStyle(ChatFormatting.GRAY)
				.getVisualOrderText());
			graphics.setTooltipForNextFrame(screen.getFontRenderer(), tooltips, xAxis, yAxis);
		    }

		}).onKeyPress(new OnKeyPress() {

		    @Override
		    public void onKeyPress(int keyCode, int scanCode, int modifiers, int x, int y, int xAxis, int yAxis,
			    ScreenGuidebook screen) {

		    }

		    @Override
		    public @Nullable Object getJeiLookup() {
			return new ItemStack(ElectrodynamicsItems.ITEM_COMBATLEGGINGS.get());
		    }

		}));
	pageData.add(
		new TextWrapperObject(ElectroTextUtils.guidebook("chapter.armor.combatleggings")).setSeparateStart());

	// Combat Boots
	pageData.add(new TextWrapperObject(ElectroTextUtils.itemName(ElectrodynamicsItems.ITEM_COMBATBOOTS.get()).copy()
		.withStyle(ChatFormatting.BOLD)).setCentered().setNewPage());

	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 10, 32, 32, 32, 2.0F,
		ElectrodynamicsItems.ITEM_COMBATBOOTS.get()).onTooltip((graphics, xAxis, yAxis, screen) -> {
		    if (JeiBuffer.isJeiInstalled()) {
			List<FormattedCharSequence> tooltips = new ArrayList<>();
			tooltips.add(ElectroTextUtils.tooltip("guidebookjeirecipe").withStyle(ChatFormatting.GRAY)
				.getVisualOrderText());
			graphics.setTooltipForNextFrame(screen.getFontRenderer(), tooltips, xAxis, yAxis);
		    }

		}).onKeyPress(new OnKeyPress() {

		    @Override
		    public void onKeyPress(int keyCode, int scanCode, int modifiers, int x, int y, int xAxis, int yAxis,
			    ScreenGuidebook screen) {

		    }

		    @Override
		    public @Nullable Object getJeiLookup() {
			return new ItemStack(ElectrodynamicsItems.ITEM_COMBATBOOTS.get());
		    }

		}));
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.armor.combatboots")).setSeparateStart());

	// Ceramic Plate Protection
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.armor.ceramicheader").withStyle(ChatFormatting.BOLD)).setCentered()
		.setNewPage());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 10, 32, 32, 32, 2.0F,
		ElectrodynamicsItems.ITEMS_CERAMIC.getValue(SubtypeCeramic.plate))
		.onTooltip((graphics, xAxis, yAxis, screen) -> {
		    if (JeiBuffer.isJeiInstalled()) {
			List<FormattedCharSequence> tooltips = new ArrayList<>();
			tooltips.add(ElectroTextUtils.tooltip("guidebookjeirecipe").withStyle(ChatFormatting.GRAY)
				.getVisualOrderText());
			graphics.setTooltipForNextFrame(screen.getFontRenderer(), tooltips, xAxis, yAxis);
		    }

		}).onKeyPress(new OnKeyPress() {

		    @Override
		    public void onKeyPress(int keyCode, int scanCode, int modifiers, int x, int y, int xAxis, int yAxis,
			    ScreenGuidebook screen) {

		    }

		    @Override
		    public @Nullable Object getJeiLookup() {
			return new ItemStack(ElectrodynamicsItems.ITEMS_CERAMIC.getValue(SubtypeCeramic.plate));
		    }

		}));
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.armor.ceramicl1")).setIndentions(1)
		.setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.armor.ceramicl2")).setIndentions(1)
		.setSeparateStart());

    }

}
