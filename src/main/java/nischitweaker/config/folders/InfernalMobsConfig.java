package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import nischitweaker.MixinUtil;
import nischitweaker.Tags;
import nischitweaker.config.ConfigHandler;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class InfernalMobsConfig {

    static {
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.infernalmobs.parasitechance.json", () -> ConfigHandler.infernalmobs.infernalParasiteChanceIncrease, "infernalmobs", "srparasites", "srpmixins");
    }

    @Config.Comment({
            "Infernal spawn chance increase for parasites in phase 9+ (0.5 = 50% increase)",
            "Set to 0 to disable mixin (requires restart)"
    })
    @Config.Name("Infernal Parasite Chance Increase (MixinToggle)")
    @Config.RangeDouble(min = 0.0)
    public float infernalParasiteChanceIncrease = 0.5F;

    @Config.Comment({
            "With this fix, Infernal Mobs config file will always keep its comments,",
            "its permitted and always infernal entity configs become two lists by entity registry name (modid:name)",
            "instead of one entry per entity class, and its drops become one list per tier (existing configs get migrated).",
            "With FermiumMixins' SetHealth Fix, the then unused entitybasehealth config gets removed."
    })
    @Config.Name("Fix Config (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.infernalmobs.configfix.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "infernalmobs", desired = true, warnIngame = false, reason = "Compat for Infernal Mobs")
    public boolean configFix = true;
}
