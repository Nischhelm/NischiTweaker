package nischitweaker.features;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.common.versioning.ArtifactVersion;
import nischitweaker.util.ForgeConfigMigrator;

import javax.annotation.Nullable;
import java.io.File;
import java.util.*;

public class BattleTowersConfigFix {
    public static final String CFG_VERSION = "nischitweaker_1";
    private static final String MAIN_OPTIONS = "MainOptions";
    private static final String BIOME_BLACKLIST = "Biome Blacklist";
    private static final String OLD_BIOME_CATEGORY = "BiomeSpawnAllowed";
    public static final String CHEST_ITEMS = "BattleTowerChestItems";
    public static final String CHEST_ITEMS_COMMENT = "Syntax for each Item entry is 'Name-Meta-Spawnchance-minAmount-maxAmount'";
    private static final String ITEM_SEPARATOR = ";";

    private static Set<String> biomeBlacklist = Collections.emptySet();

    public static Configuration loadConfig(File file) {
        return ForgeConfigMigrator.loadAndMigrate(file, CFG_VERSION, BattleTowersConfigFix::migrate);
    }

    private static void migrate(Configuration config, @Nullable ArtifactVersion fileVersion) {
        if (ForgeConfigMigrator.isOlderThan(fileVersion, "nischitweaker_1")) {
            migrateBiomesToBlacklist(config);
            migrateChestItemsToLists(config);
        }
    }

    // one boolean per biome becomes a list of the biomes that were set to false
    private static void migrateBiomesToBlacklist(Configuration config) {
        ConfigCategory biomes = ForgeConfigMigrator.getCategory(config, OLD_BIOME_CATEGORY);
        if (biomes == null) return;
        List<String> blacklist = new ArrayList<>();
        for (Property property : biomes.getOrderedValues())
            if (!property.getBoolean(true)) blacklist.add(property.getName());
        ForgeConfigMigrator.removeCategory(config, OLD_BIOME_CATEGORY);
        if (!blacklist.isEmpty())
            config.getCategory(MAIN_OPTIONS).put(BIOME_BLACKLIST, new Property(BIOME_BLACKLIST, blacklist.toArray(new String[0]), Property.Type.STRING));
    }

    // "a;b;c" per floor becomes a list per floor
    private static void migrateChestItemsToLists(Configuration config) {
        ConfigCategory chestItems = ForgeConfigMigrator.getCategory(config, CHEST_ITEMS);
        if (chestItems == null) return;
        for (String name : new ArrayList<>(chestItems.keySet()))
            if (isFloor(name)) ForgeConfigMigrator.splitToList(config, CHEST_ITEMS, name, ITEM_SEPARATOR);
    }

    public static boolean isFloor(String name) {
        return name.startsWith("Floor ") || name.equals("Top Floor");
    }

    /**
     * Reads the item list of a floor and joins it the way Battle Towers expects it
     */
    public static Property getFloorItems(Configuration config, String floor, String defaultItems) {
        String[] items = config.get(CHEST_ITEMS, floor, defaultItems.split(ITEM_SEPARATOR)).getStringList();
        return new Property(floor, String.join(ITEM_SEPARATOR, items), Property.Type.STRING);
    }

    public static void readConfig(Configuration config) {
        biomeBlacklist = new HashSet<>(Arrays.asList(config.getStringList(BIOME_BLACKLIST, MAIN_OPTIONS, new String[0],
                "Biomes in which no Battle Towers generate, as registry name (minecraft:plains) or without the mod id (plains)")));
    }

    public static boolean isBiomeAllowed(Biome biome) {
        ResourceLocation id = biome.getRegistryName();
        return id == null || !biomeBlacklist.contains(id.toString()) && !biomeBlacklist.contains(id.getPath());
    }
}
