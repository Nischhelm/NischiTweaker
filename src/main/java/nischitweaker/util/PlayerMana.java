package nischitweaker.util;

import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import xzeroair.trinkets.attributes.MagicAttributes;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.magic.MagicStats;

import java.util.UUID;
import java.util.function.Predicate;

// Trinkets and Baubles player mana. Mana only changes on the server, the client only sees the synced values
public class PlayerMana {
    private static final UUID RESERVED_MANA_UUID = UUID.fromString("0f6c2b7e-5d1a-4c3f-9b8e-7a2d4e6f1c35");

    public static float getMana(EntityPlayer player) {
        MagicStats magic = Capabilities.getMagicStats(player);
        return magic == null ? 0 : magic.getMana();
    }

    public static float getMaxMana(EntityPlayer player) {
        MagicStats magic = Capabilities.getMagicStats(player);
        return magic == null ? 0 : magic.getMaxMana();
    }

    // creative or trinkets and baubles mana disabled
    public static boolean isUnlimited(EntityPlayer player) {
        return canSpend(player, Float.MAX_VALUE);
    }

    public static boolean needsMana(EntityPlayer player) {
        MagicStats magic = Capabilities.getMagicStats(player);
        return magic != null && magic.needMana();
    }

    public static boolean canSpend(EntityPlayer player, float cost) {
        MagicStats magic = Capabilities.getMagicStats(player);
        return magic != null && magic.canSpendMana(cost);
    }

    public static boolean spend(EntityPlayer player, float cost) {
        MagicStats magic = Capabilities.getMagicStats(player);
        return magic != null && magic.spendMana(cost);
    }

    public static void add(EntityPlayer player, float amount) {
        MagicStats magic = Capabilities.getMagicStats(player);
        if (magic != null) magic.addMana(amount);
    }

    // mana held back from max mana, e.g. by active soulbound pets
    public static boolean isReservation(AttributeModifier modifier) {
        return modifier.getID().equals(RESERVED_MANA_UUID);
    }

    public static float getReservedMana(EntityPlayer player) {
        return Math.max(getUnreservedMaxMana(player) - getMaxMana(player), 0);
    }

    // max mana without the reserved part
    public static float getUnreservedMaxMana(EntityPlayer player) {
        MagicStats magic = Capabilities.getMagicStats(player);
        IAttributeInstance maxMana = player.getEntityAttribute(MagicAttributes.MAX_MANA);
        if (magic == null || maxMana == null) return getMaxMana(player);
        return (float) Math.max(getValueWithoutReservation(maxMana) + getAffinityBonus(magic, maxMana), 0);
    }

    // reserves a fraction of the unreserved max mana, including the race affinity bonus that trinkets and baubles adds outside of the attribute
    public static void setReservedFraction(EntityPlayer player, float fraction) {
        MagicStats magic = Capabilities.getMagicStats(player);
        IAttributeInstance maxMana = player.getEntityAttribute(MagicAttributes.MAX_MANA);
        if (magic == null || maxMana == null) return;
        double value = getValueWithoutReservation(maxMana);
        double amount = fraction <= 0 || value <= 0 ? 0 : -Math.min(fraction * (value + getAffinityBonus(magic, maxMana)) / value, 1);
        AttributeModifier current = maxMana.getModifier(RESERVED_MANA_UUID);
        if (current == null ? amount == 0 : Math.abs(current.getAmount() - amount) < 1.0E-4) return;
        maxMana.removeModifier(RESERVED_MANA_UUID);
        if (amount != 0) maxMana.applyModifier(new AttributeModifier(RESERVED_MANA_UUID, "Reserved Mana", amount, 2).setSaved(false));
    }

    private static double getAffinityBonus(MagicStats magic, IAttributeInstance maxMana) {
        return maxMana.getBaseValue() * (magic.getMagicAffinity() * 0.01F) - maxMana.getBaseValue();
    }

    private static double getValueWithoutReservation(IAttributeInstance attribute) {
        return computeValue(attribute, modifier -> !modifier.getID().equals(RESERVED_MANA_UUID));
    }

    // how much the given max mana modifiers raise max mana, 1 if none of them are active
    public static double getMaxManaMultiplier(EntityPlayer player, Predicate<AttributeModifier> modifiers) {
        IAttributeInstance maxMana = player.getEntityAttribute(MagicAttributes.MAX_MANA);
        if (maxMana == null || maxMana.getBaseValue() <= 0) return 1;
        return computeValue(maxMana, modifiers) / maxMana.getBaseValue();
    }

    // the attribute value like vanilla computes it, only with the given modifiers
    private static double computeValue(IAttributeInstance attribute, Predicate<AttributeModifier> modifiers) {
        double value = attribute.getBaseValue();
        for (AttributeModifier modifier : attribute.getModifiersByOperation(0)) if (modifiers.test(modifier)) value += modifier.getAmount();
        double result = value;
        for (AttributeModifier modifier : attribute.getModifiersByOperation(1)) if (modifiers.test(modifier)) result += value * modifier.getAmount();
        for (AttributeModifier modifier : attribute.getModifiersByOperation(2)) if (modifiers.test(modifier)) result *= 1 + modifier.getAmount();
        return attribute.getAttribute().clampValue(result);
    }
}
