package electrodynamics.common.item.gear.tools.electric.utils;

import java.util.Locale;

import electrodynamics.Electrodynamics;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

/**
 * Tool configuration for the electric tools.
 *
 * MC 1.21.4 removed the {@code Tier} interface and the {@code Tiers} class;
 * tools are now configured through the {@link ToolMaterial} record, which is
 * applied by the {@code DiggerItem}/{@code SwordItem} constructors. The former
 * enum constants are kept as plain markers that each expose the shared material
 * configuration.
 *
 * Durability stays at 1 like the old {@code getUses()} override: electric tools
 * never take durability damage (their {@code damageItem} returns 0), and the
 * repair tag is intentionally empty so the tools cannot be repaired, matching
 * the old unrepairable behaviour.
 */
@SuppressWarnings("static-method")
public enum ElectricItemTier {
    ELECTRIC_DRILL,
    ELECTRIC_CHAINSAW,
    ELECTRIC_BATON;

    /**
     * Dummy tag that no datapack populates; an empty REPAIRABLE set means "not
     * repairable".
     */
    private static final TagKey<Item> NO_REPAIR = TagKey.create(Registries.ITEM, Electrodynamics.rl("no_repair"));

    private static final ToolMaterial MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1,
	    ToolMaterial.GOLD.speed() * 3.5F, ToolMaterial.IRON.attackDamageBonus() * 1.6F, 5, NO_REPAIR);

    public ToolMaterial material() {
	return MATERIAL;
    }

    public float getSpeed() {
	return MATERIAL.speed();
    }

    public String tag() {
	return name().toLowerCase(Locale.ROOT);
    }

}