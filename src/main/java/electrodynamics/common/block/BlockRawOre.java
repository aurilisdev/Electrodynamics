package electrodynamics.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import voltaic.api.radiation.RadiationSystem;
import voltaic.api.radiation.SimpleRadiationSource;
import voltaic.api.radiation.util.IRadiationRecipient;
import voltaic.api.radiation.util.RadioactiveObject;
import voltaic.common.reloadlistener.RadioactiveBlockRegister;
import voltaic.registers.VoltaicCapabilities;

public class BlockRawOre extends Block {

    public BlockRawOre(Properties properties) {
	super(properties.randomTicks());
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
	    InsideBlockEffectApplier applier, boolean blockOverlap) {
	super.entityInside(state, level, pos, entity, applier, blockOverlap);
	if (level.getLevelData().getGameTime() % 10 == 0 && !level.isClientSide()
		&& entity instanceof LivingEntity living) {
	    IRadiationRecipient cap = living.getCapability(VoltaicCapabilities.CAPABILITY_RADIATIONRECIPIENT);
	    if (cap == null)
		return;
	    RadioactiveObject rad = RadioactiveBlockRegister.getValue(state.getBlock());
	    if (rad.amount() <= 0)
		return;
	    cap.recieveRadiation(living, rad.amount(), rad.strength());
	}
    }

    // adds permanent radiation source at this blocks location until the block is
    // destroyed
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
	super.randomTick(state, level, pos, random);

	if (level.getLevelData().getGameTime() % 10 != 0)
	    return;
	RadioactiveObject rad = RadioactiveBlockRegister.getValue(state.getBlock());

	if (rad.amount() <= 0 || RadiationSystem.getRadiationSources(level).contains(pos))
	    return;

	RadiationSystem.addRadiationSource(level,
		new SimpleRadiationSource(rad.amount(), rad.strength(), 10, false, 1, pos, false, false));
    }

    /**
     * 1.21.5 removed {@code Block#onRemove}. This only needed the position, so it
     * moves to the hook that runs right after the block type changed and before the
     * position counts as replaced.
     */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos,
	    boolean movedByPiston) {
	super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
	RadiationSystem.removeRadiationSource(level, pos, false);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
	super.onPlace(state, level, pos, oldState, movedByPiston);
	if (level.isClientSide())
	    return;
	RadioactiveObject rad = RadioactiveBlockRegister.getValue(state.getBlock());

	if (rad.amount() <= 0 || RadiationSystem.getRadiationSources(level).contains(pos))
	    return;
	RadiationSystem.addRadiationSource(level,
		new SimpleRadiationSource(rad.amount(), rad.strength(), 10, false, 1, pos, false, false));
    }

}
