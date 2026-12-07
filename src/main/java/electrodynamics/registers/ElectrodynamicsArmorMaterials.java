package electrodynamics.registers;

import java.util.Map;

import electrodynamics.Electrodynamics;
import electrodynamics.common.item.gear.armor.types.ItemCombatArmor;
import electrodynamics.common.item.gear.armor.types.ItemCompositeArmor;
import electrodynamics.common.item.gear.armor.types.ItemHydraulicBoots;
import electrodynamics.common.item.gear.armor.types.ItemJetpack;
import electrodynamics.common.item.gear.armor.types.ItemNightVisionGoggles;
import electrodynamics.common.item.gear.armor.types.ItemRubberArmor;
import electrodynamics.common.item.gear.armor.types.ItemServoLeggings;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

public class ElectrodynamicsArmorMaterials {

    // 1.21.4: ArmorMaterial is a data record now. Per-item model textures no longer
    // belong
    // here (the old Layer list is gone); the custom armor visuals are bound through
    // the
    // IClientItemExtensions.getArmorTexture hook in ElectrodynamicsClientRegister
    // instead,
    // so every material simply reuses a vanilla non-dyeable equipment asset for
    // layer/tint.
    // Repair tags: an unknown tag resolves to no items, matching the old
    // Ingredient.EMPTY /
    // setNoRepair() behaviour (the armor was unrepairable before 1.21.4 as well).
    private static final ResourceKey<EquipmentAsset> LAYER_ASSET = EquipmentAssets.IRON;

    private static final TagKey<net.minecraft.world.item.Item> NO_REPAIR = TagKey
	    .create(net.minecraft.core.registries.Registries.ITEM, Electrodynamics.rl("no_repair"));

    // Durability: per-type values are ArmorType.unitDurability * base. The old
    // custom
    // material carried no durability at all (most armor was unbreakable), so the
    // base is 0,
    // except composite armor which was registered with an explicit durability(2000)
    // - base
    // 125 reproduces exactly 2000 for the chestplate and ~1375-1995 for the other
    // types.
    //
    // Enchantment value: the old materials used 0 (effectively unenchantable). MC
    // 1.21.4
    // builds the item properties through ArmorMaterial.humanoidProperties, which
    // always
    // applies an Enchantable component and rejects values <= 0, so 1 is used as the
    // closest equivalent - it keeps enchantment-table levels minimal.
    public static final ArmorMaterial COMPOSITE_ARMOR = register("composite_armor", ItemCompositeArmor.DEFENSE_MAP, 125,
	    1, 2.0F, 4.0F, ElectrodynamicsSounds.SOUND_EQUIPHEAVYARMOR);
    public static final ArmorMaterial COMBAT_ARMOR = register("combat_armor", ItemCombatArmor.DEFENSE_MAP, 0, 1, 2.0F,
	    4.0F, ElectrodynamicsSounds.SOUND_EQUIPHEAVYARMOR);

    public static final ArmorMaterial NVGS = register("nvgs", ItemNightVisionGoggles.DEFENSE_MAP, 0, 1, 0, 0,
	    SoundEvents.ARMOR_EQUIP_IRON);

    public static final ArmorMaterial JETPACK = register("jetpack", ItemJetpack.DEFENSE_MAP, 0, 1, 0, 0,
	    SoundEvents.ARMOR_EQUIP_IRON);

    public static final ArmorMaterial SERVO_LEGGINGS = register("server_leggings", ItemServoLeggings.DEFENSE_MAP, 0, 1,
	    0, 0, SoundEvents.ARMOR_EQUIP_IRON);

    public static final ArmorMaterial HYDRAULIC_BOOTS = register("hydraulic_boots", ItemHydraulicBoots.DEFENSE_MAP, 0,
	    1, 0, 0, SoundEvents.ARMOR_EQUIP_IRON);

    // Rubber armor used insulation as a repair ingredient; the dedicated tag is
    // emitted by
    // datagen (see the repair tag pass) so anvil behaviour stays equivalent. Rubber
    // boots
    // were registered with durability(100000); ArmorType.BOOTS multiplies by 13, so
    // the
    // closest base is 7692 (99996). The per-item properties value can no longer
    // override
    // the material in 1.21.4.
    private static final TagKey<net.minecraft.world.item.Item> RUBBER_REPAIR = TagKey
	    .create(net.minecraft.core.registries.Registries.ITEM, Electrodynamics.rl("insulation_repair"));

    public static final ArmorMaterial RUBBER_BOOTS = registerRubber("rubber_boots", ItemRubberArmor.DEFENSE_MAP,
	    SoundEvents.ARMOR_EQUIP_LEATHER);

    private static ArmorMaterial register(String name, Map<ArmorType, Integer> slotMap, int durability,
	    int enchantValue, float toughness, float knockbackResistance, Holder<SoundEvent> sound) {
	return new ArmorMaterial(durability, slotMap, enchantValue, sound, toughness, knockbackResistance, NO_REPAIR,
		LAYER_ASSET);
    }

    private static ArmorMaterial registerRubber(String name, Map<ArmorType, Integer> slotMap,
	    Holder<SoundEvent> sound) {
	// enchantment value 1: see the note on the other materials above
	return new ArmorMaterial(7692, slotMap, 1, sound, 0, 0, RUBBER_REPAIR, LAYER_ASSET);
    }

}
