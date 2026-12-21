package mod.emt.outerlands.dimension.gen.labyrinth;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import thaumcraft.api.blocks.BlocksTC;

import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.IDirectionalBlock;
import thecodex6824.thaumicaugmentation.api.block.property.IUrnType;
import thecodex6824.thaumicaugmentation.api.block.property.IUrnType.UrnType;

import java.util.Random;

public class GenNestRoom extends GenCommon {
    public static void generateRoom(World world, Random random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;

        // Clear Room Interior
        for (int a = 2; a <= 14; ++a) {
            for (int b = 2; b <= 14; ++b) {
                for (int c = 1; c < 10; ++c) {
                    placeBlock(world, x + a, y + c, z + b, AIR_REPL, null, cell);
                }
            }
        }

        // Outer Walls
        for (int a = 2; a <= 14; ++a) {
            for (int b = 2; b <= 14; ++b) {
                for (int c = 1; c < 10; ++c) {
                    if (a == 2 || a == 14 || b == 2 || b == 14) {
                        placeBlock(world, x + a, y + c, z + b, BASE_ROCK, null, cell);
                    }
                }
            }
        }

        // Crusted Interior Walls
        for (int a = 3; a <= 13; ++a) {
            for (int b = 3; b <= 13; ++b) {
                for (int c = 2; c < 9; ++c) {
                    if (a == 3 || a == 13 || b == 3 || b == 13) {
                        placeBlock(world, x + a, y + c, z + b, CRUST, null, cell);
                    } else if ((a == 4 && !cell.west || a == 12 && !cell.east || b == 4 && !cell.north || b == 12 && !cell.south) && random.nextBoolean()) {
                        // Irregular Crusted Growth
                        placeBlock(world, x + a, y + c, z + b, CRUST, null, cell);
                    }
                }
            }
        }

        // Floor and Ceiling
        for (int a = 2; a <= 14; ++a) {
            for (int b = 2; b <= 14; ++b) {
                placeBlock(world, x + a, y, z + b, BASE_ROCK, null, cell);
                placeBlock(world, x + a, y + 10, z + b, BASE_ROCK, null, cell);

                if (a == 2 || a == 14 || b == 2 || b == 14) {
                    continue;
                }

                placeBlock(world, x + a, y + 1, z + b, CRUST, null, cell);
                placeBlock(world, x + a, y + 9, z + b, CRUST, null, cell);

                // Hanging Strange Crystals
                if (random.nextBoolean()) {
                    placeBlock(world, x + a, y + 8, z + b, CRUST, null, cell);
                } else if (random.nextBoolean()) {
                    BlockPos crystalPos = new BlockPos(x + a, y + 8, z + b);

                    if (world.isAirBlock(crystalPos) && world.getBlockState(crystalPos.up()).isSideSolid(world, crystalPos.up(), EnumFacing.DOWN)) {
                        removeDecorations(world, crystalPos);
                        world.setBlockState(crystalPos, TABlocks.STRANGE_CRYSTAL.getDefaultState().withProperty(IDirectionalBlock.DIRECTION, EnumFacing.DOWN), 18);
                    }
                }
            }
        }

        generateCentralFormations(world, random, x, y, z, cell);
        generateConnections(world, random, cx, cz, y, cell, 3, true);
        generateLoot(world, random, x, y, z);
    }

    private static void generateCentralFormations(World world, Random random, int x, int y, int z, Cell cell) {
        placeBlock(world, x + 8, y + 2, z + 8, CRUST, null, cell);
        placeBlock(world, x + 8, y + 3, z + 8, CRUST, null, cell);
        placeBlock(world, x + 8, y + 4, z + 8, CRUST, null, cell);
        placeBlock(world, x + 7, y + 2, z + 8, CRUST, null, cell);
        placeBlock(world, x + 8, y + 2, z + 7, CRUST, null, cell);
        placeBlock(world, x + 9, y + 2, z + 8, CRUST, null, cell);
        placeBlock(world, x + 8, y + 2, z + 9, CRUST, null, cell);

        if (random.nextBoolean()) {
            placeBlock(world, x + 7, y + 3, z + 8, CRUST, null, cell);
        }

        if (random.nextBoolean()) {
            placeBlock(world, x + 8, y + 3, z + 7, CRUST, null, cell);
        }

        if (random.nextBoolean()) {
            placeBlock(world, x + 9, y + 3, z + 8, CRUST, null, cell);
        }

        if (random.nextBoolean()) {
            placeBlock(world, x + 8, y + 3, z + 9, CRUST, null, cell);
        }

        // Central Ancient Light
        if (random.nextBoolean()) {
            placeBlock(world, x + 8, y + 5, z + 8, LIGHT, null, cell);
        }

        // Upper Formation
        placeBlock(world, x + 8, y + 8, z + 8, CRUST, null, cell);
        placeBlock(world, x + 8, y + 7, z + 8, CRUST, null, cell);
        placeBlock(world, x + 8, y + 6, z + 8, CRUST, null, cell);
        placeBlock(world, x + 7, y + 8, z + 8, CRUST, null, cell);
        placeBlock(world, x + 8, y + 8, z + 7, CRUST, null, cell);
        placeBlock(world, x + 9, y + 8, z + 8, CRUST, null, cell);
        placeBlock(world, x + 8, y + 8, z + 9, CRUST, null, cell);

        if (random.nextBoolean()) {
            placeBlock(world, x + 7, y + 7, z + 8, CRUST, null, cell);
        }

        if (random.nextBoolean()) {
            placeBlock(world, x + 8, y + 7, z + 7, CRUST, null, cell);
        }

        if (random.nextBoolean()) {
            placeBlock(world, x + 9, y + 7, z + 8, CRUST, null, cell);
        }

        if (random.nextBoolean()) {
            placeBlock(world, x + 8, y + 7, z + 9, CRUST, null, cell);
        }
    }

    private static void generateLoot(World world, Random random, int x, int y, int z) {
        for (int a = -5; a <= 5; ++a) {
            for (int b = -5; b <= 5; ++b) {
                BlockPos pos = new BlockPos(x + 8 + a, y + 2, z + 8 + b);
                if (random.nextFloat() < 0.15F && world.isAirBlock(pos)) {
                    float rarity = random.nextFloat();
                    int meta = rarity < 0.15F ? 2 : rarity < 0.4F ? 1 : 0;
                    IBlockState loot;
                    if (random.nextFloat() < 0.2F) {

                        // Loot Crates
                        switch (meta) {
                            case 2:
                                loot = BlocksTC.lootCrateRare.getDefaultState();
                                break;
                            case 1:
                                loot = BlocksTC.lootCrateUncommon.getDefaultState();
                                break;
                            default:
                                loot = BlocksTC.lootCrateCommon.getDefaultState();
                                break;
                        }
                    } else {

                        // Loot Urns
                        UrnType type;
                        switch (meta) {
                            case 2:
                                type = UrnType.URN_RARE;
                                break;
                            case 1:
                                type = UrnType.URN_UNCOMMON;
                                break;
                            default:
                                type = UrnType.URN_COMMON;
                                break;
                        }

                        loot = TABlocks.URN.getDefaultState().withProperty(IUrnType.URN_TYPE, type);
                    }

                    removeDecorations(world, pos);
                    world.setBlockState(pos, loot, 18);
                }
            }
        }
    }
}
