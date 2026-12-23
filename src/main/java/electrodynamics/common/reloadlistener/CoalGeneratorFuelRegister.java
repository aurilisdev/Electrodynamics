package electrodynamics.common.reloadlistener;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;

import org.apache.logging.log4j.Logger;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import electrodynamics.common.packet.types.client.PacketSetClientCoalGenFuels;
import electrodynamics.prefab.utilities.ElectroFuels;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import voltaic.Voltaic;

public class CoalGeneratorFuelRegister extends SimplePreparableReloadListener<JsonObject> {

    public static final CoalGeneratorFuelRegister INSTANCE = new CoalGeneratorFuelRegister();

    public static final String KEY = "values";
    public static final String FOLDER = "machines";
    public static final String FILE_NAME = "coal_generator_fuels";

    protected static final String JSON_EXTENSION = ".json";
    protected static final int JSON_EXTENSION_LENGTH = JSON_EXTENSION.length();

    private static final Gson GSON = new Gson();

    private final HashSet<Item> fuels = new HashSet<>();

    // MC 26.3: burn times are resolved server-side (COOKING_FUEL component + loot
    // context)
    // and synced with the fuel list, because clients cannot build a real loot
    // context.
    private final Map<Item, Integer> clientBurnTicks = new HashMap<>();

    private final HashSet<TagKey<Item>> tags = new HashSet<>();

    private final Logger logger = Voltaic.LOGGER;

    @Override
    protected JsonObject prepare(ResourceManager manager, ProfilerFiller profiler) {
	JsonObject combinedFuelsJson = new JsonObject();

	List<Entry<Identifier, Resource>> resources = new ArrayList<>(
		manager.listResources(FOLDER, CoalGeneratorFuelRegister::isJson).entrySet());
	Collections.reverse(resources);
	JsonArray combinedArray = new JsonArray();
	for (Entry<Identifier, Resource> entry : resources) {
	    Identifier loc = entry.getKey();
	    final String namespace = loc.getNamespace();
	    final String filePath = loc.getPath();
	    final String dataPath = filePath.substring(FOLDER.length() + 1, filePath.length() - JSON_EXTENSION_LENGTH);

	    final Identifier jsonFile = Identifier.fromNamespaceAndPath(namespace, dataPath);

	    Resource resource = entry.getValue();
	    try (final InputStream inputStream = resource.open();
		    final Reader reader = new BufferedReader(
			    new InputStreamReader(inputStream, StandardCharsets.UTF_8));) {
		final JsonObject json = (JsonObject) GsonHelper.fromJson(GSON, reader, JsonElement.class);
		combinedArray.addAll(json.get(KEY).getAsJsonArray());
	    } catch (RuntimeException | IOException exception) {
		logger.error("Data loader for {} could not read data {} from file {} in data pack {}", FOLDER, jsonFile,
			loc, resource.sourcePackId(), exception);
	    }

	}
	combinedFuelsJson.add(KEY, combinedArray);

	return combinedFuelsJson;
    }

    @Override
    protected void apply(@SuppressWarnings("null")     JsonObject json, ResourceManager manager, ProfilerFiller profiler) {
	fuels.clear();
	tags.clear();
	ArrayList<String> list = GSON.fromJson(json.get(KEY).getAsJsonArray(), ArrayList.class);
	list.forEach(key -> {
	    if (key.charAt(0) == '#') {
		tags.add(ItemTags.create(Identifier.parse(key.substring(1))));
	    } else {
		BuiltInRegistries.ITEM.get(Identifier.parse(key)).ifPresent(ref -> fuels.add(ref.value()));
	    }
	});

    }

    public void generateTagValues() {
	tags.forEach(tag -> {
	    for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) {
		fuels.add(holder.value());
	    }
	});
	tags.clear();
    }

    public void setClientValues(Map<Item, Integer> fuelsWithBurnTicks) {
	this.fuels.clear();
	this.fuels.addAll(fuelsWithBurnTicks.keySet());
	this.clientBurnTicks.clear();
	this.clientBurnTicks.putAll(fuelsWithBurnTicks);
    }

    public Map<Item, Integer> getClientBurnTicks() {
	return clientBurnTicks;
    }

    public CoalGeneratorFuelRegister subscribeAsSyncable() {
	NeoForge.EVENT_BUS.addListener(getDatapackSyncListener());
	return this;
    }

    public HashSet<Item> getFuels() {
	return fuels;
    }

    public boolean isFuel(Item item) {
	return fuels.contains(item);
    }

    private Consumer<OnDatapackSyncEvent> getDatapackSyncListener() {
	return event -> {
	    generateTagValues();
	    ServerLevel serverLevel = event.getPlayerList().getServer().overworld();
	    HashMap<Item, Integer> fuelsWithBurnTicks = new HashMap<>(
		    ElectroFuels.resolveBurnTimes(serverLevel, fuels));
	    ServerPlayer player = event.getPlayer();
	    PacketSetClientCoalGenFuels packet = new PacketSetClientCoalGenFuels(fuelsWithBurnTicks);
	    if (player == null) {
		PacketDistributor.sendToAllPlayers(packet);
	    } else {
		PacketDistributor.sendToPlayer(player, packet);
	    }
	};
    }

    private static boolean isJson(final Identifier filename) {
	return filename.getPath().contains(FILE_NAME + JSON_EXTENSION);
    }

}
