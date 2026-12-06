package nischitweaker.mixins.ebwizardry;

import electroblob.wizardry.inventory.ContainerArcaneWorkbench;
import electroblob.wizardry.item.ItemArmourUpgrade;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.item.Item;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Arrays;

@Mixin(ContainerArcaneWorkbench.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.DISABLE_ARMOR_UPGRADES
)
public abstract class ContainerArcaneWorkbenchMixin_ArmorUpgrades {

    @ModifyArg(
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/inventory/SlotItemList;<init>(Lnet/minecraft/inventory/IInventory;IIII[Lnet/minecraft/item/Item;)V"),
            index = 5,
            remap = false
    )
    private Item[] nischitweaker_noArmorUpgradesInUpgradeSlot(Item[] allowedItems) {
        return Arrays.stream(allowedItems).filter(item -> !(item instanceof ItemArmourUpgrade)).toArray(Item[]::new);
    }
}
