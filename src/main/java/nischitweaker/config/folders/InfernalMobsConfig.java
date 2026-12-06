package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import nischitweaker.MixinUtil;
import nischitweaker.Tags;
import nischitweaker.config.ConfigHandler;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class InfernalMobsConfig {
    public static final String NAME = "Infernal Mobs";
    public static final String DIR = ConfigHandler.ROOT + "." + NAME;

    static {
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.infernalmobs.json", () -> true, "infernalmobs");
    }

    @Config.Comment({
            "Infernal spawn chance increase for parasites in phase 9+ (0.5 = 50% increase)",
            "Set to 0 to disable mixin (requires restart)"
    })
    @Config.Name(INFERNAL_PARASITE_CHANCE_INCREASE)
    @Config.RangeDouble(min = 0.0)
    public float infernalParasiteChanceIncrease = 0.5F;
    public static final String INFERNAL_PARASITE_CHANCE_INCREASE = "Infernal Parasite Chance Increase (MixinToggle)";

    @Config.Comment({
            "With this fix, Infernal Mobs config file will always keep its comments,",
            "its permitted and always infernal entity configs become two lists by entity registry name (modid:name)",
            "instead of one entry per entity class, and its drops become one list per tier (existing configs get migrated).",
            "With FermiumMixins' SetHealth Fix, the then unused entitybasehealth config gets removed."
    })
    @Config.Name(CONFIG_FIX)
    @Config.RequiresMcRestart
    public boolean configFix = true;
    public static final String CONFIG_FIX = "Fix Config (MixinToggle)";
}
