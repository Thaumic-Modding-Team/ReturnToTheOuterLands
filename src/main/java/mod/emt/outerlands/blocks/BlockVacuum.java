package mod.emt.outerlands.blocks;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.client.fx.FXVacuumVortex;
import mod.emt.outerlands.registry.ModBlocksOL;
import mod.emt.outerlands.utils.OLDamageSource;
import net.minecraft.block.Block;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import thaumcraft.api.entities.IEldritchMob;
import thaumcraft.api.entities.ITaintedMob;
import thaumcraft.client.fx.ParticleEngine;
import thaumcraft.client.fx.particles.FXGenericP2P;

import java.util.Objects;
import java.util.Random;

public class BlockVacuum extends Block {
    private static final int damageSpread = 3;
    private static final int maxSpread = 12;
    private static final int updateDelay = 5;

    public static final PropertyInteger SPREAD = PropertyInteger.create("spread", 0, maxSpread);

    public BlockVacuum(String name) {
        super(new MaterialAiry(MapColor.AIR));
        this.setDefaultState(blockState.getBaseState().withProperty(SPREAD, 0));
        this.setRegistryName(OuterLands.MOD_ID, name);
        this.setTranslationKey(Objects.requireNonNull(getRegistryName()).toString());
        this.setBlockUnbreakable();
        this.setResistance(6000000.0F);
        this.setTickRandomly(true);
    }

    @Override
    protected @NotNull BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, SPREAD);
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(SPREAD, Math.max(0, Math.min(maxSpread, meta)));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(SPREAD);
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull EnumBlockRenderType getRenderType(@NotNull IBlockState state) {
        return EnumBlockRenderType.INVISIBLE;
    }

    @SuppressWarnings("deprecation")
    @Override
    public AxisAlignedBB getCollisionBoundingBox(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return NULL_AABB;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isOpaqueCube(@NotNull IBlockState state) {
        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isFullCube(@NotNull IBlockState state) {
        return false;
    }

    @Override
    public boolean isPassable(@NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return true;
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull BlockFaceShape getBlockFaceShape(@NotNull IBlockAccess world, @NotNull IBlockState state, @NotNull BlockPos pos, @NotNull EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
    }

    @Override
    public boolean canCollideCheck(@NotNull IBlockState state, boolean hitIfLiquid) {
        return false;
    }

    @Override
    public boolean isReplaceable(@NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return true;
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
    public int getLightOpacity(IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return state.getValue(SPREAD) * 21;
    }

    @Override
    public void getDrops(@NotNull NonNullList<ItemStack> drops, @NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull IBlockState state, int fortune) {
    }

    @Override
    public void onBlockAdded(World world, @NotNull BlockPos pos, @NotNull IBlockState state) {
        if (!world.isRemote) {
            world.scheduleUpdate(pos, this, updateDelay);
        }
    }

    private void scheduleAdjacentVacuum(World world, BlockPos pos) {
        for (EnumFacing face : EnumFacing.VALUES) {
            BlockPos adjacent = pos.offset(face);

            if (!world.isBlockLoaded(adjacent)) {
                continue;
            }

            if (world.getBlockState(adjacent).getBlock() == this) {
                world.scheduleUpdate(adjacent, this, updateDelay);
            }
        }
    }

    private void check(World world, BlockPos pos, IBlockState state) {
        if (world.isRemote || state.getBlock() != this) {
            return;
        }

        int spread = state.getValue(SPREAD);
        boolean connected = spread == 0;
        boolean unloadedNeighbor = false;

        // Check connection to a stronger vacuum source
        if (!connected) {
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
                if ((isActiveStarfield(neighbor) && spread == 1) || (neighbor.getBlock() == this && neighbor.getValue(SPREAD) < spread)) {
                    connected = true;
                    break;
                }
            }
        }

        if (connected) {
            // Spread into air or replace weaker vacuum
            if (spread < maxSpread) {
                for (EnumFacing face : EnumFacing.VALUES) {
                    BlockPos adjacent = pos.offset(face);

                    if (world.isOutsideBuildHeight(adjacent) || !world.isBlockLoaded(adjacent)) {
                        continue;
                    }

                    IBlockState neighbor = world.getBlockState(adjacent);
                    boolean air = neighbor.getBlock() == Blocks.AIR;
                    boolean weakerVacuum = neighbor.getBlock() == this && neighbor.getValue(SPREAD) > spread + 1;

                    if (air || weakerVacuum) {
                        if (world.setBlockState(adjacent, getStateFromMeta(spread + 1), 18)) {
                            world.scheduleUpdate(adjacent, this, updateDelay);
                            world.scheduleUpdate(pos, this, updateDelay);
                            scheduleAdjacentVacuum(world, adjacent);
                            break;
                        }
                    }
                }
            }
        } else {
            if (unloadedNeighbor) {
                return;
            }

            // Weaken vacuum when sealed
            if (spread < maxSpread) {
                if (world.setBlockState(pos, getStateFromMeta(spread + 1), 18)) {
                    world.scheduleUpdate(pos, this, updateDelay);
                    scheduleAdjacentVacuum(world, pos);
                }
            } else {
                // Remove vacuum when spread reaches zero
                if (world.setBlockState(pos, Blocks.AIR.getDefaultState(), 18)) {
                    scheduleAdjacentVacuum(world, pos);
                }
            }
        }
    }

    private boolean isActiveStarfield(IBlockState state) {
        return state.getBlock() == ModBlocksOL.STARFIELD && state.getValue(BlockStarfield.EXPOSED);
    }

    private boolean hasStarfieldSource(World world, BlockPos pos) {
        for (EnumFacing face : EnumFacing.VALUES) {
            BlockPos adjacent = pos.offset(face);
            if (!world.isOutsideBuildHeight(adjacent) && world.isBlockLoaded(adjacent) && isActiveStarfield(world.getBlockState(adjacent))) {
                return true;
            }
        }
        return false;
    }

    private BlockPos findSource(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);

        if (state.getBlock() != this) {
            return pos;
        }

        int spread = state.getValue(SPREAD);

        if (spread == 0) {
            return pos;
        }

        for (EnumFacing face : EnumFacing.VALUES) {
            BlockPos adjacent = pos.offset(face);

            if (!world.isBlockLoaded(adjacent)) {
                continue;
            }

            IBlockState neighbor = world.getBlockState(adjacent);

            if (spread == 1 && isActiveStarfield(neighbor)) {
                return adjacent;
            }

            if (neighbor.getBlock() == this && neighbor.getValue(SPREAD) < spread) {
                return findSource(world, adjacent);
            }
        }

        return pos;
    }

    @Override
    public void updateTick(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state, @NotNull Random random) {
        check(world, pos, state);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void neighborChanged(@NotNull IBlockState state, World world, @NotNull BlockPos pos, @NotNull Block block, @NotNull BlockPos fromPos) {
        if (!world.isRemote) {
            world.scheduleUpdate(pos, this, updateDelay);
        }
    }

    @Override
    public void breakBlock(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state) {
        super.breakBlock(world, pos, state);

        if (!world.isRemote) {
            scheduleAdjacentVacuum(world, pos);
        }
    }

    @Override
    public void onEntityCollision(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state, @NotNull Entity entity) {
        if (entity instanceof IEldritchMob || entity instanceof ITaintedMob) {
            return;
        }

        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;

            if (player.capabilities.isCreativeMode || player.isSpectator()) {
                return;
            }
        }

        if (entity.isEntityInvulnerable(OLDamageSource.BLACK_HOLE)) {
            return;
        }

        int spread = state.getValue(SPREAD);

        if (!world.isRemote && spread <= damageSpread
                && (spread == 0 || world.rand.nextInt(100) < maxSpread - spread)) {
            entity.hurtResistantTime = 0;
            entity.attackEntityFrom(OLDamageSource.BLACK_HOLE, spread == 0 ? 10.0F : 1.0F);
        }

        // Pull entities toward stronger vacuum blocks
        if (spread > 0 && (entity.canBePushed() || entity instanceof EntityItem)) {
            for (EnumFacing face : EnumFacing.VALUES) {
                BlockPos adjacent = pos.offset(face);

                if (!world.isBlockLoaded(adjacent)) {
                    continue;
                }

                IBlockState neighbor = world.getBlockState(adjacent);

                if ((spread == 1 && isActiveStarfield(neighbor)) || (neighbor.getBlock() == this && neighbor.getValue(SPREAD) < spread)) {
                    float verticalResistance = entity instanceof EntityItem ? 1.0F : 15.0F;
                    entity.motionX += (float) face.getXOffset() / (15.0F * (spread + 1));
                    entity.motionY += (float) face.getYOffset() / (verticalResistance * (spread + 1));
                    entity.motionZ += (float) face.getZOffset() / (15.0F * (spread + 1));
                }
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, @NotNull World world, @NotNull BlockPos pos, @NotNull Random random) {
        int spread = state.getValue(SPREAD);

        if (spread > 3 && random.nextInt(500) < spread) {
            BlockPos source = findSource(world, pos);

            if (!source.equals(pos)) {
                FXGenericP2P particle = new FXGenericP2P(world, pos.getX() + random.nextFloat(), pos.getY() + random.nextFloat(), pos.getZ() + random.nextFloat(), source.getX() + 0.5, source.getY() + 0.5, source.getZ() + 0.5);
                particle.setRBGColorF(1.0F, 1.0F, 1.0F);
                particle.setAlphaF(0.4F);
                particle.setGridSize(64);
                particle.setParticles(192, 14, 1);
                particle.setLoop(true);
                particle.setScale(3.0F);
                particle.setLayer(0);
                ParticleEngine.addEffect(world, particle);
            }
        }

        if (spread > 0 && spread <= 6 && random.nextInt(30) < 7 - spread) {
            BlockPos source = findSource(world, pos);

            if (!source.equals(pos)) {
                spawnVacuumVortex(world, pos, source, random);
            }
        }

        if (spread <= maxSpread) {
            OuterLands.proxy.playVacuumSound(world, findSource(world, pos));
        }
    }

    @SideOnly(Side.CLIENT)
    private void spawnVacuumVortex(World world, BlockPos pos, BlockPos source, Random random) {
        Vec3d target = new Vec3d(source).add(0.5D, 0.5D, 0.5D);
        Vec3d center = new Vec3d(pos).add(0.5D, 0.5D, 0.5D);
        Vec3d direction = center.subtract(target).normalize();
        EnumFacing facing = null;
        double alignment = -Double.MAX_VALUE;

        for (EnumFacing face : EnumFacing.VALUES) {
            BlockPos adjacent = source.offset(face);

            if (!world.isBlockLoaded(adjacent)) {
                continue;
            }

            if (world.getBlockState(adjacent).getBlock() != this) {
                continue;
            }

            Vec3d normal = new Vec3d(face.getDirectionVec());
            double dot = direction.dotProduct(normal);

            if (dot > alignment) {
                alignment = dot;
                facing = face;
            }
        }

        if (facing == null) {
            return;
        }

        Vec3d axis = new Vec3d(facing.getDirectionVec());
        int count = 1 + random.nextInt(2);

        for (int i = 0; i < count; i++) {
            Vec3d origin = new Vec3d(pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble());
            ParticleEngine.addEffect(world, new FXVacuumVortex(world, origin, target, axis));
        }
    }

    public static class MaterialAiry extends Material {
        public MaterialAiry(MapColor color) {
            super(color);
        }

        @Override
        public boolean isSolid() {
            return false;
        }

        @Override
        public boolean isReplaceable() {
            return true;
        }

        @Override
        public boolean blocksLight() {
            return false;
        }

        @Override
        public boolean blocksMovement() {
            return false;
        }
    }
}
