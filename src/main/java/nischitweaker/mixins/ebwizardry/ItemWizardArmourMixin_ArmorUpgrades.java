package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import electroblob.wizardry.item.ItemArmourUpgrade;
import electroblob.wizardry.item.ItemWizardArmour;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemWizardArmour.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.DISABLE_ARMOR_UPGRADES
)
public abstract class ItemWizardArmourMixin_ArmorUpgrades {

    @WrapMethod(method = "applyUpgrade", remap = false)
    private ItemStack nischitweaker_noArmorUpgrades(EntityPlayer player, ItemStack stack, ItemStack upgrade, Operation<ItemStack> original) {
        if(upgrade.getItem() instanceof ItemArmourUpgrade) return stack;
        return original.call(player, stack, upgrade);
    }
}
