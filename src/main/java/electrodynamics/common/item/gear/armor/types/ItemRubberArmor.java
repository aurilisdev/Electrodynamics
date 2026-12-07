package electrodynamics.common.item.gear.armor.types;

import java.util.EnumMap;

import electrodynamics.Electrodynamics;
import electrodynamics.registers.ElectrodynamicsArmorMaterials;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.equipment.ArmorType;
import voltaic.common.item.gear.ItemVoltaicArmor;

public class ItemRubberArmor extends ItemVoltaicArmor {

    public static final EnumMap<ArmorType, Integer> DEFENSE_MAP = Util.make(new EnumMap<>(ArmorType.class), map -> {
	map.put(ArmorType.HELMET, 0);
	map.put(ArmorType.CHESTPLATE, 0);
	map.put(ArmorType.LEGGINGS, 0);
	map.put(ArmorType.BOOTS, 2);
    });

    public static final ResourceLocation ARMOR_TEXTURE_LOCATION = Electrodynamics
	    .rl("textures/model/armor/rubberarmor.png");

    public ItemRubberArmor(ArmorType type, Properties properties, Holder<CreativeModeTab> creativeTab) {
	super(ElectrodynamicsArmorMaterials.RUBBER_BOOTS, type, properties, creativeTab);
    }

    /*
     * public enum ArmorMaterialRubber implements ArmorMaterial { rubber;
     * 
     * @Override public int getEnchantmentValue() { return 0; }
     * 
     * @Override public SoundEvent getEquipSound() { return
     * SoundEvents.ARMOR_EQUIP_LEATHER; }
     * 
     * @Override public Ingredient getRepairIngredient() { return
     * Ingredient.of(ElectrodynamicsItems.ITEM_INSULATION.get()); }
     * 
     * @Override public String getName() { return super.name(); }
     * 
     * @Override public float getToughness() { return 0; }
     * 
     * @Override public float getKnockbackResistance() { return 0; }
     * 
     * @Override public int getDurabilityForType(Type pType) { return 100000; }
     * 
     * @Override public int getDefenseForType(Type pType) { return 2; }
     * 
     * }
     * 
     */
}
