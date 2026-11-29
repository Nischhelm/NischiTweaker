package nischitweaker.mixins.bountifulbaubles;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import cursedflames.bountifulbaubles.baubleeffect.BaubleAttributeModifierHandler;
import cursedflames.bountifulbaubles.baubleeffect.EnumBaubleModifier;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BaubleAttributeModifierHandler.class)
public abstract class BaubleAttributeModifierHandlerDamageMixin {

    // Attack damage modifiers are applied in BaubleDamageModifiers instead
    @WrapMethod(method = "addModifier", remap = false)
    private static void nischitweaker_skipAttackDamage(EntityPlayer player, EnumBaubleModifier mod, int slot, Operation<Void> original) {
        if (mod.attribute != SharedMonsterAttributes.ATTACK_DAMAGE) original.call(player, mod, slot);
    }
}
