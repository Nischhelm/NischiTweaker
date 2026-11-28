package nischitweaker.features.customlevelup2skills.crafttweaker;

import crafttweaker.CraftTweakerAPI;
import crafttweaker.annotations.ModOnly;
import crafttweaker.annotations.ZenDoc;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import net.minecraft.item.ItemStack;
import nischitweaker.Tags;
import nischitweaker.features.customlevelup2skills.CustomSkill;
import nischitweaker.features.customlevelup2skills.CustomSkills;
import stanhebben.zenscript.annotations.Optional;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ModOnly("levelup2")
@ZenClass("mods." + Tags.MODID + ".LevelUpSkillBuilder")
@ZenDoc("Builder for a custom Level Up! skill, created with LevelUpSkills.create(name). All setters return the builder, register() adds the skill")
public class CT_LevelUpSkillBuilder {
    private final String name;
    private String page = "mining";
    private ItemStack icon = ItemStack.EMPTY;
    private int[] costs = new int[0];
    private String[] prerequisites = new String[0];
    private int column = 0;
    private int row = 0;
    private boolean active = true;
    private String displayName = null;
    private String[] description = null;
    private String classCardText = null;

    CT_LevelUpSkillBuilder(String name) {
        this.name = name;
    }

    @ZenMethod
    @ZenDoc("Sets the page the skill is shown on: mining, crafting, combat or the id of a page added with LevelUpSkills.addPage. Defaults to mining")
    public CT_LevelUpSkillBuilder page(String page) {
        this.page = page;
        return this;
    }

    @ZenMethod
    @ZenDoc("Sets the item shown as the skill's icon in the skill tree")
    public CT_LevelUpSkillBuilder icon(IItemStack icon) {
        this.icon = CraftTweakerMC.getItemStack(icon);
        return this;
    }

    @ZenMethod
    @ZenDoc("Sets the experience level cost of each skill level. The amount of entries is the skill's max level, a cost of -1 locks that level")
    public CT_LevelUpSkillBuilder costs(int[] costs) {
        this.costs = costs;
        return this;
    }

    @ZenMethod
    @ZenDoc("Sets the names of the skills that need at least level 1 before this skill can be learned")
    public CT_LevelUpSkillBuilder prerequisites(String[] prerequisites) {
        this.prerequisites = prerequisites;
        return this;
    }

    @ZenMethod
    @ZenDoc("Sets the position in the skill tree, each column and row is 32 pixels apart. Defaults to 0, 0")
    public CT_LevelUpSkillBuilder position(int column, int row) {
        this.column = column;
        this.row = row;
        return this;
    }

    @ZenMethod
    @ZenDoc("Inactive skills show the skill.inactive text instead of their description. Defaults to true")
    public CT_LevelUpSkillBuilder active(boolean active) {
        this.active = active;
        return this;
    }

    @ZenMethod
    @ZenDoc("Sets the displayed skill name, used if the lang key skill.<name>.name is missing")
    public CT_LevelUpSkillBuilder name(String displayName) {
        this.displayName = displayName;
        return this;
    }

    @ZenMethod
    @ZenDoc("Sets up to 3 description lines, used if the lang keys <name>.desc, <name>.desc.1 and <name>.desc.2 are missing. Without a description the skill menu shows an empty line")
    public CT_LevelUpSkillBuilder description(String[] description) {
        this.description = description;
        return this;
    }

    @ZenMethod
    @ZenDoc("Makes this the class skill of its page, every added page needs exactly one. Choosing the page's class in the class menu gives this skill, there is no other way to learn it. Its costs are ignored, the max level is 1. The class card shows the page title, this skill's icon (the page icon if none is set) and the optional card text below. The card texts can be overridden in lang files with skill.levelup:<page id>_bonus.short and skill.levelup:<page id>.desc")
    public CT_LevelUpSkillBuilder classSkill(@Optional String cardText) {
        this.classCardText = cardText == null ? "" : cardText;
        return this;
    }

    @ZenMethod
    @ZenDoc("Adds the skill. Has to be called in a normal or preinit script")
    public void register() {
        if (!CT_LevelUpSkills.checkCanRegister("skill " + name)) return;
        if (!name.contains(":")) {
            CraftTweakerAPI.logError("Level Up! skill name " + name + " needs a namespace, e.g. modpack:" + name);
            return;
        }
        if (CustomSkills.hasSkill(name)) {
            CraftTweakerAPI.logError("Level Up! skill " + name + " already exists");
            return;
        }
        int pageIndex = CustomSkills.getPageIndex(page);
        if (pageIndex < 0) {
            CraftTweakerAPI.logError("Unknown Level Up! skill page " + page + " for skill " + name);
            return;
        }
        boolean isClass = classCardText != null;
        if (isClass && pageIndex < CustomSkills.BUILTIN_PAGES) {
            CraftTweakerAPI.logError("Level Up! skill " + name + " can't be the class skill of built-in page " + page + ", it already has one");
            return;
        }
        if (isClass && CustomSkills.getClassSkill(pageIndex) != null) {
            CraftTweakerAPI.logError("Level Up! skill " + name + " can't be the class skill of page " + page + ", it already has " + CustomSkills.getClassSkill(pageIndex).getSkillName());
            return;
        }
        if (description != null && description.length > 3)
            CraftTweakerAPI.logWarning("Level Up! skill " + name + " has more than 3 description lines, only the first 3 are shown");

        CustomSkill skill = new CustomSkill(name, (byte) pageIndex, isClass && icon.isEmpty() ? CustomSkills.getPageIcon(pageIndex) : icon);
        skill.setLevelCosts(isClass ? new int[]{-1} : costs);
        skill.setPrerequisites(prerequisites);
        skill.setSkillColumn(column);
        skill.setSkillRow(row);
        skill.setActive(active);
        CustomSkills.addSkill(skill);
        if (isClass) CustomSkills.setClassSkill(pageIndex, skill, classCardText);

        if (displayName != null) CustomSkills.addTranslation("skill." + name + ".name", displayName);
        if (description != null && description.length > 0) {
            for (int i = 0; i < description.length && i < 3; i++)
                CustomSkills.addTranslation(name + ".desc" + (i == 0 ? "" : "." + i), description[i]);
        } else {
            // the skill menu always shows the first description line
            CustomSkills.addTranslation(name + ".desc", "");
        }
    }
}
