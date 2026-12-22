package mod.emt.outerlands.proxy;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.network.PacketHandler;
import mod.emt.outerlands.registry.ModBossRoomsOL;
import mod.emt.outerlands.registry.ModDimensionsOL;
import mod.emt.outerlands.world.OuterLandsWorldGenerator;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;
import thaumcraft.api.ThaumcraftApi;

public class CommonProxy {
    public void preInit() {
        ModDimensionsOL.init();
        PacketHandler.init();
        registerResearch();
    }

    public void init() {
        ModBossRoomsOL.registerBossRooms();
        GameRegistry.registerWorldGenerator(new OuterLandsWorldGenerator(), 0);
    }

    public void postInit() {
    }

    private void registerResearch() {
        ThaumcraftApi.registerResearchLocation(new ResourceLocation(OuterLands.MOD_ID, "research/outer_lands"));
    }
}
