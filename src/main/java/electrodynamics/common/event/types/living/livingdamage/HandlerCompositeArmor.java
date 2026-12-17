package electrodynamics.common.event.types.living.livingdamage;

import java.util.ArrayList;
import java.util.List;

import electrodynamics.prefab.utilities.ElectroEntityUtils;
import electrodynamics.registers.ElectrodynamicsItems;
import electrodynamics.registers.ElectrodynamicsSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import voltaic.common.event.type.AbstractLivingDamageHandler;
import voltaic.registers.VoltaicDataComponentTypes;

public class HandlerCompositeArmor extends AbstractLivingDamageHandler {

    private static final float LETHAL_DAMAGE_AMOUNT = 18.0f;

    // MC 26.1: the ItemStack(Item) constructor reads holder-bound default data
    // components, which are not bound until the first server resource reload -
    // after FMLCommonSetupEvent. These constants only ever feed getItem()
    // identity comparisons, so hold the Items instead of building stacks at
    // class-init time.
    private static final Item[] COMPOSITE_ARMOR = { ElectrodynamicsItems.ITEM_COMPOSITEHELMET.get(),
	    ElectrodynamicsItems.ITEM_COMPOSITECHESTPLATE.get(), ElectrodynamicsItems.ITEM_COMPOSITELEGGINGS.get(),
	    ElectrodynamicsItems.ITEM_COMPOSITEBOOTS.get() };
    private static final Item[] COMBAT_ARMOR = { ElectrodynamicsItems.ITEM_COMBATHELMET.get(),
	    ElectrodynamicsItems.ITEM_COMBATCHESTPLATE.get(), ElectrodynamicsItems.ITEM_COMBATLEGGINGS.get(),
	    ElectrodynamicsItems.ITEM_COMBATBOOTS.get() };

    @Override
    public void handle(LivingDamageEvent.Pre event) {
	if (event.getSource().is(DamageTypes.FALL))
	    return;

	List<ItemStack> armorPieces = new ArrayList<>();
	ElectroEntityUtils.forEachArmorSlot(event.getEntity(), armorPieces::add);

	if (compareArmor(armorPieces, COMPOSITE_ARMOR) || compareArmor(armorPieces, COMBAT_ARMOR)) {
	    ItemStack stack = armorPieces.get(2);
	    int stored = stack.getOrDefault(VoltaicDataComponentTypes.PLATES, 0);
	    if (event.getOriginalDamage() >= LETHAL_DAMAGE_AMOUNT && stored > 0) {
		event.setNewDamage((float) Math.sqrt(event.getOriginalDamage()));
		stack.set(VoltaicDataComponentTypes.PLATES, stored - 1);
		event.getEntity().level().playSound(null, event.getEntity().blockPosition(),
			ElectrodynamicsSounds.SOUND_CERAMICPLATEBREAKING.get(), SoundSource.PLAYERS, 1, 1);
	    }
	}

    }

    private static boolean compareArmor(List<ItemStack> set1, Item[] set2) {
	if (set1.size() >= 3)
	    return set1.get(0).getItem() == set2[3] && set1.get(1).getItem() == set2[2]
		    && set1.get(2).getItem() == set2[1] && set1.get(3).getItem() == set2[0];
	return false;
    }

}
