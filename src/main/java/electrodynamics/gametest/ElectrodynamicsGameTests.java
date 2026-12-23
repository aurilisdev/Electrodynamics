package electrodynamics.gametest;

import java.util.function.Consumer;

import com.mojang.serialization.MapCodec;

import electrodynamics.Electrodynamics;
import electrodynamics.common.block.subtype.SubtypeMachine;
import electrodynamics.common.tile.electricitygrid.batteries.TileBatteryBox;
import electrodynamics.common.tile.electricitygrid.generators.TileAdvancedSolarPanel;
import electrodynamics.common.tile.electricitygrid.generators.TileSolarPanel;
import electrodynamics.prefab.utilities.ElectricityUtils;
import electrodynamics.registers.ElectrodynamicsBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ServerLevelData;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.utilities.object.TransferPack;

/**
 * Game tests for Electrodynamics, registered through
 * {@link RegisterGameTestsEvent}.
 * <p>
 * Run headlessly with {@code gradlew runGameTestServer}; the framework picks
 * the tests up from the TEST_INSTANCE registry and spawns each one in its own
 * structure arena.
 */
public final class ElectrodynamicsGameTests {

    private ElectrodynamicsGameTests() {
    }

    public static void register(RegisterGameTestsEvent event) {
	// An empty AllOf environment matches vanilla's minecraft:default (no batch
	// constraints).
	Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(Electrodynamics.rl("default"));

	event.registerTest(Electrodynamics.rl("smoke"),
		new LambdaGameTestInstance(
			new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 20, 1, true),
			helper -> helper.succeed()));

	event.registerTest(Electrodynamics.rl("solar_panel_day_night_cycle"),
		new LambdaGameTestInstance(
			new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 40, 1, true),
			ElectrodynamicsGameTests::solarPanelDayNightCycle));

	event.registerTest(Electrodynamics.rl("advanced_solar_panel_day_night_cycle"),
		new LambdaGameTestInstance(
			new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 40, 1, true),
			ElectrodynamicsGameTests::advancedSolarPanelDayNightCycle));

	event.registerTest(Electrodynamics.rl("batterybox_accepts_and_stores_power"),
		new LambdaGameTestInstance(
			new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 40, 1, true),
			ElectrodynamicsGameTests::batteryBoxAcceptsAndStoresPower));
    }

    /**
     * The basic panel must generate at noon and stay at zero through the night.
     * Guards the sine-based {@code getSunlightFactor()} replacement for the old
     * phase-shifted cosine.
     */
    private static void solarPanelDayNightCycle(GameTestHelper helper) {
	Level level = helper.getLevel();
	BlockPos pos = helper.absolutePos(new BlockPos(0, 0, 0));
	helper.setBlock(pos, ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.solarpanel));
	TileSolarPanel tile = helper.getBlockEntity(pos, TileSolarPanel.class);

	setGameTime(level, 6000L); // noon: sun at its peak
	TransferPack noon = tile.getProduced();
	helper.assertTrue(noon.getAmps() > 0.0D, "solar panel produced no current at noon: " + noon.getAmps() + " A");
	helper.assertTrue(noon.getVoltage() > 0.0D, "solar panel reported no voltage at noon");

	setGameTime(level, 18000L); // midnight: sun fully below the horizon
	TransferPack midnight = tile.getProduced();
	helper.assertTrue(midnight.getAmps() == 0.0D, "solar panel produced " + midnight.getAmps() + " A at midnight");

	// Sunset lands on sin(pi), which is ~1e-16 rather than exactly zero; require a
	// negligible trickle only.
	setGameTime(level, 12000L);
	double sunsetAmps = tile.getProduced().getAmps();
	helper.assertTrue(sunsetAmps < 1.0E-6D, "solar panel produced " + sunsetAmps + " A at sunset");

	helper.succeed();
    }

    /**
     * Same day/night assertions for the advanced multiblock panel (2x voltage
     * output stage).
     */
    private static void advancedSolarPanelDayNightCycle(GameTestHelper helper) {
	Level level = helper.getLevel();
	BlockPos pos = helper.absolutePos(new BlockPos(0, 0, 0));
	helper.setBlock(pos, ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.advancedsolarpanel));
	TileAdvancedSolarPanel tile = helper.getBlockEntity(pos, TileAdvancedSolarPanel.class);

	setGameTime(level, 6000L);
	TransferPack noon = tile.getProduced();
	helper.assertTrue(noon.getAmps() > 0.0D,
		"advanced solar panel produced no current at noon: " + noon.getAmps() + " A");

	setGameTime(level, 18000L);
	TransferPack midnight = tile.getProduced();
	helper.assertTrue(midnight.getAmps() == 0.0D,
		"advanced solar panel produced " + midnight.getAmps() + " A at midnight");

	helper.succeed();
    }

    /**
     * The battery box must accept power on an input face, report simulation without
     * mutating state, and actually store the accepted energy on the real transfer.
     */
    private static void batteryBoxAcceptsAndStoresPower(GameTestHelper helper) {
	BlockPos pos = helper.absolutePos(new BlockPos(0, 0, 0));
	helper.setBlock(pos, ElectrodynamicsBlocks.BLOCKS_MACHINE.getValue(SubtypeMachine.batterybox));
	TileBatteryBox tile = helper.getBlockEntity(pos, TileBatteryBox.class);
	ComponentElectrodynamic electro = tile.requireComponent(IComponentType.Electrodynamic);

	double storedBefore = electro.getJoulesStored();
	helper.assertTrue(storedBefore == 0.0D, "battery box starts with stored energy: " + storedBefore);

	TransferPack pack = TransferPack.joulesVoltage(5000.0D, electro.getVoltage());
	Direction accepting = null;
	TransferPack simulated = TransferPack.EMPTY;
	for (Direction direction : Direction.values()) {
	    TransferPack candidate = ElectricityUtils.receivePower(tile, direction, pack, true);
	    if (candidate.getJoules() > 0.0D) {
		accepting = direction;
		simulated = candidate;
		break;
	    }
	}
	if (accepting == null) {
	    helper.fail("no side of the battery box accepts power on any face");
	    return;
	}
	helper.assertTrue(electro.getJoulesStored() == storedBefore,
		"battery box stored energy during a simulated transfer");

	TransferPack real = ElectricityUtils.receivePower(tile, accepting, pack, false);
	helper.assertTrue(real.getJoules() > 0.0D, "battery box refused the real transfer it simulated as accepted ("
		+ real.getJoules() + " J vs " + simulated.getJoules() + " J)");
	helper.assertTrue(electro.getJoulesStored() == storedBefore + real.getJoules(), "battery box stored "
		+ electro.getJoulesStored() + " J, expected " + (storedBefore + real.getJoules()) + " J");

	helper.succeed();
    }

    private static void setGameTime(Level level, long time) {
	((ServerLevelData) level.getLevelData()).setGameTime(time);
    }

    /**
     * In-memory test instance wrapping a plain lambda. The codec is only consulted
     * when decoding tests from data files, which never happens for programmatically
     * registered ones.
     */
    public static final class LambdaGameTestInstance extends GameTestInstance {

	private final Consumer<GameTestHelper> function;

	public LambdaGameTestInstance(TestData<Holder<TestEnvironmentDefinition<?>>> info,
		Consumer<GameTestHelper> function) {
	    super(info);
	    this.function = function;
	}

	@Override
	public void run(GameTestHelper helper) {
	    function.accept(helper);
	}

	@Override
	public MapCodec<? extends GameTestInstance> codec() {
	    // The TEST_INSTANCE registry is synced to clients during pack negotiation, so
	    // the
	    // codec must not throw. A unit map serializes to nothing and decodes back to
	    // this
	    // instance, which is all the sync needs; the lambda itself never travels.
	    return MapCodec.unit(this);
	}

	@Override
	protected MutableComponent typeDescription() {
	    return Component.literal("electrodynamics_lambda");
	}
    }
}
