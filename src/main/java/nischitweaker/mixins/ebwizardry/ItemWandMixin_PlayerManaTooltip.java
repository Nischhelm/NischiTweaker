package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import electroblob.wizardry.item.ItemWand;
import fermiumbooter.annotations.MixinConfig;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

import java.util.List;

// wands don't store mana, so the advanced tooltip doesn't show it
@Mixin(ItemWand.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = false,
        name = EBWizardryConfig.WANDS_USE_PLAYER_MANA
)
@MixinConfig.CompatHandling(modid = "xat", desired = true, warnIngame = false, reason = "Requires mod to properly function")
public abstract class ItemWandMixin_PlayerManaTooltip {
    @WrapWithCondition(
            method = "addInformation",
            at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 0, remap = false),
            slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=item.ebwizardry:wand.mana"))
    )
    private boolean nischitweaker_ebwizardryItemWand_addInformation_hideMana(List<Object> tooltip, Object line) {
        return false;
    }
}
