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

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class VanillaConfig extends ConfigFolder {

    static {
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.vanilla.frostwalkermulti.json", () -> ConfigHandler.vanilla.frostWalkerMulti != 1F);
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.vanilla.newworlddifficulty.json", () -> ConfigHandler.vanilla.newWorldDifficulty != Difficulty.NORMAL);
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.vanilla.boatfallbreak.json", () -> ConfigHandler.vanilla.boatFallBreak != BoatFallBreak.DISABLE_MIXIN);
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.srparasites.cylindricaldespawn.json", () -> ConfigHandler.vanilla.cylindricalDespawn, "srparasites");
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.vanilla.edibleitems.json", () -> ConfigHandler.vanilla.edibleItemNames);
    }

    @Config.Comment({
            "Increases frost walker frosted size by this amount. Big multipliers can be laggy.",
            "Disable mixin by setting to 1"
    })
    @Config.Name("Frost Walker Size Multiplier (MixinToggle)")
    @Config.RangeDouble(min = 0)
    public float frostWalkerMulti = 1.75F;

    @Config.Comment({
            "Difficulty newly created singleplayer worlds start with. Dedicated servers use server.properties instead",
            "Disable mixin by setting to NORMAL",
            "This is meant to replace Global GameRules' feature, as that updates the config after each world unload"
    })
    @Config.Name("New World Difficulty (MixinToggle)")
    public Difficulty newWorldDifficulty = Difficulty.NORMAL;
    public enum Difficulty { //Own enum so the config doesn't load EnumDifficulty during coremod construction (obfuscated names aren't remapped yet)
        PEACEFUL, EASY, NORMAL, HARD
    }

    @Config.Comment({
            "If level.dat or level.dat_old fail to load, keep a copy of them as level.dat_corrupted_<date> / level.dat_old_corrupted_<date>.",
            "Without this, a fresh level.dat gets created and the corrupted files are rotated away on the next saves"
    })
    @Config.Name("Backup Corrupted level.dat (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.vanilla.corruptedleveldat.json", defaultValue = true)
    public boolean backupCorruptedLevelDat = true;

    @Config.Comment({
            "Repairing two items in a crafting grid gives back each input's container item.",
            "For repairable items that have one (like No Tree Punching saws) this keeps both inputs in the grid, duping them.",
            "This makes the repair recipe consume both inputs fully."
    })
    @Config.Name("Fix Repair Recipe Container Item Dupe (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.vanilla.repaircontaineritems.json", defaultValue = true)
    public boolean fixRepairContainerItems = true;

    @Config.Comment({
            "Shift-clicking stacked potions or water bottles puts one into each empty bottle slot of the brewing stand.",
            "Shift-clicking blaze powder puts it into the fuel slot first and only into the ingredient slot once the fuel slot is full"
    })
    @Config.Name("Brewing Stand Shift-Click Fix (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.vanilla.brewingstandshiftclick.json", defaultValue = true)
    public boolean brewingStandShiftClick = true;

    @Config.Comment({
            "Stops sprinting when riding an entity like a boat.",
            "Without this, the server still thinks the player is sprinting while riding."
    })
    @Config.Name("Stop Sprinting While Riding (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.vanilla.ridingsprint.json", defaultValue = true)
    public boolean stopSprintingWhileRiding = true;

    @Config.Comment({
            "Natural mob spawning reuses one entity per mob type for checking whether a position is valid, like OptiFine does.",
            "Without this, a new entity gets constructed for every attempted spawn position, even though most attempts fail.",
            "Unlike OptiFine, the mob that actually spawns is always a new entity, so mods changing mobs during spawn checks (like InControl spawn rule actions) only apply their changes once.",
            "Disabled if OptiFine is installed"
    })
    @Config.Name("Cache Spawn Check Entities (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.vanilla.sampleentitycache.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "optifine", desired = false, warnIngame = false, reason = "OptiFine replaces natural spawning with its own version of this")
    public boolean cacheSpawnCheckEntities = true;

    @Config.Comment({
            "With only one player in a dimension, natural mob spawning only recalculates which chunks can spawn mobs when the player enters another chunk or once per second, like OptiFine does.",
            "Without this, they get recalculated every tick.",
            "Disabled if OptiFine is installed"
    })
    @Config.Name("Cache Spawn Chunks (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.vanilla.spawnchunkcache.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "optifine", desired = false, warnIngame = false, reason = "OptiFine replaces natural spawning with its own version of this")
    public boolean cacheSpawnChunks = true;

    @Config.Comment({
            "Fixes MC-119369: boats breaking when falling specific distances (like 12, 13, 49 or 51 blocks).",
            "Imagine Matt Parker from Stand-up Maths reporting a bug in minecraft: https://www.youtube.com/watch?v=ei58gGM9Z8k",
            "NO_BREAK: boats never break from falling. ALWAYS_BREAK: boats always break when falling more than 3 blocks onto land, like in 1.8",
            "DISABLE_MIXIN: vanilla behaviour"
    })
    @Config.Name("Boat Fall Breaking (MixinToggle)")
    @Config.RequiresMcRestart
    public BoatFallBreak boatFallBreak = BoatFallBreak.NO_BREAK;
    public enum BoatFallBreak {
        DISABLE_MIXIN, NO_BREAK, ALWAYS_BREAK
    }

    @Config.Comment({
            "Mobs only check the horizontal distance to the closest player for despawning, like mob spawning does.",
            "Without this, mobs on the ground despawn instantly while a player is more than 128 blocks above them.",
            "Also applies to SRParasites' own despawn logic if it is installed"
    })
    @Config.Name("Cylindrical Despawn Distance (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.vanilla.cylindricaldespawn.json", defaultValue = false)
    public boolean cylindricalDespawn = false;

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
    @Config.Name("Edible Items (MixinToggle)")
    public Set<String> edibleItemNames = new LinkedHashSet<>();

    @Config.Ignore
    private final Set<Item> edibleItems = new HashSet<>();

    @Override
    protected void updateConfig() {
        edibleItems.clear();
        for (String name : edibleItemNames) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(name.trim()));
            if (item != null) edibleItems.add(item);
        }
    }

    public boolean hasCylindricalDespawn(String creatureTypeName) {
        return cylindricalDespawnCreatureTypes.contains(creatureTypeName);
    }

    public boolean isEdible(Item item) {
        return edibleItems.contains(item);
    }
}
