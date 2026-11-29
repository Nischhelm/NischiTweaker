package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import nischitweaker.Tags;

@MixinConfig(name = Tags.MODID)
public class LevelUp2Config {

    @Config.Comment("Makes stealth attacks require the target to not face the player, instead of incorrectly checking the opposite: whether the player is facing the target")
    @Config.Name("Fix Stealth (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.levelup2.fixstealth.json", defaultValue = true)
    @MixinConfig.CompatHandling(
            modid = "levelup2",
            targetVersionRange = "(,1.1.23]",
            desired = true,
            warnIngame = false,
            reason = "Requires mod to properly function"
    )
    public boolean fixStealth = true;

    @Config.Comment("Fixes a potential exploit in Level Up! Reloaded")
    @Config.Name("Exploit Fix: Level Up! Reloaded (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.levelup2.exploitfix.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "levelup2", targetVersionRange = "(,1.1.23]", desired = true, warnIngame = false, reason = "Compat for Level Up! Reloaded")
    public boolean exploitFix = true;

    @Config.Comment("Skills disabled in the Level Up! skill jsons no longer work for players that already learned them. Their levels are kept and work again if the skill gets enabled again")
    @Config.Name("Disabled Skills Have No Effect (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.levelup2.disabledskills.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "levelup2", targetVersionRange = "(,1.1.23]", desired = true, warnIngame = false, reason = "Requires mod to properly function")
    public boolean disabledSkillsHaveNoEffect = true;

    @Config.Comment("Allows adding Level Up! skills and skill pages with CraftTweaker (mods.nischitweaker.LevelUpSkills)")
    @Config.Name("Custom Skills (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.levelup2.customskills.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "levelup2", targetVersionRange = "(,1.1.23]", desired = true, warnIngame = false, reason = "Requires mod to properly function")
    public boolean customSkills = true;
}
