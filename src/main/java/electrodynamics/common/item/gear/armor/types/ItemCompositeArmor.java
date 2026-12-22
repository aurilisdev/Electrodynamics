package electrodynamics.common.item.gear.armor.types;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import electrodynamics.Electrodynamics;
import electrodynamics.prefab.utilities.ElectroTextUtils;
import electrodynamics.registers.ElectrodynamicsArmorMaterials;
import electrodynamics.registers.ElectrodynamicsCreativeTabs;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.Level;
import voltaic.common.item.gear.ItemVoltaicArmor;
import voltaic.registers.VoltaicDataComponentTypes;

public class ItemCompositeArmor extends ItemVoltaicArmor {

    public static final EnumMap<ArmorType, Integer> DEFENSE_MAP = Util.make(new EnumMap<>(ArmorType.class), map -> {
	map.put(ArmorType.HELMET, 6);
	map.put(ArmorType.CHESTPLATE, 12);
	map.put(ArmorType.LEGGINGS, 16);
	map.put(ArmorType.BOOTS, 6);
    });

    public static final Identifier ARMOR_TEXTURE_LOCATION = Electrodynamics
	    .rl("textures/model/armor/compositearmor.png");

    public ItemCompositeArmor(ArmorType slot, String name) {
	super(ElectrodynamicsArmorMaterials.COMPOSITE_ARMOR, slot,
		// 1.21.4: setNoRepair() removed; the material's empty repair tag makes the
		// armor
		// unrepairable, and durability now scales per type from the material record.
		// Items need their registry key on the properties for description and model
		// lookups.
		new Item.Properties().stacksTo(1).fireResistant().durability(2000)
			.setId(ResourceKey.create(Registries.ITEM, Electrodynamics.rl(name))),
		ElectrodynamicsCreativeTabs.MAIN);
    }

    @Override
    public void addCreativeModeItems(CreativeModeTab group, List<ItemStack> items) {
	super.addCreativeModeItems(group, items);

	if (getEquipmentSlot() == EquipmentSlot.CHEST) {
	    ItemStack filled = new ItemStack(this);
	    filled.set(VoltaicDataComponentTypes.PLATES, 2);
	    items.add(filled);
	}

    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity,
	    Consumer<ItemStack> onBroken) {
	return 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
	    Consumer<Component> tooltip, TooltipFlag flagIn) {
	super.appendHoverText(stack, context, display, tooltip, flagIn);
	if (((ItemVoltaicArmor) stack.getItem()).getEquipmentSlot() == EquipmentSlot.CHEST) {
	    staticAppendHoverText(stack, context, tooltip, flagIn);
	}
    }

    protected static void staticAppendHoverText(ItemStack stack, TooltipContext context, Consumer<Component> tooltip,
	    TooltipFlag flagIn) {
	tooltip.accept(ElectroTextUtils
		.tooltip("ceramicplatecount",
			Component.translatable(stack.getOrDefault(VoltaicDataComponentTypes.PLATES, 0) + ""))
		.withStyle(ChatFormatting.AQUA));
    }

    @Override
    public void onWearingTick(ItemStack stack, Level level, Player player, @Nullable EquipmentSlot slot) {
	super.onWearingTick(stack, level, player, slot);
	player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20));
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
	return !oldStack.is(newStack.getItem());
    }

    /*
     * @Override public String getArmorTexture(ItemStack stack, Entity entity,
     * EquipmentSlot slot, String type) { return ARMOR_TEXTURE_LOCATION; }
     * 
     * public enum CompositeArmor implements ICustomArmor {
     * COMPOSITE_ARMOR(References.ID + ":composite", new int[] { 6, 12, 16, 6 },
     * 2.0f);
     * 
     * private final String name; private final int[] damageReductionAmountArray;
     * private final float toughness;
     * 
     * // Constructor CompositeArmor(String name, int[] damageReductionAmountArray,
     * float toughness) { this.name = name; this.damageReductionAmountArray =
     * damageReductionAmountArray; this.toughness = toughness; }
     * 
     * @Override public SoundEvent getEquipSound() { return
     * ElectrodynamicsSounds.SOUND_EQUIPHEAVYARMOR.get(); }
     * 
     * @Override public String getName() { return name; }
     * 
     * @Override public float getToughness() { return toughness; }
     * 
     * @Override public float getKnockbackResistance() { return 4; }
     * 
     * @Override public int getDurabilityForType(Type type) { return 2000; }
     * 
     * @Override public int getDefenseForType(Type type) { return
     * damageReductionAmountArray[type.ordinal()]; }
     * 
     * }
     * 
     */
}
