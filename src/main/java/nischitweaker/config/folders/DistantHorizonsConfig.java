package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import nischitweaker.Tags;

@MixinConfig(name = Tags.MODID)
public class DistantHorizonsConfig {

    @Config.Comment("Makes DistantHorizons not depend on MixinBooter.")
    @Config.Name("Remove MixinBooter Dependency (ASM Toggle)")
    public boolean removeMixinBooterDependency = true;

    @Config.Comment("Stop queueing up chunks to generate that are no longer in render distance, for example when flying fast")
    @Config.Name("Drop Out Of Range Generation (MixinToggle)")
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.distanthorizons.outofrangegeneration.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "distanthorizons", desired = true, warnIngame = false, reason = "Compat for Distant Horizons")
    public boolean dropOutOfRangeGeneration = true;
}
