package nischitweaker.config.folders;

import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import nischitweaker.Tags;

@MixinConfig(name = Tags.MODID)
public class SpartanWeaponryConfig {

    @Config.Comment({
            "When a thrown weapon hits, enchantments use the thrown weapon instead of the thrower's held item.",
            "Thrown weapons also get damage bonuses like Sharpness or Smite, fire aspect and knockback enchantments.",
            "Removes the \"invalid enchantments\" tooltip and the crafting recipe that converts enchantments on throwing weapons."
    })
    @Config.Name("Throwing Weapon Enchantments (MixinToggle)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixin.nischitweaker.spartanweaponry.throwingenchants.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "spartanweaponry", desired = true, warnIngame = false, reason = "Compat for Spartan Weaponry")
    public boolean throwingWeaponEnchantments = true;
}
