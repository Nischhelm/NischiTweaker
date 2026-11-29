package nischitweaker.mixins.lycanitesmobs;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.lycanitesmobs.client.gui.beastiary.BeastiaryScreen;
import com.lycanitesmobs.client.gui.beastiary.PetsBeastiaryScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import nischitweaker.util.PlayerMana;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// shows the player's mana and the mana reserved by active pets instead of the spirit bar
@Mixin(PetsBeastiaryScreen.class)
public abstract class PetsBeastiaryScreenMixin_PlayerMana extends BeastiaryScreen {
    public PetsBeastiaryScreenMixin_PlayerMana(EntityPlayer player) {
        super(player);
    }

    @ModifyArg(
            method = "drawForeground",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;FFIZ)I", ordinal = 0, remap = true),
            index = 0,
            remap = false
    )
    private String nischitweaker_lycanitesPetsBeastiaryScreen_drawForeground_manaText(String text) {
        String mana = text + TextFormatting.RESET + (int) PlayerMana.getMana(this.player) + " / " + (int) PlayerMana.getMaxMana(this.player);
        int reserved = (int) PlayerMana.getReservedMana(this.player);
        return reserved > 0 ? mana + " " + I18n.format("nischitweaker.lycanitesmobs.reservedmana", reserved) : mana;
    }

    @WrapWithCondition(
            method = "drawForeground",
            at = @At(value = "INVOKE", target = "Lcom/lycanitesmobs/client/gui/beastiary/PetsBeastiaryScreen;drawBar(Lnet/minecraft/util/ResourceLocation;IIFFFII)V"),
            remap = false
    )
    private boolean nischitweaker_lycanitesPetsBeastiaryScreen_drawForeground_hideBar(PetsBeastiaryScreen screen, ResourceLocation texture, int x, int y, float z, float width, float height, int segments, int segmentLimit) {
        return false;
    }

    @WrapWithCondition(
            method = "drawForeground",
            at = @At(value = "INVOKE", target = "Lcom/lycanitesmobs/client/gui/beastiary/PetsBeastiaryScreen;drawTexture(Lnet/minecraft/util/ResourceLocation;FFFFFFF)V", ordinal = 0),
            remap = false
    )
    private boolean nischitweaker_lycanitesPetsBeastiaryScreen_drawForeground_hideBarFilling(PetsBeastiaryScreen screen, ResourceLocation texture, float x, float y, float z, float u, float v, float width, float height) {
        return false;
    }
}
