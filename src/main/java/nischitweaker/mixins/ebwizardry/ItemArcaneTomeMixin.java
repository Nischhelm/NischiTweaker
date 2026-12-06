package nischitweaker.mixins.ebwizardry;

import electroblob.wizardry.item.ItemArcaneTome;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.item.Item;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemArcaneTome.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.ARCANE_TOME_STACK_SIZE
)
public abstract class ItemArcaneTomeMixin extends Item {

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void nischitweaker_modifyMaxStackSize(CallbackInfo ci) {
        this.setMaxStackSize(16);
    }
}
