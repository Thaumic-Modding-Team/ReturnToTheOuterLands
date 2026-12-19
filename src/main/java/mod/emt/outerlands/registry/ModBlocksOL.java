package mod.emt.outerlands.registry;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.blocks.*;
import mod.emt.outerlands.tiles.*;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.ArrayList;
import java.util.List;

public class ModBlocksOL {
    public static Block ELDRITCH_ALTAR;
    public static Block ELDRITCH_PORTAL;
    public static Block ELDRITCH_TOTEM_DEITY;
    public static Block ELDRITCH_TOTEM_GUARDIAN;
    public static Block ELDRITCH_TOTEM_POLE;
    public static Block ELDRITCH_TOTEM_WISDOM;
    public static Block ELDRITCH_TOTEM_WRATH;
    public static Block KNOWLEDGE_GLYPHED_STONE;
    public static Block OBSIDIAN_TILE;
    public static Block OUTER_LANDS_LOCK;
    public static Block RUNE_TRAP;
    public static BlockStarfield STARFIELD;
    public static Block VACUUM_BLOCK;

    public static final List<Block> MOD_BLOCKS = new ArrayList<>();

    public static void initBlocks() {
        MOD_BLOCKS.add(OBSIDIAN_TILE = new BlockMaterial("obsidian_tile", Material.ROCK, MapColor.OBSIDIAN, 50.0F, 4000.0F, SoundType.STONE));
        MOD_BLOCKS.add(ELDRITCH_TOTEM_POLE = new BlockMaterial("eldritch_totem_pole", Material.ROCK, MapColor.OBSIDIAN, 50.0F, 4000.0F, SoundType.STONE));
        MOD_BLOCKS.add(ELDRITCH_TOTEM_DEITY = new BlockTotemHead("eldritch_totem_deity"));
        MOD_BLOCKS.add(ELDRITCH_TOTEM_GUARDIAN = new BlockTotemHead("eldritch_totem_guardian"));
        MOD_BLOCKS.add(ELDRITCH_TOTEM_WISDOM = new BlockTotemHead("eldritch_totem_wisdom"));
        MOD_BLOCKS.add(ELDRITCH_TOTEM_WRATH = new BlockTotemHead("eldritch_totem_wrath"));
        MOD_BLOCKS.add(KNOWLEDGE_GLYPHED_STONE = new BlockKnowledgeGlyphedStone("knowledge_glyphed_stone"));
        MOD_BLOCKS.add(RUNE_TRAP = new BlockRuneTrap("rune_trap"));
        MOD_BLOCKS.add(ELDRITCH_ALTAR = new BlockEldritchAltar("eldritch_altar"));
        MOD_BLOCKS.add(ELDRITCH_PORTAL = new BlockEldritchPortal("eldritch_portal"));
        MOD_BLOCKS.add(OUTER_LANDS_LOCK = new BlockOuterLandsLock("outer_lands_lock"));
        MOD_BLOCKS.add(VACUUM_BLOCK = new BlockVacuum("vacuum_block"));
        MOD_BLOCKS.add(STARFIELD = new BlockStarfield("outer_lands_starfield"));
    }

    public static void registerTileEntities() {
        GameRegistry.registerTileEntity(TileEldritchAltar.class, new ResourceLocation(OuterLands.MOD_ID, "eldritch_altar"));
        GameRegistry.registerTileEntity(TileEldritchPortal.class, new ResourceLocation(OuterLands.MOD_ID, "eldritch_portal"));
        GameRegistry.registerTileEntity(TileOuterLandsLock.class, new ResourceLocation(OuterLands.MOD_ID, "outer_lands_lock"));
        GameRegistry.registerTileEntity(TileRuneTrap.class, new ResourceLocation(OuterLands.MOD_ID, "rune_trap"));
        GameRegistry.registerTileEntity(TileStarfield.class, new ResourceLocation(OuterLands.MOD_ID, "outer_lands_starfield"));
    }
}
