package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import electroblob.wizardry.spell.Grapple;
import electroblob.wizardry.util.AllyDesignationSystem;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Grapple.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.GRAPPLE_AGGRO
)
public abstract class GrappleMixin_Aggro {
    // third read of entityHit is where the hooked entity gets pulled
    @ModifyExpressionValue(
            method = "cast(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/EnumHand;ILelectroblob/wizardry/util/SpellModifiers;)Z",
            at = @At(value = "FIELD", target = "Lnet/minecraft/util/math/RayTraceResult;entityHit:Lnet/minecraft/entity/Entity;", opcode = Opcodes.GETFIELD, ordinal = 2)
    )
    private Entity nischitweaker_ebwizardryGrapple_cast_aggro(Entity entity, @Local(argsOnly = true) EntityPlayer caster) {
        if (caster.world.isRemote || caster.isCreative() || !(entity instanceof EntityLiving)) return entity;

        EntityLiving mob = (EntityLiving) entity;
        if (mob.getAttackTarget() != caster && AllyDesignationSystem.isValidTarget(caster, mob)) {
            mob.setRevengeTarget(caster);
            mob.setAttackTarget(caster);
        }
        return entity;
    }
}
