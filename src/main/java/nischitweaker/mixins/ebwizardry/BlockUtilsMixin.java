package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import electroblob.wizardry.util.BlockUtils;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import nischitweaker.Tags;
import nischitweaker.config.ConfigHandler;
import nischitweaker.config.folders.EBWizardryConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockUtils.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true, condition = MixinConfig.Condition.NOT_EMPTY,
        name = EBWizardryConfig.WIZARDRY_UNBREAKABLE_BLOCKS
)
public abstract class BlockUtilsMixin {

    @ModifyReturnValue(method = "isBlockUnbreakable", at = @At("RETURN"), remap = false)
    private static boolean nischitweaker_addUnbreakableBlockList(boolean original, World world, BlockPos pos) {
        if (original) return true;
        return ConfigHandler.ebwizardry.isWizardryUnbreakable(world.getBlockState(pos).getBlock());
    }
}
