package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import nischitweaker.Tags;

@MixinConfig(name = Tags.MODID)
public class BetterQuestingConfig {

    @Config.Comment({
            "Saves quest progress together with the quest name (lang key) and matches it by name when the quest book is reloaded from DefaultQuests.json",
            "Keeps progress when quest IDs change between pack versions",
            "Quests sharing a name with another quest are matched by quest ID"
    })
    @Config.Name("Match Quest Progress by Name (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.betterquesting.progressbyname.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "betterquesting", modName = "BetterQuesting", desired = true, warnIngame = false, reason = "Compat for BetterQuesting")
    public boolean progressByName = true;

    @Config.Comment({
            "Reloads the quest book of existing worlds from DefaultQuests.json when that file changed, keeping quest progress",
            "Skipped for worlds in edit mode and worlds made with a different quest pack (pack_name)",
            "Requires Match Quest Progress by Name"
    })
    @Config.Name("Auto Update Quest Book")
    public boolean autoUpdate = false;
}
