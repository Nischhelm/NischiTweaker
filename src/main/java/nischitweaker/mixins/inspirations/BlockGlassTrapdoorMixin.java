package nischitweaker.mixins.inspirations;

import knightminer.inspirations.building.block.BlockGlassTrapdoor;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

import javax.annotation.Nonnull;

@Mixin(BlockGlassTrapdoor.class)
public abstract class BlockGlassTrapdoorMixin extends BlockTrapDoor {

    protected BlockGlassTrapdoorMixin(Material material) {
        super(material);
    }

    @Override
    @Nonnull
    protected ItemStack getSilkTouchDrop(@Nonnull IBlockState state) {
        return new ItemStack(this, 1, this.damageDropped(state));
    }
}
