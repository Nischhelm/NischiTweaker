package nischitweaker.features;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import electroblob.wizardry.constants.Tier;
import net.minecraft.item.ItemStack;

import java.util.function.Predicate;

public class WizardTrades {

    /** Rerolling keeps the relative chances of the remaining trades. Wands can't be removed, so a valid trade is always found */
    public static ItemStack reroll(Tier tier, Operation<ItemStack> original, Predicate<ItemStack> removed) {
        ItemStack stack = original.call(tier);
        for(int i = 0; i < 100 && removed.test(stack); i++) stack = original.call(tier);
        return stack;
    }
}
