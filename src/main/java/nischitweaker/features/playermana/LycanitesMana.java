package nischitweaker.features.playermana;

import net.minecraft.entity.player.EntityPlayer;
import nischitweaker.config.ConfigHandler;
import nischitweaker.util.PlayerMana;

// converts lycanites summoning focus and spirit amounts to shares of trinkets and baubles max mana.
// max mana modifiers make these shares smaller, the race affinity bonus doesn't allow more summons
public class LycanitesMana {
    private static float getShare(EntityPlayer player, float points, float sharePerPoint) {
        double capacity = PlayerMana.getMaxManaMultiplier(player, modifier -> !PlayerMana.isReservation(modifier));
        return (float) (points * sharePerPoint / capacity);
    }

    // summon cost is in summoning focus points (summonFocusCharge each)
    public static float summonCostToMana(EntityPlayer player, float summonCost) {
        return getShare(player, summonCost, ConfigHandler.lycanitesmobs.maxManaSharePerSummonCost) * PlayerMana.getUnreservedMaxMana(player);
    }

    public static float spiritToFraction(EntityPlayer player, int spirit, int spiritCharge) {
        return getShare(player, (float) spirit / spiritCharge, ConfigHandler.lycanitesmobs.maxManaSharePerSpiritCost);
    }

    public static float spiritToMana(EntityPlayer player, int spirit, int spiritCharge) {
        return spiritToFraction(player, spirit, spiritCharge) * PlayerMana.getUnreservedMaxMana(player);
    }

    public static int manaToSpirit(EntityPlayer player, float mana, int spiritCharge) {
        float perPoint = spiritToMana(player, spiritCharge, spiritCharge);
        if (perPoint <= 0) return Integer.MAX_VALUE / 4;
        return (int) Math.min(mana / perPoint * spiritCharge, Integer.MAX_VALUE / 4F);
    }
}
