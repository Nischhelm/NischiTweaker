package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import electroblob.wizardry.integration.jei.ArcaneWorkbenchRecipeCategory;
import fermiumbooter.annotations.MixinConfig;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;
import java.util.List;

@Mixin(ArcaneWorkbenchRecipeCategory.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.DISABLE_SCROLLS
)
@MixinConfig.CompatHandling(modid = "jei", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry x JEI")
public abstract class ArcaneWorkbenchRecipeCategoryMixin_Scrolls {

    @WrapOperation(
            method = "generateRecipes",
            at = @At(value = "INVOKE", ordinal = 2, target = "Ljava/util/List;addAll(Ljava/util/Collection;)Z"),
            remap = false
    )
    private static boolean nischitweaker_dontRegisterScrollJeiRecipes(List<?> recipes, Collection<?> scrollRecipes, Operation<Boolean> original) {
        return false;
    }
}
