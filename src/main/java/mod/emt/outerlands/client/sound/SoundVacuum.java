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
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Objects;

@SideOnly(Side.CLIENT)
public class SoundVacuum extends MovingSound {
    private static final float maxVolume = 3.0F;
    private static final float fadeSpeed = maxVolume / 40.0F;
    public static final double soundRangeSqrd = 24.0D * 24.0D;

    private World world;

    public SoundVacuum(World world, BlockPos pos, SoundEvent sound) {
        super(sound, SoundCategory.AMBIENT);
        this.setWorld(world);
        this.xPosF = pos.getX() + 0.5F;
        this.yPosF = pos.getY() + 0.5F;
        this.zPosF = pos.getZ() + 0.5F;
        this.repeat = true;
        this.repeatDelay = 0;
        this.volume = 0.01F;
        this.pitch = 1.0F;
        this.attenuationType = AttenuationType.LINEAR;
    }

    @Override
    public void update() {
        Minecraft mc = Minecraft.getMinecraft();

        if (this.world == null || mc.world != this.world || mc.player == null) {
            mc.getSoundHandler().stopSound(this);
            this.donePlaying = true;
            return;
        }

        BlockPos pos = this.getPos();
        double distance = mc.player.getDistanceSqToCenter(pos);
        boolean active = isValidSource() && distance < soundRangeSqrd;
        float targetVolume = active ? maxVolume : 0.0F;

        if (this.volume < targetVolume) {
            this.volume = Math.min(targetVolume, this.volume + fadeSpeed);
        } else if (this.volume > targetVolume) {
            this.volume = Math.max(targetVolume, this.volume - fadeSpeed);
        }

        if (!active || this.volume <= 0.0F) {
            mc.getSoundHandler().stopSound(this);
            this.donePlaying = true;
        }
    }

    public boolean isValidSource() {
        BlockPos pos = this.getPos();
        if (!this.world.isBlockLoaded(pos)) {
            return false;
        }

        IBlockState state = this.world.getBlockState(pos);

        if (state.getBlock() == ModBlocksOL.STARFIELD) {
            return state.getValue(BlockStarfield.EXPOSED);
        }

        return state.getBlock() instanceof BlockVacuum && state.getValue(BlockVacuum.SPREAD) == 0;
    }

    public BlockPos getPos() {
        return new BlockPos(this.xPosF, this.yPosF, this.zPosF);
    }

    public World getWorld() {
        return this.world;
    }

    public void setWorld(World world) {
        this.world = world;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof SoundVacuum))
            return false;
        SoundVacuum that = (SoundVacuum) object;
        return Objects.equals(getPos(), that.getPos());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getPos());
    }
}