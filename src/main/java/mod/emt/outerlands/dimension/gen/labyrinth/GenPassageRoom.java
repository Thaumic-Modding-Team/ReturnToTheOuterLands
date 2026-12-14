package mod.emt.outerlands.dimension.gen.labyrinth;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidBase;
import thaumcraft.api.blocks.BlocksTC;
import thaumcraft.common.entities.monster.cult.EntityCultistPortalLesser;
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

    // TODO: See if taint dust actually does spawn properly, otherwise it's a leftover from 1.8.9
    private static void generateTaintedRoom(World world, Random random, int x, int y, int z) {
        if (BlocksTC.taintDust == null) {
            return;
        }

        IBlockState taintDust = BlocksTC.taintDust.getDefaultState();

        if (taintDust.getPropertyKeys().contains(BlockFluidBase.LEVEL)) {
            taintDust = taintDust.withProperty(BlockFluidBase.LEVEL, 3);
        }

        // Falling dust
        for (int qq = 0; qq < 16; ++qq) {
            BlockPos pos = new BlockPos(x + 8 + MathHelper.getInt(world.rand, -3, 3), y + 2 + qq / 2, z + 8 + MathHelper.getInt(world.rand, -3, 3));
            removeDecorations(world, pos);
            world.setBlockState(pos, taintDust, 2);
        }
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

    // TODO: Maybe a Giant Taint Seed variant of the room?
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
