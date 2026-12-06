package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import electroblob.wizardry.Wizardry;
import electroblob.wizardry.constants.Constants;
import electroblob.wizardry.item.ItemWand;
import electroblob.wizardry.registry.WizardryItems;
import electroblob.wizardry.util.WandHelper;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import nischitweaker.features.playermana.WandMana;
import nischitweaker.util.PlayerMana;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// wands don't store mana anymore, they always count as full and spells use the player's mana
@Mixin(ItemWand.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = false,
        name = EBWizardryConfig.WANDS_USE_PLAYER_MANA
)
@MixinConfig.CompatHandling(modid = "xat", desired = true, warnIngame = false, reason = "Requires mod to properly function")
public abstract class ItemWandMixin_PlayerMana extends Item {

    @ModifyReturnValue(method = "getMana", at = @At("RETURN"), remap = false)
    private int nischitweaker_ebwizardryItemWand_getMana_alwaysFull(int mana, @Local(argsOnly = true) ItemStack stack) {
        return ((ItemWand) (Object) this).getManaCapacity(stack);
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return false;
    }

    @ModifyExpressionValue(
            method = "canCast",
            at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/item/ItemWand;getMana(Lnet/minecraft/item/ItemStack;)I"),
            remap = false
    )
    private int nischitweaker_ebwizardryItemWand_canCast_playerMana(int mana, ItemStack stack, @Local(argsOnly = true) EntityPlayer caster) {
        return WandMana.getWandMana(caster, (ItemWand) (Object) this, stack);
    }

    @WrapOperation(
            method = "cast",
            at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/item/ItemWand;consumeMana(Lnet/minecraft/item/ItemStack;ILnet/minecraft/entity/EntityLivingBase;)V"),
            remap = false
    )
    private void nischitweaker_ebwizardryItemWand_cast_spendPlayerMana(ItemWand wand, ItemStack stack, int cost, EntityLivingBase caster, Operation<Void> original) {
        WandMana.consume((EntityPlayer) caster, wand, stack, cost);
    }

    @ModifyExpressionValue(
            method = "onPlayerStoppedUsing",
            at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/item/ItemWand;getMana(Lnet/minecraft/item/ItemStack;)I", remap = false)
    )
    private int nischitweaker_ebwizardryItemWand_onPlayerStoppedUsing_playerMana(int mana, ItemStack stack, @Local EntityPlayer player) {
        return WandMana.getWandMana(player, (ItemWand) (Object) this, stack);
    }

    @WrapOperation(
            method = "hitEntity",
            at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/item/ItemWand;consumeMana(Lnet/minecraft/item/ItemStack;ILnet/minecraft/entity/EntityLivingBase;)V", remap = false)
    )
    private void nischitweaker_ebwizardryItemWand_hitEntity_spendPlayerMana(ItemWand wand, ItemStack stack, int cost, EntityLivingBase wielder, Operation<Void> original) {
        if (wielder instanceof EntityPlayer) WandMana.consume((EntityPlayer) wielder, wand, stack, cost);
        else original.call(wand, stack, cost, wielder);
    }

    // condenser upgrades refill the player's mana while the wand is held
    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void nischitweaker_ebwizardryItemWand_onUpdate_condenser(ItemStack stack, World world, Entity entity, int slot, boolean isHeldInMainhand, CallbackInfo ci) {
        if (world.isRemote || !(entity instanceof EntityPlayer) || world.getTotalWorldTime() % Constants.CONDENSER_TICK_INTERVAL != 0) return;
        EntityPlayer player = (EntityPlayer) entity;
        if (!isHeldInMainhand && player.getHeldItemOffhand() != stack) return;
        int amount = (int) (WandHelper.getUpgradeLevel(stack, WizardryItems.condenser_upgrade) * Wizardry.settings.condenserAmountMultiplier);
        if (amount > 0) PlayerMana.add(player, WandMana.refillToPlayerMana(amount));
    }
}
