package nischitweaker.features;

import baubles.api.BaublesApi;
import baubles.api.cap.IBaublesItemHandler;
import cursedflames.bountifulbaubles.ModConfig;
import cursedflames.bountifulbaubles.baubleeffect.EnumBaubleModifier;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import nischitweaker.config.ConfigHandler;

public class BaubleDamageModifiers {

    public static boolean isEnabled() {
        return ConfigHandler.bountifulbaubles.attackDamageModifiersAsDamage && Loader.isModLoaded("bountifulbaubles");
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getSource().getTrueSource() instanceof EntityPlayer)) return;
        if (!ModConfig.baubleModifiersEnabled.getBoolean(true)) return;
        EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
        IBaublesItemHandler baubles = BaublesApi.getBaublesHandler(player);
        if (baubles == null) return;

        // Same stacking as the multiplicative (operation 2) attribute modifiers
        double multiplier = 1;
        for (int i = 0; i < baubles.getSlots(); i++) {
            ItemStack stack = baubles.getStackInSlot(i);
            if (stack.isEmpty() || !stack.hasTagCompound()) continue;
            EnumBaubleModifier mod = EnumBaubleModifier.get(stack.getTagCompound().getString("baubleModifier"));
            if (mod != null && mod.attribute == SharedMonsterAttributes.ATTACK_DAMAGE)
                multiplier *= 1 + mod.amount;
        }
        if (multiplier != 1) event.setAmount((float) (event.getAmount() * multiplier));
    }
}
