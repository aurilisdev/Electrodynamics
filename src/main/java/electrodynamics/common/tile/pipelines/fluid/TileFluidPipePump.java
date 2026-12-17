package electrodynamics.common.tile.pipelines.fluid;

import org.jspecify.annotations.Nullable;

import electrodynamics.common.inventory.container.tile.ContainerFluidPipePump;
import electrodynamics.common.settings.ElectrodynamicsConfig;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import voltaic.prefab.properties.types.PropertyTypes;
import voltaic.prefab.properties.variant.SingleProperty;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.BlockEntityUtils;
import voltaic.prefab.utilities.CapabilityUtils;
import voltaic.registers.VoltaicCapabilities;

public class TileFluidPipePump extends GenericTile {

    public static final BlockEntityUtils.MachineDirection INPUT_DIR = BlockEntityUtils.MachineDirection.FRONT;
    public static final BlockEntityUtils.MachineDirection OUTPUT_DIR = BlockEntityUtils.MachineDirection.BACK;

    private boolean isLocked = false;

    public final SingleProperty<Integer> priority = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.INTEGER, "pumppriority", 0)
		    .onChange((prop, oldval) -> {
			Level level = this.level;
			if (level == null || level.isClientSide())
			    return;

			BlockEntity entity = level.getBlockEntity(worldPosition.relative(getFacing()));

			if (entity != null && entity instanceof TileFluidPipe pipe) {
			    pipe.getNetwork().updateFluidPipePumpStats(this, prop.getValue(), oldval);
			}

		    }))
	    .setUpdateServer();

    public TileFluidPipePump(BlockPos pos, BlockState state) {
	super(ElectrodynamicsTiles.TILE_FLUIDPIPEPUMP.get(), pos, state);
	addComponent(new ComponentTickable(this).tickServer(this::tickServer));

	addComponent(new ComponentElectrodynamic(this, false, true).voltage(VoltaicCapabilities.DEFAULT_VOLTAGE)
		.maxJoules(ElectrodynamicsConfig.INSTANCE.PIPE_PUMP_USAGE_PER_TICK.get() * 10)
		.setInputDirections(BlockEntityUtils.MachineDirection.LEFT));
	addComponent(new ComponentContainerProvider("fluidpipepump", this)
		.createMenu((id, inv) -> new ContainerFluidPipePump(id, inv, getCoordsArray())));
    }

    public void tickServer(Level level, ComponentTickable tick) {
	ComponentElectrodynamic electro = requireComponent(IComponentType.Electrodynamic);

	electro.joules(
		Math.max(electro.getJoulesStored() - ElectrodynamicsConfig.INSTANCE.PIPE_PUMP_USAGE_PER_TICK.get(), 0));

    }

    @Override
    @Nullable
    public ResourceHandler<FluidResource> getFluidHandlerCapability(@Nullable Direction side) {
	if (side == null || isLocked)
	    return null;

	Level level = this.level;
	if (level == null)
	    return null;

	Direction facing = getFacing();

	if (side == BlockEntityUtils.getRelativeSide(facing, OUTPUT_DIR.mappedDir))
	    return CapabilityUtils.EMPTY_FLUID;

	if (side == BlockEntityUtils.getRelativeSide(facing, INPUT_DIR.mappedDir)) {

	    BlockEntity output = level.getBlockEntity(worldPosition.relative(side.getOpposite()));
	    if (output == null)
		return CapabilityUtils.EMPTY_FLUID;

	    isLocked = true;

	    ResourceHandler<FluidResource> fluid = level.getCapability(Capabilities.Fluid.BLOCK, output.getBlockPos(),
		    output.getBlockState(), output, side);

	    isLocked = false;

	    return fluid == null ? CapabilityUtils.EMPTY_FLUID : fluid;

	}

	return null;
    }

    public boolean isPowered() {
	return this.<ComponentElectrodynamic>requireComponent(IComponentType.Electrodynamic)
		.getJoulesStored() >= ElectrodynamicsConfig.INSTANCE.PIPE_PUMP_USAGE_PER_TICK.get();
    }

}
