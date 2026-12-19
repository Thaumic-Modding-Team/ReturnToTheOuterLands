package mod.emt.outerlands.blocks;

import mod.emt.outerlands.tiles.TileRuneTrap;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import thaumcraft.client.fx.FXDispatcher;

import javax.annotation.Nullable;
import java.util.Random;

public class BlockRuneTrap extends BlockMaterial {
    public BlockRuneTrap(String name) {
        super(name, Material.ROCK, MapColor.BROWN, 15.0F, 30.0F, SoundType.STONE);
        this.setHarvestLevel("pickaxe", 0);
        this.setLightLevel(0.4F);
    }

    @Override
    public boolean hasTileEntity(@NotNull IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(@NotNull World world, @NotNull IBlockState state) {
        return new TileRuneTrap();
    }

    @SuppressWarnings("deprecation")
    @Override
    protected boolean canSilkHarvest() {
        return true;
    }

    @Override
    public int quantityDropped(@NotNull Random random) {
        return 0;
    }

    @Override
    public int getExpDrop(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos, int fortune) {
        Random rand = world instanceof World ? ((World) world).rand : new Random();
        return MathHelper.getInt(rand, 5, 10);
    }

    @Override
    public boolean canCreatureSpawn(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos, EntityLiving.@NotNull SpawnPlacementType type) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(@NotNull IBlockState state, @NotNull World world, @NotNull BlockPos pos, @NotNull Random rand) {
        BlockPos particlePos = pos.add(rand.nextInt(2) - rand.nextInt(2), rand.nextInt(2) - rand.nextInt(2), rand.nextInt(2) - rand.nextInt(2));

        if (world.isAirBlock(particlePos)) {
            FXDispatcher.INSTANCE.blockRunes(particlePos.getX() + rand.nextFloat(), particlePos.getY() + rand.nextFloat(), particlePos.getZ() + rand.nextFloat(),
                    0.5F + rand.nextFloat() * 0.5F, rand.nextFloat() * 0.3F, 0.9F + rand.nextFloat() * 0.1F, 16 + rand.nextInt(4), 0.0F);
        }
    }

    @SuppressWarnings("deprecation")
    @SideOnly(Side.CLIENT)
    @Override
    public int getPackedLightmapCoords(@NotNull IBlockState state, @NotNull IBlockAccess source, @NotNull BlockPos pos) {
        return 0xf000f0;
    }
}