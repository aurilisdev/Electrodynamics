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
import electrodynamics.client.render.tile.RenderLogisticalWire;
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
import electrodynamics.registers.ElectrodynamicsFluids;
import electrodynamics.registers.ElectrodynamicsItems;
import electrodynamics.registers.ElectrodynamicsMenuTypes;
import electrodynamics.registers.ElectrodynamicsTiles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterStandalone;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import voltaic.client.VoltaicClientRegister;
import voltaic.client.guidebook.ScreenGuidebook;
import voltaic.client.misc.SWBFClientExtensions;
import voltaic.common.fluid.SimpleWaterBasedFluidType;
import voltaic.common.item.gear.ItemVoltaicArmor;
import voltaic.registers.VoltaicDataComponentTypes;

@OnlyIn(Dist.CLIENT)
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
    public static final ResourceLocation TEXTURE_QUARRYARM = Electrodynamics.rl("block/custom/quarryarm");
    public static final ResourceLocation TEXTURE_QUARRYARM_DARK = Electrodynamics.rl("block/custom/quarrydark");

    private static final HashMap<ResourceLocation, TextureAtlasSprite> CACHED_TEXTUREATLASSPRITES = new HashMap<>();
    // for registration purposes only!
    private static final List<ResourceLocation> CUSTOM_TEXTURES = List
	    .of(ElectrodynamicsClientRegister.TEXTURE_QUARRYARM, ElectrodynamicsClientRegister.TEXTURE_QUARRYARM_DARK);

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

    @SubscribeEvent
    public static void registerMenus(RegisterMenuScreensEvent event) {
	event.register(ElectrodynamicsMenuTypes.CONTAINER_COALGENERATOR.get(), ScreenCoalGenerator::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_LATHE.get(), ScreenLathe::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_WIREMILL.get(), ScreenWireMill::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_WIREMILLDOUBLE.get(), ScreenWireMillDouble::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_WIREMILLTRIPLE.get(), ScreenWireMillTriple::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_MINERALCRUSHER.get(), ScreenMineralCrusher::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_MINERALCRUSHERDOUBLE.get(), ScreenMineralCrusherDouble::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_MINERALCRUSHERTRIPLE.get(), ScreenMineralCrusherTriple::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_MINERALGRINDER.get(), ScreenMineralGrinder::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_MINERALGRINDERDOUBLE.get(), ScreenMineralGrinderDouble::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_MINERALGRINDERTRIPLE.get(), ScreenMineralGrinderTriple::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_OXIDATIONFURNACE.get(), ScreenOxidationFurnace::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_ENERGIZEDALLOYER.get(), ScreenEnergizedAlloyer::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_REINFORCEDALLOYER.get(), ScreenReinforcedAlloyer::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_ELECTRICFURNACE.get(), ScreenElectricFurnace::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_ELECTRICFURNACEDOUBLE.get(),
		ScreenElectricFurnaceDouble::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_ELECTRICFURNACETRIPLE.get(),
		ScreenElectricFurnaceTriple::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_ELECTRICARCFURNACE.get(), ScreenElectricArcFurnace::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_ELECTRICARCFURNACEDOUBLE.get(),
		ScreenElectricArcFurnaceDouble::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_ELECTRICARCFURNACETRIPLE.get(),
		ScreenElectricArcFurnaceTriple::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_BATTERYBOX.get(), ScreenBatteryBox::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_FERMENTATIONPLANT.get(), ScreenFermentationPlant::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_MINERALWASHER.get(), ScreenMineralWasher::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_CHEMICALMIXER.get(), ScreenChemicalMixer::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_CHEMICALCRYSTALLIZER.get(), ScreenChemicalCrystallizer::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_CHARGER.get(), ScreenChargerGeneric::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_TANK.get(), ScreenFluidTankGeneric::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_COMBUSTION_CHAMBER.get(), ScreenCombustionChamber::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_SOLARPANEL.get(), ScreenSolarPanel::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_WINDMILL.get(), ScreenWindmill::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_HYDROELECTRICGENERATOR.get(),
		ScreenHydroelectricGenerator::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_CREATIVEPOWERSOURCE.get(), ScreenCreativePowerSource::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_CREATIVEFLUIDSOURCE.get(), ScreenCreativeFluidSource::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_FLUIDVOID.get(), ScreenFluidVoid::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_SEISMICSCANNER.get(), ScreenSeismicScanner::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_ELECTROLYTICSEPARATOR.get(),
		ScreenElectrolyticSeparator::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_SEISMICRELAY.get(), ScreenSeismicRelay::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_COOLANTRESAVOIR.get(), ScreenCoolantResavoir::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_MOTORCOMPLEX.get(), ScreenMotorComplex::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_QUARRY.get(), ScreenQuarry::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_GASTANK.get(), ScreenGasTankGeneric::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_COMPRESSOR.get(), ScreenCompressor::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_DECOMPRESSOR.get(), ScreenDecompressor::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_ADVANCEDCOMPRESSOR.get(), ScreenAdvancedCompressor::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_ADVANCEDDECOMPRESSOR.get(), ScreenAdvancedDecompressor::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_GASVENT.get(), ScreenGasVent::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_THERMOELECTRICMANIPULATOR.get(),
		ScreenThermoelectricManipulator::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_GASPIPEPUMP.get(), ScreenGasPipePump::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_FLUIDPIPEPUMP.get(), ScreenFluidPipePump::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_GASPIPEFILTER.get(), ScreenGasPipeFilter::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_FLUIDPIPEFILTER.get(), ScreenFluidPipeFilter::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_ELECTRICDRILL.get(), ScreenElectricDrill::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_POTENTIOMETER.get(), ScreenPotentiometer::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_ADVANCEDDOWNGRADETRANSFORMER.get(),
		ScreenAdvancedDowngradeTransformer::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_ADVANCEDUPGRADETRANSFORMER.get(),
		ScreenAdvancedUpgradeTransformer::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_CIRCUITMONITOR.get(), ScreenCircuitMonitor::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_GASCOLLECTOR.get(), ScreenGasCollector::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_CHEMICALREACTOR.get(), ScreenChemicalReactor::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_CREATIVEGASSOURCE.get(), ScreenCreativeGasSource::new);
	event.register(ElectrodynamicsMenuTypes.CONTAINER_ELECTROLOSISCHAMBER.get(), ScreenElectrolosisChamber::new);

	// PARKED: Mekanism - no 1.21.4+ build available. Restored with the dependency.
	// if (ModList.get().isLoaded(Voltaic.MEKANISM_ID)) {
	// MekanismClientHandler.registerMenus(event);
	// }
    }

    @SubscribeEvent
    public static void registerEntities(EntityRenderersEvent.RegisterRenderers event) {
	event.registerEntityRenderer(ElectrodynamicsEntities.ENTITY_ENERGYBLAST.get(), RenderEnergyBlast::new);
	event.registerEntityRenderer(ElectrodynamicsEntities.ENTITY_METALROD.get(), RenderMetalRod::new);

	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_ADVANCEDSOLARPANEL.get(),
		RenderAdvancedSolarPanel::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_BATTERYBOX.get(), RenderBatteryBox::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_LITHIUMBATTERYBOX.get(),
		RenderLithiumBatteryBox::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_CARBYNEBATTERYBOX.get(),
		RenderCarbyneBatteryBox::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_HYDROELECTRICGENERATOR.get(),
		RenderHydroelectricGenerator::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_WINDMILL.get(), RenderWindmill::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_MINERALCRUSHER.get(), RenderMineralCrusher::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_MINERALCRUSHERDOUBLE.get(),
		RenderMineralCrusherDouble::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_MINERALCRUSHERTRIPLE.get(),
		RenderMineralCrusherTriple::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_MINERALGRINDER.get(), RenderMineralGrinder::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_MINERALGRINDERDOUBLE.get(),
		RenderMineralGrinderDouble::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_MINERALGRINDERTRIPLE.get(),
		RenderMineralGrinderTriple::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_FERMENTATIONPLANT.get(),
		RenderFermentationPlant::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_COMBUSTIONCHAMBER.get(),
		RenderCombustionChamber::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_MINERALWASHER.get(), RenderMineralWasher::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_CHEMICALMIXER.get(), RenderChemicalMixer::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_MULTIMETERBLOCK.get(), RenderMultimeterBlock::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_LATHE.get(), RenderLathe::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_CHARGERLV.get(), RenderChargerGeneric::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_CHARGERMV.get(), RenderChargerGeneric::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_CHARGERHV.get(), RenderChargerGeneric::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_SEISMICRELAY.get(), RenderSeismicRelay::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_COOLANTRESAVOIR.get(), RenderCoolantResavoir::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_TANKHSLA.get(), RenderTankGeneric::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_TANKREINFORCED.get(), RenderTankGeneric::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_TANKSTEEL.get(), RenderTankGeneric::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_MOTORCOMPLEX.get(), RenderMotorComplex::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_ELECTROLYTICSEPARATOR.get(),
		RenderElectrolyticSeparator::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_GASPIPEPUMP.get(), RenderGasPipePump::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_FLUIDPIPEPUMP.get(), RenderFluidPipePump::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_LOGISTICALWIRE.get(), RenderLogisticalWire::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_ELECTROLOSISCHAMBER.get(),
		RenderElectrolosisChamber::new);

	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_WIRE.get(), RenderConnectBlock::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_LOGISTICALWIRE.get(), RenderConnectBlock::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_PIPE.get(), RenderConnectBlock::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_GAS_PIPE.get(), RenderConnectBlock::new);

	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_ADVANCEDUPGRADETRANSFORMER.get(),
		RenderAdvancedTransformer.RenderAdvancedUpgradeTransformer::new);
	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_ADVANCEDDOWNGRADETRANSFORMER.get(),
		RenderAdvancedTransformer.RenderAdvancedDowngradeTransformer::new);

	event.registerBlockEntityRenderer(ElectrodynamicsTiles.TILE_CHEMICALREACTOR.get(), RenderChemicalReactor::new);
    }

    @SubscribeEvent
    public static void cacheCustomTextureAtlases(TextureAtlasStitchedEvent event) {
	if (event.getAtlas().location().equals(TextureAtlas.LOCATION_BLOCKS)) {
	    CACHED_TEXTUREATLASSPRITES.clear();
	    for (ResourceLocation loc : CUSTOM_TEXTURES) {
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
	    public ResourceLocation getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, ResourceLocation _default) {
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
	    public ResourceLocation getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, ResourceLocation _default) {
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
	    public ResourceLocation getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, ResourceLocation _default) {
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
	    public ResourceLocation getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, ResourceLocation _default) {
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
	    public ResourceLocation getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, ResourceLocation _default) {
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
	    public ResourceLocation getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, ResourceLocation _default) {
		return ItemHydraulicBoots.TEXTURE_LOCATION;
	    }
	}, ElectrodynamicsItems.ITEM_HYDRAULICBOOTS);
	/* FLUIDS */

	ElectrodynamicsFluids.FLUIDS.getEntries().forEach(fluid -> {
	    event.registerFluidType(new SWBFClientExtensions((SimpleWaterBasedFluidType) fluid.get().getFluidType()),
		    fluid.get().getFluidType());
	});

    }

    public static TextureAtlasSprite getSprite(ResourceLocation sprite) {
	return CACHED_TEXTUREATLASSPRITES.getOrDefault(sprite, VoltaicClientRegister.whiteSprite());
    }

}
