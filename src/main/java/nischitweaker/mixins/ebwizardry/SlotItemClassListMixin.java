package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import electroblob.wizardry.inventory.SlotItemClassList;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import nischitweaker.features.SpellBookWandTier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SlotItemClassList.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.SPELL_BOOK_WAND_TIER
)
public abstract class SlotItemClassListMixin {

    @ModifyReturnValue(method = "isItemValid", at = @At("RETURN"))
    private boolean nischitweaker_rejectSpellsAboveWandTier(boolean valid, ItemStack stack) {
        return valid && SpellBookWandTier.fitsWand((Slot) (Object) this, stack);
    }
}
