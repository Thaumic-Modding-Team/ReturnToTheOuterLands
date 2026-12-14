package mod.emt.outerlands.blocks;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.dimension.gen.labyrinth.GenBossEncounter;
import mod.emt.outerlands.tiles.TileOuterLandsLock;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import thecodex6824.thaumicaugmentation.api.block.property.IEldritchLockType;
import thecodex6824.thaumicaugmentation.common.block.BlockEldritchLock;
import javax.annotation.Nullable;
import java.util.Objects;

// Needed so the Outer Lands can generate content into the boss chamber
public class BlockOuterLandsLock extends BlockEldritchLock {
    public BlockOuterLandsLock(String name) {
        super();
        this.setRegistryName(OuterLands.MOD_ID, name);
        this.setTranslationKey(Objects.requireNonNull(this.getRegistryName()).toString());
        this.setCreativeTab(OuterLands.tabOL);
    }

    @Override
    @Nullable
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileOuterLandsLock();
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(pos);

            if (!(tile instanceof TileOuterLandsLock) || !((TileOuterLandsLock) tile).isClosed()) {
                return true;
            }

            if (!state.getValue(IEldritchLockType.LOCK_TYPE).isKey(player.getHeldItem(hand))) {
                return true;
            }

            // TODO: Translation support (I was lazy)
            if (world.getDifficulty() == EnumDifficulty.PEACEFUL) {
                player.sendStatusMessage(new TextComponentString("The eldritch lock remains dormant."), true);
                return true;
            }

            if (!GenBossEncounter.canInitialize(world, pos)) {
                player.sendStatusMessage(new TextComponentString("Unable to locate the boss chamber."), true);
                return true;
            }
        }

        return super.onBlockActivated(world, pos, state, player, hand, facing, hitX, hitY, hitZ);
    }

    @Override
    public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (tab == this.getCreativeTab() || tab == CreativeTabs.SEARCH) {
            for (LockType type : LockType.values()) {
                items.add(new ItemStack(this, 1, type.ordinal()));
            }
        }
    }
}
