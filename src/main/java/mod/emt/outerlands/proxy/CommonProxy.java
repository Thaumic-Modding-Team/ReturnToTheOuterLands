package mod.emt.outerlands.proxy;

import mod.emt.outerlands.registry.ModDimensionsOL;
import mod.emt.outerlands.world.OuterLandsWorldGenerator;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class CommonProxy {
    public void preInit() {
        ModDimensionsOL.init();
    }

    public void init() {
        GameRegistry.registerWorldGenerator(new OuterLandsWorldGenerator(), 0);
    }

    public void postInit() {
    }
}
