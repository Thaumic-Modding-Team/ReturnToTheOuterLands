package mod.emt.outerlands.proxy;

import mod.emt.outerlands.dimension.ambience.OuterLandsSoundEventHandler;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy extends CommonProxy {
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
}
