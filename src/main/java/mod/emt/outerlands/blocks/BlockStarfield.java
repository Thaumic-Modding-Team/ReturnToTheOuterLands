package mod.emt.outerlands.blocks;

import com.google.common.base.Predicate;
import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.registry.ModBlocksOL;
import mod.emt.outerlands.registry.ModDimensionsOL;
import mod.emt.outerlands.tiles.TileStarfield;
import net.minecraft.block.Block;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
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
import thecodex6824.thaumicaugmentation.api.block.property.IStarfieldGlassType;
import thecodex6824.thaumicaugmentation.common.block.BlockStarfieldGlass;
import thecodex6824.thaumicaugmentation.common.block.trait.IRenderableSides;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class BlockStarfield extends BlockStarfieldGlass {
    public static final PropertyBool EXPOSED = PropertyBool.create("exposed");

    public BlockStarfield(String name) {
        super();
        this.setRegistryName(OuterLands.MOD_ID, name);
        this.setTranslationKey(Objects.requireNonNull(getRegistryName()).toString());
        this.setCreativeTab(OuterLands.tabOL);
        this.setDefaultState(getDefaultState().withProperty(IStarfieldGlassType.GLASS_TYPE, GlassType.GLASS_MIRROR).withProperty(EXPOSED, false));
        this.setResistance(6000000.0F);
        this.setBlockUnbreakable();
    }

    @Override
    protected @NotNull BlockStateContainer createBlockState() {
        return new BlockStateContainer.Builder(this).add(IStarfieldGlassType.GLASS_TYPE).add(EXPOSED).add(IRenderableSides.SIDES).build();
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(EXPOSED) ? 1 : 0;
    }

    @Override
    public @NotNull IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(EXPOSED, (meta & 1) != 0);
    }

    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }

    @Override
    public boolean isReplaceable(@NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return false;
    }

    @Override
    public boolean isReplaceableOreGen(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull Predicate<IBlockState> target) {
        return false;
    }

    @Override
    public boolean canBeReplacedByLeaves(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return false;
    }

    @Override
    public boolean canEntityDestroy(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull Entity entity) {
        return false;
    }

    @Override
    public int getFireSpreadSpeed(@NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull EnumFacing face) {
        return 0;
    }

    @Override
    public int getFlammability(@NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull EnumFacing face) {
        return 0;
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull EnumPushReaction getPushReaction(@NotNull IBlockState state) {
        return EnumPushReaction.IGNORE;
    }

    @Override
    public boolean isFlammable(@NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull EnumFacing face) {
        return false;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return state.getValue(EXPOSED);
    }

    @Override
    @Nullable
    public TileEntity createTileEntity(World world, IBlockState state) {
        return state.getValue(EXPOSED) ? new TileStarfield() : null;
    }

    @Override
    public @NotNull EnumBlockRenderType getRenderType(IBlockState state) {
        return state.getValue(EXPOSED) ? EnumBlockRenderType.INVISIBLE : EnumBlockRenderType.MODEL;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return !state.getValue(EXPOSED);
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isFullCube(@NotNull IBlockState state) {
        return true;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isSideSolid(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull EnumFacing side) {
        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull BlockFaceShape getBlockFaceShape(@NotNull IBlockAccess world, @NotNull IBlockState state, @NotNull BlockPos pos, @NotNull EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
    }

    @Override
    public boolean canPlaceTorchOnTop(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return false;
    }

    @Override
    public int getLightOpacity(IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return state.getValue(EXPOSED) ? 0 : 255;
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull MapColor getMapColor(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return MapColor.BLACK;
    }

    @Override
    public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (tab == OuterLands.tabOL || tab == CreativeTabs.SEARCH) {
            items.add(new ItemStack(this));
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public void neighborChanged(@NotNull IBlockState state, @NotNull World world, @NotNull BlockPos pos, @NotNull Block block, @NotNull BlockPos fromPos) {
        super.neighborChanged(state, world, pos, block, fromPos);

        if (!world.isRemote) {
            updateExposure(world, pos);
            checkExposure(world, pos);
            world.scheduleUpdate(pos, this, 1);
        }
    }

    @Override
    public void onBlockAdded(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state) {
        super.onBlockAdded(world, pos, state);

        if (!world.isRemote) {
            updateExposure(world, pos);
            checkExposure(world, pos);
            world.scheduleUpdate(pos, this, 1);
        }
    }

    @Override
    public void updateTick(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state, @NotNull Random rand) {
        if (!world.isRemote) {
            updateExposure(world, pos);
            checkExposure(world, pos);
        }
    }

    // Spawn vacuum blocks (considered as air) when exposed to the air
    public void updateExposure(World world, BlockPos pos) {
        if (world.isRemote || !world.isBlockLoaded(pos)) {
            return;
        }

        IBlockState state = world.getBlockState(pos);
        if (state.getBlock() != this) {
            return;
        }

        boolean exposed = false;
        boolean unloadedNeighbor = false;

        for (EnumFacing face : EnumFacing.VALUES) {
            BlockPos adjacent = pos.offset(face);

            if (world.isOutsideBuildHeight(adjacent)) {
                continue;
            }

            if (!world.isBlockLoaded(adjacent)) {
                unloadedNeighbor = true;
                continue;
            }

            IBlockState neighbor = world.getBlockState(adjacent);

            if (neighbor.getBlock() == this) {
                continue;
            }

            if (neighbor.getBlock() == ModBlocksOL.VACUUM_BLOCK || world.isAirBlock(adjacent)) {
                exposed = true;
                break;
            }
        }

        if (!exposed && unloadedNeighbor) {
            return;
        }

        if (state.getValue(EXPOSED) != exposed) {
            world.setBlockState(pos, state.withProperty(EXPOSED, exposed), 18);
        }
    }

    /**
     * Generates vacuum in adjacent air blocks without
     * replacing the Starfield itself.
     */
    @SuppressWarnings("deprecation")
    public void checkExposure(World world, BlockPos pos) {
        if (world.isRemote || world.provider.getDimension() !=  ModDimensionsOL.OUTER_LANDS.getId() || !world.isBlockLoaded(pos) || world.getBlockState(pos).getBlock() != this) {
            return;
        }

        for (EnumFacing face : EnumFacing.VALUES) {
            BlockPos adjacent = pos.offset(face);
            if (world.isOutsideBuildHeight(adjacent) || !world.isBlockLoaded(adjacent)) {
                continue;
            }

            IBlockState neighbor = world.getBlockState(adjacent);
            if (neighbor.getBlock() == ModBlocksOL.VACUUM_BLOCK) {
                continue;
            }

            if (world.isAirBlock(adjacent)) {
                if (world.setBlockState(adjacent, ModBlocksOL.VACUUM_BLOCK.getStateFromMeta(1), 18)) {
                    world.scheduleUpdate(adjacent, ModBlocksOL.VACUUM_BLOCK, 1);
                }
            }
        }
    }

    @SideOnly(Side.CLIENT)
    public void addInformation(@NotNull ItemStack stack, @Nullable World worldIn, @NotNull List<String> tooltip, @NotNull ITooltipFlag flag) {
        super.addInformation(stack, worldIn, tooltip, flag);
        if (!TAConfig.disableCreativeOnlyText.getValue()) {
            tooltip.add((new TextComponentTranslation("thaumicaugmentation.text.creative_only")).setStyle((new Style()).setColor(TextFormatting.DARK_PURPLE)).getFormattedText());
        }
    }
}
