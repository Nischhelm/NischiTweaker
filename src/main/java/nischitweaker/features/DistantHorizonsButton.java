package nischitweaker.features;

import meldexun.betterconfig.api.BetterConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import nischitweaker.Tags;
import nischitweaker.config.ConfigHandler;

/** Takes the place of DHs own button in the options screen while DH is disabled, lets players enable it */
@SideOnly(Side.CLIENT)
public class DistantHorizonsButton {
    private static final String LANG = "nischitweaker.distanthorizons.";
    private static Button button;

    /** Only valid during startup, the config can change afterwards while DH stays disabled until the next restart */
    public static boolean isEnabled() {
        return ConfigHandler.distantHorizons.disableDistantHorizons
                && Loader.instance().getIndexedModList().containsKey("distanthorizons")
                && !Loader.isModLoaded("distanthorizons");
    }

    @SubscribeEvent
    public static void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        GuiScreen gui = event.getGui();
        if (!(gui instanceof GuiOptions)) return;
        // same id and position as DHs button
        button = new Button(99, gui.width / 2 - 180, gui.height / 6 - 12);
        event.getButtonList().add(button);
    }

    @SubscribeEvent
    public static void onDrawScreen(GuiScreenEvent.DrawScreenEvent.Post event) {
        GuiScreen gui = event.getGui();
        if (gui instanceof GuiOptions && button != null && button.isMouseOver())
            gui.drawHoveringText(I18n.format(LANG + (willBeEnabled() ? "pending" : "disabled")), event.getMouseX(), event.getMouseY());
    }

    @SubscribeEvent
    public static void onActionPerformed(GuiScreenEvent.ActionPerformedEvent.Post event) {
        if (!(event.getButton() instanceof Button)) return;
        if (willBeEnabled()) setDisabled(true);
        else askToEnable(event.getGui());
    }

    private static void askToEnable(GuiScreen parent) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.displayGuiScreen(new GuiYesNo((confirmed, id) -> {
            if (confirmed) {
                setDisabled(false);
                askToQuit(parent);
            } else mc.displayGuiScreen(parent);
        }, I18n.format(LANG + "enable.title"), I18n.format(LANG + "enable.text"), 0));
    }

    private static void askToQuit(GuiScreen parent) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.displayGuiScreen(new GuiYesNo((confirmed, id) -> {
            if (confirmed) quitGame(mc);
            else mc.displayGuiScreen(parent);
        }, I18n.format(LANG + "quit.title"), I18n.format(LANG + "quit.text"), I18n.format("menu.quit"), I18n.format(LANG + "quit.later"), 0));
    }

    private static void quitGame(Minecraft mc) {
        if (mc.world != null) {
            mc.world.sendQuittingDisconnectingPacket();
            mc.loadWorld(null);
        }
        mc.shutdown();
    }

    private static boolean willBeEnabled() {
        return !ConfigHandler.distantHorizons.disableDistantHorizons;
    }

    private static void setDisabled(boolean disabled) {
        ConfigHandler.distantHorizons.disableDistantHorizons = disabled;
        BetterConfigManager.sync(Tags.MODID);
    }

    private static class Button extends GuiButton {
        private static final ResourceLocation TEXTURE = new ResourceLocation("distanthorizons", "textures/gui/button.png");

        private Button(int id, int x, int y) {
            super(id, x, y, 20, 20, "");
        }

        // Looks like a disabled button unless hovered, but can be clicked
        @Override
        protected int getHoverState(boolean mouseOver) {
            return mouseOver || willBeEnabled() ? super.getHoverState(mouseOver) : 0;
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
            super.drawButton(mc, mouseX, mouseY, partialTicks);
            if (!this.visible) return;
            mc.getTextureManager().bindTexture(TEXTURE);
            GlStateManager.color(1.0F, 1.0F, 1.0F, willBeEnabled() ? 1.0F : 0.5F);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            drawModalRectWithCustomSizedTexture(this.x, this.y, 0, this.hovered ? 20 : 0, this.width, this.height, 20, 40);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
