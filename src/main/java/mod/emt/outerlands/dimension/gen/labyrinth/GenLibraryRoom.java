package mod.emt.outerlands.dimension.gen.labyrinth;

import net.minecraft.block.BlockSlab;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import thaumcraft.api.blocks.BlocksTC;

import java.util.Random;

// TODO: Make a non-decorative glyph block that always drops curios when broken
public class GenLibraryRoom extends GenCommon {
    public static void generateRoom(World world, Random random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;

        generateChamberB(world, random, cx, cz, y, cell);
        IBlockState lowerSlab = BlocksTC.slabAncient.getDefaultState().withProperty(BlockSlab.HALF, BlockSlab.EnumBlockHalf.BOTTOM);
        IBlockState upperSlab = lowerSlab.withProperty(BlockSlab.HALF, BlockSlab.EnumBlockHalf.TOP);

        // Lower Corner Formations
        generateFormation(world, x + 5, y + 4, z + 5, lowerSlab, false);
        generateFormation(world, x + 5, y + 4, z + 11, lowerSlab, false);
        generateFormation(world, x + 11, y + 4, z + 5, lowerSlab, false);
        generateFormation(world, x + 11, y + 4, z + 11, lowerSlab, false);

        // Upper Corner Formations
        generateFormation(world, x + 5, y + 7, z + 5, upperSlab, true);
        generateFormation(world, x + 5, y + 7, z + 11, upperSlab, true);
        generateFormation(world, x + 11, y + 7, z + 5, upperSlab, true);
        generateFormation(world, x + 11, y + 7, z + 11, upperSlab, true);

        // Central Lower Formation
        placeDecorativeBlock(world, new BlockPos(x + 8, y + 2, z + 8), ANCIENT_RUNES);
        generateFormation(world, x + 8, y + 3, z + 8, lowerSlab, false);

        // Central Upper Formation
        placeDecorativeBlock(world, new BlockPos(x + 8, y + 9, z + 8), ANCIENT_RUNES);
        generateFormation(world, x + 8, y + 8, z + 8, upperSlab, true);
        generateConnections(world, random, cx, cz, y, cell, 3, true);
    }

    private static void generateFormation(World world, int x, int y, int z, IBlockState slab, boolean inverted) {
        BlockPos pos = new BlockPos(x, y, z);
        placeDecorativeBlock(world, pos, ANCIENT_GLYPHS);
        placeDecorativeBlock(world, inverted ? pos.down() : pos.up(), slab);
    }

    private static void placeDecorativeBlock(World world, BlockPos pos, IBlockState state) {
        removeDecorations(world, pos);
        world.setBlockState(pos, state, 2);
    }
}
