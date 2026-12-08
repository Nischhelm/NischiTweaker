package nischitweaker.mixins.vanilla;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLiving;
import nischitweaker.Tags;
import nischitweaker.config.folders.VanillaConfig;
import nischitweaker.util.SpawnTweaker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityLiving.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VanillaConfig.DIR, defaultEnabled = false,
        name = VanillaConfig.CYLINDRICAL_DESPAWN
)
public abstract class EntityLivingMixin_CylindricalDespawn {
    /**
     * Ignore the vertical distance to the closest player when checking for despawning
     */
    @ModifyExpressionValue(
            method = "despawnEntity",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;posY:D", ordinal = 0)
    )
    private double nischitweaker_ignorePlayerY(double original) {
        EntityLiving entity = (EntityLiving) (Object) this;
        return SpawnTweaker.hasCylindricalDespawn(entity) ? entity.posY : original;
    }
}
