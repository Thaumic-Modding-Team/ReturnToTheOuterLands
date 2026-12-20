package mod.emt.outerlands.world;

import mod.emt.outerlands.config.OuterLandsConfig;
import mod.emt.outerlands.dimension.gen.labyrinth.MazeHandler;
import mod.emt.outerlands.registry.ModDimensionsOL;
import mod.emt.outerlands.world.structure.WorldGenEldritchRing;
import mod.emt.outerlands.world.structure.WorldGenEldritchTotem;
import mod.emt.outerlands.world.structure.WorldGenHilltopStones;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import javax.annotation.Nullable;

import java.util.Random;

public class OuterLandsWorldGenerator implements IWorldGenerator {
    private final WorldGenEldritchRing eldritchObelisk = new WorldGenEldritchRing();
    private final WorldGenEldritchTotem eldritchTotem = new WorldGenEldritchTotem();
    private final WorldGenHilltopStones hilltopStones = new WorldGenHilltopStones();

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.isRemote) {
            return;
        }

        int dimension = world.provider.getDimension();

        if (dimension == ModDimensionsOL.OUTER_LANDS.getId()) {
            generateOuterLands(world, random, chunkX, chunkZ);
        } else if (dimension == 0) {
            generateSurface(world, random, chunkX, chunkZ);
        }
    }

    private void generateOuterLands(World world, Random random, int chunkX, int chunkZ) {
        MazeHandler.generateEldritch(world, random, chunkX, chunkZ);
    }

    private void generateSurface(World world, Random random, int chunkX, int chunkZ) {
        if (!world.getWorldInfo().isMapFeaturesEnabled()) {
            return;
        }

        int obeliskWeight = OuterLandsConfig.structures.eldritchObeliskWeight;
        int hilltopWeight = OuterLandsConfig.structures.hilltopStonesWeight;
        int totemWeight = OuterLandsConfig.structures.eldritchTotemWeight;

        if (obeliskWeight > 0 && random.nextInt(obeliskWeight) == 0) {
            BlockPos pos = getStructurePosition(world, random, chunkX, chunkZ, 3);

            if (pos != null && eldritchObelisk.generate(world, random, pos)) {
                return;
            }
        }

        if (hilltopWeight > 0 && random.nextInt(hilltopWeight) == 0) {
            BlockPos pos = getStructurePosition(world, random, chunkX, chunkZ, 3);

            if (pos != null && hilltopStones.generate(world, random, pos)) {
                return;
            }
        }

        if (totemWeight > 0 && random.nextInt(totemWeight) == 0) {
            BlockPos pos = getStructurePosition(world, random, chunkX, chunkZ, 1);

            if (pos != null) {
                eldritchTotem.generate(world, random, pos);
            }
        }
    }

    @Nullable
    private BlockPos getStructurePosition(World world, Random random, int chunkX, int chunkZ, int margin) {
        int range = 16 - margin * 2;
        int x = chunkX * 16 + 8 + margin + random.nextInt(range);
        int z = chunkZ * 16 + 8 + margin + random.nextInt(range);
        BlockPos spawn = world.getSpawnPoint();
        double dx = (double) x - spawn.getX();
        double dz = (double) z - spawn.getZ();

        if (dx * dx + dz * dz < OuterLandsConfig.structures.spawnDistance * OuterLandsConfig.structures.spawnDistance) {
            return null;
        }

        BlockPos pos = getSurface(world, x, z);

        if (pos == null || hasNearbyLiquid(world, pos, margin)) {
            return null;
        }

        return pos;
    }

    @Nullable
    private BlockPos getSurface(World world, int x, int z) {
        BlockPos pos = world.getHeight(new BlockPos(x, 0, z)).down();

        while (pos.getY() >= 3) {
            IBlockState state = world.getBlockState(pos);
            Block block = state.getBlock();

            if (state.getMaterial().isLiquid() || block.isLeaves(state, world, pos) || block.isWood(world, pos) || block.hasTileEntity(state)) {
                return null;
            }

            if (world.isAirBlock(pos) || block.isReplaceable(world, pos)) {
                pos = pos.down();
                continue;
            }

            if (state.isSideSolid(world, pos, EnumFacing.UP)) {
                return pos;
            }

            return null;
        }

        return null;
    }

    private boolean hasNearbyLiquid(World world, BlockPos pos, int radius) {
        int buffer = radius + 2;

        for (int x = -buffer; x <= buffer; x++) {
            for (int z = -buffer; z <= buffer; z++) {
                for (int y = -3; y <= 2; y++) {
                    if (world.getBlockState(pos.add(x, y, z)).getMaterial().isLiquid()) {
                        return true;
                    }
                }
            }
        }

        return false;
    }
}
