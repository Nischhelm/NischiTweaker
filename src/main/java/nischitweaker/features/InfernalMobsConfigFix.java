package nischitweaker.features;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.versioning.ArtifactVersion;
import nischitweaker.Tags;
import nischitweaker.util.ForgeConfigMigrator;

import javax.annotation.Nullable;
import java.io.File;
import java.util.*;

public class InfernalMobsConfigFix {
    public static final String CFG_VERSION = "nischitweaker_1";
    private static final String GENERAL = "general";
    private static final String ENTITY_BLACKLIST = "Entity Blacklist";
    private static final String ALWAYS_INFERNAL = "Always Infernal Entities";
    private static final String OLD_PERMITTED_CATEGORY = "permittedentities";
    private static final String OLD_ALWAYS_INFERNAL_CATEGORY = "entitiesalwaysinfernal";
    private static final String DROPS = "Dropped Items";
    private static final String OLD_DROPS_PREFIX = "droppedItemIDs";
    private static final String BASE_HEALTH_CATEGORY = "entitybasehealth";
    private static final String ITEM_SEPARATOR = ",";

    private static Set<String> entityBlacklist = Collections.emptySet();
    private static Set<String> alwaysInfernal = Collections.emptySet();

    public static Configuration loadConfig(File file) {
        Configuration config = ForgeConfigMigrator.loadAndMigrate(file, CFG_VERSION, InfernalMobsConfigFix::migrate);
        if (isBaseHealthUnused()) ForgeConfigMigrator.removeCategory(config, BASE_HEALTH_CATEGORY);
        return config;
    }

    /**
     * FermiumMixins' SetHealth fix replaces the only usage of the entitybasehealth config
     */
    public static boolean isBaseHealthUnused() {
        return Loader.isModLoaded("fermiummixins") && fermiummixins.handlers.ConfigHandler.INFERNALMOBS_CONFIG.fixSetHealth;
    }

    private static void migrate(Configuration config, @Nullable ArtifactVersion fileVersion) {
        if (ForgeConfigMigrator.isOlderThan(fileVersion, "nischitweaker_1")) {
            migrateEntityMapToList(config, OLD_PERMITTED_CATEGORY, false, ENTITY_BLACKLIST);
            migrateEntityMapToList(config, OLD_ALWAYS_INFERNAL_CATEGORY, true, ALWAYS_INFERNAL);
            for (String tier : new String[]{"Elite", "Ultra", "Infernal"}) {
                ForgeConfigMigrator.moveProperty(config, GENERAL, OLD_DROPS_PREFIX + tier, DROPS, tier);
                ForgeConfigMigrator.splitToList(config, DROPS, tier, ITEM_SEPARATOR);
            }
        }
    }

    // one boolean per entity becomes a list of the entities that had the given value
    private static void migrateEntityMapToList(Configuration config, String oldCategory, boolean listedValue, String listName) {
        ConfigCategory entities = ForgeConfigMigrator.getCategory(config, oldCategory);
        if (entities == null) return;
        List<String> list = new ArrayList<>();
        for (Property property : entities.getOrderedValues())
            if (property.getBoolean(!listedValue) == listedValue) list.add(property.getName());
        ForgeConfigMigrator.removeCategory(config, oldCategory);
        if (!list.isEmpty())
            config.getCategory(GENERAL).put(listName, new Property(listName, list.toArray(new String[0]), Property.Type.STRING));
    }

    /**
     * Reads the drop list of a tier and joins it the way Infernal Mobs expects it
     */
    public static Property getDropList(Configuration config, String oldName, String defaultItems) {
        String tier = oldName.substring(OLD_DROPS_PREFIX.length());
        String[] items = config.get(DROPS, tier, defaultItems.split(ITEM_SEPARATOR),
                "List of equally likely to drop Items for " + tier + "s, syntax: ID-meta-stackSize-stackSizeRandomizer, everything but ID is optional").getStringList();
        return new Property(oldName, String.join(ITEM_SEPARATOR, items), Property.Type.STRING);
    }

    public static boolean isDropList(String name) {
        return name.startsWith(OLD_DROPS_PREFIX);
    }

    /**
     * Needs the entity registry, so it can only run once all entities are registered
     */
    public static void readEntityLists(Configuration config) {
        entityBlacklist = readEntityList(config, ENTITY_BLACKLIST, "Entities that never become Infernal, by registry name (modid:name)");
        alwaysInfernal = readEntityList(config, ALWAYS_INFERNAL, "Entities that always become Infernal, by registry name (modid:name)");
    }

    private static Set<String> readEntityList(Configuration config, String name, String comment) {
        Property property = config.get(GENERAL, name, new String[0], comment);
        String[] entries = toRegistryNames(property.getStringList(), name);
        property.set(entries);
        return new HashSet<>(Arrays.asList(entries));
    }

    // entries from before the migration are class names or entity names
    private static String[] toRegistryNames(String[] entries, String listName) {
        Set<String> result = new LinkedHashSet<>();
        for (String entry : entries) {
            if (entry.contains(":")) {
                result.add(entry);
                continue;
            }
            List<String> matches = new ArrayList<>();
            for (EntityEntry entityEntry : ForgeRegistries.ENTITIES.getValuesCollection())
                if (entityEntry.getRegistryName() != null && (entry.equals(entityEntry.getEntityClass().getSimpleName()) || entry.equals(entityEntry.getName())))
                    matches.add(entityEntry.getRegistryName().toString());
            if (matches.isEmpty()) {
                Tags.LOGGER.warn("Infernal Mobs {} entry '{}' doesn't match any entity, keeping it as it is", listName, entry);
                result.add(entry);
            } else result.addAll(matches);
        }
        return result.toArray(new String[0]);
    }

    public static boolean isBlacklisted(Entity entity) {
        ResourceLocation id = EntityList.getKey(entity);
        return id != null && entityBlacklist.contains(id.toString());
    }

    public static boolean isAlwaysInfernal(Entity entity) {
        ResourceLocation id = EntityList.getKey(entity);
        return id != null && alwaysInfernal.contains(id.toString());
    }
}
