package electrodynamics;

import electrodynamics.client.ElectrodynamicsClientRegister;
import electrodynamics.common.block.connect.BlockWire;
import electrodynamics.common.block.states.ElectrodynamicsBlockStates;
import electrodynamics.common.block.voxelshapes.ElectrodynamicsVoxelShapes;
import electrodynamics.common.entity.ElectrodynamicsAttributeModifiers;
import electrodynamics.common.event.ServerEventHandler;
import electrodynamics.common.eventbus.RegisterWiresEvent;
import electrodynamics.common.reloadlistener.CoalGeneratorFuelRegister;
import electrodynamics.common.reloadlistener.CombustionFuelRegister;
import electrodynamics.common.reloadlistener.GasCollectorChromoCardsRegister;
import electrodynamics.common.reloadlistener.ThermoelectricGeneratorHeatRegister;
import electrodynamics.common.settings.ElectrodynamicsConfig;
import electrodynamics.gametest.ElectrodynamicsGameTests;
import electrodynamics.registers.ElectrodynamicsBlocks;
import electrodynamics.registers.ElectrodynamicsRecipes;
import electrodynamics.registers.UnifiedElectrodynamicsRegister;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.server.loading.ServerModLoader;

@Mod(Electrodynamics.ID)
@EventBusSubscriber(modid = Electrodynamics.ID)
public final class Electrodynamics {

    public static final String ID = "electrodynamics";
    public static final String NAME = "Electrodynamics";

    public Electrodynamics(IEventBus bus, ModContainer container) {
	// 26.3: COMMON removed; LOCAL keeps both-sides loading without sync. Historical
	// filename preserved on purpose (same as Voltaic).
	container.registerConfig(ModConfig.Type.LOCAL, ElectrodynamicsConfig.INSTANCE.SPEC,
		"electrodynamics-local.toml");
	// MC 1.21.9 turned the FMLEnvironment.dist field into a getter.
	if (FMLEnvironment.getDist() == Dist.CLIENT) {
	    container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
	} // MUST GO BEFORE BLOCKS!!!!
	ElectrodynamicsBlockStates.init();
	ElectrodynamicsVoxelShapes.init();
	UnifiedElectrodynamicsRegister.register(bus);
	// MC 26.4: menu screens and entity/BER renderers are deferred registers that
	// must bind while mod construction runs.
	if (FMLEnvironment.getDist() == Dist.CLIENT) {
	    ElectrodynamicsClientRegister.registerClientRegistries(bus);
	}

	ElectrodynamicsAttributeModifiers.init();

    }

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
	ServerEventHandler.init();
	CombustionFuelRegister.INSTANCE.subscribeAsSyncable();
	CoalGeneratorFuelRegister.INSTANCE.subscribeAsSyncable();
	GasCollectorChromoCardsRegister.INSTANCE.subscribeAsSyncable();
	ThermoelectricGeneratorHeatRegister.INSTANCE.subscribeAsSyncable();
	event.enqueueWork(() -> {

	    RegisterWiresEvent wiresEvent = new RegisterWiresEvent();

	    ModLoader.postEvent(wiresEvent);

	    wiresEvent.process();
	});
	UnifiedElectrodynamicsRegister.addDescriptions();

    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
	event.enqueueWork(() -> { ElectrodynamicsClientRegister.setup(); });
    }

    // 1.21.4: the server only syncs recipes of types explicitly requested here
    // (JEI only asks for vanilla types), so without this none of our recipe
    // types reach the client-side RecipeMap used by JEI categories
    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
	for (var holder : ElectrodynamicsRecipes.RECIPE_TYPES.getEntries()) {
	    event.sendRecipes(holder.get());
	}
    }

    @SubscribeEvent
    public static void registerWires(RegisterWiresEvent event) {
	for (BlockWire wire : ElectrodynamicsBlocks.BLOCKS_WIRE.getAllValues()) {
	    event.registerWire(wire);
	}
    }

    // Only fired when the game test framework is enabled (dev/gameTestServer runs),
    // so this is inert in production.
    // Lambda-registered instances carry no registered codec identity, so they
    // cannot survive TEST_INSTANCE
    // registry sync to a connecting client; register only on the headless game test
    // server, which never syncs.
    @SubscribeEvent
    public static void onRegisterGameTests(RegisterGameTestsEvent event) {
	if (ServerModLoader.isGameTestServer())
	    ElectrodynamicsGameTests.register(event);
    }

    public static final Identifier rl(String path) {
	return Identifier.fromNamespaceAndPath(ID, path);
    }

}
