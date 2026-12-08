package nischitweaker.util;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.eventhandler.Event;
import nischitweaker.config.ConfigHandler;

import java.util.HashMap;
import java.util.Map;

public class SpawnTweaker {
    public static boolean hasCylindricalDespawn(EntityLiving entity) {
        for (EnumCreatureType type : EnumCreatureType.values())
            if (ConfigHandler.vanilla.hasCylindricalDespawn(type.name()) && entity.isCreatureType(type, false))
                return true;
        return false;
    }

    /**
     * Per world state for reusing the chunks eligible for spawning while a single player stays in the same chunk
     */
    public static class SpawnChunkCache {
        private static final int UPDATE_INTERVAL = 20;

        private int chunkCount;
        private int lastPlayerId = -1;
        private int lastChunkX;
        private int lastChunkZ;
        private long nextUpdateTime;

        public boolean canReuseChunks(WorldServer world, boolean hasChunks) {
            if (world.playerEntities.size() != 1) {
                this.lastPlayerId = -1;
                return false;
            }
            EntityPlayer player = world.playerEntities.get(0);
            int chunkX = MathHelper.floor(player.posX / 16.0D);
            int chunkZ = MathHelper.floor(player.posZ / 16.0D);
            long time = world.getTotalWorldTime();

            boolean reuse = hasChunks && !player.isSpectator()
                    && player.getEntityId() == this.lastPlayerId
                    && chunkX == this.lastChunkX && chunkZ == this.lastChunkZ
                    && time < this.nextUpdateTime;
            if (!reuse) {
                this.lastPlayerId = player.getEntityId();
                this.lastChunkX = chunkX;
                this.lastChunkZ = chunkZ;
                this.nextUpdateTime = time + UPDATE_INTERVAL;
            }
            return reuse;
        }

        /**
         * @return the stored chunk count when reusing chunks, otherwise stores and returns the given one
         */
        public int getChunkCount(int chunkCount, boolean reuseChunks) {
            if (reuseChunks) return this.chunkCount;
            this.chunkCount = chunkCount;
            return chunkCount;
        }
    }

    /**
     * Per world sample entities, one per class, used for spawn checks instead of constructing an entity for every spawn attempt
     */
    public static class SampleEntityCache {
        private final Map<Class<? extends EntityLiving>, EntityLiving> sampleEntities = new HashMap<>();

        public EntityLiving getSample(Biome.SpawnListEntry entry) {
            return this.sampleEntities.get(entry.entityClass);
        }

        public void addSample(Biome.SpawnListEntry entry, EntityLiving entity) {
            this.sampleEntities.put(entry.entityClass, entity);
        }

        public void removeSample(Biome.SpawnListEntry entry, EntityLiving entity) {
            this.sampleEntities.remove(entry.entityClass, entity);
        }

        /**
         * CheckSpawn listeners (like InControl spawn rule actions) can modify the entity they check, so a reused sample can carry changes from earlier checks.
         * When the sample passes, a newly constructed entity gets checked at the same position and put into entityRef to be spawned instead.
         */
        public static Event.Result checkSampleForSpawning(
                EntityLiving sample, World world, float x, float y, float z, boolean isSpawner, Operation<Event.Result> canEntitySpawn,
                Biome.SpawnListEntry entry, LocalRef<EntityLiving> entityRef
        ) {
            //Deciding here (instead of returning DEFAULT) skips vanilla evaluating the checks again
            if (!canSpawn(sample, canEntitySpawn.call(sample, world, x, y, z, isSpawner))) return Event.Result.DENY;

            EntityLiving newEntity;
            try {
                newEntity = entry.newInstance(world);
            } catch (Exception exception) {
                exception.printStackTrace();
                return Event.Result.DENY;
            }
            newEntity.setLocationAndAngles(x, y, z, sample.rotationYaw, 0.0F);
            entityRef.set(newEntity);
            return canSpawn(newEntity, canEntitySpawn.call(newEntity, world, x, y, z, isSpawner)) ? Event.Result.ALLOW : Event.Result.DENY;
        }

        private static boolean canSpawn(EntityLiving entity, Event.Result result) {
            return result == Event.Result.ALLOW || result == Event.Result.DEFAULT && entity.getCanSpawnHere() && entity.isNotColliding();
        }
    }
}
