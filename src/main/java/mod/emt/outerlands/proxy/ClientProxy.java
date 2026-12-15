package mod.emt.outerlands.proxy;

import mod.emt.outerlands.client.sound.SoundVacuum;
import mod.emt.outerlands.dimension.ambience.OuterLandsSoundEventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import thecodex6824.thaumicaugmentation.api.TASounds;

public class ClientProxy extends CommonProxy {
    private SoundVacuum vacuumSound;

    @Override
    public void preInit() {
        super.preInit();
    }

    @Override
    public void init() {
        super.init();
        MinecraftForge.EVENT_BUS.register(new OuterLandsSoundEventHandler());
        OuterLandsSoundEventHandler.init();
    }

    @Override
    public void postInit() {
        super.postInit();
    }

    @Override
    public void playVacuumSound(World world, BlockPos pos) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world != world || !world.isBlockLoaded(pos)) {
            return;
        }

        SoundHandler handler = mc.getSoundHandler();
        if (this.vacuumSound != null) {
            if (this.vacuumSound.getWorld() != world || this.vacuumSound.isDonePlaying() || !handler.isSoundPlaying(this.vacuumSound)) {
                handler.stopSound(this.vacuumSound);
                this.vacuumSound = null;
            }
        }

        if (mc.player.getDistanceSqToCenter(pos) >= SoundVacuum.soundRange) {
            return;
        }

        if (this.vacuumSound != null) {
            return;
        }

        SoundVacuum sound = new SoundVacuum(world, pos, TASounds.RIFT_MOVER_OUTPUT_LOOP);
        if (!sound.isValidSource()) {
            return;
        }

        this.vacuumSound = sound;
        handler.playSound(sound);
    }
}