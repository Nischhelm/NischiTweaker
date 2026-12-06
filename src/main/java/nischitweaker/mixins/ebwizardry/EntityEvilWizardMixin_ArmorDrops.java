package nischitweaker.mixins.ebwizardry;

import electroblob.wizardry.entity.living.EntityEvilWizard;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.inventory.EntityEquipmentSlot;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EntityEvilWizard.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true,
        name = EBWizardryConfig.DISABLE_ARMOR
)
public abstract class EntityEvilWizardMixin_ArmorDrops {

    @ModifyArg(
            method = "onInitialSpawn",
            at = @At(value = "INVOKE", target = "Lelectroblob/wizardry/entity/living/EntityEvilWizard;setDropChance(Lnet/minecraft/inventory/EntityEquipmentSlot;F)V"),
            index = 1
    )
    private float nischitweaker_noArmorDrops(EntityEquipmentSlot slot, float chance) {
        return slot.getSlotType() == EntityEquipmentSlot.Type.ARMOR ? -10000.0F : chance; // far below 0 so looting can't make it drop
    }
}
