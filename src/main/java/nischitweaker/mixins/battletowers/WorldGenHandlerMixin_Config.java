package nischitweaker.mixins.battletowers;

import atomicstryker.battletowers.common.WorldGenHandler;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.config.Configuration;
import nischitweaker.Tags;
import nischitweaker.config.folders.BattleTowersConfig;
import nischitweaker.features.BattleTowersConfigFix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WorldGenHandler.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = BattleTowersConfig.DIR, defaultEnabled = true,
        name = BattleTowersConfig.CONFIG_FIX
)
public abstract class WorldGenHandlerMixin_Config {

    @WrapMethod(method = "getIsBiomeAllowed", remap = false)
    private boolean nischitweaker_useBiomeBlacklist(Biome biome, Operation<Boolean> original) {
        return BattleTowersConfigFix.isBiomeAllowed(biome);
    }

    // Configuration doesn't read comments, so re-reading the file drops them
    @WrapOperation(
            method = "getIsChunkProviderAllowed",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/config/Configuration;load()V"),
            remap = false
    )
    private void nischitweaker_skipReload(Configuration config, Operation<Void> original) {
        // noop
    }
}
