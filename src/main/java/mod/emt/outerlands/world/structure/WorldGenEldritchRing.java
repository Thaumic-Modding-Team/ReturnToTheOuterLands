package mod.emt.outerlands.world.structure;

import mod.emt.outerlands.dimension.gen.labyrinth.GenObelisk;
import mod.emt.outerlands.dimension.gen.labyrinth.MazeHandler;
import mod.emt.outerlands.registry.ModBlocksOL;
import mod.emt.outerlands.tiles.TileEldritchAltar;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import org.jetbrains.annotations.NotNull;
import thaumcraft.api.blocks.BlocksTC;
import thaumcraft.common.tiles.misc.TileBanner;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.IAltarBlock;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskType.ObeliskType;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskType;

import java.util.Random;

public class WorldGenEldritchRing extends WorldGenerator {
    private static final int DEPTH = 3;
    private static final int MAX_HEIGHT = 7;
    private static final int RADIUS = 3;

    private static final IBlockState ELDRITCH_CAPSTONE = TABlocks.CAPSTONE.getDefaultState().withProperty(IObeliskType.OBELISK_TYPE, ObeliskType.ELDRITCH).withProperty(IAltarBlock.ALTAR, false);
    private static final IBlockState OBSIDIAN = Blocks.OBSIDIAN.getDefaultState();
    private static final IBlockState OBSIDIAN_TILE = ModBlocksOL.OBSIDIAN_TILE.getDefaultState();

    public enum GenerationResult {
        SUCCESS,
        INVALID_TERRAIN,
        MAZE_UNAVAILABLE
    }

    private static final int[][] CAPSTONE_OFFSETS = {
            {-1, -3},
            {-3, -1},
            {-3,  1},
            {-1,  3},
            {1, 3},
            {3, 1},
            {3, -1},
            {1, -3}
    };

    private static final int[][] GROUND_CHECK_OFFSETS = {
            {0, 0},
            {-2, -2},
            {-2,  2},
            {2, -2},
            {2, 2},
            {-3,  0},
            {3, 0},
            {0, -3},
            {0, 3}
    };

    @Override
    public boolean generate(@NotNull World world, @NotNull Random random, @NotNull BlockPos pos) {
        return generateWithResult(world, random, pos) == GenerationResult.SUCCESS;
    }

    public GenerationResult generateWithResult(World world, Random random, BlockPos pos) {
        if (world.isRemote || world.provider.getDimension() != 0) {
            return GenerationResult.INVALID_TERRAIN;
        }

        if (pos.getY() < DEPTH || pos.getY() + MAX_HEIGHT >= world.getHeight()) {
            return GenerationResult.INVALID_TERRAIN;
        }

        if (!isValidSpawnArea(world, pos)) {
            return GenerationResult.INVALID_TERRAIN;
        }

        if (!generateMaze(world, random, pos)) {
            return GenerationResult.MAZE_UNAVAILABLE;
        }

        generateFoundation(world, random, pos);
        generateCapstones(world, pos);
        generateAltar(world, pos);
        generateObelisk(world, pos.up(3));
        generateVariant(world, random, pos);

        return GenerationResult.SUCCESS;
    }

    protected boolean isValidSpawnArea(World world, BlockPos pos) {
        for (int[] offset : GROUND_CHECK_OFFSETS) {
            if (!locationIsValidSpawn(world, pos.add(offset[0], 0, offset[1]))) {
                return false;
            }
        }

        return hasValidClearance(world, pos);
    }

    public boolean locationIsValidSpawn(World world, BlockPos pos) {
        int distanceToAir = 0;

        while (!world.isAirBlock(pos.up(distanceToAir))) {
            if (++distanceToAir > 2) {
                return false;
            }
        }

        BlockPos groundPos = pos.up(distanceToAir - 1);
        IBlockState ground = world.getBlockState(groundPos);

        if (isValidGround(world, groundPos)) {
            return true;
        }

        return ground.getBlock().isReplaceable(world, groundPos) && isValidGround(world, groundPos.down());
    }

    protected boolean isValidGround(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        return !block.isReplaceable(world, pos) && !state.getMaterial().isLiquid() && !block.isLeaves(state, world, pos) && !block.isWood(world, pos) && !block.hasTileEntity(state) && state.isSideSolid(world, pos, EnumFacing.UP);
    }

    protected boolean hasValidClearance(World world, BlockPos pos) {
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                for (int y = 1; y <= 4; y++) {
                    BlockPos target = pos.add(x, y, z);
                    IBlockState state = world.getBlockState(target);
                    Block block = state.getBlock();

                    if (state.getMaterial().isLiquid() || block.hasTileEntity(state) || block.isWood(world, target) || block.isLeaves(state, world, target)) {
                        return false;
                    }

                    if (y == 1 && isValidGround(world, target)) {
                        continue;
                    }

                    if (!world.isAirBlock(target) && !block.isReplaceable(world, target)) {
                        return false;
                    }
                }
            }
        }

        for (int y = 5; y <= MAX_HEIGHT; y++) {
            BlockPos target = pos.up(y);

            if (!world.isAirBlock(target)) {
                return false;
            }
        }

        return true;
    }

    protected boolean generateMaze(World world, Random random, BlockPos pos) {
        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;
        int w = 8 + random.nextInt(5) * 2;
        int h = 8 + random.nextInt(5) * 2;

        if (MazeHandler.mazesInRange(world, chunkX, chunkZ, w, h)) {
            return false;
        }

        return MazeHandler.generateMaze(world, chunkX, chunkZ, w, h, random.nextLong());
    }

    protected void generateFoundation(World world, Random random, BlockPos pos) {
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                for (int y = -DEPTH; y <= 4; y++) {
                    BlockPos target = pos.add(x, y, z);

                    if (y <= 0 && x * x + y * y + z * z < 15) {
                        IBlockState state = random.nextInt(3) == 0 ? OBSIDIAN_TILE : OBSIDIAN;
                        world.setBlockState(target, state, 2);
                    } else if (y > 0 && !world.isAirBlock(target)) {
                        world.setBlockState(target, Blocks.AIR.getDefaultState(), 2);
                    }
                }
            }
        }
    }

    protected void generateCapstones(World world, BlockPos pos) {
        for (int[] offset : CAPSTONE_OFFSETS) {
            BlockPos target = pos.add(offset[0], 1, offset[1]);
            world.setBlockState(target, ELDRITCH_CAPSTONE, 2);
        }
    }

    protected void generateAltar(World world, BlockPos pos) {
        world.setBlockState(pos, OBSIDIAN, 2);
        world.setBlockState(pos.up(), ModBlocksOL.ELDRITCH_ALTAR.getDefaultState(), 2);
        world.setBlockState(pos.up(2), ModBlocksOL.ELDRITCH_PORTAL.getDefaultState(), 2);
    }

    private void generateObelisk(World world, BlockPos pos) {
        GenObelisk.generate(world, pos);
    }

    protected void generateVariant(World world, Random random, BlockPos pos) {
        TileEntity tile = world.getTileEntity(pos.up());
        if (!(tile instanceof TileEldritchAltar)) {
            return;
        }

        TileEldritchAltar altar = (TileEldritchAltar) tile;
        if (random.nextInt(5) == 0) {
            altar.setSpawnType(TileEldritchAltar.SPAWN_TYPE_CRIMSON);
            generateCrimsonBanners(world, pos);
        } else {
            altar.setSpawnType(TileEldritchAltar.SPAWN_TYPE_ELDRITCH);
        }

        altar.setSpawner(true);
    }

    protected void generateCrimsonBanners(World world, BlockPos pos) {
        for (EnumFacing facing : EnumFacing.HORIZONTALS) {
            BlockPos target = pos.offset(facing, RADIUS).up();
            world.setBlockState(target, BlocksTC.bannerCrimsonCult.getDefaultState(), 2);
            TileEntity tile = world.getTileEntity(target);

            if (tile instanceof TileBanner) {
                TileBanner banner = (TileBanner) tile;
                banner.setBannerFacing((byte) (facing.getHorizontalIndex() * 4));
                banner.markDirty();
            }
        }
    }
}
