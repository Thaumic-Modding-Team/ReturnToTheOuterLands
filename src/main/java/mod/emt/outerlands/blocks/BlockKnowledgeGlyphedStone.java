package mod.emt.outerlands.blocks;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.registry.ModItemsOL;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import thaumcraft.api.items.ItemsTC;

import java.util.Objects;
import java.util.Random;

public class BlockKnowledgeGlyphedStone extends Block {
    private static final int[] CURIOSITIES = {
            4, // Illuminating
            2, // Ancient
            3, // Eldritch
            5  // Twisted
    };

    public BlockKnowledgeGlyphedStone(String name) {
        super(Material.ROCK, MapColor.BROWN);
        this.setRegistryName(OuterLands.MOD_ID, name);
        this.setTranslationKey(Objects.requireNonNull(this.getRegistryName()).toString());
        this.setCreativeTab(OuterLands.tabOL);
        this.setHardness(2.0F);
        this.setHarvestLevel("pickaxe", 0);
        this.setLightLevel(0.4F);
        this.setResistance(10.0F);
        this.setSoundType(SoundType.STONE);
        this.setTickRandomly(true);
    }

    @Override
    public int getExpDrop(@NotNull IBlockState state, net.minecraft.world.@NotNull IBlockAccess world, @NotNull BlockPos pos, int fortune) {
        Random rand = world instanceof World ? ((World) world).rand : new Random();
        return MathHelper.getInt(rand, 5, 10);
    }

    @Override
    public void getDrops(@NotNull NonNullList<ItemStack> drops, @NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull IBlockState state, int fortune) {
        Random rand = world instanceof World ? ((World) world).rand : RANDOM;
        int count = 1 + rand.nextInt(3);

        if (fortune > 0) {
            count += rand.nextInt(fortune + 1);
        }

        drops.add(new ItemStack(ModItemsOL.KNOWLEDGE_FRAGMENT, count));

        if (rand.nextFloat() < 0.1F + (fortune * 0.025F)) {
            int meta = CURIOSITIES[rand.nextInt(CURIOSITIES.length)];
            drops.add(new ItemStack(ItemsTC.curio, 1, meta));
        }
    }

    @SuppressWarnings("deprecation")
    @SideOnly(Side.CLIENT)
    @Override
    public int getPackedLightmapCoords(@NotNull IBlockState state, @NotNull IBlockAccess source, @NotNull BlockPos pos) {
        return 0xf000f0;
    }
}