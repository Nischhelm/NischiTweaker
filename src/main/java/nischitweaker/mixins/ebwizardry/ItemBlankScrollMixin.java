package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import electroblob.wizardry.item.IWorkbenchItem;
import electroblob.wizardry.item.ItemBlankScroll;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemBlankScroll.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.DISABLE_SCROLLS
)
public abstract class ItemBlankScrollMixin implements IWorkbenchItem {

    @Override
    public boolean canPlace(ItemStack stack) {
        return false;
    }

    // blank scrolls can still get into the workbench through hoppers
    @WrapMethod(method = "onApplyButtonPressed", remap = false)
    private boolean nischitweaker_noScrollCrafting(EntityPlayer player, Slot centre, Slot crystals, Slot upgrade, Slot[] spellBooks, Operation<Boolean> original) {
        return false;
    }
}
