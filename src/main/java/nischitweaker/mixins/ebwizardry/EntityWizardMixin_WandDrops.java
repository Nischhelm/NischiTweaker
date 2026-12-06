package nischitweaker.mixins.ebwizardry;

import electroblob.wizardry.entity.living.EntityWizard;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.inventory.EntityEquipmentSlot;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EntityWizard.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.DISABLE_WAND_DROPS
)
public abstract class EntityWizardMixin_WandDrops {

    @ModifyArg(
            method = "onInitialSpawn",
            at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/entity/living/EntityWizard;setDropChance(Lnet/minecraft/inventory/EntityEquipmentSlot;F)V"),
            index = 1
    )
    private float nischitweaker_noWandDrops(EntityEquipmentSlot slot, float chance) {
        return slot == EntityEquipmentSlot.MAINHAND ? -10000.0F : chance; // far below 0 so looting can't make it drop
    }
}
