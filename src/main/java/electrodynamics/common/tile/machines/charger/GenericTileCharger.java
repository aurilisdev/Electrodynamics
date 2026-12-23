package electrodynamics.common.tile.machines.charger;

import electrodynamics.common.block.subtype.SubtypeMachine;
import electrodynamics.common.inventory.container.tile.ContainerChargerGeneric;
import electrodynamics.common.settings.ElectrodynamicsConfig;
import electrodynamics.registers.ElectrodynamicsItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import voltaic.api.item.IItemElectric;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.BlockEntityUtils;
import voltaic.prefab.utilities.object.TransferPack;
import voltaic.registers.VoltaicCapabilities;

public abstract class GenericTileCharger extends GenericTile {

    private static final int BATTERY_COUNT = 3;

    protected GenericTileCharger(BlockEntityType<?> typeIn, int voltageMultiplier, SubtypeMachine machine,
	    BlockPos worldPosition, BlockState blockState) {
	super(typeIn, worldPosition, blockState);

	addComponent(new ComponentTickable(this).tickServer(this::tickServer));
	addComponent(new ComponentElectrodynamic(this, false, true)
		.setInputDirections(BlockEntityUtils.MachineDirection.BACK)
		.voltage(VoltaicCapabilities.DEFAULT_VOLTAGE * voltageMultiplier)
		.maxJoules(2000.0 * voltageMultiplier));
	addComponent(new ComponentInventory(this,
		ComponentInventory.InventoryBuilder.newInv().inputs(BATTERY_COUNT + 1).outputs(1))
		.valid(machineValidator())
		.setDirectionsBySlot(0, BlockEntityUtils.MachineDirection.RIGHT, BlockEntityUtils.MachineDirection.TOP)
		.setDirectionsBySlot(4, BlockEntityUtils.MachineDirection.LEFT,
			BlockEntityUtils.MachineDirection.BOTTOM));
	addComponent(new ComponentContainerProvider(machine.tag(), this)
		.createMenu((id, player) -> new ContainerChargerGeneric(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));

    }

    public void tickServer(Level level, ComponentTickable tickable) {
	ComponentInventory inventory = requireComponent(IComponentType.Inventory);
	ComponentElectrodynamic electro = requireComponent(IComponentType.Electrodynamic);

	ItemStack itemInput = inventory.getItem(0);
	if (itemInput.isEmpty())
	    return;

	if (itemInput.getItem() instanceof IItemElectric electricItem) {

	    if (inventory.inputs() > 1 && drainBatterySlots(inventory, electro))
		return;

	    double room = electricItem.getMaximumCapacity(itemInput) - electricItem.getJoulesStored(itemInput);

	    if (electro.getJoulesStored() <= 0 || room <= 0)
		return;

	    double recieveVoltage = electricItem.getElectricProperties().receive.getVoltage();
	    double machineVoltage = electro.getVoltage();

	    if (machineVoltage > recieveVoltage) {

		electricItem.overVoltage(TransferPack
			.joulesVoltage(electricItem.getElectricProperties().receive.getJoules(), machineVoltage));
		level.setBlockAndUpdate(worldPosition, Blocks.AIR.defaultBlockState());
		level.explode(null, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 2f,
			ExplosionInteraction.BLOCK);

	    } else if (machineVoltage == recieveVoltage) {

		electro.joules(
			electro.getJoulesStored() - electricItem
				.receivePower(itemInput,
					TransferPack.joulesVoltage(electro.getJoulesStored(), machineVoltage), false)
				.getJoules());

	    } else {

		float underVoltRatio = (float) ((float) machineVoltage / recieveVoltage);
		float itemStoredRatio = (float) ((float) electricItem.getJoulesStored(itemInput)
			/ electricItem.getMaximumCapacity(itemInput));

		float x = Math.abs(itemStoredRatio
			/ (itemStoredRatio - underVoltRatio + 0.00000001F/* ensures it's never zero */));
		float reductionCoef = getRationalFunctionValue(x);

		if (itemStoredRatio >= underVoltRatio) {

		    electricItem.extractPower(itemInput, electro.getJoulesStored() * reductionCoef, false);

		} else {

		    electro.joules(electro.getJoulesStored() - electricItem
			    .receivePower(itemInput, TransferPack
				    .joulesVoltage(electro.getJoulesStored() * reductionCoef, recieveVoltage), false)
			    .getJoules());

		}
	    }

	    if (electricItem.getJoulesStored(itemInput) == electricItem.getMaximumCapacity(itemInput)
		    && inventory.getItem(4).isEmpty()) {

		inventory.setItem(4, inventory.getItem(0).copy());
		inventory.getItem(0).shrink(1);

	    }

	    inventory.setChanged();

	} else {
	    // MC 1.21.9+: non-Voltaic energy items expose an EnergyHandler via ItemAccess.
	    // There is no
	    // canReceive()/simulate query any more, so headroom is measured with an
	    // uncommitted insert
	    // (the faithful equivalent of receiveEnergy(MAX, true)); it reports 0 for
	    // extract-only or
	    // full handlers, preserving the original early-return and overvoltage guards.
	    EnergyHandler storage = itemInput.isEmpty() ? null
		    : ItemAccess.forStack(itemInput).getCapability(Capabilities.Energy.ITEM);

	    if (storage != null) {

		if (inventory.inputs() > 1 && drainBatterySlots(inventory, electro))
		    return;

		int room;
		try (Transaction simulate = Transaction.openRoot()) {
		    room = storage.insert(Integer.MAX_VALUE, simulate);
		    // left uncommitted: the probe is rolled back on close, charging nothing
		}

		if (electro.getJoulesStored() <= 0 || room <= 0)
		    return;

		double machineVoltage = electro.getVoltage();

		if (machineVoltage > VoltaicCapabilities.DEFAULT_VOLTAGE) {

		    level.setBlockAndUpdate(worldPosition, Blocks.AIR.defaultBlockState());
		    level.explode(null, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 2f,
			    ExplosionInteraction.BLOCK);
		    return;

		}

		int accepted;
		try (Transaction transaction = Transaction.openRoot()) {
		    accepted = storage.insert((int) Math.min(electro.getJoulesStored(), room), transaction);
		    transaction.commit();
		}

		electro.joules(electro.getJoulesStored() - accepted);

		inventory.setChanged();
	    }
	}

    }

    // to simulate undervolting a chargeable object
    private static float getRationalFunctionValue(float x) {
	if (x >= 100.0F)
	    return 0.0F;
	if (x <= 1.0F)
	    return 1.0F;
	return 1 / x;
    }

    private boolean drainBatterySlots(ComponentInventory inv, ComponentElectrodynamic electro) {
	Level level = this.level;
	if (level == null)
	    return false;

	double machineVoltage = electro.getVoltage();
	double battVoltage = 0;
	for (int i = 0; i < BATTERY_COUNT; i++) {
	    ItemStack battery = inv.getItem(i + 1);
	    if (!battery.isEmpty() && battery.getItem() instanceof IItemElectric electricItem) {
		battVoltage = electricItem.getElectricProperties().receive.getVoltage();
		if (battVoltage < machineVoltage) {
		    inv.setItem(i + 1, new ItemStack(ElectrodynamicsItems.ITEM_SLAG.get()).copy());
		    level.playSound(null, getBlockPos(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1F,
			    1F);
		} else if (battVoltage > machineVoltage) {
		    electro.overVoltage(TransferPack.joulesVoltage(electro.getJoulesStored(), battVoltage));
		    return true;
		} else if (electro.getMaxJoulesStored() - electro.getJoulesStored() > 0) {
		    electro.joules(electro.getJoulesStored() + electricItem
			    .extractPower(battery, ElectrodynamicsConfig.INSTANCE.CHARGER_USAGE_PER_TICK.get(), false)
			    .getJoules());
		}
	    }
	}
	return false;
    }

}
