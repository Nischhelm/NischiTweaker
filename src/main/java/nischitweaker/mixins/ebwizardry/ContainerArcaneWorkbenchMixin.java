package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import electroblob.wizardry.inventory.ContainerArcaneWorkbench;
import fermiumbooter.annotations.MixinConfig;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import nischitweaker.features.SpellBookWandTier;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ContainerArcaneWorkbench.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.SPELL_BOOK_WAND_TIER
)
public abstract class ContainerArcaneWorkbenchMixin {

    // the bookshelf panel lists books that fit spell slot 0, so it would hide spells above the wand tier
    @WrapMethod(method = "updateActiveBookshelfSlots", remap = false)
    private void nischitweaker_showAllTiersInBookshelves(Operation<Void> original) {
        SpellBookWandTier.ignoreWandTier = true;
        try {
            original.call();
        } finally {
            SpellBookWandTier.ignoreWandTier = false;
        }
    }
}
