package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import electroblob.wizardry.item.ItemArmourUpgrade;
import electroblob.wizardry.tileentity.TileEntityArcaneWorkbench;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.item.ItemStack;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TileEntityArcaneWorkbench.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.DISABLE_ARMOR_UPGRADES
)
public abstract class TileEntityArcaneWorkbenchMixin_ArmorUpgrades {

    @ModifyReturnValue(method = "isItemValidForSlot", at = @At("RETURN"))
    private boolean nischitweaker_noArmorUpgradesInUpgradeSlot(boolean valid, int slotNumber, ItemStack stack) {
        return valid && !(stack.getItem() instanceof ItemArmourUpgrade);
    }
}
