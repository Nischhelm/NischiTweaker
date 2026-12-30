package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import electroblob.wizardry.spell.Intimidate;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.event.entity.living.LivingEvent;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import nischitweaker.features.LycanitesIntimidate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// lycanites mobs aren't EntityCreatures, the only mobs intimidate affects
@Mixin(Intimidate.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.INTIMIDATE_LYCANITES
)
@MixinConfig.CompatHandling(modid = "lycanitesmobs", desired = true, warnIngame = false, reason = "Compat for Electroblob's Wizardry x Lycanites Mobs")
public abstract class IntimidateMixin_Lycanites {
    @ModifyExpressionValue(
            method = "affectEntity",
            at = @At(value = "CONSTANT", args = "classValue=net/minecraft/entity/EntityCreature"),
            remap = false
    )
    private boolean nischitweaker_ebwizardryIntimidate_affectEntity_allowLycanites(boolean isCreature, @Local(argsOnly = true, ordinal = 1) EntityLivingBase target) {
        return isCreature || LycanitesIntimidate.canBeFeared(target);
    }

    @Inject(method = "onLivingUpdateEvent", at = @At("HEAD"), remap = false)
    private static void nischitweaker_ebwizardryIntimidate_onLivingUpdateEvent_lycanitesFlee(LivingEvent.LivingUpdateEvent event, CallbackInfo ci) {
        LycanitesIntimidate.onUpdate(event.getEntityLiving());
    }
}
