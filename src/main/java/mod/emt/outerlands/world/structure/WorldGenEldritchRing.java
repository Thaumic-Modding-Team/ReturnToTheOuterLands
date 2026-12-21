package mod.emt.outerlands.world.structure;

import mod.emt.outerlands.config.OuterLandsConfig;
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
import net.minecraft.world.DimensionType;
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

    @Override
    public boolean generate(@NotNull World world, @NotNull Random random, @NotNull BlockPos pos) {
        return generateWithResult(world, random, pos) == GenerationResult.SUCCESS;
    }

    public GenerationResult generateWithResult(World world, Random random, BlockPos pos) {
        if (world.isRemote || world.provider.getDimension() != DimensionType.OVERWORLD.getId()) {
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
        int buffer = RADIUS + 2;

        for (int x = -buffer; x <= buffer; x++) {
            for (int z = -buffer; z <= buffer; z++) {
                for (int y = -DEPTH; y <= 2; y++) {
                    BlockPos target = pos.add(x, y, z);

                    if (world.getBlockState(target).getMaterial().isLiquid()) {
                        return false;
                    }
                }

                if (Math.abs(x) <= RADIUS && Math.abs(z) <= RADIUS) {
                    if (!locationIsValidSpawn(world, pos.add(x, 0, z))) {
                        return false;
                    }
                }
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
        return !WorldGenEldritchTotem.isProtectedBlock(world, pos) && !block.isReplaceable(world, pos) && state.isSideSolid(world, pos, EnumFacing.UP);
    }

    protected boolean hasValidClearance(World world, BlockPos pos) {
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                for (int y = -DEPTH; y <= 4; y++) {
                    BlockPos target = pos.add(x, y, z);

                    if (y <= 0) {
                        if (x * x + y * y + z * z < 15 && WorldGenEldritchTotem.isProtectedBlock(world, target)) {
                            return false;
                        }

                        continue;
                    }

                    if (y == 1 && isValidGround(world, target)) {
                        continue;
                    }

                    if (!WorldGenEldritchTotem.isReplaceableSpace(world, target)) {
                        return false;
                    }
                }
            }
        }

        for (int y = 5; y <= MAX_HEIGHT; y++) {
            if (!world.isAirBlock(pos.up(y))) {
                return false;
            }
        }

        return true;
    }

    protected boolean generateMaze(World world, Random random, BlockPos pos) {
        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;

        // Maze size from obelisks
        int min = OuterLandsConfig.settings.minMazeSize;
        int max = OuterLandsConfig.settings.maxMazeSize;

        if (min % 2 == 0) {
            min++;
        }

        if (max % 2 == 0) {
            max--;
        }

        max = Math.max(min, max);
        int range = (max - min) / 2 + 1;
        int w = min + random.nextInt(range) * 2;
        int h = min + random.nextInt(range) * 2;

        if (MazeHandler.mazesInRange(world, chunkX, chunkZ, w / 2 + 1, h / 2 + 1)) {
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
        if (random.nextDouble() < OuterLandsConfig.obelisk.crimsonCultChance) {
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
