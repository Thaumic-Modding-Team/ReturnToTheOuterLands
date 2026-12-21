package mod.emt.outerlands.blocks;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.registry.ModItemsOL;
import mod.emt.outerlands.tiles.TileEldritchAltar;
import mod.emt.outerlands.utils.helpers.WorldHelper;
import mod.emt.outerlands.utils.world.WorldSavedDataOL;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import thecodex6824.thaumicaugmentation.api.TAConfig;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

public class BlockEldritchAltar extends Block {
    public BlockEldritchAltar(String name) {
        super(Material.ROCK);
        this.setRegistryName(OuterLands.MOD_ID, name);
        this.setTranslationKey(Objects.requireNonNull(this.getRegistryName()).toString());
        this.setCreativeTab(OuterLands.tabOL);
        this.setHardness(-1.0F);
        this.setResistance(6000000.0F);
    }

    @Override
    public boolean hasTileEntity(@NotNull IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(@NotNull World world, @NotNull IBlockState state) {
        return new TileEldritchAltar();
    }

    @Override
    public int getLightOpacity(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return 0;
    }

    @Override
    public boolean canEntityDestroy(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull Entity entity) {
        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull BlockFaceShape getBlockFaceShape(@NotNull IBlockAccess world, @NotNull IBlockState state, @NotNull BlockPos pos, @NotNull EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
    }

    @Override
    public boolean isNormalCube(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isBlockNormalCube(@NotNull IBlockState state) {
        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isOpaqueCube(@NotNull IBlockState state) {
        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isFullBlock(@NotNull IBlockState state) {
        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isFullCube(@NotNull IBlockState state) {
        return false;
    }

    @Override
    public void getDrops(@NotNull NonNullList<ItemStack> drops, @NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull IBlockState state, int fortune) {
    }

    @Override
    public boolean onBlockActivated(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state, EntityPlayer player, @NotNull EnumHand hand, @NotNull EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        if (player.isSneaking() || stack.isEmpty() || stack.getItem() != ModItemsOL.ELDRITCH_EYE) {
            return false;
        }

        TileEntity tile = world.getTileEntity(pos);
        if (!(tile instanceof TileEldritchAltar)) {
            return false;
        }

        TileEldritchAltar altar = (TileEldritchAltar) tile;
        if (altar.hasAllEyes()) {
            return true;
        }

        if (!world.isRemote) {
            // Ensures that a labyrinth exists before accepting an eye
            if (!altar.checkForMaze()) {
                player.sendStatusMessage(new TextComponentTranslation("chat.outerlands:eldritch_altar_error"), true);
                return true;
            }

            altar.setEyes(altar.getEyes() + 1);

            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }

            world.playSound(null, pos, SoundEvents.BLOCK_END_PORTAL_FRAME_FILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }

        return true;
    }

    @Override
    public void breakBlock(World world, @NotNull BlockPos pos, @NotNull IBlockState state) {
        if (!world.isRemote) {
            WorldHelper.removeStructurePosition(world, pos, WorldSavedDataOL.ELDRITCH_ALTAR);
        }

        super.breakBlock(world, pos, state);
    }

    @SideOnly(Side.CLIENT)
    public void addInformation(@NotNull ItemStack stack, @Nullable World worldIn, @NotNull List<String> tooltip, @NotNull ITooltipFlag flag) {
        super.addInformation(stack, worldIn, tooltip, flag);
        if (!TAConfig.disableCreativeOnlyText.getValue()) {
            tooltip.add((new TextComponentTranslation("thaumicaugmentation.text.creative_only")).setStyle((new Style()).setColor(TextFormatting.DARK_PURPLE)).getFormattedText());
        }
    }
}
