package nischitweaker.mixins.vanilla;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import nischitweaker.Tags;
import nischitweaker.config.ConfigHandler;
import nischitweaker.config.folders.VanillaConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// items from the edible items config can be eaten like food, without restoring hunger
@Mixin(Item.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VanillaConfig.DIR, defaultEnabled = false, condition = MixinConfig.Condition.NOT_EMPTY,
        name = VanillaConfig.EDIBLE_ITEMS
)
public abstract class ItemMixin_EdibleItems {

    @ModifyReturnValue(method = "getItemUseAction", at = @At("RETURN"))
    private EnumAction nischitweaker_vanillaItem_getItemUseAction_edible(EnumAction action) {
        return ConfigHandler.vanilla.isEdible((Item) (Object) this) ? EnumAction.EAT : action;
    }

    @ModifyReturnValue(method = "getMaxItemUseDuration", at = @At("RETURN"))
    private int nischitweaker_vanillaItem_getMaxItemUseDuration_edible(int duration) {
        return ConfigHandler.vanilla.isEdible((Item) (Object) this) ? 32 : duration;
    }

    @WrapMethod(method = "onItemRightClick")
    private ActionResult<ItemStack> nischitweaker_vanillaItem_onItemRightClick_edible(World world, EntityPlayer player, EnumHand hand, Operation<ActionResult<ItemStack>> original) {
        if (!ConfigHandler.vanilla.isEdible((Item) (Object) this)) return original.call(world, player, hand);
        player.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }

    @WrapMethod(method = "onItemUseFinish")
    private ItemStack nischitweaker_vanillaItem_onItemUseFinish_edible(ItemStack stack, World world, EntityLivingBase entity, Operation<ItemStack> original) {
        if (!ConfigHandler.vanilla.isEdible((Item) (Object) this)) return original.call(stack, world, entity);
        world.playSound(null, entity.posX, entity.posY, entity.posZ, SoundEvents.ENTITY_PLAYER_BURP, SoundCategory.PLAYERS, 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);
        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            player.addStat(StatList.getObjectUseStats((Item) (Object) this));
            if (!player.capabilities.isCreativeMode) stack.shrink(1);
        } else stack.shrink(1);
        return stack;
    }
}
