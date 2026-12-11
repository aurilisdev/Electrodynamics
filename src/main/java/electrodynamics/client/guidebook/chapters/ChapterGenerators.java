package electrodynamics.client.guidebook.chapters;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import electrodynamics.common.block.subtype.SubtypeMachine;
import electrodynamics.common.reloadlistener.CoalGeneratorFuelRegister;
import electrodynamics.common.reloadlistener.CombustionFuelRegister;
import electrodynamics.common.reloadlistener.ThermoelectricGeneratorHeatRegister;
import electrodynamics.common.settings.ElectrodynamicsConfig;
import electrodynamics.prefab.utilities.ElectroTextUtils;
import electrodynamics.prefab.utilities.object.CombustionFuelSource;
import electrodynamics.registers.ElectrodynamicsItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.FuelValues;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.client.guidebook.ScreenGuidebook;
import voltaic.client.guidebook.utils.components.Chapter;
import voltaic.client.guidebook.utils.components.Module;
import voltaic.client.guidebook.utils.pagedata.OnKeyPress;
import voltaic.client.guidebook.utils.pagedata.graphics.ItemWrapperObject;
import voltaic.client.guidebook.utils.pagedata.text.TextWrapperObject;
import voltaic.common.item.subtype.SubtypeItemUpgrade;
import voltaic.compatibility.jei.JeiBuffer;
import voltaic.registers.VoltaicItems;

public class ChapterGenerators extends Chapter {

    private static final ItemWrapperObject LOGO = new ItemWrapperObject(7, 10, 32, 32, 32, 2.0F,
	    ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.combustionchamber));

    public ChapterGenerators(Module module) {
	super(module);
    }

    @Override
    public ItemWrapperObject getLogo() {
	return LOGO;
    }

    @Override
    public MutableComponent getTitle() {
	return ElectroTextUtils.guidebook("chapter.generators");
    }

    @SuppressWarnings("null")
    @Override
    public void addData() {

	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.l1")));

	// Thermoelectric Generator
	pageData.add(new TextWrapperObject(ElectroTextUtils
		.itemName(ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.thermoelectricgenerator)).copy()
		.withStyle(ChatFormatting.BOLD)).setCentered().setSeparateStart().setNewPage());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 5, 32, 30, 30, 2.0F,
		ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.thermoelectricgenerator))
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
		    public Object getJeiLookup() {
			return new ItemStack(
				ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.thermoelectricgenerator));
		    }

		}));
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.generationbase",
		ChatFormatter.getChatDisplayShort(
			ElectrodynamicsConfig.INSTANCE.THERMOELECTRICGENERATOR_AMPERAGE.get() * 120, DisplayUnits.WATT),
		120)).setSeparateStart());
	blankLine();
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.generators.use").withStyle(ChatFormatting.UNDERLINE))
		.setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.thermoelectricgeneratoruse"))
		.setSeparateStart());
	blankLine();
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.generators.heatsource").withStyle(ChatFormatting.UNDERLINE))
		.setSeparateStart());

	ThermoelectricGeneratorHeatRegister.INSTANCE.getHeatSources().forEach((fluid, multiplier) -> {
	    if (BuiltInRegistries.FLUID.getKey(fluid).toString().toLowerCase(Locale.ROOT).contains("flow"))
		return;
	    pageData.add(new TextWrapperObject(fluid.getFluidType().getDescription()).setSeparateStart());
	    pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.multiplier", multiplier))
		    .setSeparateStart().setIndentions(1));
	});

	// Solar Panel
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.itemName(ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.solarpanel)).copy()
			.withStyle(ChatFormatting.BOLD))
		.setCentered().setSeparateStart().setNewPage());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 5, 32, 32, 32, 2.0F,
		ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.solarpanel))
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
		    public Object getJeiLookup() {
			return new ItemStack(ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.solarpanel));
		    }

		}));
	pageData.add(
		new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.generationbase",
			ChatFormatter.getChatDisplayShort(
				ElectrodynamicsConfig.INSTANCE.SOLARPANEL_AMPERAGE.get() * 120, DisplayUnits.WATT),
			120)).setSeparateStart());
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.generators.generationupgrade", ChatFormatter.getChatDisplayShort(
			ElectrodynamicsConfig.INSTANCE.SOLARPANEL_AMPERAGE.get() * 120 * 2.25, DisplayUnits.WATT), 120))
		.setSeparateStart());
	blankLine();
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.generators.tips").withStyle(ChatFormatting.UNDERLINE))
		.setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.tipsolarweather"))
		.setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.tipsolartemperature"))
		.setSeparateStart());
	blankLine();
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.generators.upgrades").withStyle(ChatFormatting.UNDERLINE))
		.setSeparateStart());
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.itemName(VoltaicItems.ITEMS_UPGRADE.getValue(SubtypeItemUpgrade.improvedsolarcell)))
		.setIndentions(1).setSeparateStart());

	// Advanced Solar Panel
	pageData.add(new TextWrapperObject(ElectroTextUtils
		.itemName(ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.advancedsolarpanel)).copy()
		.withStyle(ChatFormatting.BOLD)).setCentered().setNewPage());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 5, 32, 32, 32, 2.0F,
		ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.advancedsolarpanel))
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
		    public Object getJeiLookup() {
			return new ItemStack(
				ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.advancedsolarpanel));
		    }

		}));
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.generationbase",
		ChatFormatter.getChatDisplayShort(
			ElectrodynamicsConfig.INSTANCE.ADVANCEDSOLARPANEL_AMPERAGE.get() * 240, DisplayUnits.WATT),
		240)).setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.generationupgrade",
		ChatFormatter.getChatDisplayShort(
			ElectrodynamicsConfig.INSTANCE.ADVANCEDSOLARPANEL_AMPERAGE.get() * 240 * 2.25,
			DisplayUnits.WATT),
		240)).setSeparateStart());
	blankLine();
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.generators.tips").withStyle(ChatFormatting.UNDERLINE))
		.setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.tipsolarweather"))
		.setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.tipsolartemperature"))
		.setSeparateStart());
	blankLine();
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.generators.upgrades").withStyle(ChatFormatting.UNDERLINE))
		.setSeparateStart());
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.itemName(VoltaicItems.ITEMS_UPGRADE.getValue(SubtypeItemUpgrade.improvedsolarcell)))
		.setIndentions(1).setSeparateStart());

	// Windmill
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.itemName(ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.windmill)).copy()
			.withStyle(ChatFormatting.BOLD))
		.setCentered().setNewPage());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 15, 32, 32, 32, 2.0F,
		ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.windmill))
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
		    public Object getJeiLookup() {
			return new ItemStack(ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.windmill));
		    }

		}));
	pageData.add(
		new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.generationbase",
			ChatFormatter.getChatDisplayShort(
				ElectrodynamicsConfig.INSTANCE.WINDMILL_MAX_AMPERAGE.get() * 120, DisplayUnits.WATT),
			120)).setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.generationupgrade",
		ChatFormatter.getChatDisplayShort(
			ElectrodynamicsConfig.INSTANCE.WINDMILL_MAX_AMPERAGE.get() * 120 * 2.25, DisplayUnits.WATT),
		120)).setSeparateStart());
	pageData.add(
		new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.tipminy", 0)).setSeparateStart());
	blankLine();
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.generators.tips").withStyle(ChatFormatting.UNDERLINE))
		.setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.tipidealy", 319))
		.setIndentions(1).setSeparateStart());
	blankLine();
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.generators.upgrades").withStyle(ChatFormatting.UNDERLINE))
		.setSeparateStart());
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.itemName(VoltaicItems.ITEMS_UPGRADE.getValue(SubtypeItemUpgrade.stator)))
		.setIndentions(1).setSeparateStart());

	// Coal Generator
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.itemName(ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.coalgenerator))
			.copy().withStyle(ChatFormatting.BOLD))
		.setCentered().setNewPage());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 10, 32, 32, 32, 2.0F,
		ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.coalgenerator))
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
		    public Object getJeiLookup() {
			return new ItemStack(ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.coalgenerator));
		    }

		}));
	blankLine();
	pageData.add(
		new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.generationbase",
			ChatFormatter.getChatDisplayShort(
				ElectrodynamicsConfig.INSTANCE.COALGENERATOR_AMPERAGE.get() * 120, DisplayUnits.WATT),
			120)).setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.tiptemprange", 27, 2500))
		.setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.tipidealtemp", 2500))
		.setSeparateStart());
	blankLine();
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.generators.fuels").withStyle(ChatFormatting.UNDERLINE))
		.setSeparateStart());
	// The guidebook only opens in-game, so the client level and its synced fuel
	// values always exist at this point (1.21.4 sources burn times from the level).
	FuelValues fuelValues = Minecraft.getInstance().level.fuelValues();
	for (Item item : CoalGeneratorFuelRegister.INSTANCE.getFuels()) {
	    pageData.add(new TextWrapperObject(ElectroTextUtils.itemName(item)).setSeparateStart());
	    pageData.add(new TextWrapperObject(
		    ElectroTextUtils.guidebook("chapter.generators.burntime", ChatFormatter.getChatDisplayShort(
			    new ItemStack(item).getBurnTime(null, fuelValues) / 20.0, DisplayUnits.TIME_SECONDS)))
		    .setIndentions(1).setSeparateStart());
	}

	// Hydroelectric Generator
	pageData.add(new TextWrapperObject(ElectroTextUtils
		.itemName(ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.hydroelectricgenerator)).copy()
		.withStyle(ChatFormatting.BOLD)).setCentered().setNewPage());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 5, 32, 32, 32, 2.0F,
		ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.hydroelectricgenerator))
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
		    public Object getJeiLookup() {
			return new ItemStack(
				ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.hydroelectricgenerator));
		    }

		}));
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.generationbase",
		ChatFormatter.getChatDisplayShort(
			ElectrodynamicsConfig.INSTANCE.HYDROELECTRICGENERATOR_AMPERAGE.get() * 120, DisplayUnits.WATT),
		120)).setSeparateStart());
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.generationupgrade",
		ChatFormatter.getChatDisplayShort(
			ElectrodynamicsConfig.INSTANCE.HYDROELECTRICGENERATOR_AMPERAGE.get() * 120 * 2.25,
			DisplayUnits.WATT),
		120)).setSeparateStart());
	blankLine();
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.generators.upgrades").withStyle(ChatFormatting.UNDERLINE))
		.setSeparateStart());
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.itemName(VoltaicItems.ITEMS_UPGRADE.getValue(SubtypeItemUpgrade.stator)))
		.setIndentions(1).setSeparateStart());

	// Combustion Chamber
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.itemName(ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.combustionchamber))
			.copy().withStyle(ChatFormatting.BOLD))
		.setCentered().setNewPage());
	pageData.add(new ItemWrapperObject(7 + ScreenGuidebook.TEXT_WIDTH / 2 - 16, 5, 32, 32, 32, 2.0F,
		ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.combustionchamber))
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
		    public Object getJeiLookup() {
			return new ItemStack(
				ElectrodynamicsItems.ITEMS_MACHINE.getValue(SubtypeMachine.combustionchamber));
		    }

		}));
	pageData.add(new TextWrapperObject(ElectroTextUtils.guidebook("chapter.generators.generationbase",
		ChatFormatter.getChatDisplayShort(
			ElectrodynamicsConfig.INSTANCE.COMBUSTIONCHAMBER_JOULES_PER_TICK.get() * 20, DisplayUnits.WATT),
		120)).setSeparateStart());
	blankLine();
	pageData.add(new TextWrapperObject(
		ElectroTextUtils.guidebook("chapter.generators.fuels").withStyle(ChatFormatting.UNDERLINE))
		.setSeparateStart());
	for (CombustionFuelSource fuel : CombustionFuelRegister.INSTANCE.getFuels()) {
	    pageData.add(new TextWrapperObject(fuel.getFuels().get(0).getFluid().getFluidType().getDescription())
		    .setSeparateStart());
	    pageData.add(new TextWrapperObject(
		    ElectroTextUtils.guidebook("chapter.generators.combustionchamberburn", fuel.getFuelUsage()))
		    .setIndentions(1).setSeparateStart());
	    pageData.add(new TextWrapperObject(
		    ElectroTextUtils.guidebook("chapter.generators.multiplier", fuel.getPowerMultiplier()))
		    .setIndentions(1).setSeparateStart());
	}

    }

}
