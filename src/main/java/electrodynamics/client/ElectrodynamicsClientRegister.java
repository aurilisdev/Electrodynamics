package electrodynamics.client;

import java.util.HashMap;
import java.util.List;

import electrodynamics.Electrodynamics;
import electrodynamics.client.guidebook.ModuleElectrodynamics;
import electrodynamics.client.model.SimpleModelStandalone;
import electrodynamics.client.model.armor.ModelCombatArmor;
import electrodynamics.client.model.armor.ModelCompositeArmor;
import electrodynamics.client.model.armor.ModelHydraulicBoots;
import electrodynamics.client.model.armor.ModelJetpack;
import electrodynamics.client.model.armor.ModelNightVisionGoggles;
import electrodynamics.client.model.armor.ModelServoLeggings;
import electrodynamics.client.render.entity.RenderEnergyBlast;
import electrodynamics.client.render.entity.RenderMetalRod;
import electrodynamics.client.render.itemdecorators.ItemDecoratorCombatHelmet;
import electrodynamics.client.render.itemdecorators.ItemDecoratorCombatLeggings;
import electrodynamics.client.render.itemdecorators.ItemDecoratorRailgun;
import electrodynamics.client.render.tile.RenderAdvancedSolarPanel;
import electrodynamics.client.render.tile.RenderAdvancedTransformer;
import electrodynamics.client.render.tile.RenderBatteryBox;
import electrodynamics.client.render.tile.RenderCarbyneBatteryBox;
import electrodynamics.client.render.tile.RenderChargerGeneric;
import electrodynamics.client.render.tile.RenderChemicalMixer;
import electrodynamics.client.render.tile.RenderChemicalReactor;
import electrodynamics.client.render.tile.RenderCombustionChamber;
import electrodynamics.client.render.tile.RenderConnectBlock;
import electrodynamics.client.render.tile.RenderCoolantResavoir;
import electrodynamics.client.render.tile.RenderElectrolosisChamber;
import electrodynamics.client.render.tile.RenderElectrolyticSeparator;
import electrodynamics.client.render.tile.RenderFermentationPlant;
import electrodynamics.client.render.tile.RenderFluidPipePump;
import electrodynamics.client.render.tile.RenderGasPipePump;
import electrodynamics.client.render.tile.RenderHydroelectricGenerator;
import electrodynamics.client.render.tile.RenderLathe;
import electrodynamics.client.render.tile.RenderLithiumBatteryBox;
import electrodynamics.client.render.tile.RenderMineralCrusher;
import electrodynamics.client.render.tile.RenderMineralCrusherDouble;
import electrodynamics.client.render.tile.RenderMineralCrusherTriple;
import electrodynamics.client.render.tile.RenderMineralGrinder;
import electrodynamics.client.render.tile.RenderMineralGrinderDouble;
import electrodynamics.client.render.tile.RenderMineralGrinderTriple;
import electrodynamics.client.render.tile.RenderMineralWasher;
import electrodynamics.client.render.tile.RenderMotorComplex;
import electrodynamics.client.render.tile.RenderMultimeterBlock;
import electrodynamics.client.render.tile.RenderSeismicRelay;
import electrodynamics.client.render.tile.RenderTankGeneric;
import electrodynamics.client.render.tile.RenderWindmill;
import electrodynamics.client.screen.item.ScreenElectricDrill;
import electrodynamics.client.screen.item.ScreenSeismicScanner;
import electrodynamics.client.screen.tile.ScreenAdvancedCompressor;
import electrodynamics.client.screen.tile.ScreenAdvancedDecompressor;
import electrodynamics.client.screen.tile.ScreenAdvancedDowngradeTransformer;
import electrodynamics.client.screen.tile.ScreenAdvancedUpgradeTransformer;
import electrodynamics.client.screen.tile.ScreenBatteryBox;
import electrodynamics.client.screen.tile.ScreenChargerGeneric;
import electrodynamics.client.screen.tile.ScreenChemicalCrystallizer;
import electrodynamics.client.screen.tile.ScreenChemicalMixer;
import electrodynamics.client.screen.tile.ScreenChemicalReactor;
import electrodynamics.client.screen.tile.ScreenCircuitMonitor;
import electrodynamics.client.screen.tile.ScreenCoalGenerator;
import electrodynamics.client.screen.tile.ScreenCombustionChamber;
import electrodynamics.client.screen.tile.ScreenCompressor;
import electrodynamics.client.screen.tile.ScreenCoolantResavoir;
import electrodynamics.client.screen.tile.ScreenCreativeFluidSource;
import electrodynamics.client.screen.tile.ScreenCreativeGasSource;
import electrodynamics.client.screen.tile.ScreenCreativePowerSource;
import electrodynamics.client.screen.tile.ScreenDecompressor;
import electrodynamics.client.screen.tile.ScreenElectricArcFurnace;
import electrodynamics.client.screen.tile.ScreenElectricArcFurnaceDouble;
import electrodynamics.client.screen.tile.ScreenElectricArcFurnaceTriple;
import electrodynamics.client.screen.tile.ScreenElectricFurnace;
import electrodynamics.client.screen.tile.ScreenElectricFurnaceDouble;
import electrodynamics.client.screen.tile.ScreenElectricFurnaceTriple;
import electrodynamics.client.screen.tile.ScreenElectrolosisChamber;
import electrodynamics.client.screen.tile.ScreenElectrolyticSeparator;
import electrodynamics.client.screen.tile.ScreenEnergizedAlloyer;
import electrodynamics.client.screen.tile.ScreenFermentationPlant;
import electrodynamics.client.screen.tile.ScreenFluidPipeFilter;
import electrodynamics.client.screen.tile.ScreenFluidPipePump;
import electrodynamics.client.screen.tile.ScreenFluidTankGeneric;
import electrodynamics.client.screen.tile.ScreenFluidVoid;
import electrodynamics.client.screen.tile.ScreenGasCollector;
import electrodynamics.client.screen.tile.ScreenGasPipeFilter;
import electrodynamics.client.screen.tile.ScreenGasPipePump;
import electrodynamics.client.screen.tile.ScreenGasTankGeneric;
import electrodynamics.client.screen.tile.ScreenGasVent;
import electrodynamics.client.screen.tile.ScreenHydroelectricGenerator;
import electrodynamics.client.screen.tile.ScreenLathe;
import electrodynamics.client.screen.tile.ScreenMineralCrusher;
import electrodynamics.client.screen.tile.ScreenMineralCrusherDouble;
import electrodynamics.client.screen.tile.ScreenMineralCrusherTriple;
import electrodynamics.client.screen.tile.ScreenMineralGrinder;
import electrodynamics.client.screen.tile.ScreenMineralGrinderDouble;
import electrodynamics.client.screen.tile.ScreenMineralGrinderTriple;
import electrodynamics.client.screen.tile.ScreenMineralWasher;
import electrodynamics.client.screen.tile.ScreenMotorComplex;
import electrodynamics.client.screen.tile.ScreenOxidationFurnace;
import electrodynamics.client.screen.tile.ScreenPotentiometer;
import electrodynamics.client.screen.tile.ScreenQuarry;
import electrodynamics.client.screen.tile.ScreenReinforcedAlloyer;
import electrodynamics.client.screen.tile.ScreenSeismicRelay;
import electrodynamics.client.screen.tile.ScreenSolarPanel;
import electrodynamics.client.screen.tile.ScreenThermoelectricManipulator;
import electrodynamics.client.screen.tile.ScreenWindmill;
import electrodynamics.client.screen.tile.ScreenWireMill;
import electrodynamics.client.screen.tile.ScreenWireMillDouble;
import electrodynamics.client.screen.tile.ScreenWireMillTriple;
// PARKED: Mekanism - no 1.21.4+ build available.
// import electrodynamics.compatibility.mekanism.MekanismClientHandler;
import electrodynamics.common.item.gear.armor.types.ItemCombatArmor;
import electrodynamics.common.item.gear.armor.types.ItemCompositeArmor;
import electrodynamics.common.item.gear.armor.types.ItemHydraulicBoots;
import electrodynamics.common.item.gear.armor.types.ItemJetpack;
import electrodynamics.common.item.gear.armor.types.ItemNightVisionGoggles;
import electrodynamics.common.item.gear.armor.types.ItemServoLeggings;
import electrodynamics.registers.ElectrodynamicsEntities;
import electrodynamics.registers.ElectrodynamicsItems;
import electrodynamics.registers.ElectrodynamicsMenuTypes;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterStandalone;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import voltaic.client.VoltaicClientRegister;
import voltaic.client.guidebook.ScreenGuidebook;
import voltaic.common.item.gear.ItemVoltaicArmor;
import voltaic.registers.VoltaicDataComponentTypes;

@EventBusSubscriber(modid = Electrodynamics.ID, value = { Dist.CLIENT })
public class ElectrodynamicsClientRegister {

    // sometimes I fucking hate this game
    public static final LayerDefinition COMPOSITE_ARMOR_LAYER_LEG_NOCHEST = ModelCompositeArmor.createBodyLayer(1,
	    true);
    public static final LayerDefinition COMPOSITE_ARMOR_LAYER_BOOTS = ModelCompositeArmor.createBodyLayer(2, false);
    public static final LayerDefinition COMPOSITE_ARMOR_LAYER_COMB_NOCHEST = ModelCompositeArmor.createBodyLayer(3,
	    true);
    public static final LayerDefinition COMPOSITE_ARMOR_LAYER_LEG_CHEST = ModelCompositeArmor.createBodyLayer(1, false);
    public static final LayerDefinition COMPOSITE_ARMOR_LAYER_COMB_CHEST = ModelCompositeArmor.createBodyLayer(3,
	    false);

    public static final LayerDefinition NIGHT_VISION_GOGGLES = ModelNightVisionGoggles.createBodyLayer();

    public static final LayerDefinition HYDRAULIC_BOOTS = ModelHydraulicBoots.createBodyLayer();

    public static final LayerDefinition JETPACK = ModelJetpack.createBodyLayer();

    public static final LayerDefinition SERVO_LEGGINGS = ModelServoLeggings.createBodyLayer();

    public static final LayerDefinition COMBAT_ARMOR_LAYER_LEG_NOCHEST = ModelCombatArmor.createBodyLayer(1, true);
    public static final LayerDefinition COMBAT_ARMOR_LAYER_BOOTS = ModelCombatArmor.createBodyLayer(2, false);
    public static final LayerDefinition COMBAT_ARMOR_LAYER_COMB_NOCHEST = ModelCombatArmor.createBodyLayer(3, true);
    public static final LayerDefinition COMBAT_ARMOR_LAYER_LEG_CHEST = ModelCombatArmor.createBodyLayer(1, false);
    public static final LayerDefinition COMBAT_ARMOR_LAYER_COMB_CHEST = ModelCombatArmor.createBodyLayer(3, false);

    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_ADVSOLARTOP = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/advancedsolarpaneltop").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_BATTERYBOX = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/batterybox").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_BATTERYBOX2 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/batterybox2").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_BATTERYBOX3 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/batterybox3").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_BATTERYBOX4 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/batterybox4").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_BATTERYBOX5 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/batterybox5").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_BATTERYBOX6 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/batterybox6").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_BATTERYBOX7 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/batterybox7").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_LITHIUMBATTERYBOX = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/lithiumbatterybox").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_LITHIUMBATTERYBOX2 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/lithiumbatterybox2").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_LITHIUMBATTERYBOX3 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/lithiumbatterybox3").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_LITHIUMBATTERYBOX4 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/lithiumbatterybox4").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_LITHIUMBATTERYBOX5 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/lithiumbatterybox5").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_LITHIUMBATTERYBOX6 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/lithiumbatterybox6").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_LITHIUMBATTERYBOX7 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/lithiumbatterybox7").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CARBYNEBATTERYBOX = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/carbynebatterybox").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CARBYNEBATTERYBOX2 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/carbynebatterybox2").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CARBYNEBATTERYBOX3 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/carbynebatterybox3").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CARBYNEBATTERYBOX4 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/carbynebatterybox4").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CARBYNEBATTERYBOX5 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/carbynebatterybox5").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CARBYNEBATTERYBOX6 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/carbynebatterybox6").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CARBYNEBATTERYBOX7 = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/carbynebatterybox7").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_HYDROELECTRICGENERATORBLADES = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/hydroelectricgeneratorblades").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_WINDMILLBLADES = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/windmillblades").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_MINERALCRUSHERHANDLE = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/mineralcrusherhandle").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_MINERALCRUSHERDOUBLEHANDLE = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/mineralcrusherdoublehandle").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_MINERALCRUSHERTRIPLEHANDLE = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/mineralcrushertriplehandle").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_MINERALGRINDERWHEEL = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/mineralgrinderwheel").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CHEMICALMIXERBLADES = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/chemicalmixerblades").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_LATHESHAFT = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/latheshaft").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_MOTORCOMPLEXROTOR = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/motorcomplexrotor").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CHEMICALREACTOR_ROTOR = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/chemicalreactormodelrotor").toString());

    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_QUARRYWHEEL_STILL = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/quarrywheelstill").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_QUARRYWHEEL_ROT = new StandaloneModelKey<>(
	    () -> Electrodynamics.rl("block/quarrywheelrot").toString());

    // Custom Textures
    public static final Identifier TEXTURE_QUARRYARM = Electrodynamics.rl("block/custom/quarryarm");
    public static final Identifier TEXTURE_QUARRYARM_DARK = Electrodynamics.rl("block/custom/quarrydark");

    private static final HashMap<Identifier, TextureAtlasSprite> CACHED_TEXTUREATLASSPRITES = new HashMap<>();
    // for registration purposes only!
    private static final List<Identifier> CUSTOM_TEXTURES = List.of(ElectrodynamicsClientRegister.TEXTURE_QUARRYARM,
	    ElectrodynamicsClientRegister.TEXTURE_QUARRYARM_DARK);

    // MC 26.4: the registration events for menu screens and entity/BER renderers
    // were removed; these
    // deferred registers replace them and are bound to the mod bus from the
    // Electrodynamics constructor.
    private static final DependentDeferredRegister.MenuScreen MENUS = DependentDeferredRegister
	    .createMenuScreens(Electrodynamics.ID);
    private static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS = DependentDeferredRegister
	    .createEntityRenderers(Electrodynamics.ID);
    private static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS = DependentDeferredRegister
	    .createBlockEntityRenderers(Electrodynamics.ID);

    public static void registerClientRegistries(IEventBus bus) {
	MENUS.register(bus);
	ENTITY_RENDERERS.register(bus);
	BLOCK_ENTITY_RENDERERS.register(bus);

	registerScreens();
	registerEntityRenderers();
	registerBlockEntityRenderers();
    }

    public static void setup() {
	ElectrodynamicsClientEvents.init();

	// TODO(port 1.21.4): classic item-model overrides (ItemProperties +
	// "minecraft:on") were
	// removed by Mojang in favour of codec-based conditional ClientItems. Restore
	// the powered
	// tool toggles for baton/drill/chainsaw via a custom
	// ConditionalItemModelProperty plus the
	// Voltaic datagen conditional client-item JSON (see
	// ELECTRODYNAMICS_PORT_BRIEF).
	// ItemProperties.register(ITEM_ELECTRICBATON, VoltaicClientRegister.ON, ...);
	// ItemProperties.register(ITEM_ELECTRICDRILL, VoltaicClientRegister.ON, ...);
	// ItemProperties.register(ITEM_ELECTRICCHAINSAW, VoltaicClientRegister.ON,
	// ...);

	ScreenGuidebook.addGuidebookModule(new ModuleElectrodynamics());
    }

    @SubscribeEvent
    public static void onModelEvent(RegisterStandalone event) {
	event.register(MODEL_ADVSOLARTOP, new SimpleModelStandalone(Electrodynamics.rl("block/advancedsolarpaneltop")));
	event.register(MODEL_BATTERYBOX, new SimpleModelStandalone(Electrodynamics.rl("block/batterybox")));
	event.register(MODEL_BATTERYBOX2, new SimpleModelStandalone(Electrodynamics.rl("block/batterybox2")));
	event.register(MODEL_BATTERYBOX3, new SimpleModelStandalone(Electrodynamics.rl("block/batterybox3")));
	event.register(MODEL_BATTERYBOX4, new SimpleModelStandalone(Electrodynamics.rl("block/batterybox4")));
	event.register(MODEL_BATTERYBOX5, new SimpleModelStandalone(Electrodynamics.rl("block/batterybox5")));
	event.register(MODEL_BATTERYBOX6, new SimpleModelStandalone(Electrodynamics.rl("block/batterybox6")));
	event.register(MODEL_BATTERYBOX7, new SimpleModelStandalone(Electrodynamics.rl("block/batterybox7")));
	event.register(MODEL_LITHIUMBATTERYBOX,
		new SimpleModelStandalone(Electrodynamics.rl("block/lithiumbatterybox")));
	event.register(MODEL_LITHIUMBATTERYBOX2,
		new SimpleModelStandalone(Electrodynamics.rl("block/lithiumbatterybox2")));
	event.register(MODEL_LITHIUMBATTERYBOX3,
		new SimpleModelStandalone(Electrodynamics.rl("block/lithiumbatterybox3")));
	event.register(MODEL_LITHIUMBATTERYBOX4,
		new SimpleModelStandalone(Electrodynamics.rl("block/lithiumbatterybox4")));
	event.register(MODEL_LITHIUMBATTERYBOX5,
		new SimpleModelStandalone(Electrodynamics.rl("block/lithiumbatterybox5")));
	event.register(MODEL_LITHIUMBATTERYBOX6,
		new SimpleModelStandalone(Electrodynamics.rl("block/lithiumbatterybox6")));
	event.register(MODEL_LITHIUMBATTERYBOX7,
		new SimpleModelStandalone(Electrodynamics.rl("block/lithiumbatterybox7")));
	event.register(MODEL_CARBYNEBATTERYBOX,
		new SimpleModelStandalone(Electrodynamics.rl("block/carbynebatterybox")));
	event.register(MODEL_CARBYNEBATTERYBOX2,
		new SimpleModelStandalone(Electrodynamics.rl("block/carbynebatterybox2")));
	event.register(MODEL_CARBYNEBATTERYBOX3,
		new SimpleModelStandalone(Electrodynamics.rl("block/carbynebatterybox3")));
	event.register(MODEL_CARBYNEBATTERYBOX4,
		new SimpleModelStandalone(Electrodynamics.rl("block/carbynebatterybox4")));
	event.register(MODEL_CARBYNEBATTERYBOX5,
		new SimpleModelStandalone(Electrodynamics.rl("block/carbynebatterybox5")));
	event.register(MODEL_CARBYNEBATTERYBOX6,
		new SimpleModelStandalone(Electrodynamics.rl("block/carbynebatterybox6")));
	event.register(MODEL_CARBYNEBATTERYBOX7,
		new SimpleModelStandalone(Electrodynamics.rl("block/carbynebatterybox7")));
	event.register(MODEL_HYDROELECTRICGENERATORBLADES,
		new SimpleModelStandalone(Electrodynamics.rl("block/hydroelectricgeneratorblades")));
	event.register(MODEL_WINDMILLBLADES, new SimpleModelStandalone(Electrodynamics.rl("block/windmillblades")));
	event.register(MODEL_MINERALCRUSHERHANDLE,
		new SimpleModelStandalone(Electrodynamics.rl("block/mineralcrusherhandle")));
	event.register(MODEL_MINERALCRUSHERDOUBLEHANDLE,
		new SimpleModelStandalone(Electrodynamics.rl("block/mineralcrusherdoublehandle")));
	event.register(MODEL_MINERALCRUSHERTRIPLEHANDLE,
		new SimpleModelStandalone(Electrodynamics.rl("block/mineralcrushertriplehandle")));
	event.register(MODEL_MINERALGRINDERWHEEL,
		new SimpleModelStandalone(Electrodynamics.rl("block/mineralgrinderwheel")));
	event.register(MODEL_CHEMICALMIXERBLADES,
		new SimpleModelStandalone(Electrodynamics.rl("block/chemicalmixerblades")));
	event.register(MODEL_LATHESHAFT, new SimpleModelStandalone(Electrodynamics.rl("block/latheshaft")));
	event.register(MODEL_MOTORCOMPLEXROTOR,
		new SimpleModelStandalone(Electrodynamics.rl("block/motorcomplexrotor")));
	event.register(MODEL_QUARRYWHEEL_STILL,
		new SimpleModelStandalone(Electrodynamics.rl("block/quarrywheelstill")));
	event.register(MODEL_QUARRYWHEEL_ROT, new SimpleModelStandalone(Electrodynamics.rl("block/quarrywheelrot")));
	event.register(MODEL_CHEMICALREACTOR_ROTOR,
		new SimpleModelStandalone(Electrodynamics.rl("block/chemicalreactormodelrotor")));
    }

    private static void registerScreens() {
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_COALGENERATOR, ScreenCoalGenerator::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_LATHE, ScreenLathe::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_WIREMILL, ScreenWireMill::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_WIREMILLDOUBLE, ScreenWireMillDouble::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_WIREMILLTRIPLE, ScreenWireMillTriple::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_MINERALCRUSHER, ScreenMineralCrusher::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_MINERALCRUSHERDOUBLE, ScreenMineralCrusherDouble::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_MINERALCRUSHERTRIPLE, ScreenMineralCrusherTriple::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_MINERALGRINDER, ScreenMineralGrinder::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_MINERALGRINDERDOUBLE, ScreenMineralGrinderDouble::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_MINERALGRINDERTRIPLE, ScreenMineralGrinderTriple::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_OXIDATIONFURNACE, ScreenOxidationFurnace::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_ENERGIZEDALLOYER, ScreenEnergizedAlloyer::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_REINFORCEDALLOYER, ScreenReinforcedAlloyer::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_ELECTRICFURNACE, ScreenElectricFurnace::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_ELECTRICFURNACEDOUBLE,
		ScreenElectricFurnaceDouble::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_ELECTRICFURNACETRIPLE,
		ScreenElectricFurnaceTriple::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_ELECTRICARCFURNACE, ScreenElectricArcFurnace::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_ELECTRICARCFURNACEDOUBLE,
		ScreenElectricArcFurnaceDouble::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_ELECTRICARCFURNACETRIPLE,
		ScreenElectricArcFurnaceTriple::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_BATTERYBOX, ScreenBatteryBox::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_FERMENTATIONPLANT, ScreenFermentationPlant::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_MINERALWASHER, ScreenMineralWasher::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_CHEMICALMIXER, ScreenChemicalMixer::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_CHEMICALCRYSTALLIZER, ScreenChemicalCrystallizer::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_CHARGER, ScreenChargerGeneric::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_TANK, ScreenFluidTankGeneric::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_COMBUSTION_CHAMBER, ScreenCombustionChamber::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_SOLARPANEL, ScreenSolarPanel::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_WINDMILL, ScreenWindmill::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_HYDROELECTRICGENERATOR,
		ScreenHydroelectricGenerator::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_CREATIVEPOWERSOURCE, ScreenCreativePowerSource::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_CREATIVEFLUIDSOURCE, ScreenCreativeFluidSource::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_FLUIDVOID, ScreenFluidVoid::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_SEISMICSCANNER, ScreenSeismicScanner::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_ELECTROLYTICSEPARATOR,
		ScreenElectrolyticSeparator::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_SEISMICRELAY, ScreenSeismicRelay::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_COOLANTRESAVOIR, ScreenCoolantResavoir::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_MOTORCOMPLEX, ScreenMotorComplex::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_QUARRY, ScreenQuarry::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_GASTANK, ScreenGasTankGeneric::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_COMPRESSOR, ScreenCompressor::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_DECOMPRESSOR, ScreenDecompressor::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_ADVANCEDCOMPRESSOR, ScreenAdvancedCompressor::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_ADVANCEDDECOMPRESSOR, ScreenAdvancedDecompressor::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_GASVENT, ScreenGasVent::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_THERMOELECTRICMANIPULATOR,
		ScreenThermoelectricManipulator::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_GASPIPEPUMP, ScreenGasPipePump::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_FLUIDPIPEPUMP, ScreenFluidPipePump::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_GASPIPEFILTER, ScreenGasPipeFilter::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_FLUIDPIPEFILTER, ScreenFluidPipeFilter::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_ELECTRICDRILL, ScreenElectricDrill::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_POTENTIOMETER, ScreenPotentiometer::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_ADVANCEDDOWNGRADETRANSFORMER,
		ScreenAdvancedDowngradeTransformer::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_ADVANCEDUPGRADETRANSFORMER,
		ScreenAdvancedUpgradeTransformer::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_CIRCUITMONITOR, ScreenCircuitMonitor::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_GASCOLLECTOR, ScreenGasCollector::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_CHEMICALREACTOR, ScreenChemicalReactor::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_CREATIVEGASSOURCE, ScreenCreativeGasSource::new);
	MENUS.registerScreen(ElectrodynamicsMenuTypes.CONTAINER_ELECTROLOSISCHAMBER, ScreenElectrolosisChamber::new);

	// PARKED: Mekanism - no 1.21.4+ build available. Restored with the dependency.
	// if (ModList.get().isLoaded(Voltaic.MEKANISM_ID)) {
	// MekanismClientHandler.registerMenus(event);
	// }
    }

    private static void registerEntityRenderers() {
	ENTITY_RENDERERS.registerRenderer(ElectrodynamicsEntities.ENTITY_ENERGYBLAST, RenderEnergyBlast::new);
	ENTITY_RENDERERS.registerRenderer(ElectrodynamicsEntities.ENTITY_METALROD, RenderMetalRod::new);
    }

    private static void registerBlockEntityRenderers() {
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_ADVANCEDSOLARPANEL,
		RenderAdvancedSolarPanel::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_BATTERYBOX, RenderBatteryBox::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_LITHIUMBATTERYBOX,
		RenderLithiumBatteryBox::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_CARBYNEBATTERYBOX,
		RenderCarbyneBatteryBox::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_HYDROELECTRICGENERATOR,
		RenderHydroelectricGenerator::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_WINDMILL, RenderWindmill::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_MINERALCRUSHER, RenderMineralCrusher::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_MINERALCRUSHERDOUBLE,
		RenderMineralCrusherDouble::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_MINERALCRUSHERTRIPLE,
		RenderMineralCrusherTriple::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_MINERALGRINDER, RenderMineralGrinder::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_MINERALGRINDERDOUBLE,
		RenderMineralGrinderDouble::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_MINERALGRINDERTRIPLE,
		RenderMineralGrinderTriple::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_FERMENTATIONPLANT,
		RenderFermentationPlant::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_COMBUSTIONCHAMBER,
		RenderCombustionChamber::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_MINERALWASHER, RenderMineralWasher::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_CHEMICALMIXER, RenderChemicalMixer::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_MULTIMETERBLOCK, RenderMultimeterBlock::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_LATHE, RenderLathe::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_CHARGERLV, RenderChargerGeneric::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_CHARGERMV, RenderChargerGeneric::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_CHARGERHV, RenderChargerGeneric::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_SEISMICRELAY, RenderSeismicRelay::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_COOLANTRESAVOIR, RenderCoolantResavoir::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_TANKHSLA, RenderTankGeneric::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_TANKREINFORCED, RenderTankGeneric::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_TANKSTEEL, RenderTankGeneric::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_MOTORCOMPLEX, RenderMotorComplex::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_ELECTROLYTICSEPARATOR,
		RenderElectrolyticSeparator::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_GASPIPEPUMP, RenderGasPipePump::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_FLUIDPIPEPUMP, RenderFluidPipePump::new);
// MC 26.4: the old event API silently overwrote duplicate keys (last put won), so 26.3
	// effectively rendered TILE_LOGISTICALWIRE with RenderConnectBlock below; the
	// deferred
	// register rejects duplicates, so only the effective one is registered.
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_ELECTROLOSISCHAMBER,
		RenderElectrolosisChamber::new);

	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_WIRE, RenderConnectBlock::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_LOGISTICALWIRE, RenderConnectBlock::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_PIPE, RenderConnectBlock::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_GAS_PIPE, RenderConnectBlock::new);

	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_ADVANCEDUPGRADETRANSFORMER,
		RenderAdvancedTransformer.RenderAdvancedUpgradeTransformer::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_ADVANCEDDOWNGRADETRANSFORMER,
		RenderAdvancedTransformer.RenderAdvancedDowngradeTransformer::new);

	BLOCK_ENTITY_RENDERERS.registerRenderer(ElectrodynamicsTiles.TILE_CHEMICALREACTOR, RenderChemicalReactor::new);
    }

    @SubscribeEvent
    public static void cacheCustomTextureAtlases(TextureAtlasStitchedEvent event) {
	if (event.getAtlas().location().equals(TextureAtlas.LOCATION_BLOCKS)) {
	    CACHED_TEXTUREATLASSPRITES.clear();
	    for (Identifier loc : CUSTOM_TEXTURES) {
		ElectrodynamicsClientRegister.CACHED_TEXTUREATLASSPRITES.put(loc, event.getAtlas().getSprite(loc));
	    }
	}
    }

    @SubscribeEvent
    public static void registerItemDecorators(final RegisterItemDecorationsEvent event) {
	event.register(ElectrodynamicsItems.ITEM_COMBATHELMET.get(), new ItemDecoratorCombatHelmet());
	event.register(ElectrodynamicsItems.ITEM_COMBATLEGGINGS.get(), new ItemDecoratorCombatLeggings());

	event.register(ElectrodynamicsItems.ITEM_KINETICRAILGUN.get(), new ItemDecoratorRailgun());
	event.register(ElectrodynamicsItems.ITEM_PLASMARAILGUN.get(), new ItemDecoratorRailgun());
    }

    @SubscribeEvent
    public static void registerClientExtensions(final RegisterClientExtensionsEvent event) {

	/* ITEMS */

	// 1.21.4 port notes for the armor extensions below:
	// - Model swapping now flows through IClientItemExtensions.getGenericArmorModel
	// via
	// EquipmentLayerRenderer; the caller copies animation state and overwrites part
	// visibility, so each hook re-applies Electrodynamics part visibility after
	// copying.
	// - The hook no longer receives the entity, so combat/composite set-completion
	// checks
	// read the local player's equipment (single-player behaviour is unchanged; on
	// other
	// clients a remote player's armour may pick variants based on local gear).
	// - The old Item.getArmorTexture overrides moved here as getArmorTexture hooks.

	// Combat Armor
	event.registerItem(new IClientItemExtensions() {
	    @Override
	    public Model getGenericArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType,
		    Model original) {
		EquipmentSlot armorSlot = ((ItemVoltaicArmor) itemStack.getItem()).getEquipmentSlot();

		LivingEntity player = Minecraft.getInstance().player;
		boolean isBoth = player != null
			&& player.getItemBySlot(EquipmentSlot.FEET).getItem() == ElectrodynamicsItems.ITEM_COMBATBOOTS
				.get()
			&& player.getItemBySlot(EquipmentSlot.LEGS)
				.getItem() == ElectrodynamicsItems.ITEM_COMBATLEGGINGS.get();
		boolean hasChest = player != null && player.getItemBySlot(EquipmentSlot.CHEST)
			.getItem() == ElectrodynamicsItems.ITEM_COMBATCHESTPLATE.get();

		ModelCombatArmor<HumanoidRenderState> model;

		if (isBoth) {
		    if (hasChest) {
			model = new ModelCombatArmor<>(COMBAT_ARMOR_LAYER_COMB_CHEST.bakeRoot(), armorSlot);
		    } else {
			model = new ModelCombatArmor<>(COMBAT_ARMOR_LAYER_COMB_NOCHEST.bakeRoot(), armorSlot);
		    }
		} else if (armorSlot == EquipmentSlot.FEET) {
		    model = new ModelCombatArmor<>(COMBAT_ARMOR_LAYER_BOOTS.bakeRoot(), armorSlot);
		} else if (hasChest) {
		    model = new ModelCombatArmor<>(COMBAT_ARMOR_LAYER_LEG_CHEST.bakeRoot(), armorSlot);
		} else {
		    model = new ModelCombatArmor<>(COMBAT_ARMOR_LAYER_LEG_NOCHEST.bakeRoot(), armorSlot);
		}

		if (original instanceof HumanoidModel<?> source) {
		    ClientHooks.copyModelProperties(source, model);
		    model.applySlotVisibility(armorSlot);
		}
		return model;
	    }

	    @Override
	    public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, Identifier _default) {
		return ItemCombatArmor.ARMOR_TEXTURE_LOCATION;
	    }
	}, ElectrodynamicsItems.ITEM_COMBATHELMET, ElectrodynamicsItems.ITEM_COMBATCHESTPLATE,
		ElectrodynamicsItems.ITEM_COMBATLEGGINGS, ElectrodynamicsItems.ITEM_COMBATBOOTS);

	// Composite Armor
	event.registerItem(new IClientItemExtensions() {
	    @Override
	    public Model getGenericArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType,
		    Model original) {
		EquipmentSlot armorSlot = ((ItemVoltaicArmor) itemStack.getItem()).getEquipmentSlot();

		LivingEntity player = Minecraft.getInstance().player;
		boolean isBoth = player != null
			&& player.getItemBySlot(EquipmentSlot.FEET)
				.getItem() == ElectrodynamicsItems.ITEM_COMPOSITEBOOTS.get()
			&& player.getItemBySlot(EquipmentSlot.LEGS)
				.getItem() == ElectrodynamicsItems.ITEM_COMPOSITELEGGINGS.get();
		boolean hasChest = player != null && player.getItemBySlot(EquipmentSlot.CHEST)
			.getItem() == ElectrodynamicsItems.ITEM_COMPOSITECHESTPLATE.get();

		ModelCompositeArmor<HumanoidRenderState> model;

		if (isBoth) {
		    if (hasChest) {
			model = new ModelCompositeArmor<>(COMPOSITE_ARMOR_LAYER_COMB_CHEST.bakeRoot(), armorSlot);
		    } else {
			model = new ModelCompositeArmor<>(COMPOSITE_ARMOR_LAYER_COMB_NOCHEST.bakeRoot(), armorSlot);
		    }
		} else if (armorSlot == EquipmentSlot.FEET) {
		    model = new ModelCompositeArmor<>(COMPOSITE_ARMOR_LAYER_BOOTS.bakeRoot(), armorSlot);
		} else if (hasChest) {
		    model = new ModelCompositeArmor<>(COMPOSITE_ARMOR_LAYER_LEG_CHEST.bakeRoot(), armorSlot);
		} else {
		    model = new ModelCompositeArmor<>(COMPOSITE_ARMOR_LAYER_LEG_NOCHEST.bakeRoot(), armorSlot);
		}

		if (original instanceof HumanoidModel<?> source) {
		    ClientHooks.copyModelProperties(source, model);
		    model.applySlotVisibility(armorSlot);
		}
		return model;
	    }

	    @Override
	    public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, Identifier _default) {
		return ItemCompositeArmor.ARMOR_TEXTURE_LOCATION;
	    }
	}, ElectrodynamicsItems.ITEM_COMPOSITEHELMET, ElectrodynamicsItems.ITEM_COMPOSITECHESTPLATE,
		ElectrodynamicsItems.ITEM_COMPOSITELEGGINGS, ElectrodynamicsItems.ITEM_COMPOSITEBOOTS);

	// Night Vision Goggles
	event.registerItem(new IClientItemExtensions() {
	    @Override
	    public Model getGenericArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType,
		    Model original) {
		ModelNightVisionGoggles<HumanoidRenderState> model = new ModelNightVisionGoggles<>(
			NIGHT_VISION_GOGGLES.bakeRoot());

		if (original instanceof HumanoidModel<?> source) {
		    ClientHooks.copyModelProperties(source, model);
		}
		model.applyRenderVisibility();
		return model;
	    }

	    @Override
	    public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, Identifier _default) {
		if (stack.getOrDefault(VoltaicDataComponentTypes.ON, false))
		    return ItemNightVisionGoggles.ARMOR_TEXTURE_ON;
		return ItemNightVisionGoggles.ARMOR_TEXTURE_OFF;
	    }
	}, ElectrodynamicsItems.ITEM_NIGHTVISIONGOGGLES);

	// Jetpack
	event.registerItem(new IClientItemExtensions() {
	    @Override
	    public Model getGenericArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType,
		    Model original) {
		ModelJetpack<HumanoidRenderState> model = new ModelJetpack<>(JETPACK.bakeRoot());

		if (original instanceof HumanoidModel<?> source) {
		    ClientHooks.copyModelProperties(source, model);
		}
		model.applyRenderVisibility();
		return model;
	    }

	    @Override
	    public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, Identifier _default) {
		return ItemJetpack.ARMOR_TEXTURE_LOCATION;
	    }
	}, ElectrodynamicsItems.ITEM_JETPACK);

	// Servo Leggings
	event.registerItem(new IClientItemExtensions() {
	    @Override
	    public Model getGenericArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType,
		    Model original) {
		ModelServoLeggings<HumanoidRenderState> model = new ModelServoLeggings<>(SERVO_LEGGINGS.bakeRoot());

		if (original instanceof HumanoidModel<?> source) {
		    ClientHooks.copyModelProperties(source, model);
		}
		model.applyRenderVisibility();
		return model;
	    }

	    @Override
	    public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, Identifier _default) {
		return ItemServoLeggings.ARMOR_TEXTURE;
	    }
	}, ElectrodynamicsItems.ITEM_SERVOLEGGINGS);

	// Hydraulic Boots
	event.registerItem(new IClientItemExtensions() {
	    @Override
	    public Model getGenericArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType,
		    Model original) {
		ModelHydraulicBoots<HumanoidRenderState> model = new ModelHydraulicBoots<>(HYDRAULIC_BOOTS.bakeRoot());

		if (original instanceof HumanoidModel<?> source) {
		    ClientHooks.copyModelProperties(source, model);
		}
		model.applyRenderVisibility();
		return model;
	    }

	    @Override
	    public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, Identifier _default) {
		return ItemHydraulicBoots.TEXTURE_LOCATION;
	    }
	}, ElectrodynamicsItems.ITEM_HYDRAULICBOOTS);
    }

    public static TextureAtlasSprite getSprite(Identifier sprite) {
	return CACHED_TEXTUREATLASSPRITES.getOrDefault(sprite, VoltaicClientRegister.whiteSprite());
    }

}
