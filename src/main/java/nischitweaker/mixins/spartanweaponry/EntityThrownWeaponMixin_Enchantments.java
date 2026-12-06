package nischitweaker.mixins.spartanweaponry;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityThrownWeapon;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.RayTraceResult;
import nischitweaker.util.ThrownWeaponContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.UUID;

@Mixin(EntityThrownWeapon.class)
public abstract class EntityThrownWeaponMixin_Enchantments {

    @WrapMethod(method = "onHit")
    private void nischitweaker_spartanweaponryEntityThrownWeapon_onHit_weaponContext(RayTraceResult result, Operation<Void> original) {
        EntityThrownWeapon self = (EntityThrownWeapon) (Object) this;
        EntityLivingBase thrower = this.nischitweaker$getThrower();
        if (result.entityHit == null || thrower == null) {
            original.call(result);
            return;
        }
        ThrownWeaponContext.run(thrower, nischitweaker$getSourceStack(thrower, self.getWeaponStack()), () -> original.call(result));
    }

    @ModifyExpressionValue(
            method = "onHit",
            at = @At(value = "INVOKE", target = "Lcom/oblivioussp/spartanweaponry/entity/projectile/EntityThrownWeapon;getDamage()D")
    )
    private double nischitweaker_spartanweaponryEntityThrownWeapon_onHit_enchantmentDamage(double damage, @Local(argsOnly = true) RayTraceResult result) {
        if (this.nischitweaker$getThrower() == null || !(result.entityHit instanceof EntityLivingBase)) return damage;
        EntityThrownWeapon self = (EntityThrownWeapon) (Object) this;
        return damage + EnchantmentHelper.getModifierForCreature(self.getWeaponStack(), ((EntityLivingBase) result.entityHit).getCreatureAttribute());
    }

    @WrapOperation(
            method = "onHit",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z")
    )
    private boolean nischitweaker_spartanweaponryEntityThrownWeapon_onHit_fireAspect(Entity target, DamageSource source, float amount, Operation<Boolean> original) {
        boolean hit = original.call(target, source, amount);
        EntityLivingBase thrower = this.nischitweaker$getThrower();
        if (hit && thrower != null && target instanceof EntityLivingBase) {
            int fireAspect = EnchantmentHelper.getFireAspectModifier(thrower);
            if (fireAspect > 0) target.setFire(fireAspect * 4);
        }
        return hit;
    }

    @ModifyExpressionValue(
            method = "onHit",
            at = @At(value = "INVOKE", target = "Lcom/oblivioussp/spartanweaponry/mixin/IEntityArrowAccessor;getKnockbackStrengthAcc()I", remap = false)
    )
    private int nischitweaker_spartanweaponryEntityThrownWeapon_onHit_knockback(int knockback) {
        EntityLivingBase thrower = this.nischitweaker$getThrower();
        return thrower == null ? knockback : EnchantmentHelper.getKnockbackModifier(thrower);
    }

    /**
     * The thrower's inventory stack the throw came from (matched the same way Spartan Weaponry returns picked up ammo),
     * so NBT that enchantments write on hit stays on the weapon instead of the thrown copy. Falls back to the thrown copy.
     */
    private static ItemStack nischitweaker$getSourceStack(EntityLivingBase thrower, ItemStack thrown) {
        if (!(thrower instanceof EntityPlayer) || !thrown.hasTagCompound() || !thrown.getTagCompound().hasUniqueId("UUID")) return thrown;
        UUID uuid = thrown.getTagCompound().getUniqueId("UUID");
        InventoryPlayer inventory = ((EntityPlayer) thrower).inventory;
        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (ItemStack.areItemsEqualIgnoreDurability(stack, thrown) && stack.hasTagCompound()
                    && uuid.equals(stack.getTagCompound().getUniqueId("UUID"))) return stack;
        }
        return thrown;
    }

    /**
     * Server-side living thrower, null otherwise
     */
    private EntityLivingBase nischitweaker$getThrower() {
        EntityThrownWeapon self = (EntityThrownWeapon) (Object) this;
        if (self.world.isRemote || !(self.shootingEntity instanceof EntityLivingBase)) return null;
        return (EntityLivingBase) self.shootingEntity;
    }
}
