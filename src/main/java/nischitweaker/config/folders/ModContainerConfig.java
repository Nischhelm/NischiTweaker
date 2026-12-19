package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import nischitweaker.MixinUtil;
import nischitweaker.Tags;
import nischitweaker.config.ConfigHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class ModContainerConfig {

    static {
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.dependencies.json", () -> ConfigHandler.modContainers.removedDependencies.values());
    }

    @Config.Comment({
            "Map of modids to dependencies that should be removed.",
            "This will not magically remove actual dependencies, just the declaration in @Mod or mcmod.info",
            "This is to allow modpack devs to deal with *wrong* declared dependencies",
            "or dependencies that were modified through other changes in the modpack."
    })
    @Config.Name("Removed declared Dependencies (MixinToggle)")
    public Map<String, ArrayList<String>> removedDependencies = new LinkedHashMap<>();
    private void initRemovedDependencies() {
    }

    public ModContainerConfig() {
        initRemovedDependencies();
    }
}
