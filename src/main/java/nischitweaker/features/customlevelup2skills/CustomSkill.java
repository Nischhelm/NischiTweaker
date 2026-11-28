package nischitweaker.features.customlevelup2skills;

import levelup2.skills.BaseSkill;
import net.minecraft.item.ItemStack;

public class CustomSkill extends BaseSkill {
    private final String name;
    private final byte page;
    private final ItemStack icon;

    public CustomSkill(String name, byte page, ItemStack icon) {
        this.name = name;
        this.page = page;
        this.icon = icon;
    }

    @Override
    public String getSkillName() {
        return name;
    }

    @Override
    public byte getSkillType() {
        return page;
    }

    @Override
    public ItemStack getRepresentativeStack() {
        return icon;
    }

    @Override
    public boolean hasSubscription() {
        return false;
    }

    @Override
    public boolean hasExternalJson() {
        return false;
    }
}
