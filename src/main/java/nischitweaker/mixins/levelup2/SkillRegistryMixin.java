package nischitweaker.mixins.levelup2;

import levelup2.skills.SkillRegistry;
import nischitweaker.features.customlevelup2skills.CustomSkills;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkillRegistry.class)
public abstract class SkillRegistryMixin {

    @Inject(method = "loadSkills", at = @At("TAIL"), remap = false)
    private static void nischitweaker_registerCustomSkills(CallbackInfo ci) {
        CustomSkills.registerAll();
    }
}
