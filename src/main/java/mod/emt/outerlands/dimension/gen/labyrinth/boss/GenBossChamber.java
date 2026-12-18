package mod.emt.outerlands.dimension.gen.labyrinth.boss;

import mod.emt.outerlands.dimension.gen.labyrinth.Cell;
import mod.emt.outerlands.dimension.gen.labyrinth.Gen2x2;
import mod.emt.outerlands.dimension.gen.labyrinth.GenCommon;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import thecodex6824.thaumicaugmentation.common.tile.TileRiftBarrier;

import java.util.Random;

public class GenBossChamber extends GenCommon {
    protected static final int[][] PAT_DOORWAY = {
            {0, 2, 2, 2, 2, 2, 0},
            {2, 2, 9, 9, 9, 2, 2},
            {2, 9, 9, 9, 9, 9, 2},
            {2, 9, 9, 1, 9, 9, 2},
            {2, 9, 9, 9, 9, 9, 2},
            {2, 2, 9, 9, 9, 2, 2},
            {0, 2, 2, 2, 2, 2, 0}
    };

    public static void generateRoom(World world, Random random, int cx, int cz, int y, Cell cell) {
        if (world.isRemote) {
            return;
        }

        int x = cx * 16;
        int z = cz * 16;

        // Boss Chamber
        switch (cell.feature) {
            case 2:
                Gen2x2.generateUpperLeft(world, random, cx, cz, y, cell);
                break;
            case 3:
                Gen2x2.generateUpperRight(world, random, cx, cz, y, cell);
                break;
            case 4:
                Gen2x2.generateLowerLeft(world, random, cx, cz, y, cell);
                break;
            case 5:
                Gen2x2.generateLowerRight(world, random, cx, cz, y, cell);
                break;
            default:
                return;
        }

        // External Locked Entrances
        switch (cell.feature) {
            case 2:
                if (cell.north) {
                    generateDoorway(world, x, y, z, EnumFacing.NORTH, cell);
                }
                if (cell.west) {
                    generateDoorway(world, x, y, z, EnumFacing.WEST, cell);
                }
                break;
            case 3:
                if (cell.north) {
                    generateDoorway(world, x, y, z, EnumFacing.NORTH, cell);
                }
                if (cell.east) {
                    generateDoorway(world, x, y, z, EnumFacing.EAST, cell);
                }
                break;
            case 4:
                if (cell.south) {
                    generateDoorway(world, x, y, z, EnumFacing.SOUTH, cell);
                }
                if (cell.west) {
                    generateDoorway(world, x, y, z, EnumFacing.WEST, cell);
                }
                break;
            case 5:
                if (cell.south) {
                    generateDoorway(world, x, y, z, EnumFacing.SOUTH, cell);
                }
                if (cell.east) {
                    generateDoorway(world, x, y, z, EnumFacing.EAST, cell);
                }
                break;
        }
    }

    private static void generateDoorway(World world, int x, int y, int z, EnumFacing facing, Cell cell) {
        // Central Eldritch Lock
        BlockPos lockPos = getDoorwayPosition(x, y, z, 3, 3, facing);
        placeBlock(world, lockPos.getX(), lockPos.getY(), lockPos.getZ(), DOOR_LOCK, facing, cell);

        // Ancient Doorway Frame
        for (int a = 0; a < 7; ++a) {
            for (int b = 0; b < 7; ++b) {
                if (PAT_DOORWAY[a][b] != 2) {
                    continue;
                }

                BlockPos pos = getDoorwayPosition(x, y, z, a, b, facing);
                placeBlock(world, pos.getX(), pos.getY(), pos.getZ(), DOOR_BLOCK, facing, cell);
            }
        }

        // Rift Barriers
        for (int a = 0; a < 7; ++a) {
            for (int b = 0; b < 7; ++b) {
                if (PAT_DOORWAY[a][b] != 9) {
                    continue;
                }

                BlockPos pos = getDoorwayPosition(x, y, z, a, b, facing);
                placeBlock(world, pos.getX(), pos.getY(), pos.getZ(), VOID_DOOR, facing, cell);
                TileEntity tile = world.getTileEntity(pos);

                if (tile instanceof TileRiftBarrier) {
                    TileRiftBarrier barrier = (TileRiftBarrier) tile;
                    barrier.setLock(lockPos);
                    barrier.markDirty();
                }
            }
        }
    }

    private static BlockPos getDoorwayPosition(int x, int y, int z, int a, int b, EnumFacing facing) {
        int blockY = y + 2 + b;

        switch (facing) {
            case NORTH:
                return new BlockPos(x + 5 + a, blockY, z + 3);
            case SOUTH:
                return new BlockPos(x + 5 + a, blockY, z + 13);
            case EAST:
                return new BlockPos(x + 13, blockY, z + 5 + a);
            case WEST:
                return new BlockPos(x + 3, blockY, z + 5 + a);
            default:
                throw new IllegalArgumentException("Invalid doorway facing: " + facing);
        }
    }
}
