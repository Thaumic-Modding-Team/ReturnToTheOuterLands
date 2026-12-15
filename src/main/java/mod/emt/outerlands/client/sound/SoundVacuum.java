package mod.emt.outerlands.client.sound;

import mod.emt.outerlands.blocks.BlockStarfield;
import mod.emt.outerlands.blocks.BlockVacuum;
import mod.emt.outerlands.registry.ModBlocksOL;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SoundVacuum extends MovingSound {
    private static final float maxVolume = 3.0F;
    private static final float fadeSpeed = maxVolume / 40.0F;
    public static final double soundRange = 24.0D * 24.0D;

    private final World world;
    private final BlockPos pos;

    public SoundVacuum(World world, BlockPos pos, SoundEvent sound) {
        super(sound, SoundCategory.AMBIENT);
        this.world = world;
        this.pos = pos.toImmutable();
        this.repeat = true;
        this.repeatDelay = 0;
        this.volume = 0.01F;
        this.pitch = 1.0F;
        this.attenuationType = AttenuationType.LINEAR;
        this.xPosF = pos.getX() + 0.5F;
        this.yPosF = pos.getY() + 0.5F;
        this.zPosF = pos.getZ() + 0.5F;
    }

    @Override
    public void update() {
        Minecraft mc = Minecraft.getMinecraft();

        if (mc.world != this.world || mc.player == null) {
            this.donePlaying = true;
            return;
        }

        double distance = mc.player.getDistanceSqToCenter(this.pos);
        boolean active = isValidSource() && distance < soundRange;
        float targetVolume = active ? maxVolume : 0.0F;

        if (this.volume < targetVolume) {
            this.volume = Math.min(targetVolume, this.volume + fadeSpeed);
        } else if (this.volume > targetVolume) {
            this.volume = Math.max(targetVolume, this.volume - fadeSpeed);
        }

        if (!active && this.volume <= 0.0F) {
            this.donePlaying = true;
        }
    }

    public boolean isValidSource() {
        if (!this.world.isBlockLoaded(this.pos)) {
            return false;
        }

        IBlockState state = this.world.getBlockState(this.pos);

        if (state.getBlock() == ModBlocksOL.STARFIELD) {
            return state.getValue(BlockStarfield.EXPOSED);
        }

        return state.getBlock() instanceof BlockVacuum && state.getValue(BlockVacuum.SPREAD) == 0;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public World getWorld() {
        return this.world;
    }
}