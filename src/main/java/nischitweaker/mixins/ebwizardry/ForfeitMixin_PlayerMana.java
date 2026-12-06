package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import electroblob.wizardry.item.IManaStoringItem;
import electroblob.wizardry.item.ItemWand;
import electroblob.wizardry.misc.Forfeit;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import nischitweaker.features.playermana.WandMana;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// forfeited wand casts take the cost from the player's mana
@Mixin(Forfeit.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = false,
        name = EBWizardryConfig.WANDS_USE_PLAYER_MANA
)
@MixinConfig.CompatHandling(modid = "xat", desired = true, warnIngame = false, reason = "Requires mod to properly function")
public abstract class ForfeitMixin_PlayerMana {
    @WrapOperation(
            method = "onSpellCastPreEvent",
            at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/item/IManaStoringItem;consumeMana(Lnet/minecraft/item/ItemStack;ILnet/minecraft/entity/EntityLivingBase;)V"),
            remap = false
    )
    private static void nischitweaker_ebwizardryForfeit_onSpellCastPreEvent_spendPlayerMana(IManaStoringItem item, ItemStack stack, int cost, EntityLivingBase caster, Operation<Void> original) {
        if (item instanceof ItemWand && caster instanceof EntityPlayer) WandMana.consume((EntityPlayer) caster, item, stack, cost);
        else original.call(item, stack, cost, caster);
    }
}
