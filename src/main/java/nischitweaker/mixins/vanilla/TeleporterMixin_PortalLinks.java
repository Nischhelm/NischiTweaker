package nischitweaker.mixins.vanilla;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;
import nischitweaker.Tags;
import nischitweaker.config.folders.VanillaConfig;
import nischitweaker.features.NetherPortalLinks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Teleporter.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VanillaConfig.DIR, defaultEnabled = true,
        name = VanillaConfig.NETHER_PORTAL_LINKS
)
public abstract class TeleporterMixin_PortalLinks {

    @Shadow @Final protected WorldServer world;
    @Shadow @Final protected Long2ObjectMap<Teleporter.PortalPosition> destinationCoordinateCache;

    // A cached portal for the entity's column gets used without searching, so the linked portal is put there for this one placement
    @WrapMethod(method = "placeInExistingPortal")
    private boolean nischitweaker_usePortalLink(Entity entity, float rotationYaw, Operation<Boolean> original) {
        long key = ChunkPos.asLong(MathHelper.floor(entity.posX), MathHelper.floor(entity.posZ));
        BlockPos linked = NetherPortalLinks.getLinkedPortal(this.world, entity);
        if (linked != null) {
            Teleporter.PortalPosition previous = this.destinationCoordinateCache.put(key, ((Teleporter) (Object) this).new PortalPosition(linked, this.world.getTotalWorldTime()));
            try {
                return original.call(entity, rotationYaw);
            } finally {
                if (previous != null) this.destinationCoordinateCache.put(key, previous);
                else this.destinationCoordinateCache.remove(key);
            }
        }

        boolean placed = original.call(entity, rotationYaw);
        if (placed) {
            BlockPos arrived = this.destinationCoordinateCache.get(key);
            if (arrived != null) NetherPortalLinks.link(this.world, entity, arrived);
        }
        return placed;
    }
}
