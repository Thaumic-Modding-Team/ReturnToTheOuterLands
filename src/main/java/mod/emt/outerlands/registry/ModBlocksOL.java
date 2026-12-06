package mod.emt.outerlands.registry;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.blocks.BlockEldritchAltar;
import mod.emt.outerlands.blocks.BlockEldritchPortal;
import mod.emt.outerlands.tiles.TileEldritchAltar;
import mod.emt.outerlands.tiles.TileEldritchPortal;
import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.ArrayList;
import java.util.List;

public class ModBlocksOL {
    public static Block ELDRITCH_ALTAR;
    public static Block ELDRITCH_PORTAL;

    public static final List<Block> MOD_BLOCKS = new ArrayList<>();

    public static void initBlocks() {
        MOD_BLOCKS.add(ELDRITCH_ALTAR = new BlockEldritchAltar("eldritch_altar"));
        MOD_BLOCKS.add(ELDRITCH_PORTAL = new BlockEldritchPortal("eldritch_portal"));
    }

    public static void registerTileEntities() {
        GameRegistry.registerTileEntity(TileEldritchAltar.class, new ResourceLocation(OuterLands.MOD_ID, "eldritch_altar"));
        GameRegistry.registerTileEntity(TileEldritchPortal.class, new ResourceLocation(OuterLands.MOD_ID, "eldritch_portal"));
    }
}
