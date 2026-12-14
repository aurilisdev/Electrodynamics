package electrodynamics.common.item;

import java.util.ArrayList;
import java.util.List;

import electrodynamics.Electrodynamics;
import electrodynamics.common.item.subtype.SubtypeCeramic;
import electrodynamics.prefab.utilities.ElectroEntityUtils;
import electrodynamics.registers.ElectrodynamicsCreativeTabs;
import electrodynamics.registers.ElectrodynamicsItems;
import electrodynamics.registers.ElectrodynamicsSounds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import voltaic.common.item.ItemVoltaic;
import voltaic.prefab.utilities.ItemUtils;
import voltaic.registers.VoltaicDataComponentTypes;

public class ItemCeramic extends ItemVoltaic {
    public SubtypeCeramic subtype;

    public ItemCeramic(SubtypeCeramic subtype) {
	// MC 1.21.4: items need their registry key on the properties for description
	// and model lookups;
	// the registration name is the subtype tag
	super(new Item.Properties().stacksTo(64)
		.setId(ResourceKey.create(Registries.ITEM, Electrodynamics.rl(subtype.tag()))),
		ElectrodynamicsCreativeTabs.MAIN);
	this.subtype = subtype;
    }

    @Override
    public InteractionResult use(Level world, Player player, InteractionHand hand) {

	ItemStack handStack = player.getItemInHand(hand);

	if (world.isClientSide() || !ItemUtils.testItems(handStack.getItem(),
		ElectrodynamicsItems.ITEMS_CERAMIC.getValue(SubtypeCeramic.plate)))
	    return InteractionResult.PASS;

	List<ItemStack> armorPieces = new ArrayList<>();
	ElectroEntityUtils.forEachArmorSlot(player, armorPieces::add);

	ItemStack chestplate = armorPieces.get(2);
	if (chestplate.getItem() == ElectrodynamicsItems.ITEM_COMPOSITECHESTPLATE.get()
		|| chestplate.getItem() == ElectrodynamicsItems.ITEM_COMBATCHESTPLATE.get()) {
	    int stored = chestplate.getOrDefault(VoltaicDataComponentTypes.PLATES, 0);
	    if (stored < 2) {
		world.playSound(null, player.getOnPos(), ElectrodynamicsSounds.SOUND_CERAMICPLATEADDED.get(),
			SoundSource.PLAYERS, 1.0F, 1.0F);
		chestplate.set(VoltaicDataComponentTypes.PLATES, stored + 1);
		if (!player.isCreative()) {
		    handStack.shrink(1);
		    player.setItemInHand(hand, handStack);
		}
	    }

	}
	return InteractionResult.PASS;
    }

}
