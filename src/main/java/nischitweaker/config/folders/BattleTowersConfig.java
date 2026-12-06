package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import nischitweaker.Tags;

@MixinConfig(name = Tags.MODID)
public class BattleTowersConfig {

    @Config.Comment("Fixes a potential exploit in Battle Towers")
    @Config.Name("Exploit Fix: Battle Towers (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.battletowers.exploitfix.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "battletowers", desired = true, warnIngame = false, reason = "Compat for Battle Towers")
    public boolean exploitFix = true;

    @Config.Comment({
            "With this fix, Battle Towers config file will always keep its comments,",
            "its biome config becomes a single blacklist instead of one entry per biome",
            "and its chest items become one list per floor (existing configs get migrated).",
            "Different to BT's original config this allows to name biomes by modid like mymod:mybiome."
    })
    @Config.Name("Fix Config (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.battletowers.configfix.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "battletowers", desired = true, warnIngame = false, reason = "Compat for Battle Towers")
    public boolean configFix = true;
}
