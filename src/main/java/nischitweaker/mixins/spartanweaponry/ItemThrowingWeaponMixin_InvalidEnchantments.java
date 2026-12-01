package nischitweaker.mixins.spartanweaponry;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.oblivioussp.spartanweaponry.item.ItemThrowingWeapon;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemThrowingWeapon.class)
public abstract class ItemThrowingWeaponMixin_InvalidEnchantments {
    @WrapOperation(
            method = "addInformation",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NBTTagCompound;hasKey(Ljava/lang/String;)Z")
    )
    private boolean nischitweaker_spartanweaponryItemThrowingWeapon_addInformation_skipEnchantmentCheck(NBTTagCompound tag, String key, Operation<Boolean> original) {
        return "enchChecked".equals(key) || original.call(tag, key);
    }

    @WrapOperation(
            method = "addInformation",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NBTTagCompound;getBoolean(Ljava/lang/String;)Z")
    )
    private boolean nischitweaker_spartanweaponryItemThrowingWeapon_addInformation_hideInvalidEnchantments(NBTTagCompound tag, String key, Operation<Boolean> original) {
        return !"enchantmentsInvalid".equals(key) && original.call(tag, key);
    }
}
