package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import nischitweaker.MixinUtil;
import nischitweaker.Tags;
import nischitweaker.config.ConfigFolder;
import nischitweaker.config.ConfigHandler;

import java.util.*;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class EBWizardryConfig extends ConfigFolder {
    public static final String NAME = "Electroblob's Wizardry";
    public static final String DIR = ConfigHandler.ROOT + "." + NAME;

    static {
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.ebwizardry.json", () -> true, "ebwizardry");
    }

    @Config.Comment({
            "Wizards don't sell or drop wizard armor, it can't be crafted, can't be charged with mana flasks",
            "and its imbuement altar recipes are hidden from JEI. Magic silk can't be crafted and is hidden from JEI"
    })
    @Config.Name(DISABLE_ARMOR)
    public boolean disableArmor = true;
    public static final String DISABLE_ARMOR = "Disable Wizard Armor (MixinToggle)";

    @Config.Comment("Wizards don't sell arcane tomes")
    @Config.Name(DISABLE_TOME_TRADES)
    public boolean disableTomeTrades = true;
    public static final String DISABLE_TOME_TRADES = "Disable Arcane Tome Trades (MixinToggle)";

    @Config.Comment("Wizards don't sell wand upgrades")
    @Config.Name(DISABLE_UPGRADE_TRADES)
    public boolean disableUpgradeTrades = true;
    public static final String DISABLE_UPGRADE_TRADES = "Disable Wand Upgrade Trades (MixinToggle)";

    @Config.Comment("Wizards and evil wizards don't drop their wand")
    @Config.Name(DISABLE_WAND_DROPS)
    public boolean disableWandDrops = true;
    public static final String DISABLE_WAND_DROPS = "Disable Wizard Wand Drops (MixinToggle)";

    @Config.Comment({
            "Armor upgrades can't be put into the arcane workbench to upgrade wizard armor,",
            "they don't generate in wizardry chests and their workbench recipes are hidden from JEI"
    })
    @Config.Name(DISABLE_ARMOR_UPGRADES)
    public boolean disableArmorUpgrades = true;
    public static final String DISABLE_ARMOR_UPGRADES = "Disable Armor Upgrades (MixinToggle)";

    @Config.Comment({
            "Blank scrolls can't be turned into spell scrolls in the arcane workbench,",
            "spell scrolls don't generate in chests and their workbench recipes are hidden from JEI"
    })
    @Config.Name(DISABLE_SCROLLS)
    public boolean disableScrolls = true;
    public static final String DISABLE_SCROLLS = "Disable Spell Scrolls (MixinToggle)";

    @Config.Comment("Set arcane tome max stack size to 16")
    @Config.Name(ARCANE_TOME_STACK_SIZE)
    public boolean arcaneTomeStackSize = true;
    public static final String ARCANE_TOME_STACK_SIZE = "Arcane Tome Stack Size (MixinToggle)";

    @Config.Comment("Arcane workbench spell book slots don't accept spells of a higher tier than the wand")
    @Config.Name(SPELL_BOOK_WAND_TIER)
    public boolean spellBookWandTier = true;
    public static final String SPELL_BOOK_WAND_TIER = "Limit Spell Books To Wand Tier (MixinToggle)";

    @Config.Comment("Show the applied upgrades in the wand tooltip")
    @Config.Name(WAND_UPGRADE_TOOLTIP)
    public boolean wandUpgradeTooltip = true;
    public static final String WAND_UPGRADE_TOOLTIP = "Wand Upgrade Tooltip (MixinToggle)";

    @Config.Comment("Remove ebwizardry enchantment info pages from JEI")
    @Config.Name(JEI_ENCHANTMENT_INFO)
    public boolean jeiEnchantmentInfo = true;
    public static final String JEI_ENCHANTMENT_INFO = "Remove Enchantments from JEI (MixinToggle)";

    @Config.Comment("Life drain and the ring of leeching don't heal when hitting a target dummy")
    @Config.Name(NO_DUMMY_LIFE_STEAL)
    public boolean noDummyLifeSteal = true;
    public static final String NO_DUMMY_LIFE_STEAL = "No Life Steal From Target Dummies (MixinToggle)";

    @Config.Comment("Lycanites mobs hit by the intimidate spell flee from the caster like other mobs, except bosses")
    @Config.Name(INTIMIDATE_LYCANITES)
    public boolean intimidateLycanites = true;
    public static final String INTIMIDATE_LYCANITES = "Intimidate Affects Lycanites Mobs (MixinToggle)";

    @Config.Comment({
            "Mobs that the grapple spell can't pull (modid:name), PLAYER for players",
            "Leave empty to disable mixin (requires restart)"
    })
    @Config.Name(GRAPPLE_BLACKLIST)
    public Set<String> grappleBlacklist = new LinkedHashSet<>(Arrays.asList(
            "PLAYER",
            "minecraft:ender_dragon"
    ));
    public static final String GRAPPLE_BLACKLIST = "Grapple Mob Blacklist (MixinToggle)";

    @Config.Comment("Mobs pulled by a player's grapple spell attack that player")
    @Config.Name(GRAPPLE_AGGRO)
    public boolean grappleAggro = true;
    public static final String GRAPPLE_AGGRO = "Grapple Aggros Mobs (MixinToggle)";

    @Config.Comment({
            "Wands use Trinkets and Baubles mana instead of storing their own mana.",
            "Condenser and siphon upgrades, the rings of condensing and extraction and mana flasks refill the player's mana instead.",
            "Wands can't be charged with crystals anymore, wizard armor keeps its own mana."
    })
    @Config.Name(WANDS_USE_PLAYER_MANA)
    @Config.RequiresMcRestart
    public boolean wandsUsePlayerMana = false;
    public static final String WANDS_USE_PLAYER_MANA = "Wands Use Player Mana (MixinToggle)";

    @Config.Comment({
            "Trinkets and Baubles mana per point of Wizardry mana.",
            "Spell costs are divided by how much more mana the wand could store than a novice wand without upgrades, so higher wand tiers and storage upgrades make spells cheaper.",
            "Refills from condenser and siphon upgrades, rings and mana flasks use the same multiplier."
    })
    @Config.Name("Wand Mana Multiplier")
    @Config.RangeDouble(min = 0)
    public float spellManaCostMultiplier = 0.15F;

    @Config.Comment({
            "Blocks that wizardry spells cannot break",
            "Leave empty to disable mixin (requires restart)"
    })
    @Config.Name(WIZARDRY_UNBREAKABLE_BLOCKS)
    public Set<String> wizardryUnbreakableBlocks = new LinkedHashSet<>(Arrays.asList(
            "minecraft:mob_spawner",
            "minecraft:chest"
    ));
    public static final String WIZARDRY_UNBREAKABLE_BLOCKS = "Wizardry Unbreakable Blocks (MixinToggle)";

    @Config.Comment({
            "Loot that can generate in wizardry chests (including the loot it adds to dungeons and jungle temple dispensers).",
            "Removing a category removes it from all of them, the rest of their loot stays.",
            "Loot disabled by the toggles above is removed regardless."
    })
    @Config.Name("Chest Loot")
    public Set<String> chestLoot = new LinkedHashSet<>(CHEST_LOOT_CATEGORIES.keySet());

    private final Set<Block> unbreakableBlocks = new HashSet<>();
    private final Set<ResourceLocation> ungrappleableMobs = new HashSet<>();
    private boolean playersUngrappleable = false;

    public EBWizardryConfig() {
        super("ebwizardry");
    }

    @Override
    protected void updateConfig() {
        unbreakableBlocks.clear();
        for (String name : wizardryUnbreakableBlocks) {
            ResourceLocation loc = new ResourceLocation(name.trim());
            if (ForgeRegistries.BLOCKS.containsKey(loc)) unbreakableBlocks.add(ForgeRegistries.BLOCKS.getValue(loc));
        }

        ungrappleableMobs.clear();
        playersUngrappleable = false;
        for (String name : grappleBlacklist) {
            if (name.trim().equalsIgnoreCase("PLAYER")) playersUngrappleable = true;
            else ungrappleableMobs.add(new ResourceLocation(name.trim()));
        }
    }

    public boolean isWizardryUnbreakable(Block block) {
        return unbreakableBlocks.contains(block);
    }

    public boolean arePlayersUngrappleable() {
        return playersUngrappleable;
    }

    public boolean isUngrappleable(ResourceLocation mob) {
        return ungrappleableMobs.contains(mob);
    }

    public static final Map<String, List<String>> CHEST_LOOT_CATEGORIES = new LinkedHashMap<>();
    static {
        chestLootCategory("wizard armor", "ebwizardry:subsets/wizard_armour");
        chestLootCategory("armor upgrades", "ebwizardry:subsets/armour_upgrades");
        chestLootCategory("wand upgrades", "ebwizardry:subsets/wand_upgrades");
        chestLootCategory("arcane tomes", "ebwizardry:subsets/arcane_tomes");
        chestLootCategory("uncommon artefacts", "ebwizardry:subsets/uncommon_artefacts");
        chestLootCategory("rare artefacts", "ebwizardry:subsets/rare_artefacts");
        chestLootCategory("epic artefacts", "ebwizardry:subsets/epic_artefacts");
        chestLootCategory("spell books", "ebwizardry:spell_book");
        chestLootCategory("ruined spell books", "ebwizardry:ruined_spell_book");
        chestLootCategory("spell scrolls", "ebwizardry:scroll");
        chestLootCategory("identification scrolls", "ebwizardry:identification_scroll");
        chestLootCategory("bombs", "ebwizardry:firebomb", "ebwizardry:poison_bomb", "ebwizardry:smoke_bomb", "ebwizardry:spark_bomb");
        chestLootCategory("crystals", "ebwizardry:magic_crystal", "ebwizardry:crystal_shard", "ebwizardry:subsets/elemental_crystals", "ebwizardry:grand_crystal");
        chestLootCategory("astral diamonds", "ebwizardry:astral_diamond");
        chestLootCategory("purifying elixirs", "ebwizardry:purifying_elixir");
    }

    private static void chestLootCategory(String name, String... entries) {
        CHEST_LOOT_CATEGORIES.put(name, Arrays.asList(entries));
    }
}
