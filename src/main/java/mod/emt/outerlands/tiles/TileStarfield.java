package mod.emt.outerlands.tiles;

import mod.emt.outerlands.blocks.BlockStarfield;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import thecodex6824.thaumicaugmentation.api.TASounds;
import thecodex6824.thaumicaugmentation.common.tile.TileStarfieldGlass;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

public class TileStarfield extends TileStarfieldGlass implements ITickable {
    private static final Map<World, Map<BlockPos, Long>> SOUND_COOLDOWN = new WeakHashMap<>();

    private boolean isPlaying = false;
    private long startTime;

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock() || !oldState.getValue(BlockStarfield.EXPOSED).equals(newState.getValue(BlockStarfield.EXPOSED));
    }

    @Override
    public void update() {
        if (!this.world.isRemote) {
            long time = this.world.getTotalWorldTime();

            if (!this.isPlaying || time - this.startTime >= 200L) {
                if (this.world.playerEntities.stream().noneMatch(player -> player.isEntityAlive() && player.getDistanceSq(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D, this.pos.getZ() + 0.5D) <= 16.0D * 16.0D)) {
                    return;
                }

                Map<BlockPos, Long> cooldown = SOUND_COOLDOWN.computeIfAbsent(this.world, world -> new HashMap<>());
                cooldown.entrySet().removeIf(entry -> time - entry.getValue() >= 200L);

                for (BlockPos soundPos : cooldown.keySet()) {
                    if (soundPos.distanceSq(this.pos) <= 16 * 16) {
                        return;
                    }
                }

                this.world.playSound(null, this.pos, TASounds.RIFT_MOVER_OUTPUT_LOOP, SoundCategory.BLOCKS, 1.0F, 1.0F);
                cooldown.put(this.pos.toImmutable(), time);

                this.isPlaying = true;
                this.startTime = time;
            }
        }
    }
}
