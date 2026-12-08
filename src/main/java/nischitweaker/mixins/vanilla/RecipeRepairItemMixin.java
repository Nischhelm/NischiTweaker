package nischitweaker.mixins.vanilla;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.RecipeRepairItem;
import net.minecraft.util.NonNullList;
import nischitweaker.Tags;
import nischitweaker.config.folders.VanillaConfig;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RecipeRepairItem.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VanillaConfig.DIR, defaultEnabled = true,
        name = VanillaConfig.FIX_REPAIR_CONTAINER_ITEMS
)
public abstract class RecipeRepairItemMixin {

    // Vanilla returns each input's container item, so repairable items with a container item (like NTP saws) stay in the grid -> dupe
    @WrapMethod(method = "getRemainingItems")
    private NonNullList<ItemStack> nischitweaker_noContainerItemsOnRepair(InventoryCrafting inv, Operation<NonNullList<ItemStack>> cir) {
        return NonNullList.withSize(inv.getSizeInventory(), ItemStack.EMPTY);
    }
}
