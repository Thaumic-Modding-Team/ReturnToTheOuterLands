package mod.emt.outerlands.proxy;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.network.PacketHandler;
import mod.emt.outerlands.registry.ModBlocksOL;
import mod.emt.outerlands.registry.ModBossRoomsOL;
import mod.emt.outerlands.registry.ModDimensionsOL;
import mod.emt.outerlands.utils.misc.ScanBlockMessage;
import mod.emt.outerlands.world.OuterLandsWorldGenerator;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.registry.GameRegistry;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.research.ScanningManager;
import thecodex6824.thaumicaugmentation.api.TABlocks;

public class CommonProxy {
    public void preInit() {
        ModDimensionsOL.init();
        PacketHandler.init();
        registerResearch();
    }

    public void init() {
        ModBossRoomsOL.registerBossRooms();
        GameRegistry.registerWorldGenerator(new OuterLandsWorldGenerator(), 0);
        registerScans();
    }

    public void postInit() {
    }

    private void registerResearch() {
        ThaumcraftApi.registerResearchLocation(new ResourceLocation(OuterLands.MOD_ID, "research/outer_lands"));
    }

    public static void registerScans() {
        ScanningManager.addScannableThing(new ScanBlockMessage("!OL_OBELISK_ALTAR", TABlocks.CAPSTONE, null, "chat.outerlands:scanned_obelisk_altar", TextFormatting.DARK_PURPLE, 0));
        ScanningManager.addScannableThing(new ScanBlockMessage("!OL_OBELISK_ALTAR", ModBlocksOL.ELDRITCH_ALTAR, null, "chat.outerlands:scanned_obelisk_altar", TextFormatting.DARK_PURPLE));
        ScanningManager.addScannableThing(new ScanBlockMessage("!OL_OBELISK_ALTAR", TABlocks.OBELISK, null, "chat.outerlands:scanned_obelisk_altar", TextFormatting.DARK_PURPLE, 0));
        ScanningManager.addScannableThing(new ScanBlockMessage("!OL_GLYPHED_STONE", ModBlocksOL.KNOWLEDGE_GLYPHED_STONE, "OL_OUTER_LANDS", "chat.outerlands:scanned_glyphed_stone", TextFormatting.DARK_PURPLE));
    }
}
