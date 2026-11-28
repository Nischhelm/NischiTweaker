package nischitweaker.mixins.levelup2;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import levelup2.gui.GuiImage;
import levelup2.gui.GuiSpecialization;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import nischitweaker.features.customlevelup2skills.CustomSkills;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// with custom classes, the class cards are shown in a row that scrolls with arrows and the mouse wheel if they don't fit on screen
@Mixin(GuiSpecialization.class)
public abstract class GuiSpecializationMixin extends GuiScreen {
    @Unique private static final int nischitweaker$CARD_WIDTH = 96;
    @Unique private static final int nischitweaker$CARD_HEIGHT = 120;
    @Unique private static final int nischitweaker$CARD_SPACING = 120;
    @Unique private static final int nischitweaker$CARD_Y = 50;

    @Shadow(remap = false) private byte spec;

    @Unique private final List<GuiImage> nischitweaker$cards = new ArrayList<>();
    @Unique private int nischitweaker$firstCard = 0;
    @Unique private int nischitweaker$visibleCards;
    @Unique private GuiButton nischitweaker$prev;
    @Unique private GuiButton nischitweaker$next;

    @Inject(method = "initGui", at = @At("TAIL"))
    private void nischitweaker_replaceClassCards(CallbackInfo ci) {
        List<Integer> classPages = CustomSkills.getClassPages();
        if (classPages.size() <= CustomSkills.BUILTIN_PAGES) return;
        this.buttonList.removeIf(button -> button instanceof GuiImage);
        this.nischitweaker$cards.clear();
        // the button id is the class id + 1, like the original cards
        for (int page : classPages) {
            GuiImage card = new GuiImage(page + 1, 0, nischitweaker$CARD_Y, nischitweaker$CARD_WIDTH, nischitweaker$CARD_HEIGHT, CustomSkills.getClassType(page));
            if (page >= CustomSkills.BUILTIN_PAGES) ((GuiImageAccessor) card).setRepStack(CustomSkills.getClassSkill(page).getRepresentativeStack());
            card.selected = page == this.spec;
            this.nischitweaker$cards.add(card);
            this.buttonList.add(card);
        }

        this.nischitweaker$visibleCards = Math.max(1, Math.min(this.nischitweaker$cards.size(), (this.width - 60) / nischitweaker$CARD_SPACING));
        this.nischitweaker$prev = null;
        this.nischitweaker$next = null;
        if (this.nischitweaker$visibleCards < this.nischitweaker$cards.size()) {
            int y = nischitweaker$CARD_Y + (nischitweaker$CARD_HEIGHT - 20) / 2;
            this.nischitweaker$prev = new GuiButton(100, 0, y, 20, 20, "<");
            this.nischitweaker$next = new GuiButton(101, 0, y, 20, 20, ">");
            this.buttonList.add(this.nischitweaker$prev);
            this.buttonList.add(this.nischitweaker$next);
        }
        this.nischitweaker$setFirstCard(this.nischitweaker$firstCard);
    }

    // the original deselects the other cards by casting every other button to GuiImage, which the arrows aren't
    @WrapMethod(method = "actionPerformed")
    private void nischitweaker_clickClassCard(GuiButton button, Operation<Void> original) {
        if (this.nischitweaker$cards.isEmpty()) original.call(button);
        else if (button == this.nischitweaker$prev) this.nischitweaker$setFirstCard(this.nischitweaker$firstCard - 1);
        else if (button == this.nischitweaker$next) this.nischitweaker$setFirstCard(this.nischitweaker$firstCard + 1);
        else if (button instanceof GuiImage) {
            this.spec = (byte) (button.id - 1);
            for (GuiImage card : this.nischitweaker$cards) card.selected = card == button;
        }
        else original.call(button);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0 && this.nischitweaker$prev != null)
            this.nischitweaker$setFirstCard(this.nischitweaker$firstCard + (wheel < 0 ? 1 : -1));
    }

    @Unique
    private void nischitweaker$setFirstCard(int first) {
        int visible = this.nischitweaker$visibleCards;
        this.nischitweaker$firstCard = Math.max(0, Math.min(first, this.nischitweaker$cards.size() - visible));
        int rowWidth = visible * nischitweaker$CARD_SPACING - (nischitweaker$CARD_SPACING - nischitweaker$CARD_WIDTH);
        int startX = this.width / 2 - rowWidth / 2 - 2;
        for (int i = 0; i < this.nischitweaker$cards.size(); i++) {
            GuiImage card = this.nischitweaker$cards.get(i);
            int slot = i - this.nischitweaker$firstCard;
            card.visible = slot >= 0 && slot < visible;
            card.x = startX + slot * nischitweaker$CARD_SPACING;
        }
        if (this.nischitweaker$prev == null) return;
        this.nischitweaker$prev.x = startX - 24;
        this.nischitweaker$next.x = startX + rowWidth + 4;
        this.nischitweaker$prev.enabled = this.nischitweaker$firstCard > 0;
        this.nischitweaker$next.enabled = this.nischitweaker$firstCard < this.nischitweaker$cards.size() - visible;
    }
}
