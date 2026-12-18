package mod.emt.outerlands.proxy;

import mod.emt.outerlands.network.PacketHandler;
import mod.emt.outerlands.registry.ModBossRoomsOL;
import mod.emt.outerlands.registry.ModDimensionsOL;
import mod.emt.outerlands.world.OuterLandsWorldGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class CommonProxy {
    public void preInit() {
        ModDimensionsOL.init();
        PacketHandler.init();
    }

    public void init() {
        ModBossRoomsOL.registerBossRooms();
        GameRegistry.registerWorldGenerator(new OuterLandsWorldGenerator(), 0);
    }

    public void postInit() {
    }

    public void playVacuumSound(World world, BlockPos pos) {
    }
}
