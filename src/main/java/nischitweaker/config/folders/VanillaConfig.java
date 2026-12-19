package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import nischitweaker.MixinUtil;
import nischitweaker.Tags;
import nischitweaker.config.ConfigFolder;
import nischitweaker.config.ConfigHandler;
import nischitweaker.features.ClientModDisconnectMessages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class VanillaConfig extends ConfigFolder {
    public static final String NAME = "Minecraft";
    public static final String DIR = ConfigHandler.ROOT + "." + NAME;

    static {
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.vanilla.json", () -> true);
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.srparasites.cylindricaldespawn.json", () -> ConfigHandler.vanilla.cylindricalDespawn, "srparasites");
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.forge.clientmoddisconnect.json", () -> ConfigHandler.vanilla.clientModDisconnectMessages.keySet());
    }

    @Config.Comment({
            "Increases frost walker frosted size by this amount. Big multipliers can be laggy.",
            "Disable mixin by setting to 1"
    })
    @Config.Name(FROST_WALKER_MULTI)
    @Config.RangeDouble(min = 0)
    public float frostWalkerMulti = 1.75F;
    public static final String FROST_WALKER_MULTI = "Frost Walker Size Multiplier (MixinToggle)";

    @Config.Comment({
            "Difficulty newly created singleplayer worlds start with. Dedicated servers use server.properties instead",
            "Disable mixin by setting to NORMAL",
            "This is meant to replace Global GameRules' feature, as that updates the config after each world unload"
    })
    @Config.Name(NEW_WORLD_DIFFICULTY)
    public Difficulty newWorldDifficulty = Difficulty.NORMAL;
    public static final String NEW_WORLD_DIFFICULTY = "New World Difficulty (MixinToggle)";
    public enum Difficulty { //Own enum so the config doesn't load EnumDifficulty during coremod construction (obfuscated names aren't remapped yet)
        PEACEFUL, EASY, NORMAL, HARD
    }

    @Config.Comment({
            "If level.dat or level.dat_old fail to load, keep a copy of them as level.dat_corrupted_<date> / level.dat_old_corrupted_<date>.",
            "Without this, a fresh level.dat gets created and the corrupted files are rotated away on the next saves"
    })
    @Config.Name(BACKUP_CORRUPTED_LEVEL_DAT)
    @Config.RequiresMcRestart
    public boolean backupCorruptedLevelDat = true;
    public static final String BACKUP_CORRUPTED_LEVEL_DAT = "Backup Corrupted level.dat (MixinToggle)";

    @Config.Comment({
            "Repairing two items in a crafting grid gives back each input's container item.",
            "For repairable items that have one (like No Tree Punching saws) this keeps both inputs in the grid, duping them.",
            "This makes the repair recipe consume both inputs fully."
    })
    @Config.Name(FIX_REPAIR_CONTAINER_ITEMS)
    @Config.RequiresMcRestart
    public boolean fixRepairContainerItems = true;
    public static final String FIX_REPAIR_CONTAINER_ITEMS = "Fix Repair Recipe Container Item Dupe (MixinToggle)";

    @Config.Comment({
            "Shift-clicking stacked potions or water bottles puts one into each empty bottle slot of the brewing stand.",
            "Shift-clicking blaze powder puts it into the fuel slot first and only into the ingredient slot once the fuel slot is full"
    })
    @Config.Name(BREWING_STAND_SHIFT_CLICK)
    @Config.RequiresMcRestart
    public boolean brewingStandShiftClick = true;
    public static final String BREWING_STAND_SHIFT_CLICK = "Brewing Stand Shift-Click Fix (MixinToggle)";

    @Config.Comment({
            "Stops sprinting when riding an entity like a boat.",
            "Without this, the server still thinks the player is sprinting while riding."
    })
    @Config.Name(STOP_SPRINTING_WHILE_RIDING)
    @Config.RequiresMcRestart
    public boolean stopSprintingWhileRiding = true;
    public static final String STOP_SPRINTING_WHILE_RIDING = "Stop Sprinting While Riding (MixinToggle)";

    @Config.Comment({
            "Natural mob spawning reuses one entity per mob type for checking whether a position is valid, like OptiFine does.",
            "Without this, a new entity gets constructed for every attempted spawn position, even though most attempts fail.",
            "Unlike OptiFine, the mob that actually spawns is always a new entity, so mods changing mobs during spawn checks (like InControl spawn rule actions) only apply their changes once.",
            "Disabled if OptiFine is installed"
    })
    @Config.Name(CACHE_SPAWN_CHECK_ENTITIES)
    @Config.RequiresMcRestart
    public boolean cacheSpawnCheckEntities = true;
    public static final String CACHE_SPAWN_CHECK_ENTITIES = "Cache Spawn Check Entities (MixinToggle)";

    @Config.Comment({
            "With only one player in a dimension, natural mob spawning only recalculates which chunks can spawn mobs when the player enters another chunk or once per second, like OptiFine does.",
            "Without this, they get recalculated every tick.",
            "Disabled if OptiFine is installed"
    })
    @Config.Name(CACHE_SPAWN_CHUNKS)
    @Config.RequiresMcRestart
    public boolean cacheSpawnChunks = true;
    public static final String CACHE_SPAWN_CHUNKS = "Cache Spawn Chunks (MixinToggle)";

    @Config.Comment({
            "Fixes MC-119369: boats breaking when falling specific distances (like 12, 13, 49 or 51 blocks).",
            "Imagine Matt Parker from Stand-up Maths reporting a bug in minecraft: https://www.youtube.com/watch?v=ei58gGM9Z8k",
            "NO_BREAK: boats never break from falling. ALWAYS_BREAK: boats always break when falling more than 3 blocks onto land, like in 1.8",
            "DISABLE_MIXIN: vanilla behaviour"
    })
    @Config.Name(BOAT_FALL_BREAK)
    @Config.RequiresMcRestart
    public BoatFallBreak boatFallBreak = BoatFallBreak.NO_BREAK;
    public static final String BOAT_FALL_BREAK = "Boat Fall Breaking (MixinToggle)";
    public enum BoatFallBreak {
        DISABLE_MIXIN, NO_BREAK, ALWAYS_BREAK
    }

    @Config.Comment({
            "Each nether portal remembers which portal it leads to, for all players and other entities.",
            "Going through a portal for the first time finds or builds the destination portal like vanilla and links to it.",
            "If the destination portal doesn't lead anywhere yet, it links back.",
            "Several portals can lead to the same portal, but that one only leads back to the first of them.",
            "Without this, every trip searches for the closest portal, so the way back often ends up at a different portal or builds a new one"
    })
    @Config.Name(NETHER_PORTAL_LINKS)
    @Config.RequiresMcRestart
    public boolean netherPortalLinks = true;
    public static final String NETHER_PORTAL_LINKS = "Nether Portal Links (MixinToggle)";

    @Config.Comment({
            "Mobs only check the horizontal distance to the closest player for despawning, like mob spawning does.",
            "Without this, mobs on the ground despawn instantly while a player is more than 128 blocks above them.",
            "Also applies to SRParasites' own despawn logic if it is installed"
    })
    @Config.Name(CYLINDRICAL_DESPAWN)
    @Config.RequiresMcRestart
    public boolean cylindricalDespawn = false;
    public static final String CYLINDRICAL_DESPAWN = "Cylindrical Despawn Distance (MixinToggle)";

    @Config.Comment({
            "Creature types that use the cylindrical despawn distance. Vanilla types are MONSTER, CREATURE, AMBIENT and WATER_CREATURE"
    })
    @Config.Name("Cylindrical Despawn Creature Types")
    public Set<String> cylindricalDespawnCreatureTypes = new LinkedHashSet<>(Collections.singletonList("MONSTER"));

    @Config.Comment({
            "Items that can be eaten - without restoring hunger.",
            "Only works for items that can't be used with right click already.",
            "Empty list to disable mixin (requires restart)"
    })
    @Config.Name(EDIBLE_ITEMS)
    public Set<String> edibleItemNames = new LinkedHashSet<>();
    public static final String EDIBLE_ITEMS = "Edible Items (MixinToggle)";

    @Config.Ignore
    private final Set<Item> edibleItems = new HashSet<>();

    @Config.Comment({
            "Servers reject joining clients with these messages, instead of Forge's own rejection or the client's \"Fatally missing registry entries\".",
            "Map of disconnect message to conditions the client's mods have to fulfill. The first message with all conditions fulfilled is used.",
            "Conditions: +modid (client has the mod) or -modid (client doesn't have the mod),",
            "optionally with a version range: +modid@[1.2,) (client has the mod in a version within the range) or -modid@[1.2,) (client doesn't have the mod in a version within the range).",
            "Use \\n for line breaks and § for formatting codes.",
            "Empty map to disable mixin (requires restart)"
    })
    @Config.Name("Client Mod Disconnect Messages (MixinToggle)")
    public Map<String, ArrayList<String>> clientModDisconnectMessages = new LinkedHashMap<>();

    @Override
    protected void updateConfig() {
        edibleItems.clear();
        for (String name : edibleItemNames) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(name.trim()));
            if (item != null) edibleItems.add(item);
        }
        ClientModDisconnectMessages.update(clientModDisconnectMessages);
    }

    public boolean hasCylindricalDespawn(String creatureTypeName) {
        return cylindricalDespawnCreatureTypes.contains(creatureTypeName);
    }

    public boolean isEdible(Item item) {
        return edibleItems.contains(item);
    }
}
