package mod.emt.outerlands.dimension.gen.labyrinth;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import thaumcraft.api.blocks.BlocksTC;
import thaumcraft.common.lib.utils.EntityUtils;
import thaumcraft.common.tiles.crafting.TilePedestal;
import thecodex6824.thaumicaugmentation.common.entity.EntityTAEldritchGuardian;

import java.util.Random;

public class GenKeyRoom extends GenCommon {
    public static void generateRoom(World world, Random random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;

        generateChamberA(world, random, cx, cz, y, cell);
        generateConnections(world, random, cx, cz, y, cell, 3, true);

        // Central Ancient Pedestal
        BlockPos pedestalPos = new BlockPos(x + 8, y + 2, z + 8);
        removeDecorations(world, pedestalPos);
        world.setBlockState(pedestalPos, BlocksTC.pedestalAncient.getDefaultState(), 2);

        // Randomized Key (four different types)
        TileEntity tile = world.getTileEntity(pedestalPos);
        if (tile instanceof TilePedestal) {
            TilePedestal pedestal = (TilePedestal) tile;
            pedestal.setInventorySlotContentsFromInfusion(0, cell.getLockType().getKey());
        }

        generateGuardians(world, x, y, z);
    }

    private static void generateGuardians(World world, int x, int y, int z) {
        if (world.isRemote || world.getDifficulty() == EnumDifficulty.PEACEFUL) {
            return;
        }

        int count = 2 + (world.getDifficulty() == EnumDifficulty.HARD ? 2 : world.getDifficulty() == EnumDifficulty.NORMAL ? 1 : 0);
        BlockPos home = new BlockPos(x + 8, y + 2, z + 8);

        for (int qq = 0; qq < count; ++qq) {
            EntityTAEldritchGuardian guardian = new EntityTAEldritchGuardian(world);

            double spawnX = x + 8.5D + MathHelper.getInt(world.rand, 1, 3) * MathHelper.getInt(world.rand, -1, 1);
            double spawnY = y + 3;
            double spawnZ = z + 8.5D + MathHelper.getInt(world.rand, 1, 3) * MathHelper.getInt(world.rand, -1, 1);

            guardian.setPosition(spawnX, spawnY, spawnZ);
            guardian.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(guardian)), null);
            guardian.setHomePosAndDistance(home, 16);
            world.spawnEntity(guardian);

            // Champion Guardians
            if (qq == 0 || qq == 3) {
                EntityUtils.makeChampion(guardian, true);
            }
        }
    }
}
