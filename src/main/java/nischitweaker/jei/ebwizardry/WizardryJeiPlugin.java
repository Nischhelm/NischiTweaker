package nischitweaker.jei.ebwizardry;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class WizardryJeiPlugin implements IModPlugin {

    // magic silk is only used to craft wizard armor
    @Override
    public void register(IModRegistry registry) {
        Item silk = ForgeRegistries.ITEMS.getValue(new ResourceLocation("ebwizardry", "magic_silk"));
        if(silk != null) registry.getJeiHelpers().getIngredientBlacklist().addIngredientToBlacklist(new ItemStack(silk));
    }
}
