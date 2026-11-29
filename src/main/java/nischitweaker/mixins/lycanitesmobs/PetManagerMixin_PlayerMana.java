package nischitweaker.mixins.lycanitesmobs;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.lycanitesmobs.core.entity.ExtendedPlayer;
import com.lycanitesmobs.core.pets.PetManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import nischitweaker.features.playermana.LycanitesMana;
import nischitweaker.util.PlayerMana;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// active soulbound pets need to fit into the player's mana, their spirit cost reserves a share of max mana
@Mixin(PetManager.class)
public abstract class PetManagerMixin_PlayerMana {
    @Shadow(remap = false) public EntityLivingBase host;

    @WrapOperation(
            method = "onUpdate",
            at = @At(value = "FIELD", target = "Lcom/lycanitesmobs/core/entity/ExtendedPlayer;spirit:I", opcode = Opcodes.GETFIELD),
            remap = false
    )
    private int nischitweaker_lycanitesPetManager_onUpdate_spiritFromMana(ExtendedPlayer playerExt, Operation<Integer> original) {
        return LycanitesMana.manaToSpirit(playerExt.player, PlayerMana.getMana(playerExt.player), playerExt.spiritCharge);
    }

    @WrapOperation(
            method = "onUpdate",
            at = @At(value = "FIELD", target = "Lcom/lycanitesmobs/core/entity/ExtendedPlayer;spiritMax:I", opcode = Opcodes.GETFIELD),
            remap = false
    )
    private int nischitweaker_lycanitesPetManager_onUpdate_spiritMaxFromMana(ExtendedPlayer playerExt, Operation<Integer> original) {
        return LycanitesMana.manaToSpirit(playerExt.player, PlayerMana.getUnreservedMaxMana(playerExt.player), playerExt.spiritCharge);
    }

    @Inject(method = "onUpdate", at = @At("TAIL"), remap = false)
    private void nischitweaker_lycanitesPetManager_onUpdate_reserveMana(World world, CallbackInfo ci) {
        if (world.isRemote || !(this.host instanceof EntityPlayer)) return;
        ExtendedPlayer playerExt = ExtendedPlayer.getForPlayer((EntityPlayer) this.host);
        if (playerExt != null) PlayerMana.setReservedFraction(playerExt.player, LycanitesMana.spiritToFraction(playerExt.player, playerExt.spiritReserved, playerExt.spiritCharge));
    }
}
