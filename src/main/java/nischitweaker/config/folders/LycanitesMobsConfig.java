package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import nischitweaker.MixinUtil;
import nischitweaker.Tags;
import nischitweaker.config.ConfigHandler;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class LycanitesMobsConfig {

    static {
        MixinUtil.conditionallyAddMixin("mixin.nischitweaker.lycanitesmobs.playermana.lycanitestweaks.json", () -> ConfigHandler.lycanitesmobs.summoningUsesPlayerMana, "lycanitesmobs", "xat", "lycanitestweaks");
    }

    @Config.Comment({
            "Summoning staffs and soulbound pets use Trinkets and Baubles mana instead of Lycanites summoning focus and spirit.",
            "Summons cost a share of max mana. Max mana modifiers make that share smaller, the race affinity bonus doesn't.",
            "Active soulbound pets and mounts reserve their share of max mana until they are dismissed."
    })
    @Config.Name("Summoning Uses Player Mana (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.lycanitesmobs.playermana.json", defaultValue = false)
    @MixinConfig.CompatHandling(modid = "lycanitesmobs", desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.CompatHandling(modid = "xat", desired = true, warnIngame = false, reason = "Requires mod to properly function")
    public boolean summoningUsesPlayerMana = false;

    @Config.Comment("Share of max mana (1=100%) per point of summon cost when summoning minions with a summoning staff. Lycanites summoning focus has 10 points")
    @Config.Name("Max Mana Share per Summon Cost")
    @Config.RangeDouble(min = 0, max = 1)
    @Config.SlidingOption
    public float maxManaSharePerSummonCost = 0.1F;

    @Config.Comment("Share of max mana (1=100%) per point of spirit cost of soulbound pets and mounts. Lycanites spirit has 10 points")
    @Config.Name("Max Mana Share per Spirit Cost")
    @Config.RangeDouble(min = 0, max = 1)
    @Config.SlidingOption
    public float maxManaSharePerSpiritCost = 0.1F;
}
