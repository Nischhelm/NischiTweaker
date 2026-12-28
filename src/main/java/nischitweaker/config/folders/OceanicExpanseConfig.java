package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import nischitweaker.Tags;

@MixinConfig(name = Tags.MODID)
public class OceanicExpanseConfig {

    @Config.Comment({
            "Oceanic Expanse 1.2.3 spawns turtles and crabs in the water creature mob cap, but they count towards the passive mob cap.",
            "Since they never despawn, they spawn endlessly on beaches while there are few squids nearby.",
            "This makes them spawn in the passive mob cap"
    })
    @Config.Name("Turtle and Crab Spawn Fix (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.oceanicexpanse.beachspawns.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "oe", targetVersionRange = "[1.2.3]", desired = true, warnIngame = false, reason = "Temporary Compat for Oceanic Expanse 1.2.3")
    public boolean beachSpawnFix = true;
}
