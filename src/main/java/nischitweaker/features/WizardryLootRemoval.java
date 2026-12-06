package nischitweaker.features;

import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.LootTable;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.IForgeRegistryModifiable;
import nischitweaker.config.ConfigHandler;
import nischitweaker.config.folders.EBWizardryConfig;

import java.util.List;

public class WizardryLootRemoval {

    public static boolean isEnabled() {
        return Loader.isModLoaded("ebwizardry");
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        ResourceLocation table = event.getName();
        if(!table.getNamespace().equals("ebwizardry") || !table.getPath().startsWith("chests/")) return;

        List<LootPool> pools = ObfuscationReflectionHelper.getPrivateValue(LootTable.class, event.getTable(), "field_186466_c");
        EBWizardryConfig.CHEST_LOOT_CATEGORIES.forEach((category, entries) -> {
            if(!isRemoved(table.getPath(), category)) return;
            for(String entry : entries) for(LootPool pool : pools) pool.removeEntry(entry);
        });
    }

    private static boolean isRemoved(String table, String category) {
        EBWizardryConfig config = ConfigHandler.ebwizardry;
        if(!config.chestLoot.contains(category)) return true;
        switch(category) {
            case "wizard armor": return config.disableArmor;
            case "armor upgrades": return config.disableArmorUpgrades;
            // jungle temple dispensers keep their scrolls, they cast them as traps
            case "spell scrolls": return config.disableScrolls && !table.equals("chests/jungle_dispenser_additions");
            default: return false;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRecipeRegister(RegistryEvent.Register<IRecipe> event) {
        IForgeRegistryModifiable<IRecipe> registry = (IForgeRegistryModifiable<IRecipe>) event.getRegistry();
        if(ConfigHandler.ebwizardry.disableScrolls)
            registry.remove(new ResourceLocation("ebwizardry", "blank_scroll"));
        if(ConfigHandler.ebwizardry.disableArmor)
            for(String recipe : new String[]{"wizard_hat", "wizard_robe", "wizard_leggings", "wizard_boots", "magic_silk"})
                registry.remove(new ResourceLocation("ebwizardry", recipe));
    }
}
