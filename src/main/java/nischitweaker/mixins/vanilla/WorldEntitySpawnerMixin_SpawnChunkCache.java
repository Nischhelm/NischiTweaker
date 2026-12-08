package nischitweaker.mixins.vanilla;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldEntitySpawner;
import net.minecraft.world.WorldServer;
import nischitweaker.Tags;
import nischitweaker.config.folders.VanillaConfig;
import nischitweaker.util.SpawnTweaker;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * With a single player in the world, the chunks eligible for spawning only get recalculated when that player enters another chunk or once per second.
 * The periodic update catches chunks that only got sent to the player after the last calculation.
 */
@Mixin(WorldEntitySpawner.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VanillaConfig.DIR, defaultEnabled = true,
        name = VanillaConfig.CACHE_SPAWN_CHUNKS
)
@MixinConfig.CompatHandling(modid = "optifine", desired = false,
        warnIngame = false, reason = "OptiFine replaces natural spawning with its own version of this")
public abstract class WorldEntitySpawnerMixin_SpawnChunkCache {
    @Shadow @Final private Set<ChunkPos> eligibleChunksForSpawning;

    @Unique private static final BlockPos.MutableBlockPos nischitweaker$randomChunkPos = new BlockPos.MutableBlockPos();

    @Unique private final SpawnTweaker.SpawnChunkCache nischitweaker$spawnChunkCache = new SpawnTweaker.SpawnChunkCache();

    @WrapOperation(
            method = "findChunksForSpawning",
            at = @At(value = "INVOKE", target = "Ljava/util/Set;clear()V", remap = false)
    )
    private void nischitweaker_keepEligibleChunks(
            Set<ChunkPos> chunks, Operation<Void> original, @Local(argsOnly = true) WorldServer world,
            @Share("reuseChunks") LocalBooleanRef reuseChunks
    ) {
        reuseChunks.set(this.nischitweaker$spawnChunkCache.canReuseChunks(world, !this.eligibleChunksForSpawning.isEmpty()));
        if (!reuseChunks.get()) original.call(chunks);
    }

    @ModifyExpressionValue(
            method = "findChunksForSpawning",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/WorldServer;playerEntities:Ljava/util/List;")
    )
    private List<EntityPlayer> nischitweaker_skipChunkCollection(List<EntityPlayer> players, @Share("reuseChunks") LocalBooleanRef reuseChunks) {
        return reuseChunks.get() ? Collections.emptyList() : players;
    }

    /**
     * Number of chunks around players, used for the mob cap
     */
    @ModifyVariable(
            method = "findChunksForSpawning",
            at = @At(value = "LOAD", ordinal = 0),
            ordinal = 0
    )
    private int nischitweaker_reuseChunkCount(int chunkCount, @Share("reuseChunks") LocalBooleanRef reuseChunks) {
        return this.nischitweaker$spawnChunkCache.getChunkCount(chunkCount, reuseChunks.get());
    }

    @WrapOperation(
            method = "getRandomChunkPosition",
            at = @At(value = "NEW", target = "(III)Lnet/minecraft/util/math/BlockPos;")
    )
    private static BlockPos nischitweaker_reuseRandomChunkPos(int x, int y, int z, Operation<BlockPos> original) {
        return nischitweaker$randomChunkPos.setPos(x, y, z);
    }
}
