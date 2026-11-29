package nischitweaker.mixins.lycanitesmobs;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.lycanitesmobs.client.gui.beastiary.BeastiaryScreen;
import com.lycanitesmobs.client.gui.beastiary.SummoningBeastiaryScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import nischitweaker.util.PlayerMana;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// shows the player's mana instead of the summoning focus bar
@Mixin(SummoningBeastiaryScreen.class)
public abstract class SummoningBeastiaryScreenMixin_PlayerMana extends BeastiaryScreen {
    public SummoningBeastiaryScreenMixin_PlayerMana(EntityPlayer player) {
        super(player);
    }

    @ModifyArg(
            method = "drawForeground",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;FFIZ)I", ordinal = 0, remap = true),
            index = 0,
            remap = false
    )
    private String nischitweaker_lycanitesSummoningBeastiaryScreen_drawForeground_manaText(String text) {
        return text + TextFormatting.RESET + (int) PlayerMana.getMana(this.player) + " / " + (int) PlayerMana.getMaxMana(this.player);
    }

    @WrapWithCondition(
            method = "drawForeground",
            at = @At(value = "INVOKE", target = "Lcom/lycanitesmobs/client/gui/beastiary/SummoningBeastiaryScreen;drawBar(Lnet/minecraft/util/ResourceLocation;IIFFFII)V"),
            remap = false
    )
    private boolean nischitweaker_lycanitesSummoningBeastiaryScreen_drawForeground_hideBar(SummoningBeastiaryScreen screen, ResourceLocation texture, int x, int y, float z, float width, float height, int segments, int segmentLimit) {
        return false;
    }

    @WrapWithCondition(
            method = "drawForeground",
            at = @At(value = "INVOKE", target = "Lcom/lycanitesmobs/client/gui/beastiary/SummoningBeastiaryScreen;drawTexture(Lnet/minecraft/util/ResourceLocation;FFFFFFF)V", ordinal = 0),
            remap = false
    )
    private boolean nischitweaker_lycanitesSummoningBeastiaryScreen_drawForeground_hideBarFilling(SummoningBeastiaryScreen screen, ResourceLocation texture, float x, float y, float z, float u, float v, float width, float height) {
        return false;
    }
}
