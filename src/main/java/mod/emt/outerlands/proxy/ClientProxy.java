package mod.emt.outerlands.proxy;

import mod.emt.outerlands.client.sound.SoundVacuum;
import mod.emt.outerlands.dimension.ambience.OuterLandsSoundEventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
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
        OuterLandsSoundEventHandler.init();
    }

    @Override
    public void postInit() {
        super.postInit();
    }

    @Override
    public void playVacuumSound(World world, BlockPos pos) {
        //TODO: See if this can just be moved to the vacuum block.
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world != world) {
            return;
        }

        SoundVacuum soundVacuum = new SoundVacuum(world, pos, TASounds.RIFT_MOVER_OUTPUT_LOOP);
        SoundHandler handler = mc.getSoundHandler();

        if (!handler.isSoundPlaying(soundVacuum) && soundVacuum.isValidSource()) {
            //TODO: Sporadic crash caused by this method call
            try {
                handler.playSound(soundVacuum);
            } catch (Exception ignored) {}
        }
    }
}