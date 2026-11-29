package nischitweaker.features.customlevelup2skills.crafttweaker;

import crafttweaker.CraftTweakerAPI;
import crafttweaker.annotations.ModOnly;
import crafttweaker.annotations.ZenDoc;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import crafttweaker.api.player.IPlayer;
import levelup2.api.IPlayerSkill;
import levelup2.skills.SkillRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import nischitweaker.Tags;
import nischitweaker.config.ConfigHandler;
import nischitweaker.features.customlevelup2skills.CustomSkills;
import stanhebben.zenscript.annotations.Optional;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ModOnly("levelup2")
@ZenClass("mods." + Tags.MODID + ".LevelUpSkills")
@ZenDoc("Adds Level Up! Reloaded skills and skill pages and reads or changes players' skill levels. Skills and pages have to be added in a normal or preinit script")
public class CT_LevelUpSkills {

    @ZenMethod
    @ZenDoc("Adds a skill page with the given id, displayed title and tab icon. The optional background is a texture path (e.g. minecraft:textures/blocks/obsidian.png) that gets tiled behind the skill tree, without it the page uses the default background. Skills are put on it with LevelUpSkillBuilder.page(id). The built-in pages are mining, crafting and combat. The title can be overridden in lang files with gui.levelup.skillmenu.<index>, where the first added page has index 3")
    public static void addPage(String id, String displayName, IItemStack icon, @Optional String background) {
        if (!checkCanRegister("page " + id)) return;
        if (CustomSkills.getPageIndex(id) >= 0) {
            CraftTweakerAPI.logError("Level Up! skill page " + id + " already exists");
            return;
        }
        CustomSkills.addPage(id, displayName, CraftTweakerMC.getItemStack(icon), background == null || background.isEmpty() ? null : new ResourceLocation(background));
    }

    @ZenMethod
    @ZenDoc("Starts building a skill with the given name, which needs a namespace (e.g. modpack:my_skill). Call register() on the builder to add it")
    public static CT_LevelUpSkillBuilder create(String name) {
        return new CT_LevelUpSkillBuilder(name);
    }

    @ZenMethod
    @ZenDoc("Returns the player's level in the given skill, works for built-in and custom skills")
    public static int getLevel(IPlayer player, String skill) {
        if (SkillRegistry.getSkillFromName(skill) == null) {
            CraftTweakerAPI.logError("Unknown Level Up! skill " + skill);
            return 0;
        }
        return SkillRegistry.getSkillLevel(CraftTweakerMC.getPlayer(player), skill);
    }

    @ZenMethod
    @ZenDoc("Sets the player's level in the given skill, clamped between 0 and the skill's max level, and syncs it to the client. Does nothing on the client side")
    public static void setLevel(IPlayer player, String skill, int level) {
        IPlayerSkill playerSkill = SkillRegistry.getSkillFromName(skill);
        if (playerSkill == null) {
            CraftTweakerAPI.logError("Unknown Level Up! skill " + skill);
            return;
        }
        EntityPlayer mcPlayer = CraftTweakerMC.getPlayer(player);
        if (mcPlayer.world.isRemote) return;
        SkillRegistry.getPlayer(mcPlayer).setSkillLevel(skill, Math.max(0, Math.min(level, playerSkill.getMaxLevel())));
        SkillRegistry.loadPlayer(mcPlayer);
    }

    @ZenMethod
    @ZenDoc("Adds the given amount (can be negative) to the player's level in the given skill, clamped between 0 and the skill's max level, and syncs it to the client. Does nothing on the client side")
    public static void addLevel(IPlayer player, String skill, int amount) {
        if (SkillRegistry.getSkillFromName(skill) == null) {
            CraftTweakerAPI.logError("Unknown Level Up! skill " + skill);
            return;
        }
        setLevel(player, skill, SkillRegistry.getSkillLevel(CraftTweakerMC.getPlayer(player), skill) + amount);
    }

    @ZenMethod
    @ZenDoc("Returns the id of the page whose class the player has chosen (mining, crafting, combat or an added page), null if they have no class yet")
    public static String getClassPage(IPlayer player) {
        byte spec = SkillRegistry.getPlayer(CraftTweakerMC.getPlayer(player)).getSpecialization();
        return spec < 0 ? null : CustomSkills.getPageId(spec);
    }

    @ZenMethod
    @ZenDoc("Returns the max level of the given skill, 0 if the skill doesn't exist")
    public static int getMaxLevel(String skill) {
        IPlayerSkill playerSkill = SkillRegistry.getSkillFromName(skill);
        return playerSkill == null ? 0 : playerSkill.getMaxLevel();
    }

    static boolean checkCanRegister(String what) {
        if (!ConfigHandler.levelup2.customSkills) {
            CraftTweakerAPI.logError("Can't add Level Up! " + what + ", Custom Skills (MixinToggle) is disabled in the NischiTweaker config");
            return false;
        }
        if (CustomSkills.isRegistered()) {
            CraftTweakerAPI.logError("Can't add Level Up! " + what + ", skills are already registered. Add it in a normal or preinit script");
            return false;
        }
        return true;
    }
}
