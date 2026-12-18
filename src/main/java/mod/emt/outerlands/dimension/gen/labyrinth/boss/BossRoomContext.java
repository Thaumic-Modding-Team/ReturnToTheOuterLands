package mod.emt.outerlands.dimension.gen.labyrinth.boss;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

public final class BossRoomContext {
    private final World world;
    private final BlockPos center;
    private final BlockPos lockPos;
    private final BossRoomEntry entry;
    private final EnumFacing entranceFacing;

    public BossRoomContext(World world, BlockPos center, BlockPos lockPos, BossRoomEntry entry) {
        this.world = world;
        this.center = center;
        this.lockPos = lockPos;
        this.entry = entry;
        this.entranceFacing = resolveEntranceFacing(center, lockPos);
    }

    public World getWorld() {
        return world;
    }

    public Random getRandom() {
        return world.rand;
    }

    public BlockPos getCenter() {
        return center;
    }

    public BlockPos getLockPos() {
        return lockPos;
    }

    public BossRoomEntry getEntry() {
        return entry;
    }

    public EnumFacing getEntranceFacing() {
        return entranceFacing;
    }

    public EnumFacing getForward() {
        return entranceFacing.getOpposite();
    }

    public EnumFacing getSideways() {
        return getForward().rotateY();
    }

    public float getEntranceYaw() {
        return entranceFacing.getHorizontalAngle();
    }

    public BlockPos getRelativePos(int x, int y, int z) {
        return center.offset(getSideways(), x).offset(getForward(), z).up(y);
    }

    private static EnumFacing resolveEntranceFacing(BlockPos center, BlockPos lockPos) {
        int dx = lockPos.getX() - center.getX();
        int dz = lockPos.getZ() - center.getZ();

        if (Math.abs(dx) > Math.abs(dz)) {
            return dx > 0 ? EnumFacing.EAST : EnumFacing.WEST;
        }

        return dz > 0 ? EnumFacing.SOUTH : EnumFacing.NORTH;
    }
}