package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import electroblob.wizardry.constants.Tier;
import electroblob.wizardry.entity.living.EntityWizard;
import electroblob.wizardry.registry.WizardryItems;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.item.ItemStack;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import nischitweaker.features.WizardTrades;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EntityWizard.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.DISABLE_TOME_TRADES
)
public abstract class EntityWizardMixin_TomeTrades {

    @WrapMethod(method = "getRandomItemOfTier", remap = false)
    private ItemStack nischitweaker_rerollTomeTrades(Tier tier, Operation<ItemStack> original) {
        return WizardTrades.reroll(tier, original, stack -> stack.getItem() == WizardryItems.arcane_tome);
    }
}
