package nischitweaker.mixins.bubblecolumns;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.xFra.WaterMechanics.Blocks.BlockDownwardsBubbleColumn;
import com.xFra.WaterMechanics.Blocks.BlockUpwardsBubbleColumn;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import nischitweaker.Tags;
import nischitweaker.config.ConfigHandler;
import nischitweaker.config.folders.BubbleColumnsConfig;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({BlockUpwardsBubbleColumn.class, BlockDownwardsBubbleColumn.class})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = BubbleColumnsConfig.DIR, defaultEnabled = true, condition = MixinConfig.Condition.NOT_EMPTY,
        name = BubbleColumnsConfig.UNAFFECTED_MOBS
)
public abstract class BubbleColumnMixin_UnaffectedMobs {

    @WrapMethod(method = "onEntityCollision")
    private void nischitweaker_bubbleColumn_onEntityCollision_unaffectedMobs(World world, BlockPos pos, IBlockState state, Entity entity, Operation<Void> original) {
        if (ConfigHandler.bubbleColumns.isUnaffected(EntityList.getKey(entity))) return;
        original.call(world, pos, state, entity);
    }
}
