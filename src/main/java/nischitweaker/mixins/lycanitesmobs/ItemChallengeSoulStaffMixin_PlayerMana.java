package nischitweaker.mixins.lycanitesmobs;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.lycanitesmobs.core.entity.ExtendedPlayer;
import lycanitestweaks.item.ItemChallengeSoulStaff;
import net.minecraft.entity.player.EntityPlayer;
import nischitweaker.features.playermana.LycanitesMana;
import nischitweaker.util.PlayerMana;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// the challenge soul staff needs mana for one point of summon cost and uses up all mana
@Mixin(ItemChallengeSoulStaff.class)
public abstract class ItemChallengeSoulStaffMixin_PlayerMana {
    @ModifyExpressionValue(
            method = "getAdditionalCosts",
            at = @At(value = "FIELD", target = "Lcom/lycanitesmobs/core/entity/ExtendedPlayer;summonFocus:I", opcode = Opcodes.GETFIELD),
            remap = false
    )
    private int nischitweaker_lycanitesTweaksChallengeSoulStaff_getAdditionalCosts_checkMana(int summonFocus, @Local(argsOnly = true) EntityPlayer player) {
        return PlayerMana.getMana(player) >= LycanitesMana.summonCostToMana(player, 1) ? Integer.MAX_VALUE : Integer.MIN_VALUE;
    }

    @WrapOperation(
            method = "getAdditionalCosts",
            at = @At(value = "FIELD", target = "Lcom/lycanitesmobs/core/entity/ExtendedPlayer;summonFocus:I", opcode = Opcodes.PUTFIELD),
            remap = false
    )
    private void nischitweaker_lycanitesTweaksChallengeSoulStaff_getAdditionalCosts_spendMana(ExtendedPlayer playerExt, int summonFocus, Operation<Void> original, @Local(argsOnly = true) EntityPlayer player) {
        PlayerMana.spend(player, PlayerMana.getMana(player));
    }
}
