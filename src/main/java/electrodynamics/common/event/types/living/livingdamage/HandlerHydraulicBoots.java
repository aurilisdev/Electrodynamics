package electrodynamics.common.event.types.living.livingdamage;

import electrodynamics.registers.ElectrodynamicsItems;
import electrodynamics.registers.ElectrodynamicsSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import voltaic.common.event.type.AbstractLivingDamageHandler;
import voltaic.prefab.utilities.ItemUtils;

public class HandlerHydraulicBoots extends AbstractLivingDamageHandler {

    @Override
    public void handle(LivingDamageEvent.Pre event) {
	LivingEntity entity = event.getEntity();
	if (!event.getSource().is(DamageTypes.FALL))
	    return;
	ItemStack playerBoots = entity.getItemBySlot(EquipmentSlot.FEET);

	if (!ItemUtils.testItems(playerBoots.getItem(), ElectrodynamicsItems.ITEM_HYDRAULICBOOTS.get(),
		ElectrodynamicsItems.ITEM_COMBATBOOTS.get()))
	    return;

	int fluidRequired = (int) Math.log10(event.getOriginalDamage());

	// MC 1.21.9+: item capabilities resolve through ItemAccess; drains run inside a
	// committed root transaction (the old FluidAction.EXECUTE path)
	ResourceHandler<FluidResource> handler = playerBoots.isEmpty() ? null
		: ItemAccess.forStack(playerBoots).getCapability(Capabilities.Fluid.ITEM);

	if (handler == null || handler.getAmountAsLong(0) < fluidRequired)
	    return;

	event.setNewDamage(0);

	if (fluidRequired > 0) {
	    try (Transaction transaction = Transaction.openRoot()) {
		handler.extract(0, handler.getResource(0), fluidRequired, transaction);
		transaction.commit();
	    }
	}

	entity.level().playSound(null, event.getEntity().blockPosition(),
		ElectrodynamicsSounds.SOUND_HYDRAULICBOOTS.get(), SoundSource.PLAYERS, 1, 1);

    }

}
