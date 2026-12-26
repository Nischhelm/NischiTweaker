package nischitweaker.mixins.oceanicexpanse;

import com.llamalad7.mixinextras.sugar.Local;
import com.sirsquidly.oe.entity.EntityCrab;
import com.sirsquidly.oe.entity.EntityTurtle;
import com.sirsquidly.oe.init.OEEntities;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(OEEntities.class)
public abstract class OEEntitiesMixin {
    /**
     * The spawner counts mobs by class, so these EntityAnimals only have a working mob cap as CREATURE
     */
    @ModifyVariable(
            method = "buildSpawnsFromConfig",
            at = @At("HEAD"),
            argsOnly = true,
            remap = false
    )
    private static EnumCreatureType nischitweaker_spawnBeachMobsAsCreature(EnumCreatureType type, @Local(argsOnly = true) Class<? extends EntityLiving> entityClass) {
        return entityClass == EntityTurtle.class || entityClass == EntityCrab.class ? EnumCreatureType.CREATURE : type;
    }
}
