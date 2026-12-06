package mod.emt.outerlands.world;

import mod.emt.outerlands.world.structure.WorldGenEldritchRing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

// TODO: Unfinished, needs to be finalized when the actual labyrinth is implemented
public class OuterLandsWorldGenerator implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.isRemote) {
            return;
        }

        if (world.provider.getDimension() == 0) {
            generateSurface(world, random, chunkX, chunkZ);
        }
    }

    private void generateSurface(World world, Random random, int chunkX, int chunkZ) {
        if (world.getWorldType() == WorldType.FLAT || !world.getWorldInfo().isMapFeaturesEnabled() || random.nextInt(66) != 0) {
            return;
        }

        int x = chunkX * 16 + random.nextInt(16);
        int z = chunkZ * 16 + random.nextInt(16);

        BlockPos pos = world.getHeight(new BlockPos(x, 0, z)).down();
        if (pos.getY() < 3 || pos.getY() + 7 >= world.getHeight()) {
            return;
        }

        WorldGenEldritchRing ring = new WorldGenEldritchRing();
        ring.generate(world, random, pos);
    }
}