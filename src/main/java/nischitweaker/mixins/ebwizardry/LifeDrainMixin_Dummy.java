package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import electroblob.wizardry.spell.LifeDrain;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import nischitweaker.util.DummyHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LifeDrain.class)
public abstract class LifeDrainMixin_Dummy {
    @WrapOperation(
            method = "onEntityHit",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;heal(F)V")
    )
    private void nischitweaker_ebwizardryLifeDrain_onEntityHit_noDummyHeal(EntityLivingBase caster, float amount, Operation<Void> original, @Local(argsOnly = true) Entity target) {
        if (!DummyHelper.isDummy(target)) original.call(caster, amount);
    }
}
