package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import electroblob.wizardry.item.ItemManaFlask;
import electroblob.wizardry.registry.WizardrySounds;
import electroblob.wizardry.util.EntityUtils;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import nischitweaker.features.playermana.WandMana;
import nischitweaker.util.PlayerMana;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

// mana flasks refill the player's mana, other mana storing items only once the player's mana is full
@Mixin(ItemManaFlask.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = false,
        name = EBWizardryConfig.WANDS_USE_PLAYER_MANA
)
@MixinConfig.CompatHandling(modid = "xat", desired = true, warnIngame = false, reason = "Requires mod to properly function")
public abstract class ItemManaFlaskMixin_PlayerMana extends Item {
    @Shadow(remap = false) @Final public ItemManaFlask.Size size;

    @ModifyExpressionValue(
            method = "onItemRightClick",
            at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;anyMatch(Ljava/util/function/Predicate;)Z", remap = false)
    )
    private boolean nischitweaker_ebwizardryItemManaFlask_onItemRightClick_playerMana(boolean canCharge, @Local(argsOnly = true) EntityPlayer player) {
        return canCharge || PlayerMana.needsMana(player);
    }

    @WrapMethod(method = "findAndChargeItem", remap = false)
    private void nischitweaker_ebwizardryItemManaFlask_findAndChargeItem_playerMana(ItemStack stack, EntityPlayer player, Operation<Void> original) {
        if (!PlayerMana.needsMana(player)) {
            original.call(stack, player);
            return;
        }
        PlayerMana.add(player, WandMana.refillToPlayerMana(this.size.capacity));
        EntityUtils.playSoundAtPlayer(player, WizardrySounds.ITEM_MANA_FLASK_USE, 1.0F, 1.0F);
        EntityUtils.playSoundAtPlayer(player, WizardrySounds.ITEM_MANA_FLASK_RECHARGE, 0.7F, 1.1F);
        if (!player.isCreative()) stack.shrink(1);
        player.getCooldownTracker().setCooldown(this, 20);
    }
}
