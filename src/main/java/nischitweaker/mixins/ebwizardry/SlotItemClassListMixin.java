package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import electroblob.wizardry.inventory.SlotItemClassList;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import nischitweaker.features.SpellBookWandTier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SlotItemClassList.class)
public abstract class SlotItemClassListMixin {

    @ModifyReturnValue(method = "isItemValid", at = @At("RETURN"))
    private boolean nischitweaker_rejectSpellsAboveWandTier(boolean valid, ItemStack stack) {
        return valid && SpellBookWandTier.fitsWand((Slot) (Object) this, stack);
    }
}
