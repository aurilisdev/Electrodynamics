package electrodynamics.common.tile.machines.quarry;

import org.jspecify.annotations.Nullable;

import electrodynamics.common.block.states.ElectrodynamicsBlockStates;
import electrodynamics.prefab.utilities.ElectroNbtUtils;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import voltaic.prefab.tile.GenericTile;

public class TileFrame extends GenericTile {

    public @Nullable BlockPos ownerQuarryPos = null;

    private static final String KEY = "quarrypos";

    public TileFrame(BlockPos pos, BlockState state) {
	super(ElectrodynamicsTiles.TILE_QUARRY_FRAME.get(), pos, state);
    }

    /**
     * 1.21.5 removed {@code Block#onRemove}, which used to raise this when a quarry
     * frame turned into air. This is the last hook that still sees a valid block
     * entity at the position. {@code LevelChunk#setBlockState} writes the new state
     * before invoking it, so reading the position here yields the state it is
     * turning into and the original "only when it becomes air" guard is preserved
     * rather than broadened to every replacement.
     */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
	super.preRemoveSideEffects(pos, state);
	Level level = getLevel();
	if (level != null && !level.isClientSide() && level.getBlockState(pos).isAir()
		&& !state.getValue(ElectrodynamicsBlockStates.QUARRY_FRAME_DECAY)) {
	    purposefullyDestroyed(level);
	}
    }

    public void purposefullyDestroyed(Level level) {
	BlockPos pOwnerQuarryPos = ownerQuarryPos;
	if (pOwnerQuarryPos == null)
	    return;

	BlockEntity entity = level.getBlockEntity(pOwnerQuarryPos);
	if (entity != null && entity instanceof TileQuarry quarry) {
	    quarry.addBrokenFrame(getBlockPos(), getBlockState());
	}
    }

    public void setQuarryPos(BlockPos pos) {
	ownerQuarryPos = pos;
	setChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
	super.saveAdditional(output);
	CompoundTag tag = new CompoundTag();
	if (ownerQuarryPos != null) {
	    tag.put(KEY, ElectroNbtUtils.writeBlockPos(ownerQuarryPos));
	    output.store(tag);
	}
    }

    @Override
    protected void loadAdditional(ValueInput input) {
	super.loadAdditional(input);
	CompoundTag tag = new CompoundTag();
	for (String key : input.keySet()) {
	    input.read(key, ExtraCodecs.NBT).ifPresent(nbt -> tag.put(key, nbt));
	}
	if (tag.contains(KEY)) {
	    ownerQuarryPos = ElectroNbtUtils.readBlockPos(tag, KEY).get();
	}
    }

}
