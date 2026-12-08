package nischitweaker.mixins.vanilla;

import fermiumbooter.annotations.MixinConfig;
import net.minecraft.enchantment.EnchantmentFrostWalker;
import nischitweaker.Tags;
import nischitweaker.config.ConfigHandler;
import nischitweaker.config.folders.VanillaConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EnchantmentFrostWalker.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VanillaConfig.DIR, defaultEnabled = true, condition = MixinConfig.Condition.NOT_EQUALS, toCompare = "1",
        name = VanillaConfig.FROST_WALKER_MULTI
)
public abstract class EnchantmentFrostWalkerMixin {
    @ModifyVariable(method = "freezeNearby", at = @At(value = "STORE"))
    private static float nischitweaker_increaseFrostWalkerSize(float original){
        return ConfigHandler.vanilla.frostWalkerMulti * original;
    }
}
