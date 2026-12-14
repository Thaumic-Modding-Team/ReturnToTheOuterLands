package mod.emt.outerlands.dimension.gen.labyrinth;

import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import java.util.Random;

public class Gen2x2 extends GenCommon {
    public static void generateUpperLeft(World world, Random random, int cx, int cz, int y, Cell cell) {
        generateQuadrant(world, random, cx, cz, y, cell, false, false);
    }

    public static void generateUpperRight(World world, Random random, int cx, int cz, int y, Cell cell) {
        generateQuadrant(world, random, cx, cz, y, cell, true, false);
    }

    public static void generateLowerLeft(World world, Random random, int cx, int cz, int y, Cell cell) {
        generateQuadrant(world, random, cx, cz, y, cell, false, true);
    }

    public static void generateLowerRight(World world, Random random, int cx, int cz, int y, Cell cell) {
        generateQuadrant(world, random, cx, cz, y, cell, true, true);
    }

    private static void generateQuadrant(World world, Random random, int cx, int cz, int y, Cell cell, boolean right, boolean lower) {
        int x = cx * 16;
        int z = cz * 16;
        int minX = right ? 0 : 2;
        int maxX = right ? 14 : 15;
        int minZ = lower ? 0 : 2;
        int maxZ = lower ? 14 : 15;
        int wallX = right ? 14 : 2;
        int wallZ = lower ? 14 : 2;
        int innerWallX = right ? 13 : 3;
        int innerWallZ = lower ? 13 : 3;
        boolean connectedX = right ? cell.east : cell.west;
        boolean connectedZ = lower ? cell.south : cell.north;

        // Chamber Interior
        for (int a = minX; a <= maxX; ++a) {
            for (int b = minZ; b <= maxZ; ++b) {
                for (int c = 1; c < 12; ++c) {
                    placeBlock(world, x + a, y + c, z + b, AIR_REPL, null, cell);
                }
            }
        }

        // Outer Chamber Walls
        for (int a = minX; a <= maxX; ++a) {
            for (int b = minZ; b <= maxZ; ++b) {
                for (int c = 1; c < 12; ++c) {
                    if ((a == wallX || b == wallZ) && (a != wallX || b <= 4 || b >= 12 || !connectedX || c >= 10) && (b != wallZ || a <= 4 || a >= 12 || !connectedZ || c >= 10)) {
                        placeBlock(world, x + a, y + c, z + b, BASE_ROCK, null, cell);
                    }
                }
            }
        }

        // Inner Chamber Walls
        int innerMinX = right ? 0 : 3;
        int innerMaxX = right ? 13 : 15;
        int innerMinZ = lower ? 0 : 3;
        int innerMaxZ = lower ? 13 : 15;

        for (int a = innerMinX; a <= innerMaxX; ++a) {
            for (int b = innerMinZ; b <= innerMaxZ; ++b) {
                for (int c = 2; c < 11; ++c) {
                    if (a == innerWallX || b == innerWallZ) {
                        placeBlock(world, x + a, y + c, z + b, ROCK, null, cell);
                    }
                }
            }
        }

        // Chamber Floor and Ceiling
        for (int a = minX; a <= maxX; ++a) {
            for (int b = minZ; b <= maxZ; ++b) {
                placeBlock(world, x + a, y, z + b, BASE_ROCK, null, cell);
                placeBlock(world, x + a, y + 1, z + b, STONE_NOSPAWN, null, cell);
                placeBlock(world, x + a, y + 12, z + b, BASE_ROCK, null, cell);
                placeBlock(world, x + a, y + 11, z + b, STONE, null, cell);
            }
        }

        // North/South Decorative Stairs
        EnumFacing facingZ = lower ? EnumFacing.SOUTH : EnumFacing.NORTH;
        int stairZ = lower ? 12 : 4;
        int stairMinX = right ? 0 : 4;
        int stairMaxX = right ? 11 : 15;

        for (int g = stairMinX; g <= stairMaxX; ++g) {
            placeBlock(world, x + g, y + 2, z + stairZ, STAIR_DIRECTIONAL, facingZ, cell);
            placeBlock(world, x + g, y + 10, z + stairZ, STAIR_DIRECTIONAL_INV, facingZ, cell);
        }

        // East/West Decorative Stairs
        EnumFacing facingX = right ? EnumFacing.EAST : EnumFacing.WEST;
        int stairX = right ? 12 : 4;
        int stairMinZ = lower ? 0 : 4;
        int stairMaxZ = lower ? (right ? 12 : 11) : 15;

        for (int g = stairMinZ; g <= stairMaxZ; ++g) {
            placeBlock(world, x + stairX, y + 2, z + g, STAIR_DIRECTIONAL, facingX, cell);
            placeBlock(world, x + stairX, y + 10, z + g, STAIR_DIRECTIONAL_INV, facingX, cell);
        }

        // Labyrinth Connections
        generateConnections(world, random, cx, cz, y, cell, 3, true);
    }
}
