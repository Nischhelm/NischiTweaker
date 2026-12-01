package nischitweaker.util;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;

/**
 * While a Spartan Weaponry thrown weapon hits something (server side), the thrower's mainhand reads as the thrown weapon,
 * so enchantment code that reads the attacker's held item uses the thrown weapon's enchantments.
 */
public class ThrownWeaponContext {
    private static EntityLivingBase thrower = null;
    private static ItemStack weapon = ItemStack.EMPTY;

    public static void run(EntityLivingBase thrower, ItemStack weapon, Runnable runnable) {
        EntityLivingBase prevThrower = ThrownWeaponContext.thrower;
        ItemStack prevWeapon = ThrownWeaponContext.weapon;
        ThrownWeaponContext.thrower = thrower;
        ThrownWeaponContext.weapon = weapon;
        try {
            runnable.run();
        } finally {
            ThrownWeaponContext.thrower = prevThrower;
            ThrownWeaponContext.weapon = prevWeapon;
        }
    }

    public static ItemStack getStackFromSlot(EntityLivingBase entity, EntityEquipmentSlot slot, ItemStack original) {
        if (entity == thrower && slot == EntityEquipmentSlot.MAINHAND) return weapon;
        return original;
    }
}
