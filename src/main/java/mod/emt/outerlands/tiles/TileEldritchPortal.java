package mod.emt.outerlands.tiles;

import mod.emt.outerlands.dimension.TeleporterOuterLands;
import mod.emt.outerlands.dimension.gen.labyrinth.MazeHandler;
import mod.emt.outerlands.registry.ModDimensionsOL;
import mod.emt.outerlands.utils.helpers.WorldHelper;
import mod.emt.outerlands.utils.world.WorldSavedDataOL;
import mod.emt.outerlands.utils.helpers.LogHelper;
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
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.Constants;
import org.jetbrains.annotations.NotNull;
import thaumcraft.common.lib.SoundsTC;

import javax.annotation.Nullable;

public class TileEldritchPortal extends TileEntity implements ITickable {
    private static final String RETURN_PORTAL_TAG = "OuterLandsReturnPortal";
    private static final String RETURN_POSITION_TAG = "Position";
    public static final int OPEN_DURATION = 30;
    private static final int SOUND_INTERVAL = 250;
    private boolean open = false;
    private int openTicks = 0;
    private int prevOpenTicks = 0;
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
        sync();
    }

    public int getOpenTicks() {
        return openTicks;
    }

    public int getPrevOpenTicks() {
        return prevOpenTicks;
    }

    public float getOpenProgress(float partialTicks) {
        return MathHelper.clamp((prevOpenTicks + (openTicks - prevOpenTicks) * partialTicks) / OPEN_DURATION, 0.0F, 1.0F);
    }

    @Override
    public void update() {
        if (world == null) {
            return;
        }

        ++ticks;

        if (!world.isRemote && !open && world.provider.getDimension() == ModDimensionsOL.OUTER_LANDS.getId()) {
            setOpen(true);
        }

        prevOpenTicks = openTicks;
        if (open && openTicks < OPEN_DURATION) {
            ++openTicks;
        } else if (!open && openTicks > 0) {
            --openTicks;
        }

        if (!world.isRemote && prevOpenTicks != openTicks) {
            markDirty();
        }

        if (open && world.isRemote && ticks % SOUND_INTERVAL == 0) {
            world.playSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, SoundsTC.evilportal, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
        }
    }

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
        boolean entering = dimension == DimensionType.OVERWORLD.getId();

        if (!entering && dimension != ModDimensionsOL.OUTER_LANDS.getId()) {
            return false;
        }

        int destinationDimension = entering ? ModDimensionsOL.OUTER_LANDS.getId() : 0;
        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;
        WorldServer destinationWorld = server.getWorld(destinationDimension);

        if (destinationWorld == null) {
            LogHelper.debug("Destination dimension {} is unavailable", destinationDimension);
            return false;
        }

        BlockPos destinationPortal;

        if (entering) {
            if (!MazeHandler.hasEntrance(world, chunkX, chunkZ)) {
                LogHelper.debug("No registered labyrinth entrance at chunk {}, {}", chunkX, chunkZ);
                return false;
            }

            destinationPortal = MazeHandler.prepareEntrance(destinationWorld, chunkX, chunkZ);
        } else {
            destinationPortal = getReturnPortal(player, destinationWorld, chunkX, chunkZ);

            if (destinationPortal == null) {
                destinationPortal = TeleporterOuterLands.findPortalInChunk(destinationWorld, chunkX, chunkZ);
            }
        }

        if (destinationPortal == null) {
            LogHelper.debug("Destination portal not found in dimension {} at chunk {}, {}", destinationDimension, chunkX, chunkZ);
            return false;
        }

        BlockPos arrival = TeleporterOuterLands.findArrivalPosition(destinationWorld, destinationPortal, player);

        if (arrival == null) {
            LogHelper.debug("No valid arrival position for portal at {} in dimension {}", destinationPortal, destinationDimension);
            return false;
        }

        BlockPos sourcePortal = pos.toImmutable();
        player.changeDimension(destinationDimension, new TeleporterOuterLands(arrival));

        if (player.dimension != destinationDimension) {
            LogHelper.debug("Failed to teleport player {} to dimension {}", player.getName(), destinationDimension);
            return false;
        }

        if (entering) {
            saveReturnPortal(player, sourcePortal);
            // TODO: Complete Outer Lands entry research
        } else {
            player.getEntityData().removeTag(RETURN_PORTAL_TAG);
        }

        LogHelper.debug("Teleported player {} from dimension {} to dimension {} at {}", player.getName(), dimension, destinationDimension, arrival);
        return true;
    }

    private static void saveReturnPortal(EntityPlayerMP player, BlockPos portal) {
        NBTTagCompound data = player.getEntityData();
        NBTTagCompound returnData = new NBTTagCompound();
        returnData.setLong(RETURN_POSITION_TAG, portal.toLong());
        data.setTag(RETURN_PORTAL_TAG, returnData);
    }

    private static boolean hasReturnPortal(EntityPlayerMP player) {
        NBTTagCompound data = player.getEntityData();
        return data.hasKey(RETURN_PORTAL_TAG, Constants.NBT.TAG_COMPOUND);
    }

    @Nullable
    private static BlockPos getReturnPortal(EntityPlayerMP player, WorldServer world, int chunkX, int chunkZ) {
        if (!hasReturnPortal(player)) {
            return null;
        }

        NBTTagCompound returnData = player.getEntityData().getCompoundTag(RETURN_PORTAL_TAG);

        if (!returnData.hasKey(RETURN_POSITION_TAG, Constants.NBT.TAG_LONG)) {
            return null;
        }

        BlockPos portal = BlockPos.fromLong(returnData.getLong(RETURN_POSITION_TAG));

        if ((portal.getX() >> 4) != chunkX || (portal.getZ() >> 4) != chunkZ) {
            return null;
        }

        world.getChunkProvider().provideChunk(chunkX, chunkZ);
        TileEntity tile = world.getTileEntity(portal);

        if (!(tile instanceof TileEldritchPortal) || tile.isInvalid()) {
            return null;
        }

        return portal;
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
        prevOpenTicks = openTicks;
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
        int currentTicks = openTicks;
        int previousTicks = prevOpenTicks;
        readFromNBT(packet.getNbtCompound());
        openTicks = currentTicks;
        prevOpenTicks = previousTicks;

        if (world != null) {
            world.markBlockRangeForRenderUpdate(pos, pos);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (world != null && !world.isRemote && world.provider.getDimension() == ModDimensionsOL.OUTER_LANDS.getId()) {
            WorldHelper.setStructurePosition(world, pos, WorldSavedDataOL.ELDRITCH_PORTAL);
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
