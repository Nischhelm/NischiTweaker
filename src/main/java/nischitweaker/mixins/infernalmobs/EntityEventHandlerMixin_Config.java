package nischitweaker.mixins.infernalmobs;

import atomicstryker.infernalmobs.common.EntityEventHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Configuration;
import nischitweaker.Tags;
import nischitweaker.config.folders.InfernalMobsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityEventHandler.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = InfernalMobsConfig.DIR, defaultEnabled = true,
        name = InfernalMobsConfig.CONFIG_FIX
)
public abstract class EntityEventHandlerMixin_Config {

    // Configuration doesn't read comments, so re-reading the file drops them
    @WrapOperation(
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/config/Configuration;load()V"),
            remap = false
    )
    private void nischitweaker_skipReload(Configuration config, Operation<Void> original) {
        // noop
    }
}
