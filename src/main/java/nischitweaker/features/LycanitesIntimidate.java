package nischitweaker.features;

import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.entity.goals.actions.RandomPositionGenerator;
import electroblob.wizardry.registry.WizardryPotions;
import electroblob.wizardry.spell.Intimidate;
import electroblob.wizardry.util.EntityUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class LycanitesIntimidate {
    private static final int UPDATE_INTERVAL = 50;

    public static boolean canBeFeared(EntityLivingBase entity) {
        return entity instanceof BaseCreatureEntity && !((BaseCreatureEntity) entity).isBoss();
    }

    // same interval and distance as Intimidate uses for other mobs
    public static void onUpdate(EntityLivingBase entity) {
        if (entity.world.isRemote || entity.ticksExisted % UPDATE_INTERVAL != 0 || !canBeFeared(entity)) return;
        PotionEffect fear = entity.getActivePotionEffect(WizardryPotions.fear);
        if (fear == null || !entity.getEntityData().hasUniqueId(Intimidate.NBT_KEY)) return;

        Entity caster = EntityUtils.getEntityByUUID(entity.world, entity.getEntityData().getUniqueId(Intimidate.NBT_KEY));
        double distance = 16 + 4 * fear.getAmplifier();
        if (!(caster instanceof EntityLivingBase) || entity.getDistance(caster) >= distance) return;

        flee((BaseCreatureEntity) entity, (EntityLivingBase) caster, distance, Math.min(UPDATE_INTERVAL, fear.getDuration()));
    }

    private static void flee(BaseCreatureEntity creature, EntityLivingBase caster, double distance, int ticks) {
        creature.setAttackTarget(null);
        if (!creature.useDirectNavigator()) {
            creature.setAvoidTarget(caster);
            creature.currentFleeTime = ticks;
            return;
        }
        // AvoidGoal moves creatures with a direct navigator towards their avoid target
        Vec3d pos = RandomPositionGenerator.findRandomTargetAwayFrom(creature, (int) distance, (int) (distance / 2), caster.getPositionVector());
        if (pos != null) creature.directNavigator.setTargetPosition(new BlockPos(pos), 1.25);
    }
}
