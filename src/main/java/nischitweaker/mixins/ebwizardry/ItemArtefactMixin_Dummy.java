package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import electroblob.wizardry.item.ItemArtefact;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import nischitweaker.util.DummyHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemArtefact.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.NO_DUMMY_LIFE_STEAL
)
@MixinConfig.CompatHandling(modid = "testdummy", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry x MmmMmmMmmMmm")
public abstract class ItemArtefactMixin_Dummy {
    // Ring of leeching
    @WrapOperation(
            method = "onLivingHurtEvent",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;heal(F)V")
    )
    private static void nischitweaker_ebwizardryItemArtefact_onLivingHurtEvent_noDummyHeal(EntityPlayer player, float amount, Operation<Void> original, @Local(argsOnly = true) LivingHurtEvent event) {
        if (!DummyHelper.isDummy(event.getEntityLiving())) original.call(player, amount);
    }
}
