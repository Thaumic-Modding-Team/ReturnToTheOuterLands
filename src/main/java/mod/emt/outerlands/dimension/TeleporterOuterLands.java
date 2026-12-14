package mod.emt.outerlands.dimension;

import mod.emt.outerlands.tiles.TileEldritchPortal;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.util.ITeleporter;

import javax.annotation.Nullable;

public class TeleporterOuterLands implements ITeleporter {
    private static final int SEARCH_RADIUS = 128;

    private static final int[][] ARRIVAL_OFFSETS = {
            {-1, -1},
            {-1, 1},
            {1, -1},
            {1, 1}
    };

    private final BlockPos destination;

    public TeleporterOuterLands(BlockPos destination) {
        this.destination = destination.toImmutable();
    }

    @Nullable
    public static BlockPos findPortalInChunk(WorldServer world, int chunkX, int chunkZ) {
        Chunk chunk = world.getChunkProvider().provideChunk(chunkX, chunkZ);
        BlockPos portal = null;

        for (TileEntity tile : chunk.getTileEntityMap().values()) {
            if (!(tile instanceof TileEldritchPortal) || tile.isInvalid()) {
                continue;
            }

            TileEldritchPortal eldritchPortal = (TileEldritchPortal) tile;
            if (!eldritchPortal.isOpen()) {
                continue;
            }

            if (portal != null) {
                return null;
            }

            portal = tile.getPos().toImmutable();
        }

        return portal;
    }

    @Nullable
    public static BlockPos findPortal(WorldServer world, BlockPos origin) {
        BlockPos closest = null;
        double closestDistance = Double.MAX_VALUE;
        int minChunkX = (origin.getX() - SEARCH_RADIUS) >> 4;
        int maxChunkX = (origin.getX() + SEARCH_RADIUS) >> 4;
        int minChunkZ = (origin.getZ() - SEARCH_RADIUS) >> 4;
        int maxChunkZ = (origin.getZ() + SEARCH_RADIUS) >> 4;

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                Chunk chunk = world.getChunkProvider().getLoadedChunk(cx, cz);

                if (chunk == null) {
                    continue;
                }

                for (TileEntity tile : chunk.getTileEntityMap().values()) {
                    if (!(tile instanceof TileEldritchPortal) || tile.isInvalid()) {
                        continue;
                    }

                    BlockPos portal = tile.getPos();
                    if (Math.abs(portal.getX() - origin.getX()) > SEARCH_RADIUS || Math.abs(portal.getZ() - origin.getZ()) > SEARCH_RADIUS) {
                        continue;
                    }

                    double distance = portal.distanceSq(origin);
                    if (distance < closestDistance) {
                        closestDistance = distance;
                        closest = portal.toImmutable();
                    }
                }
            }
        }

        return closest;
    }

    @Nullable
    public static BlockPos findArrivalPosition(WorldServer world, BlockPos portal, Entity entity) {
        int start = world.rand.nextInt(ARRIVAL_OFFSETS.length);

        for (int dy = 0; dy >= -2; --dy) {
            for (int i = 0; i < ARRIVAL_OFFSETS.length; ++i) {
                int[] offset = ARRIVAL_OFFSETS[(start + i) % ARRIVAL_OFFSETS.length];
                BlockPos target = portal.add(offset[0], dy, offset[1]);
                double x = target.getX() + 0.5D;
                double y = target.getY();
                double z = target.getZ() + 0.5D;
                double halfWidth = entity.width / 2.0D;
                AxisAlignedBB bounds = new AxisAlignedBB(x - halfWidth, y, z - halfWidth, x + halfWidth, y + entity.height, z + halfWidth);

                if (world.getWorldBorder().contains(target) && world.getCollisionBoxes(entity, bounds).isEmpty() && !world.containsAnyLiquid(bounds) && world.isSideSolid(target.down(), EnumFacing.UP)) {
                    return target;
                }
            }
        }

        return null;
    }

    @Override
    public void placeEntity(World world, Entity entity, float yaw) {
        entity.setLocationAndAngles(destination.getX() + 0.5D, destination.getY(), destination.getZ() + 0.5D, yaw, entity.rotationPitch);
        entity.motionX = 0.0D;
        entity.motionY = 0.0D;
        entity.motionZ = 0.0D;
        entity.fallDistance = 0.0F;
    }
}