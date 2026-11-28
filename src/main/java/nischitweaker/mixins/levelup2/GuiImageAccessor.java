package nischitweaker.mixins.levelup2;

import levelup2.gui.GuiImage;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiImage.class)
public interface GuiImageAccessor {
    @Accessor(value = "repStack", remap = false)
    void setRepStack(ItemStack stack);
}
