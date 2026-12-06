package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import electroblob.wizardry.integration.jei.ArcaneWorkbenchRecipeCategory;
import electroblob.wizardry.item.ItemArmourUpgrade;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.item.Item;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ArcaneWorkbenchRecipeCategory.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.DISABLE_ARMOR_UPGRADES
)
@MixinConfig.CompatHandling(modid = "jei", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry x JEI")
public abstract class ArcaneWorkbenchRecipeCategoryMixin_ArmorUpgrades {

    @Definition(id = "ItemArmourUpgrade", type = ItemArmourUpgrade.class)
    @Definition(id = "item", local = @Local(type = Item.class, name = "item"))
    @Expression("item instanceof ItemArmourUpgrade")
    @ModifyExpressionValue(
            method = "generateUpgradeRecipes",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private static boolean nischitweaker_dontRegisterArmorUpgradeJeiRecipes(boolean original) {
        return false;
    }
}
