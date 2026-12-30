package nischitweaker;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import nischitweaker.config.ConfigHandler;
import nischitweaker.config.folders.SRParasitesConfig;
import nischitweaker.features.BaubleDamageModifiers;
import nischitweaker.features.DistantHorizonsButton;
import nischitweaker.features.GreaterXPTome;
import nischitweaker.features.NetherPortalLinks;
import nischitweaker.features.QuestBookAutoUpdate;
import nischitweaker.features.WizardryLootRemoval;
import nischitweaker.features.antilure.AntiLure;
import nischitweaker.features.antilure.AntiLureClient;
import nischitweaker.features.antilure.ParasiteMelting;
import nischitweaker.features.bookwyrmbucket.BucketedBookWyrm;
import nischitweaker.features.infestedbed.InfestedBed;
import nischitweaker.features.customlevelup2skills.CustomSkills;
import nischitweaker.features.playermana.WandManaCostPreview;
import nischitweaker.network.PacketHandler;

@Mod(
        modid = Tags.MODID,
        version = Tags.VERSION,
        name = Tags.NAME,
        dependencies =
                "required-after:fermiumbooter@[1.7.0,);" +
                "required:betterconfig@[1.3.0,)",
        acceptableRemoteVersions = "*"
)
public class NischiTweaker {
    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        PacketHandler.init();
        if(GreaterXPTome.isEnabled())
            MinecraftForge.EVENT_BUS.register(GreaterXPTome.class);
        if(BucketedBookWyrm.isEnabled()) {
            MinecraftForge.EVENT_BUS.register(BucketedBookWyrm.class);
        }
        if(InfestedBed.isEnabled()) {
            MinecraftForge.EVENT_BUS.register(InfestedBed.class);
        }
        if(SRParasitesConfig.AntiLureConfig.isEnabled()) {
            MinecraftForge.EVENT_BUS.register(AntiLure.class);
            MinecraftForge.EVENT_BUS.register(ParasiteMelting.class);
            if(event.getSide().isClient()) MinecraftForge.EVENT_BUS.register(AntiLureClient.class);
        }
        if(BaubleDamageModifiers.isEnabled())
            MinecraftForge.EVENT_BUS.register(BaubleDamageModifiers.class);
        if(NetherPortalLinks.isEnabled())
            MinecraftForge.EVENT_BUS.register(NetherPortalLinks.class);
        if(WizardryLootRemoval.isEnabled())
            MinecraftForge.EVENT_BUS.register(WizardryLootRemoval.class);
        if(event.getSide().isClient() && ConfigHandler.ebwizardry.wandsUsePlayerMana && Loader.isModLoaded("ebwizardry") && Loader.isModLoaded("xat"))
            MinecraftForge.EVENT_BUS.register(WandManaCostPreview.class);
        if(event.getSide().isClient() && DistantHorizonsButton.isEnabled())
            MinecraftForge.EVENT_BUS.register(DistantHorizonsButton.class);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        ConfigHandler.updateFolders();
        if(event.getSide().isClient() && ConfigHandler.levelup2.customSkills && Loader.isModLoaded("levelup2"))
            CustomSkills.addTranslations();
    }

    @Mod.EventHandler
    public void serverStarted(FMLServerStartedEvent event) {
        if(ConfigHandler.betterquesting.autoUpdate && ConfigHandler.betterquesting.progressByName && Loader.isModLoaded("betterquesting"))
            QuestBookAutoUpdate.update();
    }
}