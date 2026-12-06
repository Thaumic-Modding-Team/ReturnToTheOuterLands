package mod.emt.outerlands.dimension.gen.labyrinth;

import mod.emt.outerlands.registry.ModBlocksOL;
import mod.emt.outerlands.registry.ModDimensionsOL;
import mod.emt.outerlands.tiles.TileEldritchPortal;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;

// TODO: Unfinished, needs to be finalized when the actual labyrinth is implemented
public class GenPortal extends GenCommon {
    public static final int ROOM_Y = 50;

    public static BlockPos getPortalPos(int cx, int cz) {
        return new BlockPos(cx * 16 + 8, ROOM_Y + 3, cz * 16 + 8);
    }

    @Nullable
    public static BlockPos generate(WorldServer world, int cx, int cz) {
        if (world.provider.getDimension() != ModDimensionsOL.OUTER_LANDS_ID) {
            return null;
        }

        world.getChunkProvider().provideChunk(cx, cz);
        BlockPos portalPos = getPortalPos(cx, cz);

        if (world.getTileEntity(portalPos) instanceof TileEldritchPortal) {
            return portalPos;
        }

        if (!world.getBlockState(portalPos).isFullBlock()) {
            return null;
        }

        generatePortal(world, cx, cz, ROOM_Y);

        return world.getTileEntity(portalPos) instanceof TileEldritchPortal ? portalPos : null;
    }

    private static void generatePortal(World world, int cx, int cz, int y) {
        int x = cx * 16;
        int z = cz * 16;

        // Chamber Interior
        for (int a = 2; a <= 14; ++a) {
            for (int b = 2; b <= 14; ++b) {
                for (int c = 1; c < 12; ++c) {
                    placeBlock(world, x + a, y + c, z + b, AIR_REPL);
                }
            }
        }

        // Outer Walls
        // TODO: Unseal the entrances to the rest of the labyrinth
        for (int a = 2; a <= 14; ++a) {
            for (int b = 2; b <= 14; ++b) {
                for (int c = 1; c < 12; ++c) {
                    if (a == 2 || a == 14 || b == 2 || b == 14) {
                        placeBlock(world, x + a, y + c, z + b, BASE_ROCK);
                    }
                }
            }
        }

        // Inner Walls
        for (int a = 3; a <= 13; ++a) {
            for (int b = 3; b <= 13; ++b) {
                for (int c = 2; c < 11; ++c) {
                    if ((a == 3 || a == 13 || b == 3 || b == 13) && (a > 4 || b > 4) && (a > 4 || b < 12) && (a < 12 || b > 4) && (a < 12 || b < 12)) {
                        placeBlock(world, x + a, y + c, z + b, STONE);
                    }
                }
            }
        }

        // Floor and ceiling
        for (int a = 2; a <= 14; ++a) {
            for (int b = 2; b <= 14; ++b) {
                placeBlock(world, x + a, y, z + b, BASE_ROCK);
                placeBlock(world, x + a, y + 1, z + b, STONE_NOSPAWN);
                placeBlock(world, x + a, y + 12, z + b, BASE_ROCK);
                placeBlock(world, x + a, y + 11, z + b, STONE);

                if (a > 1 && a < 15 && b > 1 && b < 15) {
                    int q = Math.min(Math.abs(8 - a), Math.abs(8 - b));
                    for (int g = 0; g < q - 1; ++g) {
                        placeBlock(world, x + a, y + 1 + g, z + b, STONE_NOSPAWN);
                    }
                }

                if (a > 3 && a < 13 && b > 3 && b < 13) {
                    int q = Math.min(Math.abs(8 - a), Math.abs(8 - b));
                    for (int g = 0; g < q; ++g) {
                        placeBlock(world, x + a, y + 11 - g, z + b, STONE_NOSPAWN);
                    }
                }
            }
        }

        // Stairs
        for (int g = 0; g < 5; ++g) {
            placeBlock(world, x + 6 + g, y + 2, z + 4, STAIR_DIRECTIONAL, EnumFacing.NORTH);
            placeBlock(world, x + 6 + g, y + 2, z + 12, STAIR_DIRECTIONAL, EnumFacing.SOUTH);
            placeBlock(world, x + 12, y + 2, z + 6 + g, STAIR_DIRECTIONAL, EnumFacing.EAST);
            placeBlock(world, x + 4, y + 2, z + 6 + g, STAIR_DIRECTIONAL, EnumFacing.WEST);
        }

        // TODO: Generate labyrinth connections.
        // GenCommon.generateConnections(world, random, cx, cz, y, cell, 3, true);

        // Pillars
        for (int a = 3; a <= 13; ++a) {
            for (int b = 3; b <= 13; ++b) {
                for (int c = 1; c < 12; ++c) {
                    if ((a <= 4 && b <= 4) || (a <= 4 && b >= 12) || (a >= 12 && b <= 4) || (a >= 12 && b >= 12)) {
                        placeBlock(world, x + a, y + c, z + b, DOOR_BLOCK);
                    }
                }
            }
        }

        // Northwest Pillar Decorations
        placeBlock(world, x + 5, y + 3, z + 5, STAIR_DIRECTIONAL, EnumFacing.NORTH);
        placeBlock(world, x + 4, y + 3, z + 5, STAIR_DIRECTIONAL, EnumFacing.NORTH);
        placeBlock(world, x + 5, y + 3, z + 4, STAIR_DIRECTIONAL, EnumFacing.WEST);
        placeBlock(world, x + 5, y + 8, z + 5, STAIR_DIRECTIONAL_INV, EnumFacing.NORTH);
        placeBlock(world, x + 4, y + 8, z + 5, STAIR_DIRECTIONAL_INV, EnumFacing.NORTH);
        placeBlock(world, x + 5, y + 8, z + 4, STAIR_DIRECTIONAL_INV, EnumFacing.WEST);

        // Northeast Pillar Decorations
        placeBlock(world, x + 12, y + 3, z + 5, STAIR_DIRECTIONAL, EnumFacing.NORTH);
        placeBlock(world, x + 11, y + 3, z + 5, STAIR_DIRECTIONAL, EnumFacing.NORTH);
        placeBlock(world, x + 11, y + 3, z + 4, STAIR_DIRECTIONAL, EnumFacing.EAST);
        placeBlock(world, x + 12, y + 8, z + 5, STAIR_DIRECTIONAL_INV, EnumFacing.NORTH);
        placeBlock(world, x + 11, y + 8, z + 5, STAIR_DIRECTIONAL_INV, EnumFacing.NORTH);
        placeBlock(world, x + 11, y + 8, z + 4, STAIR_DIRECTIONAL_INV, EnumFacing.EAST);

        // Southwest Pillar Decorations
        placeBlock(world, x + 5, y + 3, z + 11, STAIR_DIRECTIONAL, EnumFacing.SOUTH);
        placeBlock(world, x + 4, y + 3, z + 11, STAIR_DIRECTIONAL, EnumFacing.SOUTH);
        placeBlock(world, x + 5, y + 3, z + 12, STAIR_DIRECTIONAL, EnumFacing.WEST);
        placeBlock(world, x + 5, y + 8, z + 11, STAIR_DIRECTIONAL_INV, EnumFacing.SOUTH);
        placeBlock(world, x + 4, y + 8, z + 11, STAIR_DIRECTIONAL_INV, EnumFacing.SOUTH);
        placeBlock(world, x + 5, y + 8, z + 12, STAIR_DIRECTIONAL_INV, EnumFacing.WEST);

        // Southeast Pillar Decorations
        placeBlock(world, x + 12, y + 3, z + 11, STAIR_DIRECTIONAL, EnumFacing.SOUTH);
        placeBlock(world, x + 11, y + 3, z + 11, STAIR_DIRECTIONAL, EnumFacing.SOUTH);
        placeBlock(world, x + 11, y + 3, z + 12, STAIR_DIRECTIONAL, EnumFacing.EAST);
        placeBlock(world, x + 12, y + 8, z + 11, STAIR_DIRECTIONAL_INV, EnumFacing.SOUTH);
        placeBlock(world, x + 11, y + 8, z + 11, STAIR_DIRECTIONAL_INV, EnumFacing.SOUTH);
        placeBlock(world, x + 11, y + 8, z + 12, STAIR_DIRECTIONAL_INV, EnumFacing.EAST);

        // Central Capstone
        world.setBlockState(new BlockPos(x + 8, y + 2, z + 8), ELDRITCH_CAPSTONE, 2);

        // Portal
        BlockPos portalPos = new BlockPos(x + 8, y + 3, z + 8);
        world.setBlockState(portalPos, ModBlocksOL.ELDRITCH_PORTAL.getDefaultState(), 2);
        genObelisk(world, new BlockPos(x + 8, y + 4, z + 8));

        TileEntity tile = world.getTileEntity(portalPos);
        if (tile instanceof TileEldritchPortal) {
            ((TileEldritchPortal) tile).setOpen(true);
        }
    }
}