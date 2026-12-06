package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import nischitweaker.MixinUtil;
import nischitweaker.Tags;
import nischitweaker.config.ConfigHandler;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class BattleTowersConfig {
    public static final String NAME = "Battle Towers";
    public static final String DIR = ConfigHandler.ROOT + "." + NAME;

    static {
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.battletowers.json", () -> true, "battletowers");
    }

    @Config.Comment("Fixes a potential exploit in Battle Towers")
    @Config.Name(EXPLOIT_FIX)
    @Config.RequiresMcRestart
    public boolean exploitFix = true;
    public static final String EXPLOIT_FIX = "Exploit Fix: Battle Towers (MixinToggle)";

    @Config.Comment({
            "With this fix, Battle Towers config file will always keep its comments,",
            "its biome config becomes a single blacklist instead of one entry per biome",
            "and its chest items become one list per floor (existing configs get migrated).",
            "Different to BT's original config this allows to name biomes by modid like mymod:mybiome."
    })
    @Config.Name(CONFIG_FIX)
    @Config.RequiresMcRestart
    public boolean configFix = true;
    public static final String CONFIG_FIX = "Fix Config (MixinToggle)";
}
