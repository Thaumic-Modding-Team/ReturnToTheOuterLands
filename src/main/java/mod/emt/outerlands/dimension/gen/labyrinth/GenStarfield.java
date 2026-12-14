package mod.emt.outerlands.dimension.gen.labyrinth;

import mod.emt.outerlands.blocks.BlockStarfield;
import mod.emt.outerlands.registry.ModBlocksOL;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Set;

public final class GenStarfield extends GenCommon {
    private GenStarfield() {
    }

    public static void generate(World world, int cx, int cz, int y) {
        if (world.isRemote) {
            return;
        }

        int minX = cx * 16;
        int minZ = cz * 16;
        int maxX = minX + 15;
        int maxZ = minZ + 15;

        BlockStarfield block = ModBlocksOL.STARFIELD;
        IBlockState starfield = block.getDefaultState().withProperty(BlockStarfield.EXPOSED, false);
        Set<BlockPos> positions = new HashSet<>();

        // Outer Void Stone Layer
        for (int x = minX; x <= maxX; ++x) {
            for (int z = minZ; z <= maxZ; ++z) {
                for (int h = y - 1; h <= y + 14; ++h) {
                    BlockPos pos = new BlockPos(x, h, z);

                    if (!isReinforcement(world.getBlockState(pos))) {
                        continue;
                    }

                    for (EnumFacing facing : EnumFacing.VALUES) {
                        BlockPos adjacent = pos.offset(facing);

                        if (adjacent.getX() < minX || adjacent.getX() > maxX || adjacent.getZ() < minZ || adjacent.getZ() > maxZ) {
                            continue;
                        }

                        if (world.getBlockState(adjacent).equals(VOID_STONE) && !touchesAir(world, adjacent, cx, cz)) {
                            positions.add(adjacent);
                        }
                    }
                }
            }
        }

        // Concealed Starfield Layer
        for (BlockPos pos : positions) {
            world.setBlockState(pos, starfield, 18);
        }
    }

    private static boolean touchesAir(World world, BlockPos pos, int cx, int cz) {
        for (EnumFacing face : EnumFacing.VALUES) {
            BlockPos adjacent = pos.offset(face);
            if ((adjacent.getX() >> 4) != cx || (adjacent.getZ() >> 4) != cz || world.isOutsideBuildHeight(adjacent)) {
                continue;
            }
            if (world.isAirBlock(adjacent) || world.getBlockState(adjacent).getBlock() == ModBlocksOL.VACUUM_BLOCK) {
                return true;
            }
        }
        return false;
    }

    private static boolean isReinforcement(IBlockState state) {
        return state.equals(ANCIENT_ROCK) || state.equals(SMOOTH_ANCIENT_BRICKS);
    }
}
