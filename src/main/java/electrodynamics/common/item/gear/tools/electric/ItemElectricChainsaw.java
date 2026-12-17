package electrodynamics.common.item.gear.tools.electric;

import java.util.List;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import electrodynamics.common.item.gear.tools.electric.utils.ElectricItemTier;
import electrodynamics.prefab.utilities.ElectroTextUtils;
import electrodynamics.registers.ElectrodynamicsItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import voltaic.api.creativetab.CreativeTabSupplier;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.api.item.IItemElectric;
import voltaic.prefab.item.ElectricItemProperties;
import voltaic.prefab.utilities.VoltaicTextUtils;

public class ItemElectricChainsaw extends Item implements IItemElectric, CreativeTabSupplier {

    private final ElectricItemProperties properties;
    private final Holder<CreativeModeTab> creativeTab;

    public ItemElectricChainsaw(ElectricItemProperties properties, Holder<CreativeModeTab> creativeTab) {
	super(properties.tool(ElectricItemTier.ELECTRIC_CHAINSAW.material(), BlockTags.MINEABLE_WITH_AXE, 4, -2.4F,
		0.0F));
	this.properties = properties;
	this.creativeTab = creativeTab;
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
	return true;
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity,
	    Consumer<Item> onBroken) {
	return 0;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
	return !oldStack.is(newStack.getItem());
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {

    }

    @Override
    public void addCreativeModeItems(CreativeModeTab group, List<ItemStack> items) {

	ItemStack empty = new ItemStack(this);
	IItemElectric.setEnergyStored(empty, 0);
	items.add(empty);

	ItemStack charged = new ItemStack(this);
	IItemElectric.setEnergyStored(charged, getMaximumCapacity(charged));
	items.add(charged);

    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
	if (getJoulesStored(stack) < properties.extract.getJoules())
	    return 0;

	if (state.is(BlockTags.LOGS))
	    return ElectricItemTier.ELECTRIC_CHAINSAW.getSpeed();

	return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level worldIn, BlockState state, BlockPos pos,
	    LivingEntity entityLiving) {
	extractPower(stack, properties.extract.getJoules(), false);
	return super.mineBlock(stack, worldIn, state, pos, entityLiving);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {

    }

    @Override
    public int getBarWidth(ItemStack stack) {
	return (int) Math.round(13.0f * getJoulesStored(stack) / getMaximumCapacity(stack));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
	return getJoulesStored(stack) < getMaximumCapacity(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
	    Consumer<Component> tooltip, TooltipFlag flagIn) {
	super.appendHoverText(stack, context, display, tooltip, flagIn);
	tooltip.accept(
		ElectroTextUtils
			.tooltip("item.electric.info",
				VoltaicTextUtils.ratio(
					ChatFormatter.getChatDisplayShort(getJoulesStored(stack), DisplayUnits.JOULES),
					ChatFormatter.getChatDisplayShort(getMaximumCapacity(stack),
						DisplayUnits.JOULES))
					.withStyle(ChatFormatting.GRAY))
			.withStyle(ChatFormatting.DARK_GRAY));
	tooltip.accept(ElectroTextUtils.tooltip("item.electric.voltage",
		ChatFormatter.getChatDisplayShort(properties.receive.getVoltage(), DisplayUnits.VOLTAGE)
			.withStyle(ChatFormatting.GRAY))
		.withStyle(ChatFormatting.DARK_GRAY));
	ElectroTextUtils.addBatteryTooltip(stack, context, tooltip);
    }

    @Override
    public ElectricItemProperties getElectricProperties() {
	return properties;
    }

    @Override
    public Item getDefaultStorageBattery() {
	return ElectrodynamicsItems.ITEM_BATTERY.get();
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action,
	    Player player, SlotAccess access) {

	if (!IItemElectric.overrideOtherStackedOnMe(stack, other, slot, action, player, access))
	    return IItemElectric.overrideOtherStackedOnMe(stack, other, slot, action, player, access);

	return true;

    }

    @Override
    public boolean isAllowedInCreativeTab(CreativeModeTab tab) {
	return creativeTab.value() == tab;
    }

    @Override
    public boolean hasCreativeTab() {
	return true;
    }

    @Override
    public boolean canPerformAction(ItemInstance stack, ItemAbility ability) {
	// MC 26.1: IItemExtension#canPerformAction now receives an ItemInstance; the
	// energy check reads components off the concrete stack, which in practice is
	// always the case (ItemStack implements ItemInstance).
	return stack instanceof ItemStack itemStack && getJoulesStored(itemStack) >= properties.extract.getJoules()
		&& (ItemAbilities.DEFAULT_AXE_ACTIONS.contains(ability)
			|| ItemAbilities.DEFAULT_SHEARS_ACTIONS.contains(ability));
    }

}
