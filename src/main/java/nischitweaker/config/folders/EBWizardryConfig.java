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

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class EBWizardryConfig extends ConfigFolder {

    static {
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.ebwizardry.unbreakableblocks.json", () -> ConfigHandler.ebwizardry.wizardryUnbreakableBlocks, "ebwizardry");
    }

    //TODO: add complete feature toggles for armor, armor upgrades, scrolls etc so this is not so dispersed
    @Config.Comment("Remove various wizard trades (arcane tomes, armor, wand upgrades)")
    @Config.Name("Modify Wizard Trades (MixinToggle)")
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.ebwizardry.wizardtrades.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "ebwizardry", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry")
    public boolean modifyWizardTrades = true;

    @Config.Comment("Set arcane tome max stack size to 16")
    @Config.Name("Arcane Tome Stack Size (MixinToggle)")
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.ebwizardry.arcanetomestacksize.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "ebwizardry", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry")
    public boolean arcaneTomeStackSize = true;

    @Config.Comment("Arcane workbench spell book slots don't accept spells of a higher tier than the wand")
    @Config.Name("Limit Spell Books To Wand Tier (MixinToggle)")
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.ebwizardry.spellbooktier.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "ebwizardry", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry")
    public boolean spellBookWandTier = true;

    @Config.Comment("Show the applied upgrades in the wand tooltip")
    @Config.Name("Wand Upgrade Tooltip (MixinToggle)")
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.ebwizardry.upgradetooltip.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "ebwizardry", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry")
    public boolean wandUpgradeTooltip = true;

    @Config.Comment("Remove scroll and armor upgrade recipes from JEI")
    @Config.Name("Disable Scroll & Armor Upgrade JEI Recipes (MixinToggle)")
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.ebwizardry.jeiworkbench.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "ebwizardry", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry")
    @MixinConfig.CompatHandling(modid = "jei", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry x JEI")
    public boolean jeiWorkbenchRecipes = true;

    @Config.Comment("Remove armor recipes from JEI imbuement altar category")
    @Config.Name("JEI Imbuement Recipes (MixinToggle)")
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.ebwizardry.jeiimbuement.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "ebwizardry", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry")
    @MixinConfig.CompatHandling(modid = "jei", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry x JEI")
    public boolean jeiImbuementRecipes = true;

    @Config.Comment("Remove ebwizardry enchantment info pages from JEI")
    @Config.Name("Remove Enchantments from JEI (MixinToggle)")
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.ebwizardry.jeienchantments.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "ebwizardry", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry")
    @MixinConfig.CompatHandling(modid = "jei", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry x JEI")
    public boolean jeiEnchantmentInfo = true;

    @Config.Comment("Remove mana flask charging recipes for wizard armor")
    @Config.Name("Disable Armor Charging (MixinToggle)")
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.ebwizardry.disablearmorcharging.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "ebwizardry", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry")
    public boolean armourJeiRegistration = true;

    @Config.Comment("Disable armor and wand drops from wizards and evil wizards")
    @Config.Name("Disable Wizard Gear Drops (MixinToggle)")
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.ebwizardry.wizarddrops.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "ebwizardry", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry")
    public boolean wizardDrops = true;

    @Config.Comment("Life drain and the ring of leeching don't heal when hitting a target dummy")
    @Config.Name("No Life Steal From Target Dummies (MixinToggle)")
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.ebwizardry.dummylifesteal.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "ebwizardry", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry")
    @MixinConfig.CompatHandling(modid = "testdummy", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry x MmmMmmMmmMmm")
    public boolean noDummyLifeSteal = true;

    @Config.Comment({
            "Wands use Trinkets and Baubles mana instead of storing their own mana.",
            "Condenser and siphon upgrades, the rings of condensing and extraction and mana flasks refill the player's mana instead.",
            "Wands can't be charged with crystals anymore, wizard armor keeps its own mana."
    })
    @Config.Name("Wands Use Player Mana (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.ebwizardry.playermana.json", defaultValue = false)
    @MixinConfig.CompatHandling(modid = "ebwizardry", desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.CompatHandling(modid = "xat", desired = true, warnIngame = false, reason = "Requires mod to properly function")
    public boolean wandsUsePlayerMana = false;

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
    @Config.Name("Wizardry Unbreakable Blocks (MixinToggle)")
    public Set<String> wizardryUnbreakableBlocks = new LinkedHashSet<>(Arrays.asList(
            "minecraft:mob_spawner",
            "minecraft:chest"
    ));

    private final Set<Block> unbreakableBlocks = new HashSet<>();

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
    }

    public boolean isWizardryUnbreakable(Block block) {
        return unbreakableBlocks.contains(block);
    }
}
