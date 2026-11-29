package nischitweaker.util;

import levelup2.api.IPlayerSkill;
import levelup2.skills.SkillRegistry;
import levelup2.util.SkillProperties;

public class LevelUpHelper {
    // json skill properties only get copied into the skill objects on the client (SkillProperties.fromNBT), a dedicated server only has them in the registry
    public static SkillProperties getProperties(IPlayerSkill skill) {
        return skill.hasExternalJson() ? SkillRegistry.getProperty(skill) : null;
    }

    public static boolean isEnabled(IPlayerSkill skill) {
        SkillProperties skillProperties = getProperties(skill);
        return skillProperties != null ? skillProperties.isEnabled() : skill.isEnabled();
    }
}
