package nischitweaker.features.customlevelup2skills;

import crafttweaker.CraftTweakerAPI;
import levelup2.skills.SkillRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import nischitweaker.mixins.levelup2.I18nAccessor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomSkills {
    public static final int BUILTIN_PAGES = 3;
    private static final String[] BUILTIN_PAGE_IDS = {"mining", "crafting", "combat"};
    public static final String[] BUILTIN_CLASS_SKILLS = {"levelup:mining_bonus", "levelup:craft_bonus", "levelup:combat_bonus"};
    /** GuiImage builds the class card lang keys from this, skill.levelup:<type>_bonus.short and skill.levelup:<type>.desc */
    private static final String[] BUILTIN_CLASS_TYPES = {"mining", "craft", "combat"};

    private static final List<String> pages = new ArrayList<>();
    private static final List<ItemStack> pageIcons = new ArrayList<>();
    private static final List<ResourceLocation> pageBackgrounds = new ArrayList<>();
    private static final List<CustomSkill> pageClassSkills = new ArrayList<>();
    private static final List<CustomSkill> skills = new ArrayList<>();
    private static final Map<String, String> translations = new HashMap<>();
    private static boolean registered = false;

    public static int getPageCount() {
        return BUILTIN_PAGES + pages.size();
    }

    /** -1 if no page with that id exists */
    public static int getPageIndex(String id) {
        for (int i = 0; i < BUILTIN_PAGES; i++)
            if (BUILTIN_PAGE_IDS[i].equals(id)) return i;
        int index = pages.indexOf(id);
        return index < 0 ? -1 : BUILTIN_PAGES + index;
    }

    public static String getPageId(int index) {
        return index < BUILTIN_PAGES ? BUILTIN_PAGE_IDS[index] : pages.get(index - BUILTIN_PAGES);
    }

    public static ItemStack getPageIcon(int index) {
        switch (index) {
            case 0: return new ItemStack(Items.IRON_PICKAXE);
            case 1: return new ItemStack(Blocks.CRAFTING_TABLE);
            case 2: return new ItemStack(Items.IRON_SWORD);
            default: return pageIcons.get(index - BUILTIN_PAGES);
        }
    }

    /** null for the default generated background */
    public static ResourceLocation getPageBackground(int index) {
        return index < BUILTIN_PAGES ? null : pageBackgrounds.get(index - BUILTIN_PAGES);
    }

    public static void addPage(String id, String displayName, ItemStack icon, ResourceLocation background) {
        pages.add(id);
        pageIcons.add(icon);
        pageBackgrounds.add(background);
        pageClassSkills.add(null);
        translations.put("gui.levelup.skillmenu." + (BUILTIN_PAGES + pages.size() - 1), displayName);
        translations.put("skill.levelup:" + id + "_bonus.short", displayName);
    }

    /** null for built-in pages and custom pages without a class skill */
    public static CustomSkill getClassSkill(int page) {
        return page < BUILTIN_PAGES ? null : pageClassSkills.get(page - BUILTIN_PAGES);
    }

    public static void setClassSkill(int page, CustomSkill skill, String cardText) {
        pageClassSkills.set(page - BUILTIN_PAGES, skill);
        translations.put("skill.levelup:" + getClassType(page) + ".desc", cardText);
    }

    public static String getClassType(int page) {
        return page < BUILTIN_PAGES ? BUILTIN_CLASS_TYPES[page] : getPageId(page);
    }

    /** the pages that can be chosen as class, the class id is the page index */
    public static List<Integer> getClassPages() {
        List<Integer> classPages = new ArrayList<>();
        for (int page = 0; page < getPageCount(); page++)
            if (page < BUILTIN_PAGES || getClassSkill(page) != null) classPages.add(page);
        return classPages;
    }

    public static boolean hasSkill(String name) {
        for (CustomSkill skill : skills)
            if (skill.getSkillName().equals(name)) return true;
        return SkillRegistry.getSkillFromName(name) != null;
    }

    public static void addSkill(CustomSkill skill) {
        skills.add(skill);
    }

    public static void addTranslation(String key, String value) {
        translations.put(key, value);
    }

    public static Map<String, String> getTranslations() {
        return translations;
    }

    public static boolean isRegistered() {
        return registered;
    }

    public static void registerAll() {
        for (CustomSkill skill : skills)
            SkillRegistry.addSkill(skill);
        for (int page = BUILTIN_PAGES; page < getPageCount(); page++)
            if (getClassSkill(page) == null)
                CraftTweakerAPI.logError("Level Up! skill page " + getPageId(page) + " has no class skill, add one with LevelUpSkillBuilder.classSkill()");
        registered = true;
    }

    /** the language files are already loaded when CraftTweaker scripts run, later reloads get them via LocaleMixin_CustomSkills */
    @SideOnly(Side.CLIENT)
    public static void addTranslations() {
        ((ICustomSkillsLocale) I18nAccessor.getLocale()).nischitweaker$addCustomSkillTranslations();
    }
}
