package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.config.Config;
import nischitweaker.MixinUtil;
import nischitweaker.Tags;
import nischitweaker.config.ConfigFolder;
import nischitweaker.config.ConfigHandler;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class BubbleColumnsConfig extends ConfigFolder {
    public static final String NAME = "Bubble Columns Backport";
    public static final String DIR = ConfigHandler.ROOT + "." + NAME;
    public static final String MODID = "113_water_mechanics";

    static {
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.bubblecolumns.json", () -> true, MODID);
    }

    @Config.Comment({
            "Fixes a server crash (ConcurrentModificationException) when an arrow or thrown projectile is in an unloaded chunk.",
            "Bubble columns no longer load or generate chunks to check for projectiles inside them"
    })
    @Config.Name(FIX_PROJECTILE_CRASH)
    @Config.RequiresMcRestart
    public boolean fixProjectileCrash = true;
    public static final String FIX_PROJECTILE_CRASH = "Fix Projectile Crash (MixinToggle)";

    @Config.Comment({
            "Mobs that aren't pushed up or pulled down by bubble columns.",
            "Empty list to disable mixin (requires restart)"
    })
    @Config.Name(UNAFFECTED_MOBS)
    public Set<String> unaffectedMobNames = new LinkedHashSet<>(Arrays.asList(
            "minecraft:guardian",
            "minecraft:elder_guardian",
            "oe:drowned"
    ));
    public static final String UNAFFECTED_MOBS = "Unaffected Mobs (MixinToggle)";

    @Config.Ignore
    private final Set<ResourceLocation> unaffectedMobs = new HashSet<>();

    public BubbleColumnsConfig() {
        super(MODID);
    }

    @Override
    protected void updateConfig() {
        unaffectedMobs.clear();
        for (String name : unaffectedMobNames) unaffectedMobs.add(new ResourceLocation(name.trim()));
    }

    public boolean isUnaffected(ResourceLocation entityId) {
        return entityId != null && unaffectedMobs.contains(entityId);
    }
}
