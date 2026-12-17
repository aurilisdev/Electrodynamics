package electrodynamics.client.guidebook.chapters;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import electrodynamics.common.item.gear.tools.electric.ItemRailgunKinetic;
import electrodynamics.common.item.gear.tools.electric.ItemRailgunPlasma;
import electrodynamics.common.item.gear.tools.electric.utils.ItemRailgun;
import electrodynamics.common.item.subtype.SubtypeDrillHead;
import electrodynamics.common.item.subtype.SubtypeRod;
import electrodynamics.prefab.utilities.ElectroTextUtils;
import electrodynamics.registers.ElectrodynamicsItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.client.guidebook.ScreenGuidebook;
import voltaic.client.guidebook.utils.components.Chapter;
import voltaic.client.guidebook.utils.components.Module;
import voltaic.client.guidebook.utils.pagedata.OnKeyPress;
import voltaic.client.guidebook.utils.pagedata.graphics.ItemWrapperObject;
import voltaic.client.guidebook.utils.pagedata.text.TextWrapperObject;
import voltaic.compatibility.jei.JeiBuffer;

public class ChapterTools extends Chapter {

    private static final ItemWrapperObject LOGO = new ItemWrapperObject(7, 10, 32, 32, 32, 2.0F,
	    ElectrodynamicsItems.ITEM_ELECTRICDRILL.get());

    public ChapterTools(Module module) {
	super(module);
    }

    @Override
    public ItemWrapperObject getLogo() {
	return LOGO;
    }

    @Override
    public MutableComponent getTitle() {
	return ElectroTextUtils.guidebook("chapter.tools");
    }

    @Override
    public void addData() {

	// Kinetic Railgun
	pageData.add(new TextWrapperObject(ElectroTextUtils.itemName(ElectrodynamicsItems.ITEM_KINETICRAILGUN.get())
		.copy().withStyle(ChatFormatting.BOLD)).setCentered().setSeparateStart());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 5, 32, 30, 30, 2.0F,
		ElectrodynamicsItems.ITEM_KINETICRAILGUN.get()).onTooltip((graphics, xAxis, yAxis, screen) -> {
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
			return new ItemStack(ElectrodynamicsItems.ITEM_KINETICRAILGUN.get());
		    }

		}));
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.tools.ammo")).setSeparateStart());
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.itemName(ElectrodynamicsItems.ITEMS_ROD.getValue(SubtypeRod.steel))).setIndentions(1)
		.setSeparateStart());
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.itemName(ElectrodynamicsItems.ITEMS_ROD.getValue(SubtypeRod.stainlesssteel)))
		.setIndentions(1).setSeparateStart());
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.itemName(ElectrodynamicsItems.ITEMS_ROD.getValue(SubtypeRod.hslasteel)))
		.setIndentions(1).setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.tools.damage")).setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.tools.roddamage",
		ElectroTextUtils.guidebook("chapter.tools.steel"), 16)).setIndentions(1).setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.tools.roddamage",
		ElectroTextUtils.guidebook("chapter.tools.stainless"), 20)).setIndentions(1).setSeparateStart());
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.tools.roddamage", ElectroTextUtils.guidebook("chapter.tools.steel"),
			Component.literal("" + 4).append(ElectroTextUtils.guidebook("chapter.tools.ap"))))
		.setIndentions(1).setSeparateStart());
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.tools.apnote").withStyle(ChatFormatting.ITALIC))
		.setSeparateStart());
	blankLine();
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.tools.kineticl1",
		ItemRailgunKinetic.TEMPERATURE_PER_SHOT, ItemRailgunKinetic.COOLANT_PER_SHOT, ItemRailgun.CAPACITY))
		.setNewPage());

	// Plasma Railgun
	pageData.add(new TextWrapperObject(ElectroTextUtils.itemName(ElectrodynamicsItems.ITEM_PLASMARAILGUN.get())
		.copy().withStyle(ChatFormatting.BOLD)).setCentered().setNewPage());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 5, 32, 30, 30, 2.0F,
		ElectrodynamicsItems.ITEM_PLASMARAILGUN.get()).onTooltip((graphics, xAxis, yAxis, screen) -> {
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
			return new ItemStack(ElectrodynamicsItems.ITEM_KINETICRAILGUN.get());
		    }

		}));
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.tools.ammo")).setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.tools.energy")).setIndentions(1)
		.setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.tools.damage")).setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.tools.roddamage",
		ElectroTextUtils.guidebook("chapter.tools.initial"),
		Component.literal("" + 40).append(ElectroTextUtils.guidebook("chapter.tools.ap")))).setIndentions(1)
		.setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.tools.roddamage",
		ElectroTextUtils.guidebook("chapter.tools.after", "1s"),
		Component.literal("" + 20).append(ElectroTextUtils.guidebook("chapter.tools.ap")))).setIndentions(1)
		.setSeparateStart());
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.tools.apnote").withStyle(ChatFormatting.ITALIC))
		.setSeparateStart());
	blankLine();
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.tools.plasmal1",
		ItemRailgunPlasma.TEMPERATURE_PER_SHOT, ItemRailgunPlasma.COOLANT_PER_SHOT, ItemRailgun.CAPACITY))
		.setNewPage());

	// Seismic Scanner
	pageData.add(new TextWrapperObject(ElectroTextUtils.itemName(ElectrodynamicsItems.ITEM_SEISMICSCANNER.get())
		.copy().withStyle(ChatFormatting.BOLD)).setCentered().setNewPage());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 5, 32, 30, 30, 2.0F,
		ElectrodynamicsItems.ITEM_SEISMICSCANNER.get()).onTooltip((graphics, xAxis, yAxis, screen) -> {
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
			return new ItemStack(ElectrodynamicsItems.ITEM_SEISMICSCANNER.get());
		    }

		}));
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.tools.seismicl1")).setIndentions(1)
		.setSeparateStart());

	// Electric Drill
	pageData.add(new TextWrapperObject(ElectroTextUtils.itemName(ElectrodynamicsItems.ITEM_ELECTRICDRILL.get())
		.copy().withStyle(ChatFormatting.BOLD)).setCentered().setNewPage());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 10, 32, 32, 32, 2.0F,
		ElectrodynamicsItems.ITEM_ELECTRICDRILL.get()).onTooltip((graphics, xAxis, yAxis, screen) -> {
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
			return new ItemStack(ElectrodynamicsItems.ITEM_ELECTRICDRILL.get());
		    }

		}));
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.tools.electricdrilll1")).setIndentions(1)
		.setSeparateStart());
	pageData.add(
		new TextWrapperObject(ElectroTextUtils.guidebook("chapter.quarry.drillhead",
			ElectroTextUtils.guidebook("chapter.quarry.steelhead"), ChatFormatter
				.getChatDisplayShort(SubtypeDrillHead.steel.speedBoost * 100, DisplayUnits.PERCENTAGE)))
			.setIndentions(1).setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.quarry.drillhead",
		ElectroTextUtils.guidebook("chapter.quarry.stainlesshead"), ChatFormatter.getChatDisplayShort(
			SubtypeDrillHead.stainlesssteel.speedBoost * 100, DisplayUnits.PERCENTAGE)))
		.setIndentions(1).setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.quarry.drillhead",
		ElectroTextUtils.guidebook("chapter.quarry.hslahead"), ChatFormatter
			.getChatDisplayShort(SubtypeDrillHead.hslasteel.speedBoost * 100, DisplayUnits.PERCENTAGE)))
		.setIndentions(1).setSeparateStart());
	pageData.add(
		new TextWrapperObject(ElectroTextUtils.guidebook("chapter.quarry.drillhead",
			ElectroTextUtils.guidebook("chapter.quarry.titaniumhead"), ChatFormatter.getChatDisplayShort(
				SubtypeDrillHead.titanium.speedBoost * 100, DisplayUnits.PERCENTAGE)))
			.setIndentions(1).setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.quarry.drillhead",
		ElectroTextUtils.guidebook("chapter.quarry.carbidehead"), ChatFormatter.getChatDisplayShort(
			SubtypeDrillHead.titaniumcarbide.speedBoost * 100, DisplayUnits.PERCENTAGE)))
		.setIndentions(1).setSeparateStart());
	pageData.add(
		new TextWrapperObject(ElectroTextUtils.guidebook("chapter.tools.electricdrilll2")).setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.tools.electricdrilll3")).setIndentions(1)
		.setSeparateStart());

    }

}
