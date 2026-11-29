package nischitweaker.mixins.levelup2;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import levelup2.api.IPlayerSkill;
import levelup2.skills.SkillRegistry;
import net.minecraft.entity.player.EntityPlayer;
import nischitweaker.util.LevelUpHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// skill effects read the level through here, the stored level stays so re-enabling a skill gives it back
@Mixin(SkillRegistry.class)
public abstract class SkillRegistryMixin_DisabledSkills {
    @ModifyReturnValue(method = "getSkillLevel", at = @At("RETURN"), remap = false)
    private static int nischitweaker_disabledSkillsHaveNoLevel(int level, EntityPlayer player, String skillName) {
        if (level <= 0) return level;
        IPlayerSkill skill = SkillRegistry.getSkillFromName(skillName);
        return skill != null && !LevelUpHelper.isEnabled(skill) ? 0 : level;
    }
}
