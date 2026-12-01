package nischitweaker.features.playermana;

import electroblob.wizardry.constants.Tier;
import electroblob.wizardry.item.IManaStoringItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import nischitweaker.config.ConfigHandler;
import nischitweaker.util.PlayerMana;

// converts electroblob's wizardry wand mana to trinkets and baubles mana
public class WandMana {
    // costs get divided by how much more mana the wand could store than a novice wand without upgrades
    public static float costToPlayerMana(IManaStoringItem item, ItemStack wand, float cost) {
        int capacity = item.getManaCapacity(wand);
        return cost * ConfigHandler.ebwizardry.spellManaCostMultiplier * Tier.NOVICE.maxCharge / Math.max(capacity, 1);
    }

    public static float refillToPlayerMana(float amount) {
        return amount * ConfigHandler.ebwizardry.spellManaCostMultiplier;
    }

    // the player's mana in wand mana of the given wand
    public static int getWandMana(EntityPlayer player, IManaStoringItem item, ItemStack wand) {
        float perPoint = costToPlayerMana(item, wand, 1);
        if (perPoint <= 0 || PlayerMana.isUnlimited(player)) return Integer.MAX_VALUE;
        return (int) Math.min(PlayerMana.getMana(player) / perPoint, Integer.MAX_VALUE);
    }

    public static void consume(EntityPlayer player, IManaStoringItem item, ItemStack wand, int cost) {
        PlayerMana.spend(player, costToPlayerMana(item, wand, cost));
    }
}
