package electrodynamics.common.item.gear.armor.types;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import electrodynamics.Electrodynamics;
import electrodynamics.client.keys.KeyBinds;
import electrodynamics.common.packet.types.client.PacketRenderJetpackParticles;
import electrodynamics.common.packet.types.server.PacketJetpackFlightServer;
import electrodynamics.prefab.utilities.ElectroTextUtils;
import electrodynamics.registers.ElectrodynamicsArmorMaterials;
import electrodynamics.registers.ElectrodynamicsCreativeTabs;
import electrodynamics.registers.ElectrodynamicsGases;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;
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
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.api.gas.Gas;
import voltaic.api.gas.GasAction;
import voltaic.api.gas.GasStack;
import voltaic.api.gas.IGasHandlerItem;
import voltaic.common.item.gear.ItemVoltaicArmor;
import voltaic.prefab.utilities.VoltaicTextUtils;
import voltaic.registers.VoltaicCapabilities;
import voltaic.registers.VoltaicDataComponentTypes;

public class ItemJetpack extends ItemVoltaicArmor {

    // public static final Fluid EMPTY_FLUID = Fluids.EMPTY;

    public static final EnumMap<ArmorType, Integer> DEFENSE_MAP = Util.make(new EnumMap<>(ArmorType.class), map -> {
	map.put(ArmorType.HELMET, 0);
	map.put(ArmorType.CHESTPLATE, 1);
	map.put(ArmorType.LEGGINGS, 0);
	map.put(ArmorType.BOOTS, 0);
    });

    public static final int MAX_CAPACITY = 30000;

    public static final int USAGE_PER_TICK = 1;
    public static final double VERT_SPEED_INCREASE = 0.5;
    public static final double TERMINAL_VERTICAL_VELOCITY = 1;
    public static final int MAX_PRESSURE = 4;
    public static final int MAX_TEMPERATURE = Gas.ROOM_TEMPERATURE;

    public static final Identifier ARMOR_TEXTURE_LOCATION = Electrodynamics
	    .rl("textures/model/armor/jetpack.png");

    public static final float OFFSET = 0.1F;

    public static final String DELTA_Y_KEY = "prevdeltay";
    public static final String WAS_HURT_KEY = "washurt";

    public ItemJetpack(String name) {
	// GLIDER: 1.21.4 replacement for the removed canElytraFly hook - the marker
	// component on
	// a matching EQUIPPABLE slot is what lets LivingEntity.canGlide() accept this
	// item.
	// MC 1.21.4: items need their registry key on the properties for description
	// and model lookups.
	super(ElectrodynamicsArmorMaterials.JETPACK, ArmorType.CHESTPLATE,
		new Item.Properties().stacksTo(1).component(DataComponents.GLIDER, Unit.INSTANCE)
			.setId(ResourceKey.create(Registries.ITEM, Electrodynamics.rl(name))),
		ElectrodynamicsCreativeTabs.MAIN);
    }

    @Override
    public void addCreativeModeItems(CreativeModeTab tab, List<ItemStack> items) {
	super.addCreativeModeItems(tab, items);
	ItemStack full = new ItemStack(this);

	IGasHandlerItem handler = full.getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM);

	if (handler == null)
	    return;

	GasStack gas = new GasStack(ElectrodynamicsGases.HYDROGEN.value(), MAX_CAPACITY, Gas.ROOM_TEMPERATURE,
		Gas.PRESSURE_AT_SEA_LEVEL);

	handler.fill(gas, GasAction.EXECUTE);

	items.add(full);

    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
	    Consumer<Component> tooltip, TooltipFlag flagIn) {
	staticAppendHoverText(stack, context, tooltip, flagIn);
	super.appendHoverText(stack, context, display, tooltip, flagIn);
    }

    public static void staticAppendHoverText(ItemStack stack, TooltipContext context, Consumer<Component> tooltips,
	    TooltipFlag flagIn) {

	IGasHandlerItem handler = stack.getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM);

	if (handler != null) {

	    GasStack gas = handler.getGasInTank(0);
	    // tooltips.accept(gas.getGas().getDescription());
	    if (gas.isEmpty()) {
		tooltips.accept(VoltaicTextUtils
			.ratio(Component.literal("0"), ChatFormatter.formatFluidMilibuckets(MAX_CAPACITY))
			.withStyle(ChatFormatting.GRAY));
	    } else {
		tooltips.accept(
			VoltaicTextUtils
				.ratio(ChatFormatter.formatFluidMilibuckets(gas.getAmount()),
					ChatFormatter.formatFluidMilibuckets(MAX_CAPACITY))
				.withStyle(ChatFormatting.GRAY));
		tooltips.accept(ChatFormatter.getChatDisplayShort(gas.getTemperature(), DisplayUnits.TEMPERATURE_KELVIN)
			.withStyle(ChatFormatting.GRAY));
		tooltips.accept(ChatFormatter.getChatDisplayShort(gas.getPressure(), DisplayUnits.PRESSURE_ATM)
			.withStyle(ChatFormatting.GRAY));
	    }

	}

	if (Minecraft.getInstance().hasShiftDown()) {
	    tooltips.accept(ElectroTextUtils
		    .tooltip("maxpressure", ChatFormatter.getChatDisplayShort(MAX_PRESSURE, DisplayUnits.PRESSURE_ATM))
		    .withStyle(ChatFormatting.GRAY));
	    tooltips.accept(ElectroTextUtils
		    .tooltip("maxtemperature",
			    ChatFormatter.getChatDisplayShort(MAX_TEMPERATURE, DisplayUnits.TEMPERATURE_KELVIN))
		    .withStyle(ChatFormatting.GRAY));
	}
	// cheesing sync issues one line of code at a time
	tooltips.accept(getModeText(stack.getOrDefault(VoltaicDataComponentTypes.MODE, 0)));
    }

    public static Component getModeText(int mode) {
	return switch (mode) {
	case 0 -> ElectroTextUtils.tooltip("jetpack.mode").withStyle(ChatFormatting.DARK_GRAY)
		.append(ElectroTextUtils.tooltip("jetpack.moderegular").withStyle(ChatFormatting.GREEN));
	case 1 -> ElectroTextUtils.tooltip("jetpack.mode").withStyle(ChatFormatting.DARK_GRAY)
		.append(ElectroTextUtils.tooltip("jetpack.modehover").withStyle(ChatFormatting.AQUA));
	case 2 -> ElectroTextUtils.tooltip("jetpack.mode").withStyle(ChatFormatting.DARK_GRAY)
		.append(ElectroTextUtils.tooltip("jetpack.modeelytra").withStyle(ChatFormatting.YELLOW));
	case 3 -> ElectroTextUtils.tooltip("jetpack.mode").withStyle(ChatFormatting.DARK_GRAY)
		.append(ElectroTextUtils.tooltip("jetpack.modeoff").withStyle(ChatFormatting.RED));
	default -> Component.empty();
	};
    }

    @Override
    public void onWearingTick(ItemStack stack, Level level, Player player, @Nullable EquipmentSlot slot) {
	super.onWearingTick(stack, level, player, slot);
	wearingTick(stack, level, player, OFFSET, false);
	glideTick(stack, level, player);
    }

    public static void wearingTick(ItemStack stack, Level world, Player player, float particleZ, boolean isCombat) {
	if (!world.isClientSide()) {
	    if (!stack.getOrDefault(VoltaicDataComponentTypes.USED, false))
		return;

	    drainHydrogen(stack);
	    PacketDistributor.sendToPlayer((ServerPlayer) player,
		    new PacketRenderJetpackParticles(player.getUUID(), isCombat));
	    player.resetFallDistance();
	    return;
	}

	if (!(stack.getItem() instanceof ItemVoltaicArmor item) || item.getEquipmentSlot() != EquipmentSlot.CHEST) {
	    sendPacket(player, false, player.getDeltaMovement().y);
	    return;
	}

	IGasHandlerItem handler = stack.getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM);

	if (handler == null) {
	    sendPacket(player, false, player.getDeltaMovement().y);
	    return;
	}

	GasStack gas = handler.getGasInTank(0);

	if (gas.getAmount() < ItemJetpack.USAGE_PER_TICK) {
	    sendPacket(player, false, player.getDeltaMovement().y);
	    return;
	}

	int mode = stack.getOrDefault(VoltaicDataComponentTypes.MODE, 0);
	int pressure = gas.getPressure();
	boolean isDown = KeyBinds.jetpackAscend.isDown();

	if (mode == 0 && isDown) {
	    double deltaY = moveWithJetpack(ItemJetpack.VERT_SPEED_INCREASE,
		    ItemJetpack.TERMINAL_VERTICAL_VELOCITY * pressure, player, stack);

	    renderClientParticles(world, player, particleZ);
	    sendPacket(player, true, deltaY);
	    return;
	}

	if (mode == 1 && isDown) {
	    double deltaY = moveWithJetpack(ItemJetpack.VERT_SPEED_INCREASE / 2.0 * pressure,
		    ItemJetpack.TERMINAL_VERTICAL_VELOCITY / 2.0 * pressure, player, stack);

	    renderClientParticles(world, player, particleZ);
	    sendPacket(player, true, deltaY);
	    return;
	}

	if (mode == 1 && player.getBlockStateOn().isAir()) {
	    double deltaY = hoverWithJetpack(pressure, player, stack);

	    renderClientParticles(world, player, particleZ);
	    sendPacket(player, true, deltaY);
	    return;
	}

	if (mode == 2 && isDown) {
	    double deltaY = moveWithJetpack(ItemJetpack.VERT_SPEED_INCREASE / 4.0 * pressure,
		    ItemJetpack.TERMINAL_VERTICAL_VELOCITY / 4.0 * pressure, player, stack);

	    sendPacket(player, true, deltaY);
	    return;
	}

	sendPacket(player, false, player.getDeltaMovement().y);
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity,
	    Consumer<ItemStack> onBroken) {
	return 0;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
	return staticIsBarVisible(stack);
    }

    public static boolean staticIsBarVisible(ItemStack stack) {

	IGasHandlerItem handler = stack.getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM);

	if (handler == null)
	    return false;

	return !handler.getGasInTank(0).isEmpty();

    }

    @Override
    public int getBarWidth(ItemStack stack) {
	return staticGetBarWidth(stack);
    }

    public static int staticGetBarWidth(ItemStack stack) {

	IGasHandlerItem handler = stack.getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM);

	if (handler == null)
	    return 13;

	return (int) (13.0 * handler.getGasInTank(0).getAmount() / handler.getTankCapacity(0));

    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
	return !oldStack.is(newStack.getItem());
    }

    public static Predicate<GasStack> getGasValidator() {
	return gas -> gas.getGas().equals(ElectrodynamicsGases.HYDROGEN.value());
    }

    /**
     * 1.21.4: NeoForge's canElytraFly/elytraFlightTick item hooks were removed;
     * gliding is now enabled per item via the GLIDER data component (added to these
     * properties), and the old per-flight tick counter no longer exists. This runs
     * from onWearingTick while equipped: the mode/gas gating that canElytraFly
     * applied is enforced here by cancelling an invalid glide, and the game event /
     * hydrogen drain keep their old every-10/20-tick cadence, now aligned to the
     * entity tick count instead of a per-session counter.
     */
    public static void glideTick(ItemStack stack, Level level, Player player) {
	if (level.isClientSide() || !player.isFallFlying())
	    return;

	if (!staticCanElytraFly(stack, player)) {
	    player.stopFallFlying();
	    return;
	}

	int tick = player.tickCount;
	if (tick % 10 == 0) {
	    if (tick % 20 == 0) {
		drainHydrogen(stack);
	    }
	    player.gameEvent(net.minecraft.world.level.gameevent.GameEvent.ELYTRA_GLIDE);
	}
    }

    public static boolean staticCanElytraFly(ItemStack stack, LivingEntity entity) {
	int mode = stack.getOrDefault(VoltaicDataComponentTypes.MODE, 0);

	if (mode != 2)
	    return false;

	IGasHandlerItem handler = stack.getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM);

	if (handler == null)
	    return false;

	return handler.getGasInTank(0).getAmount() >= ItemJetpack.USAGE_PER_TICK;

    }

    protected static double moveWithJetpack(double speed, double termVelocity, Player player, ItemStack jetpack) {

	Vec3 movement = player.getDeltaMovement();

	// if (player.hasImpulse && wasEntityHurt(jetpack)) {
	// movement = new Vec3(movement.x, getPrevDeltaY(jetpack), movement.z);
	// }

	double newY = Math.min(movement.y + speed, termVelocity);
	Vec3 currMovement = new Vec3(movement.x, newY, movement.z);

	player.setDeltaMovement(currMovement);
	player.resetFallDistance();
	// we keep track of the previous delta y for impulses
	return currMovement.y;
    }

    protected static double hoverWithJetpack(double multiplier, Player player, ItemStack jetpack) {

	Vec3 movement = player.getDeltaMovement();

	// TODO(1.21.11-open-question): MC 1.21.11 removed Player#hasImpulse; the new
	// impulse-context API only tracks explosion knockback. hurtTime > 0 keeps the
	// "recently struck" half of the old condition (a hit applies both damage and
	// knockback). Verify in game: take a hit while jetpack-hovering - vertical motion
	// should still be suppressed as before.
	if (player.hurtTime > 0 && wasEntityHurt(jetpack)) {
	    movement = new Vec3(movement.x, getPrevDeltaY(jetpack), movement.z);
	}

	if (player.isShiftKeyDown()) {
	    movement = new Vec3(movement.x, -0.3 * multiplier, movement.z);
	} else {
	    movement = new Vec3(movement.x, 0, movement.z);
	}
	player.setDeltaMovement(movement);
	player.resetFallDistance();
	// we keep track of the previous delta y for impulses
	return movement.y;
    }

    public static void renderClientParticles(Level world, Player player, float particleZ) {
	Vec3 worldPosition = player.position();
	float rad = (float) (processDeg(player.yBodyRot) / 180.0F * Math.PI);
	double cosY = Mth.cos(rad);
	double sinY = Mth.sin(rad);
	double xOffCos = cosY * 0.2;
	double xOffSin = sinY * 0.2;
	double zOffCos = cosY * particleZ;
	double zOffSin = sinY * particleZ;
	double xRight = worldPosition.x - xOffCos + zOffSin;
	double xLeft = worldPosition.x + xOffCos + zOffSin;
	double zRight = worldPosition.z - zOffCos - xOffSin;
	double zLeft = worldPosition.z - zOffCos + xOffSin;
	double y = worldPosition.y + (player.isShiftKeyDown() ? 0.5 : 0.8);
	for (int i = 0; i < 10; i++) {
	    world.addParticle(ParticleTypes.FLAME, xRight, y, zRight, 0, -2D, 0);
	    // world.sendParticles(ParticleTypes.FLAME, xRight, y , zRight, 0, 0.0D, -2D,
	    // 0.0D, 2D);
	}
	for (int i = 0; i < 10; i++) {
	    world.addParticle(ParticleTypes.FLAME, xLeft, y, zLeft, 0, -2D, 0);
	    // world.sendParticles(ParticleTypes.FLAME, xLeft, y, zLeft, 0, 0.0D, -2D, 0.0D,
	    // 2D);
	}
    }

    protected static void drainHydrogen(ItemStack stack) {

	IGasHandlerItem handler = stack.getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_ITEM);

	if (handler == null)
	    return;

	handler.drain(ItemJetpack.USAGE_PER_TICK, GasAction.EXECUTE);

    }

    protected static void sendPacket(Player player, boolean state, double prevDeltaMove) {
	ClientPacketDistributor.sendToServer(new PacketJetpackFlightServer(player.getUUID(), state, prevDeltaMove));
    }

    protected static double getPrevDeltaY(ItemStack stack) {
	return stack.getOrDefault(VoltaicDataComponentTypes.DELTA_Y, 0.0);
    }

    protected static boolean wasEntityHurt(ItemStack stack) {
	return stack.getOrDefault(VoltaicDataComponentTypes.HURT, false);
    }

    // we need to do this based upon some testing I did
    private static float processDeg(float deg) {
	if (deg > 180)
	    return deg - 360;
	if (deg < 180)
	    return deg + 360;
	return deg;
    }

    /*
     * 
     * public enum Jetpack implements ICustomArmor { JETPACK;
     * 
     * @Override public SoundEvent getEquipSound() { return
     * SoundEvents.ARMOR_EQUIP_IRON; }
     * 
     * @Override public String getName() { return References.ID + ":jetpack"; }
     * 
     * @Override public float getToughness() { return 0.0F; }
     * 
     * @Override public float getKnockbackResistance() { return 0.0F; }
     * 
     * @Override public int getDurabilityForType(Type pType) { return 100; }
     * 
     * @Override public int getDefenseForType(Type pType) { return 1; }
     * 
     * }
     */
}
