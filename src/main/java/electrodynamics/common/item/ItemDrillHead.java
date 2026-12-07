package electrodynamics.common.item;

import java.util.ArrayList;
import java.util.List;

import electrodynamics.Electrodynamics;
import electrodynamics.common.item.subtype.SubtypeDrillHead;
import electrodynamics.registers.ElectrodynamicsCreativeTabs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import voltaic.common.item.ItemVoltaic;

public class ItemDrillHead extends ItemVoltaic {

    private static final List<ItemDrillHead> HEADS = new ArrayList<>();

    public SubtypeDrillHead head;

    public ItemDrillHead(SubtypeDrillHead head) {
	// MC 1.21.4: items need their registry key on the properties for description
	// and model lookups;
	// the registration name is the subtype tag
	super(new Item.Properties().durability(head.durability).durability(head.durability)
		.rarity(head.isUnbreakable ? Rarity.UNCOMMON : Rarity.COMMON)
		.setId(ResourceKey.create(Registries.ITEM, Electrodynamics.rl(head.tag()))),
		ElectrodynamicsCreativeTabs.MAIN);
	this.head = head;
	HEADS.add(this);
    }

// PARKED: RegisterColorHandlersEvent.Item was removed in NeoForge 21.4 (MC 1.21.4).
// Item tinting is now data-driven via net.minecraft.client.color.item.ItemTintSource;
// per-layer (index) tints have no direct equivalent. Redesign needed: custom
// ItemTintSource + client item model wiring + runtime verification.
//    @EventBusSubscriber(value = Dist.CLIENT, modid = Electrodynamics.ID)
//    private static class ColorHandler {

//	@SubscribeEvent
//	public static void registerColoredBlocks(RegisterColorHandlersEvent.Item event) {
//	    HEADS.forEach(item -> event.register((stack, index) -> item.head.color.color(), item));
//	}

//    }
}
