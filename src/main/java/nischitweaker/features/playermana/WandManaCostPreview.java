package nischitweaker.features.playermana;

import electroblob.wizardry.item.ItemWand;
import electroblob.wizardry.spell.Spell;
import electroblob.wizardry.util.SpellModifiers;
import electroblob.wizardry.util.WandHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import xzeroair.trinkets.client.events.ScreenOverlayEvents;

// shows the mana cost of the held wand's spell on the trinkets and baubles mana bar, per second for continuous spells
public class WandManaCostPreview {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EntityPlayer player = Minecraft.getMinecraft().player;
        if (player == null) return;
        ItemStack wand = player.getHeldItemMainhand();
        if (!(wand.getItem() instanceof ItemWand)) wand = player.getHeldItemOffhand();
        if (!(wand.getItem() instanceof ItemWand)) return;

        Spell spell = WandHelper.getCurrentSpell(wand);
        ItemWand item = (ItemWand) wand.getItem();
        SpellModifiers modifiers = item.calculateModifiers(wand, player, spell);
        float cost = WandMana.costToPlayerMana(item, wand, (int) (spell.getCost() * modifiers.get(SpellModifiers.COST) + 0.1F));
        if (cost > 0) ScreenOverlayEvents.instance.SyncCost(cost);
    }
}
