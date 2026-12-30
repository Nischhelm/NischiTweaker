package nischitweaker.mixins.ebwizardry;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import electroblob.wizardry.spell.Grapple;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.MultiPartEntityPart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import nischitweaker.Tags;
import nischitweaker.config.ConfigHandler;
import nischitweaker.config.folders.EBWizardryConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Grapple.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EBWizardryConfig.DIR, defaultEnabled = true, condition = MixinConfig.Condition.NOT_EMPTY,
        name = EBWizardryConfig.GRAPPLE_BLACKLIST
)
public abstract class GrappleMixin_Blacklist {
    @ModifyReturnValue(method = "findTarget", at = @At("RETURN"), remap = false)
    private RayTraceResult nischitweaker_ebwizardryGrapple_findTarget_missBlacklisted(RayTraceResult hit) {
        Entity entity = hit.entityHit;
        if (entity instanceof MultiPartEntityPart && ((MultiPartEntityPart) entity).parent instanceof Entity)
            entity = (Entity) ((MultiPartEntityPart) entity).parent;

        if (entity == null || !nischitweaker$isBlacklisted(entity)) return hit;
        return new RayTraceResult(RayTraceResult.Type.MISS, hit.hitVec, EnumFacing.DOWN, new BlockPos(hit.hitVec));
    }

    @Unique
    private static boolean nischitweaker$isBlacklisted(Entity entity) {
        if (entity instanceof EntityPlayer) return ConfigHandler.ebwizardry.arePlayersUngrappleable();
        return ConfigHandler.ebwizardry.isUngrappleable(EntityList.getKey(entity));
    }
}
