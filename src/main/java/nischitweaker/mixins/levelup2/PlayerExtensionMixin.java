package nischitweaker.mixins.levelup2;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import levelup2.player.PlayerExtension;
import net.minecraft.nbt.NBTTagCompound;
import nischitweaker.features.customlevelup2skills.CustomSkill;
import nischitweaker.features.customlevelup2skills.CustomSkills;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerExtension.class)
public abstract class PlayerExtensionMixin {
    @Shadow(remap = false) public abstract int getSkillLevel(String name);
    @Shadow(remap = false) public abstract void setSkillLevel(String name, int level);

    // fix saveNBTData writing every skill page besides crafting and combat into "Mining"
    @WrapOperation(
            method = "loadNBTData",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NBTTagCompound;getCompoundTag(Ljava/lang/String;)Lnet/minecraft/nbt/NBTTagCompound;", remap = true),
            remap = false
    )
    private NBTTagCompound nischitweaker_loadCustomPagesFromMining(NBTTagCompound tag, String key, Operation<NBTTagCompound> original, @Local byte skillType) {
        return original.call(tag, skillType > 2 ? "Mining" : key);
    }

    // the class of a custom page is having its class skill
    @ModifyReturnValue(method = "hasClass", at = @At("RETURN"), remap = false)
    private boolean nischitweaker_hasCustomClass(boolean hasClass) {
        return hasClass || this.nischitweaker$getCustomSpecialization() >= 0;
    }

    @ModifyReturnValue(method = "getSpecialization", at = @At("RETURN"), remap = false)
    private byte nischitweaker_getCustomSpecialization(byte spec) {
        return spec >= 0 ? spec : this.nischitweaker$getCustomSpecialization();
    }

    @Inject(method = "setSpecialization", at = @At("TAIL"), remap = false)
    private void nischitweaker_setCustomSpecialization(byte spec, CallbackInfo ci) {
        if (spec < 0) return;
        if (spec >= CustomSkills.BUILTIN_PAGES)
            for (String classSkill : CustomSkills.BUILTIN_CLASS_SKILLS)
                this.setSkillLevel(classSkill, 0);
        for (int page = CustomSkills.BUILTIN_PAGES; page < CustomSkills.getPageCount(); page++) {
            CustomSkill classSkill = CustomSkills.getClassSkill(page);
            if (classSkill != null) this.setSkillLevel(classSkill.getSkillName(), page == spec ? 1 : 0);
        }
    }

    @Unique
    private byte nischitweaker$getCustomSpecialization() {
        for (int page = CustomSkills.BUILTIN_PAGES; page < CustomSkills.getPageCount(); page++) {
            CustomSkill classSkill = CustomSkills.getClassSkill(page);
            if (classSkill != null && this.getSkillLevel(classSkill.getSkillName()) > 0) return (byte) page;
        }
        return -1;
    }
}
