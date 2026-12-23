package electrodynamics.datagen.server;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import electrodynamics.Electrodynamics;
import electrodynamics.common.block.subtype.SubtypeGlass;
import electrodynamics.common.block.subtype.SubtypeMachine;
import electrodynamics.common.tile.machines.TileElectrolosisChamber;
import electrodynamics.registers.ElectrodynamicsBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import voltaic.api.multiblock.assemblybased.MultiblockSlaveNode;
import voltaic.common.block.states.VoltaicBlockStates;
import voltaic.datagen.utils.server.multiblock.BaseMultiblockProvider;
import voltaic.registers.VoltaicBlocks;

public class ElectrodynamicsMultiblockProvider extends BaseMultiblockProvider {

    public ElectrodynamicsMultiblockProvider(PackOutput output,
	    CompletableFuture<HolderLookup.Provider> lookupProvider) {
	super(output, lookupProvider, Electrodynamics.ID);
    }

    @Override
    protected void gather() {

	BlockState slave = VoltaicBlocks.BLOCK_MULTIBLOCK_SLAVE.get().defaultBlockState()
		.setValue(VoltaicBlockStates.WATERLOGGED, false);
	BlockState scaffold = ElectrodynamicsBlocks.BLOCK_STEELSCAFFOLDING.get().defaultBlockState();

	Identifier ecWindow = Electrodynamics.rl("multiblockmodels/electrolosischamberwindow");
	Identifier ecWindowTopC1 = Electrodynamics.rl("multiblockmodels/electrolosischamberwindowc1");
	Identifier ecWindowTopC2 = Electrodynamics.rl("multiblockmodels/electrolosischamberwindowc2");
	Identifier ecWindowTopC3 = Electrodynamics.rl("multiblockmodels/electrolosischamberwindowc3");
	Identifier ecWindowTopC4 = Electrodynamics.rl("multiblockmodels/electrolosischamberwindowc4");
	Identifier ecWindowTopS1 = Electrodynamics.rl("multiblockmodels/electrolosischamberwindows1");
	Identifier ecWindowTopS2 = Electrodynamics.rl("multiblockmodels/electrolosischamberwindows2");
	Identifier ecWindowTopS3 = Electrodynamics.rl("multiblockmodels/electrolosischamberwindows3");
	Identifier ecWindowTopS4 = Electrodynamics.rl("multiblockmodels/electrolosischamberwindows4");
	Identifier ecCorner = Electrodynamics.rl("multiblockmodels/electrolosischambercorner");
	Identifier ecVertSide = Electrodynamics.rl("multiblockmodels/electrolosischambervertside");
	Identifier ecHorSideFB = Electrodynamics.rl("multiblockmodels/electrolosischamberhorsidefb");
	Identifier ecHorSideLR = Electrodynamics.rl("multiblockmodels/electrolosischamberhorsidelr");
	Identifier ecBottom = Electrodynamics.rl("multiblockmodels/electrolosischamberbottom");
	Identifier ecPowerIn = Electrodynamics.rl("multiblockmodels/electrolosischamberpowerin");
	Identifier ecFluidIn = Electrodynamics.rl("multiblockmodels/electrolosischamberfluidin");
	Identifier ecFluidOut = Electrodynamics.rl("multiblockmodels/electrolosischamberfluidout");
	Identifier ecCoilC1 = Electrodynamics.rl("multiblockmodels/electrolosischambercoilc1");
	Identifier ecCoilC2 = Electrodynamics.rl("multiblockmodels/electrolosischambercoilc2");
	Identifier ecCoilC3 = Electrodynamics.rl("multiblockmodels/electrolosischambercoilc3");
	Identifier ecCoilC4 = Electrodynamics.rl("multiblockmodels/electrolosischambercoilc4");
	Identifier ecCoilS1 = Electrodynamics.rl("multiblockmodels/electrolosischambercoils1");
	Identifier ecCoilS2 = Electrodynamics.rl("multiblockmodels/electrolosischambercoils2");
	Identifier ecCoilS3 = Electrodynamics.rl("multiblockmodels/electrolosischambercoils3");
	Identifier ecCoilS4 = Electrodynamics.rl("multiblockmodels/electrolosischambercoils4");

	addMultiblock(Electrodynamics.rl("testing"),
		// MC 26.2: the per-species acacia log tag is gone; the generic logs tag
		// replaces it
		List.of(new MultiblockSlaveNode(slave, Blocks.OAK_LOG.defaultBlockState(), BlockTags.LOGS,
			new Vec3i(0, 0, 1), Shapes.block(),
			// StandaloneModelKey no longer exposes the model id in 1.21.8; reference the
			// battery-box model directly (mirrors
			// ElectrodynamicsClientRegister.MODEL_BATTERYBOX).
			Electrodynamics.rl("block/batterybox"))));

	addMultiblock(TileElectrolosisChamber.ID, List.of(

		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-2, -1, -4),
			Shapes.block(), ecCorner),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-1, -1, -4),
			Shapes.block(), ecHorSideFB),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(0, -1, -4),
			Shapes.block(), ecHorSideFB),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(1, -1, -4),
			Shapes.block(), ecHorSideFB),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(2, -1, -4),
			Shapes.block(), ecCorner),
		//
		//
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-2, 0, -4),
			Shapes.block(), ecVertSide),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(-1, 0, -4), Shapes.block(), ecWindow),
		//
		new MultiblockSlaveNode(slave, Blocks.GOLD_BLOCK.defaultBlockState(), MultiblockSlaveNode.NOTAG,
			new Vec3i(0, 0, -4), Shapes.block(), ecPowerIn),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(1, 0, -4), Shapes.block(), ecWindow),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(2, 0, -4), Shapes.block(),
			ecVertSide),
		//
		//
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-2, 1, -4),
			Shapes.block(), ecCorner),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-1, 1, -4),
			Shapes.block(), ecHorSideFB),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(0, 1, -4), Shapes.block(),
			ecHorSideFB),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(1, 1, -4), Shapes.block(),
			ecHorSideFB),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(2, 1, -4), Shapes.block(),
			ecCorner),
		//
		//
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-2, -1, -3),
			Shapes.block(), ecHorSideLR),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-1, -1, -3),
			Shapes.block(), ecBottom),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(0, -1, -3),
			Shapes.block(), ecBottom),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(1, -1, -3),
			Shapes.block(), ecBottom),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(2, -1, -3),
			Shapes.block(), ecHorSideLR),
		//
		//
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(-2, 0, -3), Shapes.block(), ecWindow),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.tanksteel).defaultBlockState()
				.setValue(VoltaicBlockStates.WATERLOGGED, false)
				.setValue(VoltaicBlockStates.LIT, false),
			MultiblockSlaveNode.NOTAG, new Vec3i(-1, 0, -3), Shapes.block(), ecCoilC1),
		//
		new MultiblockSlaveNode(slave, Blocks.GOLD_BLOCK.defaultBlockState(), MultiblockSlaveNode.NOTAG,
			new Vec3i(0, 0, -3), Shapes.block(), ecCoilS1),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.tanksteel).defaultBlockState()
				.setValue(VoltaicBlockStates.WATERLOGGED, false)
				.setValue(VoltaicBlockStates.LIT, false),
			MultiblockSlaveNode.NOTAG, new Vec3i(1, 0, -3), Shapes.block(), ecCoilC2),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(2, 0, -3), Shapes.block(), ecWindow),
		//
		//
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-2, 1, -3),
			Shapes.block(), ecHorSideLR),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(-1, 1, -3), Shapes.block(), ecWindowTopC3),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(0, 1, -3), Shapes.block(), ecWindowTopS4),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(1, 1, -3), Shapes.block(), ecWindowTopC4),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(2, 1, -3), Shapes.block(),
			ecHorSideLR),
		//
		//
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-2, -1, -2),
			Shapes.block(), ecHorSideLR),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-1, -1, -2),
			Shapes.block(), ecBottom),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(0, -1, -2),
			Shapes.block(), ecBottom),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(1, -1, -2),
			Shapes.block(), ecBottom),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(2, -1, -2),
			Shapes.block(), ecHorSideLR),
		//
		//
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.tanksteel).defaultBlockState()
				.setValue(VoltaicBlockStates.WATERLOGGED, false)
				.setValue(VoltaicBlockStates.LIT, false),
			MultiblockSlaveNode.NOTAG, new Vec3i(-2, 0, -2), Shapes.block(), ecFluidIn),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.tanksteel).defaultBlockState()
				.setValue(VoltaicBlockStates.WATERLOGGED, false)
				.setValue(VoltaicBlockStates.LIT, false),
			MultiblockSlaveNode.NOTAG, new Vec3i(-1, 0, -2), Shapes.block(), ecCoilS4),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.electrolyticseparator)
				.defaultBlockState().setValue(VoltaicBlockStates.WATERLOGGED, false)
				.setValue(VoltaicBlockStates.LIT, false),
			MultiblockSlaveNode.NOTAG, new Vec3i(0, 0, -2), Shapes.block(), MultiblockSlaveNode.NOMODEL),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.tanksteel).defaultBlockState()
				.setValue(VoltaicBlockStates.WATERLOGGED, false)
				.setValue(VoltaicBlockStates.LIT, false),
			MultiblockSlaveNode.NOTAG, new Vec3i(1, 0, -2), Shapes.block(), ecCoilS2),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.tanksteel).defaultBlockState()
				.setValue(VoltaicBlockStates.WATERLOGGED, false)
				.setValue(VoltaicBlockStates.LIT, false),
			MultiblockSlaveNode.NOTAG, new Vec3i(2, 0, -2), Shapes.block(), ecFluidOut),
		//
		//
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-2, 1, -2),
			Shapes.block(), ecHorSideLR),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(-1, 1, -2), Shapes.block(), ecWindowTopS3),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(0, 1, -2), Shapes.block(), MultiblockSlaveNode.NOMODEL),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(1, 1, -2), Shapes.block(), ecWindowTopS1),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(2, 1, -2), Shapes.block(),
			ecHorSideLR),
		//
		//
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-2, -1, -1),
			Shapes.block(), ecHorSideLR),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-1, -1, -1),
			Shapes.block(), ecBottom),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(0, -1, -1),
			Shapes.block(), ecBottom),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(1, -1, -1),
			Shapes.block(), ecBottom),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(2, -1, -1),
			Shapes.block(), ecHorSideLR),
		//
		//
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(-2, 0, -1), Shapes.block(), ecWindow),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.tanksteel).defaultBlockState()
				.setValue(VoltaicBlockStates.WATERLOGGED, false)
				.setValue(VoltaicBlockStates.LIT, false),
			MultiblockSlaveNode.NOTAG, new Vec3i(-1, 0, -1), Shapes.block(), ecCoilC4),
		//
		new MultiblockSlaveNode(slave, Blocks.GOLD_BLOCK.defaultBlockState(), MultiblockSlaveNode.NOTAG,
			new Vec3i(0, 0, -1), Shapes.block(), ecCoilS3),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.tanksteel).defaultBlockState()
				.setValue(VoltaicBlockStates.WATERLOGGED, false)
				.setValue(VoltaicBlockStates.LIT, false),
			MultiblockSlaveNode.NOTAG, new Vec3i(1, 0, -1), Shapes.block(), ecCoilC3),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(2, 0, -1), Shapes.block(), ecWindow),
		//
		//
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-2, 1, -1),
			Shapes.block(), ecHorSideLR),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(-1, 1, -1), Shapes.block(), ecWindowTopC2),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(0, 1, -1), Shapes.block(), ecWindowTopS2),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(1, 1, -1), Shapes.block(), ecWindowTopC1),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(2, 1, -1), Shapes.block(),
			ecHorSideLR),
		//
		//
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-2, -1, 0),
			Shapes.block(), ecCorner),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-1, -1, 0),
			Shapes.block(), ecHorSideFB),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(0, -1, 0), Shapes.block(),
			ecHorSideFB),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(1, -1, 0), Shapes.block(),
			ecHorSideFB),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(2, -1, 0), Shapes.block(),
			ecCorner),
		//
		//
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-2, 0, 0), Shapes.block(),
			ecVertSide),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(-1, 0, 0), Shapes.block(), ecWindow),
		//
		new MultiblockSlaveNode(slave,
			ElectrodynamicsBlocks.BLOCKS_CUSTOMGLASS.getValue(SubtypeGlass.aluminum).defaultBlockState(),
			MultiblockSlaveNode.NOTAG, new Vec3i(1, 0, 0), Shapes.block(), ecWindow),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(2, 0, 0), Shapes.block(),
			ecVertSide),
		//
		//
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-2, 1, 0), Shapes.block(),
			ecCorner),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(-1, 1, 0), Shapes.block(),
			ecHorSideFB),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(0, 1, 0), Shapes.block(),
			ecHorSideFB),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(1, 1, 0), Shapes.block(),
			ecHorSideFB),
		//
		new MultiblockSlaveNode(slave, scaffold, MultiblockSlaveNode.NOTAG, new Vec3i(2, 1, 0), Shapes.block(),
			ecCorner)

	));

    }

}
