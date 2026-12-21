package mod.emt.outerlands.world.structure;

import mod.emt.outerlands.registry.ModBlocksOL;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class WorldGenEldritchTotem extends WorldGenerator {
    private static final int MAX_HEIGHT = 5;

    @Override
    public boolean generate(World world, @NotNull Random random, @NotNull BlockPos pos) {
        if (world.isRemote || world.provider.getDimension() != DimensionType.OVERWORLD.getId()) {
            return false;
        }

        if (pos.getY() < 60 || pos.getY() > 120 || pos.getY() + MAX_HEIGHT >= world.getHeight()) {
            return false;
        }

        if (!isValidGround(world, pos)) {
            return false;
        }

        if (containsTree(world, pos)) {
            return false;
        }

        int availableHeight = 0;

        for (int y = 1; y <= MAX_HEIGHT; y++) {
            if (!isReplaceableSpace(world, pos.up(y))) {
                break;
            }

            availableHeight++;
        }

        if (availableHeight < 2) {
            return false;
        }

        generateBase(world, pos);
        generateTotem(world, random, pos, availableHeight);
        return true;
    }

    protected void generateBase(World world, BlockPos pos) {
        world.setBlockState(pos, ModBlocksOL.OBSIDIAN_TILE.getDefaultState(), 2);
        BlockPos below = pos.down();

        if (world.getBlockState(below).getBlock() == Blocks.GRASS) {
            world.setBlockState(below, world.getBiome(pos).fillerBlock, 2);
        }
    }

    protected void generateTotem(World world, Random random, BlockPos pos, int availableHeight) {
        IBlockState totemPole = ModBlocksOL.ELDRITCH_TOTEM_POLE.getDefaultState();
        IBlockState totemHead = getRandomTotemHead(random);

        for (int y = 1; y <= availableHeight; y++) {
            BlockPos target = pos.up(y);

            if (y == availableHeight || (y > 1 && random.nextInt(4) == 0)) {
                world.setBlockState(target, totemHead, 2);
                break;
            }

            world.setBlockState(target, totemPole, 2);
        }
    }

    protected boolean containsTree(World world, BlockPos pos) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = 0; y <= MAX_HEIGHT; y++) {
                    BlockPos target = pos.add(x, y, z);
                    IBlockState state = world.getBlockState(target);
                    Block block = state.getBlock();

                    if (block.isLeaves(state, world, target) || block.isWood(world, target)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    static boolean isValidGround(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();

        return !isProtectedBlock(world, pos) && !block.isReplaceable(world, pos) && state.isSideSolid(world, pos, EnumFacing.UP) && isReplaceableSpace(world, pos.up());
    }

    static boolean isProtectedBlock(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();

        return state.getMaterial().isLiquid() || block.isLeaves(state, world, pos) || block.isWood(world, pos) || block.hasTileEntity(state) || state.getBlockHardness(world, pos) < 0.0F;
    }

    static boolean isReplaceableSpace(World world, BlockPos pos) {
        if (isProtectedBlock(world, pos)) {
            return false;
        }

        IBlockState state = world.getBlockState(pos);
        return world.isAirBlock(pos) || state.getBlock().isReplaceable(world, pos);
    }

    static IBlockState getRandomTotemHead(Random random) {
        switch (random.nextInt(4)) {
            case 0:
                return ModBlocksOL.ELDRITCH_TOTEM_DEITY.getDefaultState();
            case 1:
                return ModBlocksOL.ELDRITCH_TOTEM_GUARDIAN.getDefaultState();
            case 2:
                return ModBlocksOL.ELDRITCH_TOTEM_WISDOM.getDefaultState();
            default:
                return ModBlocksOL.ELDRITCH_TOTEM_WRATH.getDefaultState();
        }
    }
}
