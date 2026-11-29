package nischitweaker.mixins.lycanitesmobs;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.lycanitesmobs.core.entity.ExtendedPlayer;
import com.lycanitesmobs.core.entity.PortalEntity;
import net.minecraft.entity.player.EntityPlayer;
import nischitweaker.features.playermana.LycanitesMana;
import nischitweaker.util.PlayerMana;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PortalEntity.class)
public abstract class PortalEntityMixin_PlayerMana {
    @Shadow(remap = false) public EntityPlayer shootingEntity;

    @ModifyExpressionValue(
            method = "onUpdate",
            at = @At(value = "FIELD", target = "Lcom/lycanitesmobs/core/entity/ExtendedPlayer;summonFocus:I", opcode = Opcodes.GETFIELD, ordinal = 0, remap = false)
    )
    private int nischitweaker_lycanitesPortalEntity_onUpdate_checkMana(int summonFocus, @Local(ordinal = 0) float summonMultiplier) {
        return PlayerMana.canSpend(this.shootingEntity, LycanitesMana.summonCostToMana(this.shootingEntity, summonMultiplier)) ? Integer.MAX_VALUE : Integer.MIN_VALUE;
    }

    @WrapOperation(
            method = "onUpdate",
            at = @At(value = "FIELD", target = "Lcom/lycanitesmobs/core/entity/ExtendedPlayer;summonFocus:I", opcode = Opcodes.PUTFIELD, remap = false)
    )
    private void nischitweaker_lycanitesPortalEntity_onUpdate_spendMana(ExtendedPlayer playerExt, int summonFocus, Operation<Void> original, @Local(ordinal = 0) float summonMultiplier) {
        PlayerMana.spend(this.shootingEntity, LycanitesMana.summonCostToMana(this.shootingEntity, summonMultiplier));
    }
}
