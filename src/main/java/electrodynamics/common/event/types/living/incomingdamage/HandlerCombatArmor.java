package electrodynamics.common.event.types.living.incomingdamage;

import java.util.ArrayList;
import java.util.List;

import electrodynamics.prefab.utilities.ElectroEntityUtils;
import electrodynamics.registers.ElectrodynamicsItems;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import voltaic.api.gas.GasStack;
import voltaic.common.event.type.AbstractIncomingDamageHandler;
import voltaic.registers.VoltaicDataComponentTypes;

public class HandlerCombatArmor extends AbstractIncomingDamageHandler {

    // MC 26.1: the ItemStack(Item) constructor reads holder-bound default data
    // components, which are not bound until the first server resource reload -
    // after FMLCommonSetupEvent. These constants only ever feed getItem()
    // identity comparisons, so hold the Items instead of building stacks at
    // class-init time.
    private static final Item[] COMBAT_ARMOR = { ElectrodynamicsItems.ITEM_COMBATHELMET.get(),
	    ElectrodynamicsItems.ITEM_COMBATCHESTPLATE.get(), ElectrodynamicsItems.ITEM_COMBATLEGGINGS.get(),
	    ElectrodynamicsItems.ITEM_COMBATBOOTS.get() };

    @Override
    public void handle(LivingIncomingDamageEvent event) {

	if (!event.getSource().is(DamageTypeTags.IS_FIRE))
	    return;

	List<ItemStack> armorPieces = new ArrayList<>();
	ElectroEntityUtils.forEachArmorSlot(event.getEntity(), armorPieces::add);

	if (!compareArmor(armorPieces, COMBAT_ARMOR))
	    return;

	GasStack gas = armorPieces.get(1).getOrDefault(VoltaicDataComponentTypes.GAS_STACK, GasStack.EMPTY);

	if (gas.isEmpty())
	    return;

	gas.shrink(1);

	armorPieces.get(1).set(VoltaicDataComponentTypes.GAS_STACK, gas.copy());

	event.setCanceled(true);

    }

    private static boolean compareArmor(List<ItemStack> set1, Item[] set2) {
	if (set1.size() >= 3)
	    return set1.get(0).getItem() == set2[3] && set1.get(1).getItem() == set2[2]
		    && set1.get(2).getItem() == set2[1] && set1.get(3).getItem() == set2[0];
	return false;
    }
}
