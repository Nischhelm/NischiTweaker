package nischitweaker.mixins.bubblecolumns;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.xFra.WaterMechanics.RegistryHandler;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import nischitweaker.Tags;
import nischitweaker.config.folders.BubbleColumnsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The world tick handler iterates World#loadedEntityList and looks up the block at every projectile.
 * For a projectile in an unloaded chunk this loads the chunk, which adds its entities to the list mid-iteration.
 */
@Mixin(RegistryHandler.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = BubbleColumnsConfig.DIR, defaultEnabled = true,
        name = BubbleColumnsConfig.FIX_PROJECTILE_CRASH
)
public abstract class RegistryHandlerMixin {

    @WrapOperation(
            method = "onWorldTick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/IBlockState;", remap = true),
            remap = false
    )
    private static IBlockState nischitweaker_bubbleColumnsRegistryHandler_onWorldTick_skipUnloaded(World world, BlockPos pos, Operation<IBlockState> original) {
        if (!world.isBlockLoaded(pos)) return Blocks.AIR.getDefaultState();
        return original.call(world, pos);
    }
}
