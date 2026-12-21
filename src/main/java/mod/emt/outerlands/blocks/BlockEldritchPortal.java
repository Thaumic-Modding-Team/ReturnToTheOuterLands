package mod.emt.outerlands.blocks;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.tiles.TileEldritchPortal;
import mod.emt.outerlands.utils.helpers.WorldHelper;
import mod.emt.outerlands.utils.world.WorldSavedDataOL;
import mod.emt.outerlands.utils.helpers.LogHelper;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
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

public class BlockEldritchPortal extends Block {
    private static final AxisAlignedBB INACTIVE_AABB = new AxisAlignedBB(0.4375D, 0.4375D, 0.4375D, 0.5625D, 0.5625D, 0.5625D);

    public BlockEldritchPortal(String name) {
        super(Material.PORTAL);
        this.setRegistryName(OuterLands.MOD_ID, name);
        this.setTranslationKey(Objects.requireNonNull(this.getRegistryName()).toString());
        this.setCreativeTab(OuterLands.tabOL);
        this.setHardness(-1.0F);
        this.setResistance(6000000.0F);
        this.setLightOpacity(0);
    }

    @Override
    public boolean hasTileEntity(@NotNull IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(@NotNull World world, @NotNull IBlockState state) {
        return new TileEldritchPortal();
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull EnumBlockRenderType getRenderType(@NotNull IBlockState state) {
        return EnumBlockRenderType.INVISIBLE;
    }

    @Nullable
    @SuppressWarnings("deprecation")
    @Override
    public AxisAlignedBB getCollisionBoundingBox(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return NULL_AABB;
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
    public boolean onBlockActivated(World world, @NotNull BlockPos pos, @NotNull IBlockState state, @NotNull EntityPlayer player, @NotNull EnumHand hand, @NotNull EnumFacing facing, float hitX, float hitY, float hitZ) {
        TileEntity tile = world.getTileEntity(pos);

        if (!(tile instanceof TileEldritchPortal)) {
            return false;
        }

        TileEldritchPortal portal = (TileEldritchPortal) tile;

        if (!world.isRemote && player instanceof EntityPlayerMP) {
            LogHelper.debug("Portal right-clicked at {} by {} (open: {}, open ticks: {})", pos, player.getName(), portal.isOpen(), portal.getOpenTicks());

            if (portal.isFullyOpen()) {
                boolean success = portal.teleportPlayer((EntityPlayerMP) player);
                LogHelper.debug("Teleport result: {}", success);
            }
        }

        return true;
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull AxisAlignedBB getBoundingBox(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        TileEntity tile = world.getTileEntity(pos);

        if (tile instanceof TileEldritchPortal && ((TileEldritchPortal) tile).isFullyOpen()) {
            return FULL_BLOCK_AABB;
        }

        return INACTIVE_AABB;
    }

    @Override
    public boolean canCollideCheck(@NotNull IBlockState state, boolean hitIfLiquid) {
        return true;
    }

    @Override
    public void getDrops(@NotNull NonNullList<ItemStack> drops, @NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull IBlockState state, int fortune) {
    }

    @Override
    public void breakBlock(World world, @NotNull BlockPos pos, @NotNull IBlockState state) {
        if (!world.isRemote) {
            WorldHelper.removeStructurePosition(world, pos, WorldSavedDataOL.ELDRITCH_PORTAL);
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