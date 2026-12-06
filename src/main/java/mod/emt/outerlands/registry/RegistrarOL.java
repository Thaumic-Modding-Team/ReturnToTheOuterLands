package mod.emt.outerlands.registry;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.client.renderer.tile.RenderEldritchAltar;
import mod.emt.outerlands.client.renderer.tile.RenderEldritchPortal;
import mod.emt.outerlands.tiles.TileEldritchAltar;
import mod.emt.outerlands.tiles.TileEldritchPortal;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.registries.IForgeRegistry;

import java.util.Objects;

@Mod.EventBusSubscriber(modid = OuterLands.MOD_ID)
public class RegistrarOL {
    private static int entityID = 0;

    @SubscribeEvent
    public static void registerBiomes(RegistryEvent.Register<Biome> event) {
        registerBiome(ModBiomesOL.OUTER_LANDS, "outer_lands", BiomeDictionary.Type.COLD, BiomeDictionary.Type.SPARSE, BiomeDictionary.Type.SPOOKY, BiomeDictionary.Type.VOID);
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        IForgeRegistry<Block> registry = event.getRegistry();
        ModBlocksOL.initBlocks();
        ModBlocksOL.MOD_BLOCKS.forEach(registry::register);
        ModBlocksOL.registerTileEntities();
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        IForgeRegistry<Item> registry = event.getRegistry();
        ModItemsOL.initItems();
        ModBlocksOL.MOD_BLOCKS.forEach(block -> registry.register(new ItemBlock(block)
                .setRegistryName(Objects.requireNonNull(block.getRegistryName()))
                .setTranslationKey(block.getTranslationKey())
                .setCreativeTab(block.getCreativeTab())
        ));
        ModItemsOL.MOD_ITEMS.forEach(registry::register);
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        ModBlocksOL.MOD_BLOCKS.forEach(block -> {
            ModelResourceLocation loc = new ModelResourceLocation(Objects.requireNonNull(block.getRegistryName()), "inventory");
            ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(block), 0, loc);
        });
        ModItemsOL.MOD_ITEMS.forEach(item -> {
            ModelResourceLocation loc = new ModelResourceLocation(Objects.requireNonNull(item.getRegistryName()), "inventory");
            ModelLoader.setCustomModelResourceLocation(item, 0, loc);
        });
        ClientRegistry.bindTileEntitySpecialRenderer(TileEldritchAltar.class, new RenderEldritchAltar());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEldritchPortal.class, new RenderEldritchPortal());
    }

    private static void registerBiome(Biome biome, String name, BiomeDictionary.Type... types) {
        biome.setRegistryName(name);
        ForgeRegistries.BIOMES.register(biome);
        BiomeDictionary.addTypes(biome, types);
    }
}
