package nischitweaker.mixins.levelup2;

import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.Locale;
import nischitweaker.features.customlevelup2skills.CustomSkills;
import nischitweaker.features.customlevelup2skills.ICustomSkillsLocale;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;

@Mixin(Locale.class)
public abstract class LocaleMixin_CustomSkills implements ICustomSkillsLocale {
    @Shadow Map<String, String> properties;

    @Inject(method = "loadLocaleDataFiles", at = @At("TAIL"))
    private void nischitweaker_addCustomSkillTranslations(IResourceManager resourceManager, List<String> languageList, CallbackInfo ci) {
        this.nischitweaker$addCustomSkillTranslations();
    }

    // names given in CraftTweaker scripts, lang files take priority
    @Override
    public void nischitweaker$addCustomSkillTranslations() {
        CustomSkills.getTranslations().forEach(this.properties::putIfAbsent);
    }
}
