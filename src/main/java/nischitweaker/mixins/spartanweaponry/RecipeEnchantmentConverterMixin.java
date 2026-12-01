package nischitweaker.mixins.spartanweaponry;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.oblivioussp.spartanweaponry.item.crafting.RecipeEnchantmentConverter;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RecipeEnchantmentConverter.class)
public abstract class RecipeEnchantmentConverterMixin {
    @WrapMethod(method = "matches")
    private boolean nischitweaker_spartanweaponryRecipeEnchantmentConverter_matches_disable(InventoryCrafting inv, World world, Operation<Boolean> original) {
        return false;
    }
}
