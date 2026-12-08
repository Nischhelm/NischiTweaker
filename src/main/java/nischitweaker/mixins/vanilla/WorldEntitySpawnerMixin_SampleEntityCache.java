package nischitweaker.mixins.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;
import net.minecraft.world.WorldEntitySpawner;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.eventhandler.Event;
import nischitweaker.Tags;
import nischitweaker.config.folders.VanillaConfig;
import nischitweaker.util.SpawnTweaker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Natural spawning constructs an entity for every position it tries, even though most of them fail the spawn checks.
 * Keeps one sample entity per class for those checks and only constructs a new one once a sample passes them.
 */
@Mixin(WorldEntitySpawner.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VanillaConfig.DIR, defaultEnabled = true,
        name = VanillaConfig.CACHE_SPAWN_CHECK_ENTITIES
)
@MixinConfig.CompatHandling(modid = "optifine", desired = false,
        warnIngame = false, reason = "OptiFine replaces natural spawning with its own version of this")
public abstract class WorldEntitySpawnerMixin_SampleEntityCache {
    @Unique
    private final SpawnTweaker.SampleEntityCache nischitweaker$sampleEntityCache = new SpawnTweaker.SampleEntityCache();

    /**
     * isNewEntity: whether the entity of the current spawn attempt was newly constructed, as opposed to a sample that already went through earlier spawn checks
     */
    @WrapOperation(
            method = "findChunksForSpawning",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/biome/Biome$SpawnListEntry;newInstance(Lnet/minecraft/world/World;)Lnet/minecraft/entity/EntityLiving;", remap = false)
    )
    private EntityLiving nischitweaker_reuseSampleEntity(
            Biome.SpawnListEntry entry, World world, Operation<EntityLiving> original,
            @Share("isNewEntity") LocalBooleanRef isNewEntity
    ) {
        EntityLiving entity = this.nischitweaker$sampleEntityCache.getSample(entry);
        isNewEntity.set(entity == null);
        if (entity == null) {
            entity = original.call(entry, world);
            this.nischitweaker$sampleEntityCache.addSample(entry, entity);
        }
        return entity;
    }

    @WrapOperation(
            method = "findChunksForSpawning",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/event/ForgeEventFactory;canEntitySpawn(Lnet/minecraft/entity/EntityLiving;Lnet/minecraft/world/World;FFFZ)Lnet/minecraftforge/fml/common/eventhandler/Event$Result;", remap = false)
    )
    private Event.Result nischitweaker_checkNewEntityForSpawning(
            EntityLiving entity, World world, float x, float y, float z, boolean isSpawner, Operation<Event.Result> original,
            @Local Biome.SpawnListEntry entry, @Local LocalRef<EntityLiving> entityRef,
            @Share("isNewEntity") LocalBooleanRef isNewEntity
    ) {
        if (isNewEntity.get()) return original.call(entity, world, x, y, z, isSpawner);
        return SpawnTweaker.SampleEntityCache.checkSampleForSpawning(entity, world, x, y, z, isSpawner, original, entry, entityRef);
    }

    @Inject(
            method = "findChunksForSpawning",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/event/ForgeEventFactory;doSpecialSpawn(Lnet/minecraft/entity/EntityLiving;Lnet/minecraft/world/World;FFF)Z", remap = false)
    )
    private void nischitweaker_uncacheSpawnedEntity(CallbackInfoReturnable<Integer> cir, @Local Biome.SpawnListEntry entry, @Local EntityLiving entity) {
        this.nischitweaker$sampleEntityCache.removeSample(entry, entity);
    }
}
