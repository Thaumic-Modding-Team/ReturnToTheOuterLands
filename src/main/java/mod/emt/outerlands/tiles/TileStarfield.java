package mod.emt.outerlands.tiles;

import mod.emt.outerlands.blocks.BlockStarfield;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import thecodex6824.thaumicaugmentation.api.TASounds;
import thecodex6824.thaumicaugmentation.common.tile.TileStarfieldGlass;

public class TileStarfield extends TileStarfieldGlass implements ITickable {
    private boolean isPlaying = false;
    private long startTime;

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock() || !oldState.getValue(BlockStarfield.EXPOSED).equals(newState.getValue(BlockStarfield.EXPOSED));
    }

    @Override
    public void update() {
        if(!this.world.isRemote) {
            if(!this.isPlaying) {
                this.isPlaying = true;
                this.startTime = this.world.getTotalWorldTime();
            }
            if((this.world.getTotalWorldTime() - this.startTime) % 200L == 0) {
                this.world.playSound(null, this.pos, TASounds.RIFT_MOVER_OUTPUT_LOOP, SoundCategory.BLOCKS, 0.1f, 1.0f);
            }
        }
    }
}
