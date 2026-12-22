package mod.emt.outerlands.registry;

import mod.emt.outerlands.OuterLands;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.IForgeRegistry;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.ThaumcraftApiHelper;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.crafting.InfusionRecipe;
import thaumcraft.api.items.ItemsTC;
import thecodex6824.thaumicaugmentation.api.TABlocks;

public class ModRecipesOL {
    public static void registerRecipes(IForgeRegistry<IRecipe> registry) {
        ThaumcraftApi.addInfusionCraftingRecipe(new ResourceLocation(OuterLands.MOD_ID, "eldritch_eye"), new InfusionRecipe(
                "OL_OPENING_THE_EYE@1",
                new ItemStack(ModItemsOL.ELDRITCH_EYE),
                4,
                new AspectList().add(Aspect.DARKNESS, 50).add(Aspect.ELDRITCH, 100).add(Aspect.MOTION, 50).add(Aspect.VOID, 50),
                new ItemStack(Items.ENDER_EYE),
                ItemsTC.voidSeed,
                "ingotGold"
        ));
        ThaumcraftApi.addInfusionCraftingRecipe(new ResourceLocation(OuterLands.MOD_ID, "sinister_lodestone"), new InfusionRecipe(
                "OL_SINISTER_LODESTONE",
                new ItemStack(ModItemsOL.SINISTER_LODESTONE),
                4,
                new AspectList().add(Aspect.AURA, 70).add(Aspect.DARKNESS, 50).add(Aspect.ELDRITCH, 70).add(Aspect.SENSES, 50),
                new ItemStack(TABlocks.STONE, 1, 0),
                "nitor",
                ThaumcraftApiHelper.makeCrystal(Aspect.ORDER),
                new ItemStack(ItemsTC.nuggets, 1, 10),
                ModItemsOL.KNOWLEDGE_FRAGMENT,
                ThaumcraftApiHelper.makeCrystal(Aspect.ENTROPY)
        ));
    }
}
