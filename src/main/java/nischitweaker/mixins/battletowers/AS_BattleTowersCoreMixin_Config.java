package nischitweaker.mixins.battletowers;

import atomicstryker.battletowers.common.AS_BattleTowersCore;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import nischitweaker.Tags;
import nischitweaker.config.folders.BattleTowersConfig;
import nischitweaker.features.BattleTowersConfigFix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

@Mixin(AS_BattleTowersCore.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = BattleTowersConfig.DIR, defaultEnabled = true,
        name = BattleTowersConfig.CONFIG_FIX
)
public abstract class AS_BattleTowersCoreMixin_Config {

    @Shadow(remap = false) public Configuration configuration;

    @WrapOperation(
            method = "preInit",
            at = @At(value = "NEW", target = "(Ljava/io/File;Z)Lnet/minecraftforge/common/config/Configuration;"),
            remap = false
    )
    private Configuration nischitweaker_migrateConfig(File file, boolean caseSensitiveCustomCategories, Operation<Configuration> original) {
        return BattleTowersConfigFix.loadConfig(file);
    }

    // Configuration doesn't read comments, so re-reading the file drops them (and unsaved migrations)
    @WrapOperation(
            method = {"loadForgeConfig", "modsLoaded"},
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/config/Configuration;load()V"),
            remap = false
    )
    private void nischitweaker_skipReload(Configuration config, Operation<Void> original) {
        // noop
    }

    @WrapOperation(
            method = "modsLoaded",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/config/Configuration;get(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lnet/minecraftforge/common/config/Property;"),
            remap = false
    )
    private Property nischitweaker_readFloorItemList(Configuration config, String category, String floor, String defaultItems, Operation<Property> original) {
        if (!BattleTowersConfigFix.isFloor(floor)) return original.call(config, category, floor, defaultItems);
        return BattleTowersConfigFix.getFloorItems(config, floor, defaultItems);
    }

    @WrapOperation(
            method = "modsLoaded",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/config/Configuration;addCustomCategoryComment(Ljava/lang/String;Ljava/lang/String;)V"),
            remap = false
    )
    private void nischitweaker_fixChestItemsComment(Configuration config, String category, String comment, Operation<Void> original) {
        original.call(config, category, BattleTowersConfigFix.CHEST_ITEMS_COMMENT);
    }

    @Inject(
            method = "loadForgeConfig",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/config/Configuration;save()V"),
            remap = false
    )
    private void nischitweaker_readBiomeBlacklist(CallbackInfo ci) {
        BattleTowersConfigFix.readConfig(this.configuration);
    }
}
