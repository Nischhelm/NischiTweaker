package nischitweaker.mixins.lycanitesmobs;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.lycanitesmobs.core.entity.ExtendedPlayer;
import com.lycanitesmobs.core.pets.PetEntry;
import com.lycanitesmobs.core.pets.SummonSet;
import nischitweaker.features.playermana.LycanitesMana;
import nischitweaker.util.PlayerMana;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

// summoning a soulbound pet spends its spirit cost in mana
@Mixin(PetEntry.class)
public abstract class PetEntryMixin_PlayerMana {
    @Shadow(remap = false) public SummonSet summonSet;
    @Shadow(remap = false) public abstract int getSpiritCost();

    @ModifyExpressionValue(
            method = "setSpawningActive",
            at = @At(value = "FIELD", target = "Lcom/lycanitesmobs/core/entity/ExtendedPlayer;spirit:I", opcode = Opcodes.GETFIELD, ordinal = 0),
            remap = false
    )
    private int nischitweaker_lycanitesPetEntry_setSpawningActive_checkMana(int spirit) {
        ExtendedPlayer playerExt = this.summonSet.playerExt;
        return PlayerMana.canSpend(playerExt.player, LycanitesMana.spiritToMana(playerExt.player, this.getSpiritCost(), playerExt.spiritCharge)) ? Integer.MAX_VALUE : Integer.MIN_VALUE;
    }

    @WrapOperation(
            method = "setSpawningActive",
            at = @At(value = "FIELD", target = "Lcom/lycanitesmobs/core/entity/ExtendedPlayer;spirit:I", opcode = Opcodes.PUTFIELD),
            remap = false
    )
    private void nischitweaker_lycanitesPetEntry_setSpawningActive_spendMana(ExtendedPlayer playerExt, int spirit, Operation<Void> original) {
        PlayerMana.spend(playerExt.player, LycanitesMana.spiritToMana(playerExt.player, this.getSpiritCost(), playerExt.spiritCharge));
    }
}
