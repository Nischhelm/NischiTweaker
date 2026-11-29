package nischitweaker.mixins.bountifulbaubles;

import com.llamalad7.mixinextras.sugar.Local;
import cursedflames.bountifulbaubles.baubleeffect.BaubleAttributeModifierHandler;
import cursedflames.bountifulbaubles.baubleeffect.EnumBaubleModifier;
import net.minecraft.entity.SharedMonsterAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(BaubleAttributeModifierHandler.class)
public abstract class BaubleAttributeModifierHandlerDamageTooltipMixin {

    @ModifyArg(
            method = "onItemTooltip",
            at = @At(value = "INVOKE", target = "Lcursedflames/bountifulbaubles/proxy/ISideProxy;translate(Ljava/lang/String;)Ljava/lang/String;", ordinal = 0),
            remap = false
    )
    private static String nischitweaker_damageModifierInfo(String key, @Local(ordinal = 0) String mod) {
        EnumBaubleModifier modifier = EnumBaubleModifier.get(mod);
        if (modifier != null && modifier.attribute == SharedMonsterAttributes.ATTACK_DAMAGE)
            return "nischitweaker." + key;
        return key;
    }
}
