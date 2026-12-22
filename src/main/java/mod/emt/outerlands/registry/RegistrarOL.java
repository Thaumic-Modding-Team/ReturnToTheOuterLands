package mod.emt.outerlands.registry;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.blocks.BlockOuterLandsLock;
import mod.emt.outerlands.blocks.BlockStarfield;
import mod.emt.outerlands.client.model.BuiltInSinisterLodestoneModel;
import mod.emt.outerlands.client.model.BuiltInStarfieldModel;
import mod.emt.outerlands.client.renderer.item.RenderItemSinisterLodestone;
import mod.emt.outerlands.client.renderer.item.RenderItemStarfield;
import mod.emt.outerlands.client.renderer.tile.RenderEldritchAltar;
import mod.emt.outerlands.client.renderer.tile.RenderEldritchPortal;
import mod.emt.outerlands.tiles.TileEldritchAltar;
import mod.emt.outerlands.tiles.TileEldritchPortal;
import mod.emt.outerlands.tiles.TileOuterLandsLock;
import mod.emt.outerlands.tiles.TileStarfield;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.registries.IForgeRegistry;
import thecodex6824.thaumicaugmentation.api.block.property.IStarfieldGlassType;
import thecodex6824.thaumicaugmentation.client.renderer.tile.RenderEldritchLock;
import thecodex6824.thaumicaugmentation.client.renderer.tile.RenderStarfieldGlass;

import java.util.Collections;
import java.util.Objects;

@Mod.EventBusSubscriber(modid = OuterLands.MOD_ID)
public class RegistrarOL {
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
        ModBlocksOL.MOD_BLOCKS.forEach(block -> {
            if (block == ModBlocksOL.VACUUM_BLOCK) {
                return;
            }
            ItemBlock item;
            if (block instanceof BlockOuterLandsLock) {
                item = ((BlockOuterLandsLock) block).createItemBlock();
            } else {
                item = new ItemBlock(block);
            }
            item.setRegistryName(Objects.requireNonNull(block.getRegistryName()));
            item.setTranslationKey(block.getTranslationKey());
            item.setCreativeTab(block.getCreativeTab());
            registry.register(item);
        });

        ModItemsOL.MOD_ITEMS.forEach(registry::register);
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        // The vacuum requires no blockstate models as it's based on air
        ModelLoader.setCustomStateMapper(ModBlocksOL.VACUUM_BLOCK, block -> Collections.emptyMap());

        ModBlocksOL.MOD_BLOCKS.forEach(block -> {
            if (block == ModBlocksOL.VACUUM_BLOCK) {
                return;
            }

            Item item = Item.getItemFromBlock(block);

            if (block == ModBlocksOL.OUTER_LANDS_LOCK) {
                String[] variants = {
                        "inventory",
                        "inventory_prison",
                        "inventory_library",
                        "inventory_boss"
                };
                for (int meta = 0; meta < variants.length; ++meta) {
                    ModelLoader.setCustomModelResourceLocation(item, meta, new ModelResourceLocation(Objects.requireNonNull(block.getRegistryName()), variants[meta]));
                }
            } else {
                ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(Objects.requireNonNull(block.getRegistryName()), "inventory"));
            }

            if (block instanceof BlockStarfield) {
                ModelLoader.setCustomStateMapper(block, new StateMap.Builder().ignore(IStarfieldGlassType.GLASS_TYPE).build());
                item.setTileEntityItemStackRenderer(new RenderItemStarfield(block));
            }
        });

        ModItemsOL.MOD_ITEMS.forEach(item -> {
            ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(Objects.requireNonNull(item.getRegistryName()), "inventory"));
        });

        ModelBakery.registerItemVariants(ModItemsOL.SINISTER_LODESTONE, RenderItemSinisterLodestone.INACTIVE, RenderItemSinisterLodestone.ACTIVE);
        ModItemsOL.SINISTER_LODESTONE.setTileEntityItemStackRenderer(new RenderItemSinisterLodestone());

        ClientRegistry.bindTileEntitySpecialRenderer(TileEldritchAltar.class, new RenderEldritchAltar());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEldritchPortal.class, new RenderEldritchPortal());
        ClientRegistry.bindTileEntitySpecialRenderer(TileOuterLandsLock.class, new RenderEldritchLock());
        ClientRegistry.bindTileEntitySpecialRenderer(TileStarfield.class, new RenderStarfieldGlass());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        IForgeRegistry<IRecipe> registry = event.getRegistry();
        ModRecipesOL.registerRecipes(registry);
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void onModelBake(ModelBakeEvent event) {
        ModBlocksOL.MOD_BLOCKS.forEach(block -> {
            if (block instanceof BlockStarfield) {
                ModelResourceLocation loc = new ModelResourceLocation(Objects.requireNonNull(block.getRegistryName()), "inventory");
                IBakedModel model = event.getModelRegistry().getObject(loc);
                if (model != null) {
                    event.getModelRegistry().putObject(loc, new BuiltInStarfieldModel(model));
                }
            }
        });

        ModelResourceLocation loc = new ModelResourceLocation(Objects.requireNonNull(ModItemsOL.SINISTER_LODESTONE.getRegistryName()), "inventory");
        IBakedModel model = event.getModelRegistry().getObject(loc);
        if (model != null) {
            event.getModelRegistry().putObject(loc, new BuiltInSinisterLodestoneModel(model));
        }
    }

    @SubscribeEvent
    public static void onSoundEventRegistry(RegistryEvent.Register<SoundEvent> event) {
        for (ModSoundsOL soundEvents : ModSoundsOL.values()) {
            event.getRegistry().register(soundEvents.getSoundEvent());
        }
    }

    private static void registerBiome(Biome biome, String name, BiomeDictionary.Type... types) {
        biome.setRegistryName(name);
        ForgeRegistries.BIOMES.register(biome);
        BiomeDictionary.addTypes(biome, types);
    }
}
