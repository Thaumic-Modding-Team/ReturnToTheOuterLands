package mod.emt.outerlands.dimension.gen.labyrinth;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import thaumcraft.Thaumcraft;
import thaumcraft.api.blocks.BlocksTC;
import thaumcraft.common.entities.monster.tainted.EntityTaintacle;
import thecodex6824.thaumicaugmentation.api.TABlocks;

import java.util.Random;

public class GenPassage extends GenCommon {
    public static void generateDefaultPassage(World world, Random random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;

        // Central Passage Interior
        for (int w = 2; w < 7; ++w) {
            for (int h = 2; h < 7; ++h) {
                for (int d = 1; d < 7; ++d) {
                    placeBlock(world, x + 4 + w, y + 2 + d, z + 4 + h, AIR_REPL, null, cell);
                }
            }
        }

        // Labyrinth Connections
        generateConnections(world, random, cx, cz, y, cell, 4, false);

        // Random Four-Way Intersection Variant
        int mod = 0;

        if (cell.north && cell.south && cell.west && cell.east && random.nextBoolean()) {
            mod = 1;
        }

        // Floor and Ceiling
        for (int w = 1; w < 8; ++w) {
            for (int h = 1; h < 8; ++h) {
                if (w == 4 && h == 4 && mod == 1) {
                    placeBlock(world, x + 4 + w, y + 2, z + 4 + h, LIGHT, null, cell);
                    placeBlock(world, x + 4 + w, y + 8, z + 4 + h, LIGHT, null, cell);
                } else {
                    placeBlock(world, x + 4 + w, y + 2, z + 4 + h, getPassageStone(random, cell), null, cell);
                    placeBlock(world, x + 4 + w, y + 8, z + 4 + h, getPassageStone(random, cell), null, cell);
                }

                placeBlock(world, x + 4 + w, y + 1, z + 4 + h, BASE_ROCK, null, cell);
                placeBlock(world, x + 4 + w, y + 9, z + 4 + h, BASE_ROCK, null, cell);
            }
        }

        // North Passage
        if (cell.north) {
            generatePassageOpening(world, x, z, y, cell, EnumFacing.NORTH, mod);

            if (mod == 0) {
                if (cell.west) {
                    placeStairPair(world, x + 6, y, z + 6, false, EnumFacing.EAST, cell);
                }

                if (cell.east) {
                    placeStairPair(world, x + 10, y, z + 6, false, EnumFacing.EAST, cell);
                }
            }
        } else {
            for (int w = 1; w < 8; ++w) {
                for (int h = 1; h < 8; ++h) {
                    placeBlock(world, x + 4 + w, y + 9 - h, z + 5, getPassageStone(random, cell), null, cell);
                    placeBlock(world, x + 4 + w, y + 9 - h, z + 4, BASE_ROCK, null, cell);
                }
            }

            for (int w = 2; w < 7; ++w) {
                placeStairPair(world, x + 4 + w, y, z + 6, false, EnumFacing.EAST, cell);
            }
        }

        // South Passage
        if (cell.south) {
            generatePassageOpening(world, x, z, y, cell, EnumFacing.SOUTH, mod);

            if (mod == 0) {
                if (cell.west) {
                    placeStairPair(world, x + 6, y, z + 10, true, EnumFacing.EAST, cell);
                }

                if (cell.east) {
                    placeStairPair(world, x + 10, y, z + 10, true, EnumFacing.EAST, cell);
                }
            }
        } else {
            for (int w = 1; w < 8; ++w) {
                for (int h = 1; h < 8; ++h) {
                    placeBlock(world, x + 4 + w, y + 9 - h, z + 11, getPassageStone(random, cell), null, cell);
                    placeBlock(world, x + 4 + w, y + 9 - h, z + 12, BASE_ROCK, null, cell);
                }
            }

            for (int w = 2; w < 7; ++w) {
                placeStairPair(world, x + 4 + w, y, z + 10, true, EnumFacing.EAST, cell);
            }
        }

        // East Passage
        if (cell.east) {
            generatePassageOpening(world, x, z, y, cell, EnumFacing.EAST, mod);

            if (mod == 0) {
                if (cell.north) {
                    placeStairPair(world, x + 10, y, z + 6, true, EnumFacing.NORTH, cell);
                }

                if (cell.south) {
                    placeStairPair(world, x + 10, y, z + 10, true, EnumFacing.NORTH, cell);
                }
            }
        } else {
            for (int w = 1; w < 8; ++w) {
                for (int h = 1; h < 8; ++h) {
                    placeBlock(world, x + 11, y + 9 - h, z + 4 + w, getPassageStone(random, cell), null, cell);
                    placeBlock(world, x + 12, y + 9 - h, z + 4 + w, BASE_ROCK, null, cell);
                }
            }

            for (int w = 2; w < 7; ++w) {
                placeStairPair(world, x + 10, y, z + 4 + w, true, EnumFacing.NORTH, cell);
            }
        }

        // West Passage
        if (cell.west) {
            generatePassageOpening(world, x, z, y, cell, EnumFacing.WEST, mod);

            if (mod == 0) {
                if (cell.north) {
                    placeStairPair(world, x + 6, y, z + 6, false, EnumFacing.NORTH, cell);
                }

                if (cell.south) {
                    placeStairPair(world, x + 6, y, z + 10, false, EnumFacing.NORTH, cell);
                }
            }
        } else {
            for (int w = 1; w < 8; ++w) {
                for (int h = 1; h < 8; ++h) {
                    placeBlock(world, x + 5, y + 9 - h, z + 4 + w, getPassageStone(random, cell), null, cell);
                    placeBlock(world, x + 4, y + 9 - h, z + 4 + w, BASE_ROCK, null, cell);
                }
            }

            for (int w = 2; w < 7; ++w) {
                placeStairPair(world, x + 6, y, z + 4 + w, false, EnumFacing.NORTH, cell);
            }
        }

        // Four-Way Intersection Decorations
        if (mod == 1) {
            // Corner Stairs
            placeStairPair(world, x + 6, y, z + 6, false, EnumFacing.NORTH, cell);
            placeStairPair(world, x + 10, y, z + 6, true, EnumFacing.NORTH, cell);
            placeStairPair(world, x + 6, y, z + 10, false, EnumFacing.NORTH, cell);
            placeStairPair(world, x + 10, y, z + 10, true, EnumFacing.NORTH, cell);
        }

        // Special Passage Variants
        switch (cell.feature) {
            case 22:
                generateCrustedPassage(world, random, x, z, y, cell);
                break;
            case 23:
                if (random.nextBoolean()) {
                    generateTaintedPassage(world, random, x, z, y);
                } else {
                    generateTaintaclePassage(world, random, x, z, y);
                }
                break;
            case 24:
                generateSpiderPassage(world, random, x, z, y);
                break;
            default:
                break;
        }
    }

    private static int getPassageStone(Random random, Cell cell) {
        return cell.feature == 21 && random.nextInt(3) == 0 ? PUNCTURE : STONE;
    }

    private static void placeStairPair(World world, int x, int y, int z, boolean alternate, EnumFacing facing, Cell cell) {
        placeBlock(world, x, y + 3, z, alternate ? STAIR_ALT : STAIR, facing, cell);
        placeBlock(world, x, y + 7, z, alternate ? STAIR_ALT_INV : STAIR_INV, facing, cell);
    }

    private static void generatePassageOpening(World world, int x, int z, int y, Cell cell, EnumFacing facing, int mod) {
        for (int w = 2; w < 9; ++w) {
            for (int h = 2; h < 9; ++h) {
                int type = PAT_CONNECT[h][w];

                if (mod == 1) {
                    if (h == 2 || h == 8 || w == 2 || w == 8) {
                        type = STONE;
                    }
                }

                if (type == 0) {
                    continue;
                }

                int blockY = y + 10 - h;

                switch (facing) {
                    case NORTH:
                        placeBlock(world, x + 3 + w, blockY, z + 5, type, facing, cell);
                        break;
                    case SOUTH:
                        placeBlock(world, x + 3 + w, blockY, z + 11, type, facing, cell);
                        break;
                    case EAST:
                        placeBlock(world, x + 11, blockY, z + 3 + w, type, facing, cell);
                        break;
                    case WEST:
                        placeBlock(world, x + 5, blockY, z + 3 + w, type, facing, cell);
                        break;
                    default:
                        break;
                }
            }
        }
    }

    // Crusted Stone Growth
    private static void generateCrustedPassage(World world, Random random, int x, int z, int y, Cell cell) {
        for (int w = -4; w <= 4; ++w) {
            for (int h = -4; h <= 4; ++h) {
                for (int j = -4; j <= 4; ++j) {
                    BlockPos pos = new BlockPos(x + 8 + w, y + 4 + h, z + 8 + j);
                    IBlockState state = world.getBlockState(pos);

                    if ((world.isAirBlock(pos) || isPassageStone(state) || state.getBlock() == TABlocks.STAIRS_ANCIENT) && random.nextBoolean()) {
                        placeBlock(world, pos.getX(), pos.getY(), pos.getZ(), CRUST, null, cell);
                    }
                }
            }
        }
    }

    private static void generateTaintaclePassage(World world, Random random, int x, int z, int y) {
        BlockPos center = new BlockPos(x + 8, y + 3, z + 8);

        int direction = random.nextBoolean() ? -1 : 1;
        BlockPos[] spawnPositions = {
                center.add(-1, 0, direction),
                center.add(1, 0, -direction)
        };

        IBlockState soil = BlocksTC.taintSoil.getDefaultState();
        IBlockState crust = BlocksTC.taintCrust.getDefaultState();
        IBlockState fibre = BlocksTC.taintFibre.getDefaultState();

        // Tainted Floors
        for (int a = -2; a <= 2; ++a) {
            for (int b = -2; b <= 2; ++b) {
                BlockPos pos = center.add(a, 0, b);
                BlockPos floor = pos.down();

                if (!world.isAirBlock(pos) || !isPassageStone(world.getBlockState(floor))) {
                    continue;
                }

                boolean spawnArea = false;

                for (BlockPos spawnPos : spawnPositions) {
                    if (pos.equals(spawnPos)) {
                        spawnArea = true;
                        break;
                    }
                }

                if (spawnArea || random.nextFloat() < 0.65F) {
                    removeDecorations(world, pos);
                    world.setBlockState(floor, soil, 2);

                    if (!spawnArea && random.nextFloat() < 0.15F) {
                        world.setBlockState(pos, crust, 2);

                        if (random.nextFloat() < 0.2F && world.isAirBlock(pos.up())) {
                            world.setBlockState(pos.up(), crust, 2);
                        }
                    }
                }
            }
        }

        // Fibrous Taint
        for (int a = -3; a <= 3; ++a) {
            for (int b = -3; b <= 3; ++b) {
                for (int c = 0; c <= 4; ++c) {
                    BlockPos pos = center.add(a, c, b);
                    boolean spawnArea = false;

                    for (BlockPos spawnPos : spawnPositions) {
                        if (pos.equals(spawnPos) || pos.equals(spawnPos.up())) {
                            spawnArea = true;
                            break;
                        }
                    }

                    if (spawnArea || !world.isAirBlock(pos) || !isAdjacentToSolidBlock(world, pos)) {
                        continue;
                    }

                    float chance = isAdjacentToTaint(world, pos) ? 2.0F / 3.0F : 0.35F;

                    if (random.nextFloat() < chance) {
                        world.setBlockState(pos, fibre, 2);
                    }
                }
            }
        }

        if (world.isRemote || world.getDifficulty() == EnumDifficulty.PEACEFUL) {
            return;
        }

        // Taintacles
        for (BlockPos pos : spawnPositions) {
            if (!world.isAirBlock(pos) || !world.isAirBlock(pos.up())) {
                continue;
            }

            removeDecorations(world, pos);
            world.setBlockState(pos.down(), soil, 2);

            EntityTaintacle taintacle = new EntityTaintacle(world);
            taintacle.setPosition(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
            taintacle.onInitialSpawn(world.getDifficultyForLocation(pos), null);
            taintacle.enablePersistence();
            world.spawnEntity(taintacle);
        }
    }

    // Fibrous Taint
    private static void generateTaintedPassage(World world, Random random, int x, int z, int y) {
        for (int w = -4; w <= 4; ++w) {
            for (int h = -3; h <= 3; ++h) {
                for (int j = -4; j <= 4; ++j) {
                    BlockPos pos = new BlockPos(x + 8 + w, y + 4 + h, z + 8 + j);

                    if (world.isAirBlock(pos) && isAdjacentToSolidBlock(world, pos) && random.nextInt(3) != 0) {
                        world.setBlockState(pos, BlocksTC.taintFibre.getDefaultState(), 2);
                    }
                }
            }
        }
    }

    // Cobwebs and Mind Spider Spawner
    private static void generateSpiderPassage(World world, Random random, int x, int z, int y) {
        for (int w = -3; w <= 3; ++w) {
            for (int h = -3; h <= 3; ++h) {
                for (int j = -3; j <= 3; ++j) {
                    BlockPos pos = new BlockPos(x + 8 + w, y + 4 + h, z + 8 + j);

                    if (world.isAirBlock(pos) && random.nextFloat() < 0.35F) {
                        world.setBlockState(pos, Blocks.WEB.getDefaultState(), 2);
                    }
                }
            }
        }

        BlockPos spawnerPos = new BlockPos(x + 8, y + 4, z + 8);
        world.setBlockState(spawnerPos, Blocks.MOB_SPAWNER.getDefaultState(), 2);
        TileEntity tile = world.getTileEntity(spawnerPos);

        if (tile instanceof TileEntityMobSpawner) {
            TileEntityMobSpawner spawner = (TileEntityMobSpawner) tile;
            spawner.getSpawnerBaseLogic().setEntityId(new ResourceLocation(Thaumcraft.MODID, "mindspider"));
            spawner.markDirty();
        }
    }

    private static boolean isAdjacentToTaint(World world, BlockPos pos) {
        for (EnumFacing facing : EnumFacing.values()) {
            IBlockState state = world.getBlockState(pos.offset(facing));

            if (state.getBlock() == BlocksTC.taintSoil || state.getBlock() == BlocksTC.taintCrust) {
                return true;
            }
        }

        return false;
    }

    private static boolean isPassageStone(IBlockState state) {
        return state.equals(ANCIENT_STONE) || state.equals(ANCIENT_ROCK) || state.equals(ELDRITCH_TILE) || state.equals(ANCIENT_DOORWAY) || state.equals(ANCIENT_LIGHT);
    }

    private static boolean isAdjacentToSolidBlock(World world, BlockPos pos) {
        for (EnumFacing facing : EnumFacing.values()) {
            BlockPos adjacent = pos.offset(facing);

            if (world.getBlockState(adjacent).getMaterial().isSolid()) {
                return true;
            }
        }

        return false;
    }
}
