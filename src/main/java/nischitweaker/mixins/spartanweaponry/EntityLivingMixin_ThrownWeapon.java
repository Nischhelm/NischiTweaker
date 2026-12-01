package nischitweaker.mixins.spartanweaponry;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityLiving;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import nischitweaker.util.ThrownWeaponContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityLiving.class)
public abstract class EntityLivingMixin_ThrownWeapon {
    @ModifyReturnValue(method = "getItemStackFromSlot", at = @At("RETURN"))
    private ItemStack nischitweaker_vanillaEntityLiving_getItemStackFromSlot_thrownWeapon(ItemStack original, EntityEquipmentSlot slot) {
        return ThrownWeaponContext.getStackFromSlot((EntityLivingBase) (Object) this, slot, original);
    }
}
