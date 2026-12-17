package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import nischitweaker.MixinUtil;
import nischitweaker.Tags;
import nischitweaker.config.ConfigHandler;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class AquaAcrobaticsConfig {
    public static final String NAME = "Aqua Acrobatics";
    public static final String DIR = ConfigHandler.ROOT + "." + NAME;

    static {
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.aquaacrobatics.togglesneak.json", () -> true, "aquaacrobatics", "togglesneak");
    }

    @Config.Comment({
            "Makes the sprint swimming values below configurable.",
            "With the defaults, sprint swimming is as fast as in Aqua Acrobatics (and 1.13+)"
    })
    @Config.Name("Sprint Swimming Tweaks (ASM Toggle)")
    @Config.RequiresMcRestart
    @Order(1)
    public boolean sprintSwimmingTweaks = false;

    @Config.Comment({
            "Share of horizontal speed kept per tick while sprinting in water. Top speed scales with 1 / (1 - drag).",
            "Aqua Acrobatics: 0.9 (10x the acceleration). Without sprinting, and in 1.12: 0.8 (5x the acceleration).",
            "Also scales every other horizontal swim speed bonus (forge.swimSpeed, Depth Strider) while sprinting"
    })
    @Config.Name("Sprint Swimming Water Drag")
    @Config.RangeDouble(min = 0, max = 0.99)
    @Order(2)
    public float sprintDrag = 0.9F;

    @Config.Comment({
            "How fast vertical motion follows the look direction while swimming.",
            "Higher values give faster vertical swimming. Aqua Acrobatics: 0.06 (top speed ~4.8 m/s looking straight up).",
            "While holding jump, the faster of jump and steering is used. 0.022 gives the 1.12 swim speed of ~2 m/s"
    })
    @Config.Name("Swimming Vertical Steering")
    @Config.RangeDouble(min = 0, max = 1)
    @Order(3)
    public float steering = 0.06F;

    @Config.Comment({
            "Same as Swimming Vertical Steering, used while looking down steeper than ~11.5 degrees.",
            "Aqua Acrobatics: 0.085 (top speed ~6.3 m/s looking straight down)"
    })
    @Config.Name("Swimming Vertical Steering Looking Down")
    @Config.RangeDouble(min = 0, max = 1)
    @Order(4)
    public float steeringDown = 0.085F;

    @Config.Comment({
            "Multiplies sprint swimming top speed, horizontal and vertical.",
            "Applied to the horizontal acceleration while sprinting in water and to the look direction vertical motion follows while swimming"
    })
    @Config.Name("Sprint Swimming Speed Multiplier")
    @Config.RangeDouble(min = 0)
    @Order(5)
    public float speedMultiplier = 1.0F;

    @Config.Comment({
            "Fixes toggled sprinting from Toggle Sneak & Sprint doing nothing, Aqua Acrobatics resets it every tick.",
            "Toggled sprint now works like holding the sprint key, including sprint swimming"
    })
    @Config.Name(TOGGLE_SPRINT_FIX)
    @Config.RequiresMcRestart
    @Order(6)
    public boolean toggleSprintFix = true;
    public static final String TOGGLE_SPRINT_FIX = "Toggle Sneak & Sprint Compat (MixinToggle)";
}
