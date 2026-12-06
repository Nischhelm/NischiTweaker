package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import electroblob.wizardry.event.SpellCastEvent;
import electroblob.wizardry.item.IManaStoringItem;
import electroblob.wizardry.item.ItemArtefact;
import electroblob.wizardry.item.ItemWand;
import electroblob.wizardry.util.InventoryUtils;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import nischitweaker.features.playermana.WandMana;
import nischitweaker.util.PlayerMana;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
import java.util.function.Consumer;

@Mixin(ItemArtefact.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = false,
        name = EBWizardryConfig.WANDS_USE_PLAYER_MANA
)
@MixinConfig.CompatHandling(modid = "xat", desired = true, warnIngame = false, reason = "Requires mod to properly function")
public abstract class ItemArtefactMixin_PlayerMana {

    // charm of hunger casting checks the player's mana
    @WrapOperation(
            method = "onSpellCastPreEvent",
            at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/item/IManaStoringItem;getMana(Lnet/minecraft/item/ItemStack;)I"),
            remap = false
    )
    private static int nischitweaker_ebwizardryItemArtefact_onSpellCastPreEvent_playerMana(IManaStoringItem item, ItemStack stack, Operation<Integer> original, @Local(argsOnly = true) SpellCastEvent.Pre event) {
        if (item instanceof ItemWand && event.getCaster() instanceof EntityPlayer) return WandMana.getWandMana((EntityPlayer) event.getCaster(), item, stack);
        return original.call(item, stack);
    }

    // ring of condensing refills the player's mana for each wand in the hotbar
    @WrapOperation(
            method = "onPlayerTickEvent",
            at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/item/IManaStoringItem;rechargeMana(Lnet/minecraft/item/ItemStack;I)V"),
            remap = false
    )
    private static void nischitweaker_ebwizardryItemArtefact_onPlayerTickEvent_refillPlayerMana(IManaStoringItem item, ItemStack stack, int amount, Operation<Void> original, @Local(argsOnly = true) TickEvent.PlayerTickEvent event) {
        if (item instanceof ItemWand) PlayerMana.add(event.player, WandMana.refillToPlayerMana(amount));
        else original.call(item, stack, amount);
    }

    // ring of extraction refills the player's mana if they carry a wand
    @WrapOperation(
            method = "onLivingHurtEvent",
            at = @At(value = "INVOKE", target = "Ljava/util/Optional;ifPresent(Ljava/util/function/Consumer;)V", ordinal = 1),
            remap = false
    )
    private static void nischitweaker_ebwizardryItemArtefact_onLivingHurtEvent_extractionPlayerMana(Optional<ItemStack> stack, Consumer<ItemStack> recharge, Operation<Void> original, @Local(argsOnly = true) LivingHurtEvent event) {
        EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
        if (InventoryUtils.getPrioritisedHotbarAndOffhand(player).stream().anyMatch(s -> s.getItem() instanceof ItemWand))
            PlayerMana.add(player, WandMana.refillToPlayerMana(4 + player.world.rand.nextInt(3)));
        else original.call(stack, recharge);
    }
}
