package mod.emt.outerlands.tiles;

import mod.emt.outerlands.blocks.BlockStarfield;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import thecodex6824.thaumicaugmentation.common.tile.TileStarfieldGlass;

public class TileStarfield extends TileStarfieldGlass {
    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock() || !oldState.getValue(BlockStarfield.EXPOSED).equals(newState.getValue(BlockStarfield.EXPOSED));
    }
}
