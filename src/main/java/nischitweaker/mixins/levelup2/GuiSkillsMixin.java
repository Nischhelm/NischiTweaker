package nischitweaker.mixins.levelup2;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import levelup2.gui.GuiSkills;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.PngSizeInfo;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import nischitweaker.features.customlevelup2skills.CustomSkills;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;

// with custom pages, the three page buttons get replaced by advancement style tabs above the menu
@Mixin(GuiSkills.class)
public abstract class GuiSkillsMixin extends GuiScreen {
    @Unique private static final ResourceLocation nischitweaker$TABS = new ResourceLocation("textures/gui/advancements/tabs.png");
    @Unique private static final int nischitweaker$TAB_WIDTH = 28;
    @Unique private static final int nischitweaker$TAB_HEIGHT = 32;
    @Unique private static final int nischitweaker$TAB_SPACING = 32;
    /** as many tabs as fit above the skill menu, more pages are shown in rows that are switched with arrows */
    @Unique private static final int nischitweaker$TABS_PER_ROW = 8;
    @Unique private static final int nischitweaker$PREV_ROW = 100;
    @Unique private static final int nischitweaker$NEXT_ROW = 101;

    @Shadow(remap = false) private byte skillTree;
    @Shadow(remap = false) private int imageWidth;
    @Shadow(remap = false) private int imageHeight;

    @Unique private int nischitweaker$tabRow = 0;
    @Unique private ResourceLocation nischitweaker$sizedBackground;
    @Unique private int nischitweaker$backgroundWidth;
    @Unique private int nischitweaker$backgroundHeight;
    @Unique private GuiButton nischitweaker$prevRow;
    @Unique private GuiButton nischitweaker$nextRow;

    @Unique
    private static boolean nischitweaker$hasTabs() {
        return CustomSkills.getPageCount() > CustomSkills.BUILTIN_PAGES;
    }

    @Unique
    private static int nischitweaker$getTabRows() {
        return (CustomSkills.getPageCount() + nischitweaker$TABS_PER_ROW - 1) / nischitweaker$TABS_PER_ROW;
    }

    @Inject(method = "initGui", at = @At("TAIL"))
    private void nischitweaker_replacePageButtons(CallbackInfo ci) {
        if (!nischitweaker$hasTabs()) return;
        this.buttonList.removeIf(button -> button.id >= 0 && button.id < CustomSkills.BUILTIN_PAGES);
        if (nischitweaker$getTabRows() <= 1) return;
        int y = this.nischitweaker$getTabY() + (nischitweaker$TAB_HEIGHT - 20) / 2;
        this.nischitweaker$prevRow = new GuiButton(nischitweaker$PREV_ROW, this.nischitweaker$getEdgeX() - 24, y, 20, 20, "<");
        this.nischitweaker$nextRow = new GuiButton(nischitweaker$NEXT_ROW, this.nischitweaker$getEdgeX() + this.imageWidth + 4, y, 20, 20, ">");
        this.buttonList.add(this.nischitweaker$prevRow);
        this.buttonList.add(this.nischitweaker$nextRow);
        this.nischitweaker$setTabRow(this.skillTree / nischitweaker$TABS_PER_ROW);
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"))
    private void nischitweaker_switchTabRow(GuiButton button, CallbackInfo ci) {
        if (button.id == nischitweaker$PREV_ROW) this.nischitweaker$setTabRow(this.nischitweaker$tabRow - 1);
        else if (button.id == nischitweaker$NEXT_ROW) this.nischitweaker$setTabRow(this.nischitweaker$tabRow + 1);
    }

    // the default background tiles get picked from block textures, the darkening towards the bottom stays. Custom textures are repeated in their own size
    @WrapOperation(
            method = "drawSkills",
            at = @At(value = "INVOKE", target = "Llevelup2/gui/GuiSkills;drawTexturedModalRect(IILnet/minecraft/client/renderer/texture/TextureAtlasSprite;II)V", remap = true),
            remap = false
    )
    private void nischitweaker_drawPageBackground(GuiSkills gui, int x, int y, TextureAtlasSprite sprite, int width, int height, Operation<Void> original, @Local(ordinal = 2) int scrollX, @Local(ordinal = 3) int scrollY) {
        ResourceLocation background = CustomSkills.getPageBackground(this.skillTree);
        if (background == null) {
            original.call(gui, x, y, sprite, width, height);
            return;
        }
        this.mc.getTextureManager().bindTexture(background);
        if (!background.equals(this.nischitweaker$sizedBackground)) {
            this.nischitweaker$sizedBackground = background;
            this.nischitweaker$readBackgroundSize(background);
        }
        // split at the texture edges instead of relying on GL_REPEAT, not every texture is uploaded with it
        int texWidth = this.nischitweaker$backgroundWidth;
        int texHeight = this.nischitweaker$backgroundHeight;
        int v = Math.floorMod(y + scrollY, texHeight);
        for (int dy = 0; dy < height; ) {
            int partHeight = Math.min(height - dy, texHeight - v);
            int u = Math.floorMod(x + scrollX, texWidth);
            for (int dx = 0; dx < width; ) {
                int partWidth = Math.min(width - dx, texWidth - u);
                drawModalRectWithCustomSizedTexture(x + dx, y + dy, u, v, partWidth, partHeight, texWidth, texHeight);
                dx += partWidth;
                u = 0;
            }
            dy += partHeight;
            v = 0;
        }
    }

    // right before the buttons and the skill tooltip get drawn
    @Inject(method = "drawSkills", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;drawScreen(IIF)V", remap = true), remap = false)
    private void nischitweaker_drawTabs(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!nischitweaker$hasTabs()) return;
        int x = this.nischitweaker$getEdgeX();
        int y = this.nischitweaker$getTabY();
        int first = this.nischitweaker$tabRow * nischitweaker$TABS_PER_ROW;
        int count = Math.min(nischitweaker$TABS_PER_ROW, CustomSkills.getPageCount() - first);

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        this.mc.getTextureManager().bindTexture(nischitweaker$TABS);
        for (int i = 0; i < count; i++) {
            int u = i == 0 ? 0 : (i == nischitweaker$TABS_PER_ROW - 1 ? 2 * nischitweaker$TAB_WIDTH : nischitweaker$TAB_WIDTH);
            int v = first + i == this.skillTree ? nischitweaker$TAB_HEIGHT : 0;
            this.drawTexturedModalRect(x + i * nischitweaker$TAB_SPACING, y, u, v, nischitweaker$TAB_WIDTH, nischitweaker$TAB_HEIGHT);
        }

        GlStateManager.enableDepth();
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < count; i++)
            this.itemRender.renderItemAndEffectIntoGUI(CustomSkills.getPageIcon(first + i), x + i * nischitweaker$TAB_SPACING + 6, y + 9);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableDepth();
    }

    @Inject(method = "drawScreen", at = @At("TAIL"))
    private void nischitweaker_drawTabTooltip(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!nischitweaker$hasTabs()) return;
        int tab = this.nischitweaker$getHoveredTab(mouseX, mouseY);
        if (tab >= 0) this.drawHoveringText(I18n.format("gui.levelup.skillmenu." + tab), mouseX, mouseY);
    }

    @WrapMethod(method = "mouseClicked")
    private void nischitweaker_clickTab(int mouseX, int mouseY, int mouseButton, Operation<Void> original) {
        int tab = nischitweaker$hasTabs() && mouseButton == 0 ? this.nischitweaker$getHoveredTab(mouseX, mouseY) : -1;
        if (tab >= 0) this.skillTree = (byte) tab;
        else original.call(mouseX, mouseY, mouseButton);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0 || !nischitweaker$hasTabs()) return;
        int pages = CustomSkills.getPageCount();
        this.skillTree = (byte) ((this.skillTree + (wheel < 0 ? 1 : -1) + pages) % pages);
        if (nischitweaker$getTabRows() > 1) this.nischitweaker$setTabRow(this.skillTree / nischitweaker$TABS_PER_ROW);
    }

    @Unique
    private void nischitweaker$readBackgroundSize(ResourceLocation background) {
        // missing textures get replaced by the 16x16 missing texture
        this.nischitweaker$backgroundWidth = 16;
        this.nischitweaker$backgroundHeight = 16;
        try (IResource resource = this.mc.getResourceManager().getResource(background)) {
            PngSizeInfo size = PngSizeInfo.makeFromResource(resource);
            if (size.pngWidth > 0 && size.pngHeight > 0) {
                this.nischitweaker$backgroundWidth = size.pngWidth;
                this.nischitweaker$backgroundHeight = size.pngHeight;
            }
        } catch (IOException ignored) {}
    }

    @Unique
    private void nischitweaker$setTabRow(int row) {
        this.nischitweaker$tabRow = Math.max(0, Math.min(row, nischitweaker$getTabRows() - 1));
        this.nischitweaker$prevRow.enabled = this.nischitweaker$tabRow > 0;
        this.nischitweaker$nextRow.enabled = this.nischitweaker$tabRow < nischitweaker$getTabRows() - 1;
    }

    @Unique
    private int nischitweaker$getHoveredTab(int mouseX, int mouseY) {
        int x = this.nischitweaker$getEdgeX();
        int y = this.nischitweaker$getTabY();
        if (mouseY < y || mouseY >= y + nischitweaker$TAB_HEIGHT || mouseX < x) return -1;
        int slot = (mouseX - x) / nischitweaker$TAB_SPACING;
        int tab = this.nischitweaker$tabRow * nischitweaker$TABS_PER_ROW + slot;
        if (slot >= nischitweaker$TABS_PER_ROW || tab >= CustomSkills.getPageCount() || mouseX - x - slot * nischitweaker$TAB_SPACING >= nischitweaker$TAB_WIDTH) return -1;
        return tab;
    }

    @Unique
    private int nischitweaker$getEdgeX() {
        return (this.width - this.imageWidth) / 2;
    }

    @Unique
    private int nischitweaker$getTabY() {
        return (this.height - this.imageHeight) / 2 - nischitweaker$TAB_HEIGHT + 4;
    }
}
