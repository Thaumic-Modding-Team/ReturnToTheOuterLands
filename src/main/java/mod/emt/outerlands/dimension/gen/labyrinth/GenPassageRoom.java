package mod.emt.outerlands.dimension.gen.labyrinth;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import thaumcraft.api.blocks.BlocksTC;
import thaumcraft.common.entities.monster.cult.EntityCultistPortalLesser;
import thaumcraft.common.entities.monster.tainted.EntityTaintacle;
import thaumcraft.common.lib.utils.EntityUtils;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.IUrnType;
import thecodex6824.thaumicaugmentation.api.block.property.IUrnType.UrnType;
import thecodex6824.thaumicaugmentation.common.entity.EntityTAEldritchGuardian;

import java.util.Random;

public class GenPassageRoom extends GenCommon {
    public static void generateRoom(World world, Random random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;

        if (random.nextBoolean()) {
            generateChamberA(world, random, cx, cz, y, cell);
        } else {
            generateChamberB(world, random, cx, cz, y, cell);
        }

        generateConnections(world, random, cx, cz, y, cell, 3, true);

        int feature = random.nextInt(8);
        switch (feature) {
            case 0:
                generateTaintedRoom(world, random, x, y, z);
                break;
            case 1:
                generateMiniBossGuardians(world, random, x, y, z);
                break;
            case 2:
                genObelisk(world, new BlockPos(x + 8, y + 4, z + 8));
                break;
            case 3:
            case 4:
            case 5:
                generateLiquidPool(world, random, x, y, z);
                break;
            case 6:
                generateMiniBossPortal(world, random, x, y, z);
                break;
            default:
                break;
        }
    }

    private static void generateTaintedRoom(World world, Random random, int x, int y, int z) {
        BlockPos center = new BlockPos(x + 8, y + 2, z + 8);

        int direction = random.nextBoolean() ? -1 : 1;
        BlockPos[] spawnPositions = {
                center.add(-2, 0, direction),
                center.add(2, 0, direction),
                center.add(0, 0, -direction)
        };

        IBlockState soil = BlocksTC.taintSoil.getDefaultState();
        IBlockState crust = BlocksTC.taintCrust.getDefaultState();
        IBlockState fibre = BlocksTC.taintFibre.getDefaultState();

        // Tainted Floors
        for (int a = -2; a <= 2; ++a) {
            for (int b = -2; b <= 2; ++b) {
                BlockPos pos = center.add(a, 0, b);
                BlockPos floor = pos.down();
                boolean spawnArea = false;

                for (BlockPos spawnPos : spawnPositions) {
                    if (pos.equals(spawnPos)) {
                        spawnArea = true;
                        break;
                    }
                }

                if (!spawnArea && (a * a + b * b > 5 || random.nextFloat() < 0.25F)) {
                    continue;
                }

                removeDecorations(world, pos);
                world.setBlockState(floor, soil, 2);

                if (!spawnArea && world.isAirBlock(pos) && random.nextFloat() < 0.15F) {
                    world.setBlockState(pos, crust, 2);

                    if (random.nextFloat() < 0.2F && world.isAirBlock(pos.up())) {
                        world.setBlockState(pos.up(), crust, 2);
                    }
                }
            }
        }

        // Fibrous Taint
        for (int a = -5; a <= 5; ++a) {
            for (int b = -5; b <= 5; ++b) {
                for (int c = 0; c <= 8; ++c) {
                    BlockPos pos = center.add(a, c, b);
                    boolean spawnArea = false;

                    for (BlockPos spawnPos : spawnPositions) {
                        if (pos.equals(spawnPos) || pos.equals(spawnPos.up())) {
                            spawnArea = true;
                            break;
                        }
                    }

                    if (spawnArea || !world.isAirBlock(pos)) {
                        continue;
                    }

                    boolean adjacentToTaint = isAdjacentToTaint(world, pos);
                    if (!adjacentToTaint && !hasTaintSurface(world, pos)) {
                        continue;
                    }

                    float chance = adjacentToTaint ? 2.0F / 3.0F : 0.25F;
                    if (random.nextFloat() < chance) {
                        world.setBlockState(pos, fibre, 2);
                    }
                }
            }
        }

        if (world.isRemote || world.getDifficulty() == EnumDifficulty.PEACEFUL) {
            return;
        }

        // Champion Taintacles
        for (BlockPos pos : spawnPositions) {
            if (!world.isAirBlock(pos) || !world.isAirBlock(pos.up())) {
                continue;
            }

            removeDecorations(world, pos);
            world.setBlockState(pos.down(), soil, 2);
            EntityTaintacle taintacle = new EntityTaintacle(world);
            taintacle.setPosition(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
            taintacle.onInitialSpawn(world.getDifficultyForLocation(pos), null);
            EntityUtils.makeChampion(taintacle, true);
            taintacle.enablePersistence();
            world.spawnEntity(taintacle);
        }
    }

    private static boolean hasTaintSurface(World world, BlockPos pos) {
        for (EnumFacing facing : EnumFacing.values()) {
            if (facing == EnumFacing.DOWN) {
                continue;
            }

            BlockPos adjacent = pos.offset(facing);

            if (world.getBlockState(adjacent).isSideSolid(world, adjacent, facing.getOpposite())) {
                return true;
            }
        }

        return false;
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

    private static void generateLiquidPool(World world, Random random, int x, int y, int z) {
        int q = random.nextInt(4);
        IBlockState liquid;

        switch (q) {
            case 0:
                liquid = Blocks.LAVA.getDefaultState();
                break;
            case 1:
                liquid = BlocksTC.liquidDeath.getDefaultState();
                break;
            case 2:
                liquid = BlocksTC.purifyingFluid.getDefaultState();
                break;
            default:
                liquid = Blocks.WATER.getDefaultState();
                break;
        }

        // Central 3x3 Liquid Pool
        for (int qq = -1; qq <= 1; ++qq) {
            for (int ww = -1; ww <= 1; ++ww) {
                BlockPos pos = new BlockPos(x + 8 + qq, y + 1, z + 8 + ww);
                removeDecorations(world, pos);
                world.setBlockState(pos, liquid, 2);
            }
        }
    }

    private static void generateMiniBossPortal(World world, Random random, int x, int y, int z) {
        if (world.isRemote || world.getDifficulty() == EnumDifficulty.PEACEFUL) {
            return;
        }

        EntityCultistPortalLesser portal = new EntityCultistPortalLesser(world);
        portal.setPosition(x + 8.5D, y + 2, z + 8.5D);
        portal.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(portal)), null);
        world.spawnEntity(portal);
    }

    private static void generateMiniBossGuardians(World world, Random random, int x, int y, int z) {
        if (world.isRemote) {
            return;
        }

        int count = 1 + (world.getDifficulty() == EnumDifficulty.HARD ? 2 : world.getDifficulty() == EnumDifficulty.NORMAL ? 1 : 0);

        // Eldritch Obelisk Chance
        if (random.nextFloat() < count / 10.0F) {
            genObelisk(world, new BlockPos(x + 8, y + 4, z + 8));
        }

        // Rare Loot Urn in the center
        BlockPos urnPos = new BlockPos(x + 8, y + 2, z + 8);
        removeDecorations(world, urnPos);
        world.setBlockState(urnPos, TABlocks.URN.getDefaultState().withProperty(IUrnType.URN_TYPE, UrnType.URN_RARE), 2);

        if (world.getDifficulty() == EnumDifficulty.PEACEFUL) {
            return;
        }

        // Eldritch Guardians
        for (int qq = 0; qq < count; ++qq) {
            EntityTAEldritchGuardian guardian = new EntityTAEldritchGuardian(world);

            double spawnX = x + 8.5D + MathHelper.getInt(world.rand, 1, 3) * MathHelper.getInt(world.rand, -1, 1);
            double spawnY = y + 3;
            double spawnZ = z + 8.5D + MathHelper.getInt(world.rand, 1, 3) * MathHelper.getInt(world.rand, -1, 1);

            guardian.setPosition(spawnX, spawnY, spawnZ);
            guardian.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(guardian)), null);
            guardian.setHomePosAndDistance(new BlockPos(x + 8, y + 2, z + 8), 16);
            world.spawnEntity(guardian);

            if (qq == 0) {
                EntityUtils.makeChampion(guardian, true);
            }
        }
    }
}
