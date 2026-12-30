package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import nischitweaker.Tags;

@MixinConfig(name = Tags.MODID)
public class DistantHorizonsConfig {

    @Config.Comment({
            "Fully disables Distant Horizons, as if it wasn't installed.",
            "For modpacks that want to ship it turned off. Players can enable it with the Distant Horizons button in the options menu",
            "or by setting this to false."
    })
    @Config.Name("Disable Distant Horizons (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.distanthorizons.disable.json", defaultValue = false)
    @MixinConfig.CompatHandling(modid = "distanthorizons", desired = true, warnIngame = false, reason = "Compat for Distant Horizons")
    public boolean disableDistantHorizons = false;

    @Config.Comment("Makes DistantHorizons not depend on MixinBooter.")
    @Config.Name("Remove MixinBooter Dependency (ASM Toggle)")
    public boolean removeMixinBooterDependency = true;

    @Config.Comment("Stop queueing up chunks to generate that are no longer in render distance, for example when flying fast")
    @Config.Name("Drop Out Of Range Generation (MixinToggle)")
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.distanthorizons.outofrangegeneration.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "distanthorizons", desired = true, warnIngame = false, reason = "Compat for Distant Horizons")
    public boolean dropOutOfRangeGeneration = true;
}
