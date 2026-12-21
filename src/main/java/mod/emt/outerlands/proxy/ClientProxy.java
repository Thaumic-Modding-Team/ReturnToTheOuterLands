package mod.emt.outerlands.proxy;

import mod.emt.outerlands.dimension.ambience.OuterLandsSoundEventHandler;

public class ClientProxy extends CommonProxy {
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
}