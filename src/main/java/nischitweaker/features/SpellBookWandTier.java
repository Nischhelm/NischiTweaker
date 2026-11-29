package nischitweaker.features;

import electroblob.wizardry.item.ItemSpellBook;
import electroblob.wizardry.item.ItemWand;
import electroblob.wizardry.spell.Spell;
import electroblob.wizardry.tileentity.TileEntityArcaneWorkbench;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class SpellBookWandTier {
    public static boolean ignoreWandTier = false;

    public static boolean fitsWand(Slot slot, ItemStack stack) {
        if (ignoreWandTier) return true;
        if (!(slot.inventory instanceof TileEntityArcaneWorkbench) || slot.getSlotIndex() >= 8) return true;
        if (!(stack.getItem() instanceof ItemSpellBook)) return true;
        ItemStack centre = slot.inventory.getStackInSlot(9);
        if (!(centre.getItem() instanceof ItemWand)) return true;
        return Spell.byMetadata(stack.getMetadata()).getTier().level <= ((ItemWand) centre.getItem()).tier.level;
    }
}
