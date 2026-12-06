package nischitweaker.mixins.ebwizardry;

import electroblob.wizardry.constants.Constants;
import electroblob.wizardry.item.ItemWand;
import electroblob.wizardry.util.WandHelper;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ItemWand.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.WAND_UPGRADE_TOOLTIP
)
public abstract class ItemWandMixin_UpgradeTooltip {
    @Inject(method = "addInformation", at = @At("TAIL"))
    private void nischitweaker_ebwizardryItemWand_addInformation_upgrades(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag, CallbackInfo ci) {
        int total = WandHelper.getTotalUpgrades(stack);
        if (total <= 0) return;

        ItemWand wand = (ItemWand) (Object) this;
        int max = wand.tier.upgradeLimit + (wand.element == null ? Constants.NON_ELEMENTAL_UPGRADE_BONUS : 0);
        tooltip.add(TextFormatting.GRAY + I18n.format("nischitweaker.ebwizardry.wand.upgrades", total, max));
        for (Item upgrade : WandHelper.getSpecialUpgrades()) {
            int level = WandHelper.getUpgradeLevel(stack, upgrade);
            if (level > 0) tooltip.add(TextFormatting.DARK_GRAY + " " + I18n.format("nischitweaker.ebwizardry.wand.upgrade", level, getShortName(upgrade)));
        }
    }

    private static String getShortName(Item upgrade) {
        String key = "nischitweaker.ebwizardry.upgrade." + upgrade.getRegistryName().getPath();
        return I18n.hasKey(key) ? I18n.format(key) : upgrade.getItemStackDisplayName(new ItemStack(upgrade));
    }
}
