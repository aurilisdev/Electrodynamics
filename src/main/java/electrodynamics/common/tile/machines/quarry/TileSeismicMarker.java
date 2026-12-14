package electrodynamics.common.tile.machines.quarry;

import java.util.ArrayList;
import java.util.List;

import electrodynamics.client.event.levelstage.HandlerMarkerLines;
import electrodynamics.common.settings.ElectrodynamicsConfig;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.type.ComponentTickable;

public class TileSeismicMarker extends GenericTile {

    public static final int MAX_RADIUS = Math.max(Math.min(ElectrodynamicsConfig.INSTANCE.MARKER_RADIUS.get(), 128), 2);

    public TileSeismicMarker(BlockPos pos, BlockState state) {
	super(ElectrodynamicsTiles.TILE_SEISMICMARKER.get(), pos, state);
	addComponent(new ComponentTickable(this).tickClient(this::tickClient));
    }

    private void tickClient(Level level, ComponentTickable tick) {
	BlockPos pos = getBlockPos();
	if (level.hasNeighborSignal(pos)) {
	    // do not combine!
	    if (!HandlerMarkerLines.containsLines(pos)) {
		List<AABB> boxes = new ArrayList<>();
		boxes.add(new AABB(pos.getX() + 0.25, pos.getY() + 0.5625, pos.getZ() + 0.4375,
			pos.getX() + MAX_RADIUS + 1.5625, pos.getY() + 0.6875, pos.getZ() + 0.5625));
		boxes.add(new AABB(pos.getX() + 0.25, pos.getY() + 0.5625, pos.getZ() + 0.4375,
			pos.getX() - MAX_RADIUS - 0.5625, pos.getY() + 0.6875, pos.getZ() + 0.5625));
		boxes.add(new AABB(pos.getX() + 0.4375, pos.getY() + 0.5625, pos.getZ() + 0.25, pos.getX() + 0.5625,
			pos.getY() + 0.6875, pos.getZ() + MAX_RADIUS + 1.5625));
		boxes.add(new AABB(pos.getX() + 0.4375, pos.getY() + 0.5625, pos.getZ() + 0.25, pos.getX() + 0.5625,
			pos.getY() + 0.6875, pos.getZ() - MAX_RADIUS - 0.5625));
		HandlerMarkerLines.addLines(pos, boxes);
	    }
	} else {
	    HandlerMarkerLines.removeLines(pos);
	}
    }

    @Override
    public void setRemoved() {
	super.setRemoved();
	Level level = this.level;
	if (level != null && level.isClientSide()) {
	    HandlerMarkerLines.removeLines(getBlockPos());
	}
    }

}
