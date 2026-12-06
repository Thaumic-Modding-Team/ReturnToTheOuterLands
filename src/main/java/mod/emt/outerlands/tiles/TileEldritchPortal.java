package mod.emt.outerlands.tiles;

import mod.emt.outerlands.dimension.TeleporterOuterLands;
import mod.emt.outerlands.dimension.gen.labyrinth.GenPortal;
import mod.emt.outerlands.registry.ModDimensionsOL;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import org.jetbrains.annotations.NotNull;

import thaumcraft.common.lib.SoundsTC;

import javax.annotation.Nullable;

public class TileEldritchPortal extends TileEntity implements ITickable {
    public static final int OPEN_DURATION = 30;
    private static final int SOUND_INTERVAL = 250;

    private boolean open = false;
    private int openTicks = 0;
    private int ticks = 0;

    public boolean isOpen() {
        return open;
    }

    public boolean isFullyOpen() {
        return open && openTicks >= OPEN_DURATION;
    }

    public void setOpen(boolean open) {
        if (this.open == open) {
            return;
        }

        this.open = open;
        this.openTicks = 0;
        sync();
    }

    public int getOpenTicks() {
        return openTicks;
    }

    public float getOpenProgress(float partialTicks) {
        if (!open) {
            return 0.0F;
        }

        return MathHelper.clamp((openTicks + partialTicks) / OPEN_DURATION, 0.0F, 1.0F);
    }

    @Override
    public void update() {
        if (world == null) {
            return;
        }

        ++ticks;

        if (!world.isRemote && !open && world.provider.getDimension() == ModDimensionsOL.OUTER_LANDS_ID) {
            setOpen(true);
        }

        if (!open) {
            return;
        }

        if (openTicks < OPEN_DURATION) {
            ++openTicks;

            if (!world.isRemote) {
                markDirty();

                if (openTicks == OPEN_DURATION) {
                    sync();
                }
            }
        }

        if (world.isRemote && ticks % SOUND_INTERVAL == 0) {
            world.playSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, SoundsTC.evilportal, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
        }
    }

    // TODO: Remove debug prints when finalized (or add checks for dev environments)
    public boolean teleportPlayer(EntityPlayerMP player) {
        if (world == null || world.isRemote || !isFullyOpen()) {
            return false;
        }

        if (!player.isEntityAlive() || player.isSpectator() || player.isRiding() || player.isBeingRidden() || player.world != world) {
            return false;
        }

        MinecraftServer server = world.getMinecraftServer();
        if (server == null) {
            return false;
        }

        int dimension = world.provider.getDimension();
        int destinationDimension;

        if (dimension == 0) {
            destinationDimension = ModDimensionsOL.OUTER_LANDS_ID;
        } else if (dimension == ModDimensionsOL.OUTER_LANDS_ID) {
            destinationDimension = 0;
        } else {
            return false;
        }

        WorldServer destinationWorld = server.getWorld(destinationDimension);

        if (destinationWorld == null) {
            System.out.println("[Outer Lands] Destination world unavailable");
            return false;
        }

        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;
        BlockPos destinationPortal;

        if (destinationDimension == ModDimensionsOL.OUTER_LANDS_ID) {
            destinationPortal = GenPortal.generate(destinationWorld, chunkX, chunkZ);
        } else {
            destinationWorld.getChunkProvider().provideChunk(chunkX, chunkZ);
            destinationPortal = TeleporterOuterLands.findPortal(destinationWorld, pos);
        }

        if (destinationPortal == null) {
            System.out.println("[Outer Lands] Destination portal not found");
            return false;
        }

        System.out.println("[Outer Lands] Destination portal: " + destinationPortal);
        BlockPos arrival = TeleporterOuterLands.findArrivalPosition(destinationWorld, destinationPortal, player);

        if (arrival == null) {
            System.out.println("[Outer Lands] No valid arrival position");
            return false;
        }

        System.out.println("[Outer Lands] Arrival position: " + arrival);
        player.changeDimension(destinationDimension, new TeleporterOuterLands(arrival));

        // TODO: Research requirement to open the portal and place eyes

        return player.dimension == destinationDimension;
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
        compound.setBoolean("open", open);
        compound.setInteger("openTicks", openTicks);
        return compound;
    }

    @Override
    public void readFromNBT(@NotNull NBTTagCompound compound) {
        super.readFromNBT(compound);
        open = compound.getBoolean("open");
        openTicks = MathHelper.clamp(compound.getInteger("openTicks"), 0, OPEN_DURATION);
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
    public boolean shouldRenderInPass(int pass) {
        return pass == 1;
    }

    @Override
    public @NotNull AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(pos).grow(1.0D);
    }
}