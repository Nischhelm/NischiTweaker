package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import electroblob.wizardry.WizardryEventHandler;
import electroblob.wizardry.item.IManaStoringItem;
import electroblob.wizardry.item.ItemWand;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import nischitweaker.features.playermana.WandMana;
import nischitweaker.util.PlayerMana;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// siphon upgrades refill the player's mana on kills
@Mixin(WizardryEventHandler.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = false,
        name = EBWizardryConfig.WANDS_USE_PLAYER_MANA
)
@MixinConfig.CompatHandling(modid = "xat", desired = true, warnIngame = false, reason = "Requires mod to properly function")
public abstract class WizardryEventHandlerMixin_PlayerMana {
    @WrapOperation(
            method = "onLivingDeathEvent",
            at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/item/IManaStoringItem;isManaFull(Lnet/minecraft/item/ItemStack;)Z"),
            remap = false
    )
    private static boolean nischitweaker_ebwizardryEventHandler_onLivingDeathEvent_siphonPlayerMana(IManaStoringItem item, ItemStack stack, Operation<Boolean> original, @Local EntityPlayer player) {
        if (item instanceof ItemWand) return !PlayerMana.needsMana(player);
        return original.call(item, stack);
    }

    @WrapOperation(
            method = "onLivingDeathEvent",
            at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/item/IManaStoringItem;rechargeMana(Lnet/minecraft/item/ItemStack;I)V"),
            remap = false
    )
    private static void nischitweaker_ebwizardryEventHandler_onLivingDeathEvent_refillPlayerMana(IManaStoringItem item, ItemStack stack, int amount, Operation<Void> original, @Local EntityPlayer player) {
        if (item instanceof ItemWand) PlayerMana.add(player, WandMana.refillToPlayerMana(amount));
        else original.call(item, stack, amount);
    }
}
