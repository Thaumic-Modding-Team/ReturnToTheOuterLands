package mod.emt.outerlands.tiles;

import mod.emt.outerlands.dimension.gen.labyrinth.MazeHandler;
import mod.emt.outerlands.registry.ModSoundsOL;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import thaumcraft.api.casters.IInteractWithCaster;
import thaumcraft.common.lib.SoundsTC;

import javax.annotation.Nullable;

// TODO: Remove debug prints when finalized (or add checks for dev environments)
public class TileEldritchAltar extends TileEntity implements IInteractWithCaster {
    private byte eyes = 0;

    public byte getEyes() {
        return eyes;
    }

    public void setEyes(int eyes) {
        this.eyes = (byte) MathHelper.clamp(eyes, 0, 4);
        sync();
    }

    public boolean hasAllEyes() {
        return eyes >= 4;
    }

    public boolean checkForMaze() {
        if (world == null || world.isRemote || world.provider.getDimension() != 0) {
            return false;
        }

        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;

        if (MazeHandler.hasEntrance(world, chunkX, chunkZ)) {
            return true;
        }

        int w = 15 + world.rand.nextInt(8) * 2;
        int h = 15 + world.rand.nextInt(8) * 2;

        System.out.println("[Outer Lands] Generating labyrinth from altar");
        System.out.println("[Outer Lands] Entrance chunk: " + chunkX + ", " + chunkZ);
        System.out.println("[Outer Lands] Maze dimensions: " + w + " x " + h);
        boolean generated = MazeHandler.generateMaze(world, chunkX, chunkZ, w, h, world.rand.nextLong());
        System.out.println("[Outer Lands] Labyrinth generation result: " + generated);
        return generated;
    }

    @Override
    public boolean onCasterRightClick(@NotNull World world, @NotNull ItemStack stack, @NotNull EntityPlayer player, @NotNull BlockPos pos, @NotNull EnumFacing facing, @NotNull EnumHand hand) {
        if (!hasAllEyes()) {
            return false;
        }

        TileEntity tile = world.getTileEntity(pos.up());
        if (!(tile instanceof TileEldritchPortal)) {
            return false;
        }

        TileEldritchPortal portal = (TileEldritchPortal) tile;
        if (!world.isRemote) {
            if (!checkForMaze()) {
                player.sendStatusMessage(new TextComponentString("Unable to establish a connection to the Outer Lands."), true);
                return true;
            }

            if (!portal.isOpen()) {
                portal.setOpen(true);
                world.playSound(null, pos, ModSoundsOL.PORTAL_OPEN.getSoundEvent(), SoundCategory.BLOCKS, 1.0F, 1.0F);
                world.playSound(null, pos.up(), SoundsTC.evilportal, SoundCategory.BLOCKS, 0.5F, 1.0F);
            }
        }

        return true;
    }

    private void sync() {
        if (world != null && !world.isRemote) {
            markDirty();
            IBlockState state = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, state, state, 3);
        }
    }

    @Override
    public @NotNull NBTTagCompound writeToNBT(@NotNull NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setByte("eyes", eyes);
        return compound;
    }

    @Override
    public void readFromNBT(@NotNull NBTTagCompound compound) {
        super.readFromNBT(compound);
        eyes = (byte) MathHelper.clamp(compound.getByte("eyes"), 0, 4);
    }

    @Override
    public @NotNull NBTTagCompound getUpdateTag() {
        return writeToNBT(new NBTTagCompound());
    }

    @Override
    @Nullable
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(pos, 0, getUpdateTag());
    }

    @Override
    public void onDataPacket(@NotNull NetworkManager net, SPacketUpdateTileEntity packet) {
        readFromNBT(packet.getNbtCompound());
        if (world != null) {
            world.markBlockRangeForRenderUpdate(pos, pos);
        }
    }

    @Override
    public boolean shouldRefresh(@NotNull World world, @NotNull BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    @Override
    public double getMaxRenderDistanceSquared() {
        return 9216.0D;
    }

    @Override
    public @NotNull AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(pos).grow(0.3D);
    }
}