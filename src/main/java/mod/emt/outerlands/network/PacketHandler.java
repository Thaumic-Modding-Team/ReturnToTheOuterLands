package mod.emt.outerlands.network;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.network.packets.PacketFXCultistPortal;
import mod.emt.outerlands.network.packets.PacketFXRuneTrap;
import mod.emt.outerlands.network.packets.PacketSinisterLodestoneUpdate;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class PacketHandler {
    public static final SimpleNetworkWrapper INSTANCE = new SimpleNetworkWrapper(OuterLands.MOD_ID);

    public static void init() {
        int id = 0;
        INSTANCE.registerMessage(PacketFXCultistPortal.Handler.class, PacketFXCultistPortal.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(PacketFXRuneTrap.Handler.class, PacketFXRuneTrap.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(PacketSinisterLodestoneUpdate.Handler.class, PacketSinisterLodestoneUpdate.class, id++, Side.CLIENT);
    }
}