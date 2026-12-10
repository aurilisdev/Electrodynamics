package electrodynamics.prefab.utilities;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * 1.21.5 moved worn equipment out of {@code Inventory} and into the
 * {@code EntityEquipment} component, removing both
 * {@code LivingEntity#getArmorSlots()} and the public {@code Inventory#armor}
 * list. Armor is now read one {@link EquipmentSlot} at a time.
 * <p>
 * These helpers restore the old "every worn armor piece" view so call sites
 * keep working unchanged.
 */
public final class ElectroEntityUtils {

    private static final EquipmentSlot[] ARMOR_SLOTS = { EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST,
	    EquipmentSlot.HEAD };

    private ElectroEntityUtils() {
    }

    /**
     * Runs {@code action} once per worn armor piece, in feet, legs, chest, helmet
     * order.
     */
    public static void forEachArmorSlot(LivingEntity entity, Consumer<ItemStack> action) {
	for (EquipmentSlot slot : ARMOR_SLOTS)
	    action.accept(entity.getItemBySlot(slot));
    }

    /**
     * A snapshot of the worn armor pieces, indexed feet, legs, chest, helmet like
     * the old list was.
     */
    public static List<ItemStack> armorStacks(LivingEntity entity) {
	List<ItemStack> stacks = new ArrayList<>(ARMOR_SLOTS.length);
	forEachArmorSlot(entity, stacks::add);
	return stacks;
    }

}