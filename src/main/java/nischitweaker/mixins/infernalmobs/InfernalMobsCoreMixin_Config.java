package nischitweaker.mixins.infernalmobs;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import nischitweaker.Tags;
import nischitweaker.config.folders.InfernalMobsConfig;
import nischitweaker.features.InfernalMobsConfigFix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

@Mixin(InfernalMobsCore.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = InfernalMobsConfig.DIR, defaultEnabled = true,
        name = InfernalMobsConfig.CONFIG_FIX
)
public abstract class InfernalMobsCoreMixin_Config {

    @Shadow(remap = false) public Configuration config;

    @WrapOperation(
            method = "preInit",
            at = @At(value = "NEW", target = "(Ljava/io/File;)Lnet/minecraftforge/common/config/Configuration;"),
            remap = false
    )
    private Configuration nischitweaker_migrateConfig(File file, Operation<Configuration> original) {
        return InfernalMobsConfigFix.loadConfig(file);
    }

    // Configuration doesn't read comments, so re-reading the file drops them (and unsaved migrations)
    @WrapOperation(
            method = {"loadMods", "loadConfig", "getMobClassMaxHealth"},
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/config/Configuration;load()V"),
            remap = false
    )
    private void nischitweaker_skipReload(Configuration config, Operation<Void> original) {
        // noop
    }

    @WrapOperation(
            method = "loadConfig",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/config/Configuration;get(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lnet/minecraftforge/common/config/Property;"),
            remap = false
    )
    private Property nischitweaker_readDropList(Configuration config, String category, String name, String defaultValue, String comment, Operation<Property> original) {
        if (!InfernalMobsConfigFix.isDropList(name)) return original.call(config, category, name, defaultValue, comment);
        return InfernalMobsConfigFix.getDropList(config, name, defaultValue);
    }

    @Inject(
            method = "loadConfig",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/config/Configuration;save()V"),
            remap = false
    )
    private void nischitweaker_readEntityLists(CallbackInfo ci) {
        InfernalMobsConfigFix.readEntityLists(this.config);
    }

    @WrapMethod(method = "getMobClassMaxHealth", remap = false)
    private float nischitweaker_skipUnusedBaseHealth(EntityLivingBase entity, Operation<Float> original) {
        if (InfernalMobsConfigFix.isBaseHealthUnused()) return entity.getMaxHealth();
        return original.call(entity);
    }

    @WrapMethod(method = "checkEntityClassAllowed", remap = false)
    private boolean nischitweaker_useEntityBlacklist(EntityLivingBase entity, Operation<Boolean> original) {
        return !InfernalMobsConfigFix.isBlacklisted(entity);
    }

    @WrapMethod(method = "checkEntityClassForced", remap = false)
    private boolean nischitweaker_useAlwaysInfernalList(EntityLivingBase entity, Operation<Boolean> original) {
        return InfernalMobsConfigFix.isAlwaysInfernal(entity);
    }
}
