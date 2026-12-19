package nischitweaker.features;

import net.minecraft.block.BlockPortal;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import nischitweaker.Tags;
import nischitweaker.config.ConfigHandler;

import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class NetherPortalLinks {
    private static WeakReference<Entity> travelingEntity = new WeakReference<>(null);
    @Nullable
    private static PortalRef travelSource = null;

    public static boolean isEnabled() {
        return ConfigHandler.vanilla.netherPortalLinks;
    }

    // Fires before the entity leaves its dimension, while it still stands in the portal it entered
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTravelToDimension(EntityTravelToDimensionEvent event) {
        Entity entity = event.getEntity();
        travelingEntity = new WeakReference<>(entity);
        travelSource = null;
        if (entity.world.isRemote) return;
        BlockPos portal = findPortalInside(entity);
        if (portal != null) travelSource = new PortalRef(entity.dimension, getPortalCorner(entity.world, portal));
    }

    /** @return the portal in the given world that the portal the entity entered is linked to, null if there is none */
    @Nullable
    public static BlockPos getLinkedPortal(WorldServer world, Entity entity) {
        PortalRef source = getTravelSource(entity);
        if (source == null) return null;
        LinkData data = LinkData.get(world);
        PortalRef target = data.links.get(source);
        if (target == null || target.dim != world.provider.getDimension()) return null;
        if (world.getBlockState(target.pos).getBlock() == Blocks.PORTAL) return target.pos;
        data.links.remove(source);
        data.markDirty();
        return null;
    }

    /** Links the portal the entity entered to the portal it got placed into, and that one back if it isn't linked to an existing portal yet */
    public static void link(WorldServer world, Entity entity, BlockPos arrivedPortal) {
        PortalRef source = getTravelSource(entity);
        if (source == null || source.dim == world.provider.getDimension()) return;
        if (world.getBlockState(arrivedPortal).getBlock() != Blocks.PORTAL) return;
        PortalRef target = new PortalRef(world.provider.getDimension(), getPortalCorner(world, arrivedPortal));
        LinkData data = LinkData.get(world);
        data.links.put(source, target);
        PortalRef back = data.links.get(target);
        if (back == null || !isPortal(back)) data.links.put(target, source);
        data.markDirty();
    }

    @Nullable
    private static PortalRef getTravelSource(Entity entity) {
        return travelingEntity.get() == entity ? travelSource : null;
    }

    @Nullable
    private static BlockPos findPortalInside(Entity entity) {
        AxisAlignedBB box = entity.getEntityBoundingBox();
        BlockPos min = new BlockPos(MathHelper.floor(box.minX), MathHelper.floor(box.minY), MathHelper.floor(box.minZ));
        BlockPos max = new BlockPos(MathHelper.floor(box.maxX), MathHelper.floor(box.maxY), MathHelper.floor(box.maxZ));
        for (BlockPos pos : BlockPos.getAllInBoxMutable(min, max)) {
            if (entity.world.getBlockState(pos).getBlock() == Blocks.PORTAL) return pos.toImmutable();
        }
        return null;
    }

    // Lowest block at the negative end of the portal, the same for every block of one portal
    private static BlockPos getPortalCorner(World world, BlockPos portal) {
        EnumFacing negative = world.getBlockState(portal).getValue(BlockPortal.AXIS) == EnumFacing.Axis.X ? EnumFacing.WEST : EnumFacing.NORTH;
        BlockPos corner = portal;
        while (world.getBlockState(corner.down()).getBlock() == Blocks.PORTAL) corner = corner.down();
        while (world.getBlockState(corner.offset(negative)).getBlock() == Blocks.PORTAL) corner = corner.offset(negative);
        return corner;
    }

    // Portals in unloaded dimensions count as existing
    private static boolean isPortal(PortalRef ref) {
        WorldServer world = DimensionManager.getWorld(ref.dim);
        return world == null || world.getBlockState(ref.pos).getBlock() == Blocks.PORTAL;
    }

    private static class PortalRef {
        private final int dim;
        private final BlockPos pos;

        private PortalRef(int dim, BlockPos pos) {
            this.dim = dim;
            this.pos = pos;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof PortalRef)) return false;
            PortalRef other = (PortalRef) o;
            return dim == other.dim && pos.equals(other.pos);
        }

        @Override
        public int hashCode() {
            return Objects.hash(dim, pos);
        }
    }

    public static class LinkData extends WorldSavedData {
        private static final String NAME = Tags.MODID + "_portal_links";
        private final Map<PortalRef, PortalRef> links = new HashMap<>();

        public LinkData(String name) {
            super(name);
        }

        // Map storage is shared by all dimensions and saved with the overworld
        private static LinkData get(World world) {
            MapStorage storage = world.getMapStorage();
            LinkData data = (LinkData) storage.getOrLoadData(LinkData.class, NAME);
            if (data == null) {
                data = new LinkData(NAME);
                storage.setData(NAME, data);
            }
            return data;
        }

        @Override
        public void readFromNBT(NBTTagCompound nbt) {
            links.clear();
            NBTTagList list = nbt.getTagList("Links", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound link = list.getCompoundTagAt(i);
                links.put(
                        new PortalRef(link.getInteger("FromDim"), BlockPos.fromLong(link.getLong("From"))),
                        new PortalRef(link.getInteger("ToDim"), BlockPos.fromLong(link.getLong("To")))
                );
            }
        }

        @Override
        public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
            NBTTagList list = new NBTTagList();
            links.forEach((from, to) -> {
                NBTTagCompound link = new NBTTagCompound();
                link.setInteger("FromDim", from.dim);
                link.setLong("From", from.pos.toLong());
                link.setInteger("ToDim", to.dim);
                link.setLong("To", to.pos.toLong());
                list.appendTag(link);
            });
            nbt.setTag("Links", list);
            return nbt;
        }
    }
}
