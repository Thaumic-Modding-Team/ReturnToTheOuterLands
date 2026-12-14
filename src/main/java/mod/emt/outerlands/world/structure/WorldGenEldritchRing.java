package mod.emt.outerlands.world.structure;

import mod.emt.outerlands.dimension.gen.labyrinth.GenObelisk;
import mod.emt.outerlands.dimension.gen.labyrinth.MazeHandler;
import mod.emt.outerlands.registry.ModBlocksOL;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import org.jetbrains.annotations.NotNull;
import thaumcraft.api.blocks.BlocksTC;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.IAltarBlock;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskType;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskType.ObeliskType;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType.StoneType;

import java.util.Random;

public class WorldGenEldritchRing extends WorldGenerator {
    private static final int UPDATE_FLAGS = 2;
    private static final IBlockState ANCIENT_COBBLESTONE = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.ANCIENT_COBBLESTONE);
    private static final IBlockState ELDRITCH_STONE = BlocksTC.stoneEldritchTile.getDefaultState();
    private static final IBlockState ELDRITCH_CAPSTONE = TABlocks.CAPSTONE.getDefaultState().withProperty(IObeliskType.OBELISK_TYPE, ObeliskType.ELDRITCH).withProperty(IAltarBlock.ALTAR, false);

    private static final int[][] CAPSTONE_OFFSETS = {
            {-1, -3},
            {-3, -1},
            {-3, 1},
            {-1, 3},
            {1, 3},
            {3, 1},
            {3, -1},
            {1, -3}
    };

    // TODO: Check for plant type instead
    protected boolean isValidGround(Block block) {
        return block == Blocks.STONE || block == Blocks.SAND || block == Blocks.HARDENED_CLAY || block == Blocks.GRASS || block == Blocks.GRAVEL || block == Blocks.DIRT;
    }

    public boolean locationIsValidSpawn(World world, BlockPos pos) {
        int distanceToAir = 0;

        while (!world.isAirBlock(pos.up(distanceToAir))) {
            distanceToAir++;
            if (distanceToAir > 2) {
                return false;
            }
        }

        BlockPos groundPos = pos.up(distanceToAir - 1);
        Block ground = world.getBlockState(groundPos).getBlock();
        Block above = world.getBlockState(groundPos.up()).getBlock();
        Block below = world.getBlockState(groundPos.down()).getBlock();

        if (above != Blocks.AIR) {
            return false;
        }

        if (isValidGround(ground)) {
            return true;
        }

        return (ground == Blocks.SNOW_LAYER || ground == Blocks.TALLGRASS) && isValidGround(below);
    }

    @Override
    public boolean generate(World world, @NotNull Random random, @NotNull BlockPos pos) {
        if (world.isRemote || world.provider.getDimension() != 0) {
            return false;
        }

        if (pos.getY() < 3 || pos.getY() + 7 >= world.getHeight()) {
            return false;
        }

        if (!locationIsValidSpawn(world, pos.add(-3, 0, -3)) || !locationIsValidSpawn(world, pos) || !locationIsValidSpawn(world, pos.add(3, 0, 0)) || !locationIsValidSpawn(world, pos.add(3, 0, 3)) || !locationIsValidSpawn(world, pos.add(0, 0, 3))) {
            return false;
        }

        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;
        int w = 8 + random.nextInt(5) * 2;
        int h = 8 + random.nextInt(5) * 2;

        // See if other mazes exist to prevent overlap
        if (MazeHandler.mazesInRange(world, chunkX, chunkZ, w, h)) {
            return false;
        }

        if (!MazeHandler.generateMaze(world, chunkX, chunkZ, w, h, random.nextLong())) {
            return false;
        }

        // Eldritch Ring
        generateFoundation(world, random, pos);
        generateCapstones(world, pos);

        // Central Altar and Portal
        world.setBlockState(pos, ELDRITCH_STONE, UPDATE_FLAGS);
        world.setBlockState(pos.up(), ModBlocksOL.ELDRITCH_ALTAR.getDefaultState(), UPDATE_FLAGS);
        world.setBlockState(pos.up(2), ModBlocksOL.ELDRITCH_PORTAL.getDefaultState(), UPDATE_FLAGS);

        // Eldritch Obelisk
        generateObelisk(world, pos.up(3));

        return true;
    }

    // TODO: Add Obsidian Tiles instead
    protected void generateFoundation(World world, Random random, BlockPos pos) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                for (int y = -3; y < 5; y++) {
                    BlockPos target = pos.add(x, y, z);
                    double distanceSq = x * x + y * y + z * z;
                    if (y <= 0 && distanceSq < 15.0D) {
                        IBlockState state = random.nextInt(3) == 0 ? ANCIENT_COBBLESTONE : ELDRITCH_STONE;
                        world.setBlockState(target, state, UPDATE_FLAGS);
                    } else if (y > 0) {
                        world.setBlockState(target, Blocks.AIR.getDefaultState(), UPDATE_FLAGS);
                    }
                }
            }
        }
    }

    protected void generateCapstones(World world, BlockPos pos) {
        for (int[] offset : CAPSTONE_OFFSETS) {
            BlockPos target = pos.add(offset[0], 1, offset[1]);
            world.setBlockState(target, ELDRITCH_CAPSTONE, UPDATE_FLAGS);
        }
    }

    private void generateObelisk(World world, BlockPos pos) {
        GenObelisk.generate(world, pos);
    }
}
