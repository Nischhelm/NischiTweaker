package nischitweaker.mixins.lycanitesmobs;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.lycanitesmobs.client.gui.overlays.BaseOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// hides the summoning focus bar above the hotbar, the trinkets and baubles mana bar is used instead
@Mixin(BaseOverlay.class)
public abstract class BaseOverlayMixin_PlayerMana {
    @ModifyExpressionValue(
            method = "onRenderExperienceBar",
            at = @At(value = "CONSTANT", args = "classValue=com/lycanitesmobs/core/item/temp/ItemStaffSummoning"),
            remap = false
    )
    private boolean nischitweaker_lycanitesBaseOverlay_onRenderExperienceBar_hideFocus(boolean isStaff) {
        return false;
    }
}
