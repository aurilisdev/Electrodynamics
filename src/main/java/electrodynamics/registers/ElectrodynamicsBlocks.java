package electrodynamics.registers;

import electrodynamics.Electrodynamics;
import electrodynamics.common.block.BlockFrame;
import electrodynamics.common.block.BlockLogisticalManager;
import electrodynamics.common.block.BlockOre;
import electrodynamics.common.block.BlockRawOre;
import electrodynamics.common.block.BlockSeismicMarker;
import electrodynamics.common.block.chemicalreactor.BlockChemicalReactor;
import electrodynamics.common.block.chemicalreactor.BlockChemicalReactorExtra;
import electrodynamics.common.block.connect.BlockFluidPipe;
import electrodynamics.common.block.connect.BlockGasPipe;
import electrodynamics.common.block.connect.BlockLogisticalWire;
import electrodynamics.common.block.connect.BlockWire;
import electrodynamics.common.block.gastransformer.BlockAdvancedCompressor;
import electrodynamics.common.block.gastransformer.BlockCompressor;
import electrodynamics.common.block.gastransformer.thermoelectricmanipulator.BlockAdvancedThermoelectricManipulator;
import electrodynamics.common.block.gastransformer.thermoelectricmanipulator.BlockThermoelectricManipulator;
import electrodynamics.common.block.gastransformer.util.BlockGasTransformerAddonTank;
import electrodynamics.common.block.gastransformer.util.BlockGasTransformerSide;
import electrodynamics.common.block.subtype.SubtypeFluidPipe;
import electrodynamics.common.block.subtype.SubtypeGasPipe;
import electrodynamics.common.block.subtype.SubtypeGlass;
import electrodynamics.common.block.subtype.SubtypeMachine;
import electrodynamics.common.block.subtype.SubtypeOre;
import electrodynamics.common.block.subtype.SubtypeOreDeepslate;
import electrodynamics.common.block.subtype.SubtypeRawOreBlock;
import electrodynamics.common.block.subtype.SubtypeResourceBlock;
import electrodynamics.common.block.subtype.SubtypeWire;
import electrodynamics.common.block.subtype.SubtypeWire.WireClass;
import electrodynamics.common.block.voxelshapes.ElectrodynamicsVoxelShapes;
import electrodynamics.common.tile.compatibility.TileRotaryUnifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import voltaic.api.registration.BulkDeferredHolder;
import voltaic.api.tile.IMachine;
import voltaic.common.block.BlockCustomGlass;
import voltaic.common.block.BlockMachine;
import voltaic.common.block.connect.BlockScaffold;
import voltaic.common.block.voxelshapes.VoxelShapeProvider;
import voltaic.prefab.block.GenericMachineBlock;

public class ElectrodynamicsBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, Electrodynamics.ID);

    public static final BulkDeferredHolder<Block, BlockOre, SubtypeOre> BLOCKS_ORE = new BulkDeferredHolder<>(
	    SubtypeOre.values(),
	    subtype -> BLOCKS.register(subtype.tag(), () -> new BlockOre(subtype, Electrodynamics.rl(subtype.tag()))));
    public static final BulkDeferredHolder<Block, BlockOre, SubtypeOreDeepslate> BLOCKS_DEEPSLATEORE = new BulkDeferredHolder<>(
	    SubtypeOreDeepslate.values(),
	    subtype -> BLOCKS.register(subtype.tag(), () -> new BlockOre(subtype, Electrodynamics.rl(subtype.tag()))));
    public static final BulkDeferredHolder<Block, BlockRawOre, SubtypeRawOreBlock> BLOCKS_RAWORE = new BulkDeferredHolder<>(
	    SubtypeRawOreBlock.values(),
	    subtype -> BLOCKS
		    .register(subtype.tag(),
			    () -> new BlockRawOre(Properties.ofFullCopy(Blocks.STONE).requiresCorrectToolForDrops()
				    .strength(5.0F, 6.0F)
				    .setId(ResourceKey.create(Registries.BLOCK, Electrodynamics.rl(subtype.tag()))))));
    public static final BulkDeferredHolder<Block, BlockMachine, SubtypeMachine> BLOCKS_MACHINE = new BulkDeferredHolder<>(
	    SubtypeMachine.values(), subtype -> BLOCKS.register(subtype.tag(),
		    () -> new BlockMachine(subtype, Electrodynamics.rl(subtype.tag()))));
    public static final DeferredHolder<Block, BlockChemicalReactor> BLOCK_CHEMICALREACTOR = BLOCKS
	    .register("chemicalreactor", () -> new BlockChemicalReactor(Electrodynamics.rl("chemicalreactor")));
    public static final DeferredHolder<Block, GenericMachineBlock> BLOCK_ROTARYUNIFIER = BLOCKS
	    .register("rotaryunifier", () -> new BlockMachine(new IMachine() {
		@Override
		public BlockEntityType.BlockEntitySupplier<BlockEntity> getBlockEntitySupplier() {
		    return TileRotaryUnifier::new;
		}

		@Override
		public int getLitBrightness() {
		    return 15;
		}

		@Override
		public RenderShape getRenderShape() {
		    return RenderShape.MODEL;
		}

		@Override
		public boolean isMultiblock() {
		    return false;
		}

		@Override
		public boolean propegatesLightDown() {
		    return false;
		}

		@Override
		public boolean isPlayerStorable() {
		    return false;
		}

		@Override
		public VoxelShapeProvider getVoxelShapeProvider() {
		    return ElectrodynamicsVoxelShapes.ROTARY_UNIFIER;
		}

		@Override
		public boolean usesLit() {
		    return true;
		}
	    }, Electrodynamics.rl("rotaryunifier")));
    public static final BulkDeferredHolder<Block, BlockWire, SubtypeWire> BLOCKS_WIRE = new BulkDeferredHolder<>(
	    SubtypeWire.values(), subtype -> {
		if (subtype.getWireClass() == WireClass.LOGISTICAL)
		    return BLOCKS.register(subtype.tag(),
			    () -> new BlockLogisticalWire(subtype, Electrodynamics.rl(subtype.tag())));
		return BLOCKS.register(subtype.tag(), () -> new BlockWire(subtype, Electrodynamics.rl(subtype.tag())));
	    });
    public static final BulkDeferredHolder<Block, BlockFluidPipe, SubtypeFluidPipe> BLOCKS_FLUIDPIPE = new BulkDeferredHolder<>(
	    SubtypeFluidPipe.values(), subtype -> BLOCKS.register(subtype.tag(),
		    () -> new BlockFluidPipe(subtype, Electrodynamics.rl(subtype.tag()))));
    public static final BulkDeferredHolder<Block, BlockCustomGlass, SubtypeGlass> BLOCKS_CUSTOMGLASS = new BulkDeferredHolder<>(
	    SubtypeGlass.values(),
	    subtype -> BLOCKS.register(subtype.tag(), () -> new BlockCustomGlass(subtype.hardness, subtype.resistance,
		    Electrodynamics.rl(subtype.tag()))));
    public static final BulkDeferredHolder<Block, Block, SubtypeResourceBlock> BLOCKS_RESOURCE = new BulkDeferredHolder<>(
	    SubtypeResourceBlock.values(),
	    subtype -> BLOCKS.register(subtype.tag(),
		    () -> new Block(subtype.getProperties().strength(subtype.getHardness(), subtype.getResistance())
			    .sound(subtype.getSoundType())
			    .setId(ResourceKey.create(Registries.BLOCK, Electrodynamics.rl(subtype.tag()))))));
    public static final BulkDeferredHolder<Block, BlockGasPipe, SubtypeGasPipe> BLOCKS_GASPIPE = new BulkDeferredHolder<>(
	    SubtypeGasPipe.values(), subtype -> BLOCKS.register(subtype.tag(),
		    () -> new BlockGasPipe(subtype, Electrodynamics.rl(subtype.tag()))));

    public static final DeferredHolder<Block, BlockSeismicMarker> BLOCK_SEISMICMARKER = BLOCKS.register("seismicmarker",
	    () -> new BlockSeismicMarker(Electrodynamics.rl("seismicmarker")));
    public static final DeferredHolder<Block, BlockFrame> BLOCK_FRAME = BLOCKS.register("frame",
	    () -> new BlockFrame(0, Electrodynamics.rl("frame")));
    public static final DeferredHolder<Block, BlockFrame> BLOCK_FRAME_CORNER = BLOCKS.register("framecorner",
	    () -> new BlockFrame(1, Electrodynamics.rl("framecorner")));
    public static final DeferredHolder<Block, BlockLogisticalManager> BLOCK_LOGISTICALMANAGER = BLOCKS
	    .register("logisticalmanager", () -> new BlockLogisticalManager(Electrodynamics.rl("logisticalmanager")));
    public static final DeferredHolder<Block, BlockCompressor> BLOCK_COMPRESSOR = BLOCKS.register("compressor",
	    () -> new BlockCompressor(false, Electrodynamics.rl("compressor")));
    public static final DeferredHolder<Block, BlockCompressor> BLOCK_DECOMPRESSOR = BLOCKS.register("decompressor",
	    () -> new BlockCompressor(true, Electrodynamics.rl("decompressor")));
    public static final DeferredHolder<Block, BlockAdvancedCompressor> BLOCK_ADVANCEDCOMPRESSOR = BLOCKS.register(
	    "advancedcompressor", () -> new BlockAdvancedCompressor(false, Electrodynamics.rl("advancedcompressor")));
    public static final DeferredHolder<Block, BlockAdvancedCompressor> BLOCK_ADVANCEDDECOMPRESSOR = BLOCKS.register(
	    "advanceddecompressor",
	    () -> new BlockAdvancedCompressor(true, Electrodynamics.rl("advanceddecompressor")));
    public static final DeferredHolder<Block, BlockGasTransformerSide> BLOCK_COMPRESSOR_SIDE = BLOCKS
	    .register("compressorside", () -> new BlockGasTransformerSide(Electrodynamics.rl("compressorside")));
    public static final DeferredHolder<Block, BlockGasTransformerAddonTank> BLOCK_COMPRESSOR_ADDONTANK = BLOCKS
	    .register("compressoraddontank",
		    () -> new BlockGasTransformerAddonTank(Electrodynamics.rl("compressoraddontank")));
    public static final DeferredHolder<Block, BlockThermoelectricManipulator> BLOCK_THERMOELECTRICMANIPULATOR = BLOCKS
	    .register("thermoelectricmanipulator",
		    () -> new BlockThermoelectricManipulator(Electrodynamics.rl("thermoelectricmanipulator")));
    public static final DeferredHolder<Block, BlockAdvancedThermoelectricManipulator> BLOCK_ADVANCED_THERMOELECTRICMANIPULATOR = BLOCKS
	    .register("advancedthermoelectricmanipulator", () -> new BlockAdvancedThermoelectricManipulator(
		    Electrodynamics.rl("advancedthermoelectricmanipulator")));
    public static final DeferredHolder<Block, BlockScaffold> BLOCK_STEELSCAFFOLDING = BLOCKS.register("steelscaffold",
	    () -> new BlockScaffold(Properties.ofFullCopy(Blocks.IRON_BLOCK).requiresCorrectToolForDrops()
		    .strength(2.0F, 3.0F).sound(BlockSoundSets.METAL).noOcclusion()
		    .setId(ResourceKey.create(Registries.BLOCK, Electrodynamics.rl("steelscaffold")))));
    public static final DeferredHolder<Block, BlockChemicalReactorExtra> BLOCK_CHEMICALREACTOREXTRA_MIDDLE = BLOCKS
	    .register("chemicalreactorextramiddle",
		    () -> new BlockChemicalReactorExtra(BlockChemicalReactorExtra.Location.MIDDLE,
			    Electrodynamics.rl("chemicalreactorextramiddle")));
    public static final DeferredHolder<Block, BlockChemicalReactorExtra> BLOCK_CHEMICALREACTOREXTRA_TOP = BLOCKS
	    .register("chemicalreactorextratop",
		    () -> new BlockChemicalReactorExtra(BlockChemicalReactorExtra.Location.TOP,
			    Electrodynamics.rl("chemicalreactorextratop")));

}
