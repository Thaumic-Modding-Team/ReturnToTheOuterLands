package mod.emt.outerlands.tiles;

import com.invadermonky.thaumicapi.api.ThaumicAPI;
import com.invadermonky.thaumicapi.api.entity.EnumPortalType;
import mod.emt.outerlands.config.OuterLandsConfig;
import mod.emt.outerlands.dimension.gen.labyrinth.MazeHandler;
import mod.emt.outerlands.entity.IRitualCleric;
import mod.emt.outerlands.network.PacketHandler;
import mod.emt.outerlands.network.packets.PacketFXCultistPortal;
import mod.emt.outerlands.registry.ModSoundsOL;
import mod.emt.outerlands.utils.helpers.WorldHelper;
import mod.emt.outerlands.utils.world.WorldSavedDataOL;
import mod.emt.outerlands.utils.helpers.LogHelper;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.DimensionType;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import org.jetbrains.annotations.NotNull;
import thaumcraft.api.casters.IInteractWithCaster;
import thaumcraft.common.entities.monster.cult.EntityCultist;
import thaumcraft.common.entities.monster.cult.EntityCultistCleric;
import thaumcraft.common.entities.monster.cult.EntityCultistPortalLesser;
import thecodex6824.thaumicaugmentation.api.TASounds;
import thecodex6824.thaumicaugmentation.api.augment.AugmentAPI;
import thecodex6824.thaumicaugmentation.api.augment.CapabilityAugmentableItem;
import thecodex6824.thaumicaugmentation.api.augment.IAugmentableItem;
import thecodex6824.thaumicaugmentation.api.impetus.CapabilityImpetusStorage;
import thecodex6824.thaumicaugmentation.api.impetus.IImpetusStorage;
import thecodex6824.thaumicaugmentation.api.impetus.ImpetusAPI;
import thecodex6824.thaumicaugmentation.common.entity.EntityTAEldritchGuardian;
import thecodex6824.thaumicaugmentation.common.item.ItemRiftEnergyCasterAugment;
import thecodex6824.thaumicaugmentation.common.network.PacketAugmentableItemSync;
import thecodex6824.thaumicaugmentation.common.network.TANetwork;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class TileEldritchAltar extends TileEntity implements IInteractWithCaster, ITickable {
    public static final byte SPAWN_TYPE_CRIMSON = 0;
    public static final byte SPAWN_TYPE_ELDRITCH = 1;
    public static int CULTIST_LIMIT = 8;

    private static final int[][] CLERIC_OFFSETS = {
            {-2, -2},
            {-2, 2},
            {2, -2},
            {2, 2}
    };

    private boolean spawner;
    private boolean spawnedClerics;
    private boolean ritualCompleted;
    private boolean guardianInvasion;

    private byte spawnType = SPAWN_TYPE_ELDRITCH;
    private byte eyes;

    private int counter;
    private int portalChargeTicks;
    private int clericRecruitmentCooldown;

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

    public boolean isSpawner() {
        return spawner;
    }

    public void setSpawner(boolean spawner) {
        this.spawner = spawner;
        markDirty();
    }

    public byte getSpawnType() {
        return spawnType;
    }

    public void setSpawnType(byte spawnType) {
        this.spawnType = (byte) MathHelper.clamp(spawnType, 0, 1);
        markDirty();
    }

    public boolean isPortalOpen() {
        if (world == null) return false;
        TileEntity tile = world.getTileEntity(pos.up());
        return tile instanceof TileEldritchPortal && ((TileEldritchPortal) tile).isOpen();
    }

    public boolean isPortalCharging() {
        return portalChargeTicks > 0;
    }

    public boolean isRitualCompleted() {
        return ritualCompleted;
    }

    public boolean isCrimsonPhase() {
        return isSpawner() && spawnType == SPAWN_TYPE_CRIMSON && !ritualCompleted;
    }

    @Override
    public void update() {
        if (world == null || world.isRemote) {
            return;
        }

        if (portalChargeTicks > 0) {
            if (--portalChargeTicks == 0) {
                finishPortalOpening();
            }
            markDirty();
        }

        if (!isSpawner() || world.getDifficulty() == EnumDifficulty.PEACEFUL) {
            return;
        }

        if (isCrimsonPhase() && !spawnedClerics) {
            spawnClerics();
            return;
        }

        if (!world.isAnyPlayerWithinRangeAt(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 48.0)) {
            return;
        }

        boolean crimsonPhase = isCrimsonPhase();

        if (!crimsonPhase && (!isPortalOpen() || !guardianInvasion)) {
            counter = 0;
            return;
        }

        if (crimsonPhase && clericRecruitmentCooldown > 0) {
            clericRecruitmentCooldown--;
            if (clericRecruitmentCooldown % 20 == 0) {
                markDirty();
            }
        }

        int interval = crimsonPhase ? OuterLandsConfig.obelisk.reinforcementInterval : OuterLandsConfig.obelisk.guardianSpawnInterval;

        if (interval <= 0 || ++counter < interval) {
            return;
        }

        counter = 0;

        if (crimsonPhase) {
            updateCrimsonSpawner();
        } else {
            spawnGuardian();
        }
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

        int impetusCost = OuterLandsConfig.obelisk.impetusCost;
        ItemStack conductor = ItemStack.EMPTY;

        if (impetusCost > 0) {
            conductor = findImpetusConductor(stack);

            if (conductor.isEmpty()) {
                return false;
            }
        }

        TileEldritchPortal portal = (TileEldritchPortal) tile;

        if (world.isRemote) {
            return true;
        }

        if (isPortalCharging()) {
            return true;
        }

        if (portal.isOpen()) {
            portal.setOpen(false);
            guardianInvasion = false;
            counter = 0;
            markDirty();
            world.playSound(null, pos, ModSoundsOL.PORTAL_OPEN.getSoundEvent(), SoundCategory.BLOCKS, 1.0F, 0.7F);
            return true;
        }

        if (impetusCost == 0) {
            if (!checkForMaze()) {
                player.sendStatusMessage(new TextComponentTranslation("chat.outerlands:eldritch_altar_error"), true);
                return true;
            }

            portalChargeTicks = 0;
            finishPortalOpening();
            return true;
        }

        IImpetusStorage storage = conductor.getCapability(CapabilityImpetusStorage.IMPETUS_STORAGE, null);
        if (storage == null || !storage.canExtract() || storage.getEnergyStored() < impetusCost) {
            player.sendStatusMessage(new TextComponentTranslation("chat.outerlands:insufficient_impetus"), true);
            return true;
        }

        if (!checkForMaze()) {
            player.sendStatusMessage(new TextComponentTranslation("chat.outerlands:eldritch_altar_error"), true);
            return true;
        }

        if (!ImpetusAPI.tryExtractFully(storage, impetusCost)) {
            player.sendStatusMessage(new TextComponentTranslation("chat.outerlands:insufficient_impetus"), true);
            return true;
        }

        storage.onEnergyChanged();
        player.inventory.markDirty();
        syncCasterAugments(player, stack);
        portalChargeTicks = 120;
        world.playSound(null, pos.up(), TASounds.RIFT_ENERGY_ZAP, SoundCategory.BLOCKS, 1.0F, 1.0F);

        for (int i = 0; i < 4; ++i) {
            ImpetusAPI.createImpetusParticles(world, player.getPositionVector().add(0, player.height / 2.0D, 0), new Vec3d(pos.up()).add(0.5D, 0.5D, 0.5D));
        }

        sync();
        return true;
    }

    private ItemStack findImpetusConductor(ItemStack caster) {
        IAugmentableItem augmentable = caster.getCapability(CapabilityAugmentableItem.AUGMENTABLE_ITEM, null);

        if (augmentable == null) {
            return ItemStack.EMPTY;
        }

        for (ItemStack augment : augmentable.getAllAugments()) {
            if (!augment.isEmpty() && augment.getItem() instanceof ItemRiftEnergyCasterAugment) {
                return augment;
            }
        }

        return ItemStack.EMPTY;
    }

    private void finishPortalOpening() {
        if (world == null || world.isRemote || !hasAllEyes()) {
            sync();
            return;
        }

        TileEntity tile = world.getTileEntity(pos.up());
        if (!(tile instanceof TileEldritchPortal) || ((TileEldritchPortal) tile).isOpen()) {
            sync();
            return;
        }

        ((TileEldritchPortal) tile).setOpen(true);
        counter = 0;
        world.playSound(null, pos, ModSoundsOL.PORTAL_OPEN.getSoundEvent(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        guardianInvasion = false;

        if (isCrimsonPhase()) {
            completeRitual();
        } else {
            guardianInvasion = isSpawner() && world.getDifficulty() != EnumDifficulty.PEACEFUL && world.rand.nextDouble() < OuterLandsConfig.obelisk.invasionChance;

            if (guardianInvasion) {
                int min = Math.min(OuterLandsConfig.obelisk.minInitialGuardians, OuterLandsConfig.obelisk.guardianLimit);
                int max = MathHelper.clamp(OuterLandsConfig.obelisk.maxInitialGuardians, min, OuterLandsConfig.obelisk.guardianLimit);
                int count = MathHelper.getInt(world.rand, min, max);

                for (int i = 0; i < count; i++) {
                    spawnGuardian();
                }
            }
        }

        sync();
    }

    public boolean checkForMaze() {
        if (world == null || world.isRemote || world.provider.getDimension() != DimensionType.OVERWORLD.getId()) {
            return false;
        }

        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;

        if (MazeHandler.hasEntrance(world, chunkX, chunkZ)) {
            return true;
        }

        int w = 15 + world.rand.nextInt(8) * 2;
        int h = 15 + world.rand.nextInt(8) * 2;

        LogHelper.debug("Generating labyrinth from altar at chunk {}, {} with dimensions {} x {}", chunkX, chunkZ, w, h);
        boolean generated = MazeHandler.generateMaze(world, chunkX, chunkZ, w, h, world.rand.nextLong());
        LogHelper.debug("Labyrinth generation at chunk {}, {} result: {}", chunkX, chunkZ, generated);
        return generated;
    }

    public void completeRitual() {
        if (world == null || world.isRemote || !isCrimsonPhase() || !hasAllEyes()) {
            return;
        }

        TileEntity tile = world.getTileEntity(pos.up());
        if (!(tile instanceof TileEldritchPortal) || !((TileEldritchPortal) tile).isOpen()) {
            return;
        }

        ritualCompleted = true;
        clericRecruitmentCooldown = 0;
        counter = 0;
        spawner = true;
        markDirty();

        if (world.getDifficulty() != EnumDifficulty.PEACEFUL) {
            TextComponentTranslation message = new TextComponentTranslation("chat.outerlands:altar_crimson");
            message.getStyle().setColor(TextFormatting.RED);

            for (EntityPlayer player : world.playerEntities) {
                if (player.getDistanceSq(pos) < 300.0D) {
                    player.sendMessage(message);
                }
            }

            spawnLesserPortals();
        }

        sync();
    }

    private void updateCrimsonSpawner() {
        boolean[] occupied = getOccupiedRitualPositions();

        if (hasVacantRitualPosition(occupied) && clericRecruitmentCooldown <= 0) {
            if (recruitCleric(occupied)) {
                return;
            }
        }

        spawnGuards();
    }

    private void spawnClerics() {
        boolean[] occupied = getOccupiedRitualPositions();

        for (int i = 0; i < CLERIC_OFFSETS.length; i++) {
            if (occupied[i]) {
                continue;
            }

            BlockPos target = getRitualPosition(i);

            if (!hasSolidGround(target)) {
                continue;
            }

            EntityCultistCleric cleric = new EntityCultistCleric(world);
            cleric.setPosition(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D);

            if (!canSpawnAt(cleric)) {
                continue;
            }

            cleric.setHomePosAndDistance(pos, 8);
            cleric.onInitialSpawn(world.getDifficultyForLocation(target), null);
            ((IRitualCleric) cleric).outerlands$setRitualPosition(target);
            cleric.enablePersistence();

            if (world.spawnEntity(cleric)) {
                cleric.setIsRitualist(true);
                spawnCultistParticles(cleric);
            }
        }

        spawnedClerics = true;
        clericRecruitmentCooldown = OuterLandsConfig.obelisk.reinforcementInterval;
        markDirty();
    }

    private boolean recruitCleric(boolean[] occupied) {
        for (int i = 0; i < CLERIC_OFFSETS.length; i++) {
            if (occupied[i]) {
                continue;
            }

            BlockPos ritualPos = getRitualPosition(i);

            if (!hasSolidGround(ritualPos)) {
                continue;
            }

            for (int attempt = 0; attempt < 8; attempt++) {
                BlockPos spawnPos = getClericRecruitmentPosition();

                if (!hasSolidGround(spawnPos)) {
                    continue;
                }

                EntityCultistCleric cleric = new EntityCultistCleric(world);
                cleric.setPosition(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D);

                if (!canSpawnAt(cleric)) {
                    continue;
                }

                cleric.setHomePosAndDistance(pos, 8);
                cleric.onInitialSpawn(world.getDifficultyForLocation(spawnPos), null);
                ((IRitualCleric) cleric).outerlands$setRitualPosition(ritualPos);
                cleric.setIsRitualist(false);

                if (world.spawnEntity(cleric)) {
                    spawnCultistParticles(cleric);
                    clericRecruitmentCooldown = OuterLandsConfig.obelisk.reinforcementInterval;
                    markDirty();
                    return true;
                }
            }
        }

        return false;
    }

    private BlockPos getRitualPosition(int index) {
        return pos.add(CLERIC_OFFSETS[index][0], 0, CLERIC_OFFSETS[index][1]);
    }

    private boolean[] getOccupiedRitualPositions() {
        boolean[] occupied = new boolean[CLERIC_OFFSETS.length];
        AxisAlignedBB area = new AxisAlignedBB(pos).grow(48.0D, 32.0D, 48.0D);
        List<EntityCultistCleric> clerics = world.getEntitiesWithinAABB(EntityCultistCleric.class, area);

        for (EntityCultistCleric cleric : clerics) {
            if (!cleric.isEntityAlive() || !cleric.hasHome() || !pos.equals(cleric.getHomePosition())) {
                continue;
            }

            BlockPos ritualPos = ((IRitualCleric) cleric).outerlands$getRitualPosition();

            if (ritualPos == null) {
                continue;
            }

            for (int i = 0; i < CLERIC_OFFSETS.length; i++) {
                if (getRitualPosition(i).equals(ritualPos)) {
                    occupied[i] = true;
                    break;
                }
            }
        }

        return occupied;
    }

    private boolean hasVacantRitualPosition(boolean[] occupied) {
        for (boolean position : occupied) {
            if (!position) {
                return true;
            }
        }

        return false;
    }

    private BlockPos getClericRecruitmentPosition() {
        double angle = world.rand.nextDouble() * Math.PI * 2.0D;
        double distance = 5.0D + world.rand.nextDouble() * 3.0D;
        int x = (int) Math.round(Math.cos(angle) * distance);
        int z = (int) Math.round(Math.sin(angle) * distance);
        int y = MathHelper.getInt(world.rand, -2, 2);
        return pos.add(x, y, z);
    }

    private void spawnGuards() {
        AxisAlignedBB area = new AxisAlignedBB(pos).grow(24.0D, 16.0D, 24.0D);

        if (world.getEntitiesWithinAABB(EntityCultist.class, area, EntityCultist::isEntityAlive).size() >= CULTIST_LIMIT) {
            return;
        }

        for (int attempt = 0; attempt < 4; attempt++) {
            BlockPos target = getRandomSpawnPosition();

            if (!hasSolidGround(target)) {
                continue;
            }

            EntityLivingBase cultist = ThaumicAPI.getCultistPortalRegistry().getWeightedPortalSpawn(EnumPortalType.LESSER, this.world);
            if(cultist != null) {
                cultist.setPosition(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D);

                if (!canSpawnAt(cultist)) {
                    continue;
                }

                if (cultist instanceof EntityLiving)
                    ((EntityLiving) cultist).onInitialSpawn(world.getDifficultyForLocation(target), null);

                if (cultist instanceof EntityCreature)
                    ((EntityCreature) cultist).setHomePosAndDistance(pos, 16);

                if (cultist instanceof EntityCultistCleric) {
                    EntityCultistCleric cleric = (EntityCultistCleric) cultist;
                    cleric.setIsRitualist(false);
                    ((IRitualCleric) cleric).outerlands$setRitualPosition(null);
                }

                if (world.spawnEntity(cultist)) {
                    spawnCultistParticles(cultist);
                    return;
                }
            }
        }
    }

    private void spawnLesserPortals() {
        if (!isSpawner() || spawnType != SPAWN_TYPE_CRIMSON || !ritualCompleted) {
            return;
        }

        int portalCount = OuterLandsConfig.obelisk.lesserPortalCount;
        if (portalCount <= 0) {
            return;
        }

        List<BlockPos> spawnedPositions = new ArrayList<>();
        double startingAngle = world.rand.nextDouble() * Math.PI * 2.0D;

        for (int i = 0; i < portalCount; i++) {
            double baseAngle = startingAngle + i * (Math.PI * 2.0D / portalCount);
            BlockPos spawned = trySpawnLesserPortal(baseAngle, 5, 8, spawnedPositions, false);

            if (spawned == null) {
                spawned = trySpawnLesserPortal(baseAngle, 9, 16, spawnedPositions, false);
            }

            if (spawned == null) {
                spawned = trySpawnLesserPortal(baseAngle, 5, 16, spawnedPositions, true);
            }

            if (spawned != null) {
                spawnedPositions.add(spawned);
            }
        }
    }

    @Nullable
    private BlockPos trySpawnLesserPortal(double baseAngle, int minDistance, int maxDistance, List<BlockPos> spawnedPositions, boolean unrestrictedAngle) {
        EntityCultistPortalLesser portal = new EntityCultistPortalLesser(world);

        for (int attempt = 0; attempt < 24; attempt++) {
            double angle;

            if (unrestrictedAngle) {
                angle = world.rand.nextDouble() * Math.PI * 2.0D;
            } else {
                angle = baseAngle + Math.toRadians(MathHelper.getInt(world.rand, -40, 40));
            }

            int distance = MathHelper.getInt(world.rand, minDistance, maxDistance);
            int x = (int) Math.round(Math.cos(angle) * distance);
            int z = (int) Math.round(Math.sin(angle) * distance);
            BlockPos column = pos.add(x, 0, z);

            if (!world.isBlockLoaded(column)) {
                continue;
            }

            for (int y = 4; y >= -6; y--) {
                BlockPos target = column.add(0, y, 0);

                if (!isValidLesserPortalPosition(target, spawnedPositions)) {
                    continue;
                }

                portal.setLocationAndAngles(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D, world.rand.nextFloat() * 360.0F, 0.0F);

                if (!canSpawnAt(portal)) {
                    continue;
                }

                portal.onInitialSpawn(world.getDifficultyForLocation(target), null);

                if (world.spawnEntity(portal)) {
                    //spawnCultistParticles(portal);
                    return target;
                }

                portal.setDead();
                return null;
            }
        }

        return null;
    }

    private boolean isValidLesserPortalPosition(BlockPos target, List<BlockPos> spawnedPositions) {
        if (!hasSolidGround(target)) {
            return false;
        }

        if (!world.isBlockLoaded(target.up()) || !world.isBlockLoaded(target.up(2))) {
            return false;
        }

        for (int y = 0; y <= 2; y++) {
            BlockPos check = target.up(y);
            IBlockState state = world.getBlockState(check);

            if (state.getMaterial().isLiquid() || state.getMaterial().blocksMovement()) {
                return false;
            }
        }

        double minSpacingSq = 4.0D * 4.0D;

        for (BlockPos previous : spawnedPositions) {
            double dx = previous.getX() - target.getX();
            double dz = previous.getZ() - target.getZ();

            if (dx * dx + dz * dz < minSpacingSq) {
                return false;
            }
        }

        return true;
    }

    private void spawnGuardian() {
        if (!guardianInvasion) {
            return;
        }

        AxisAlignedBB area = new AxisAlignedBB(pos).grow(24.0D, 16.0D, 24.0D);
        if (world.getEntitiesWithinAABB(EntityTAEldritchGuardian.class, area, EntityTAEldritchGuardian::isEntityAlive).size() >= OuterLandsConfig.obelisk.guardianLimit) {
            return;
        }

        for (int attempt = 0; attempt < 8; attempt++) {
            BlockPos target = getRandomSpawnPosition();

            if (!hasSolidGround(target)) {
                continue;
            }

            EntityTAEldritchGuardian guardian = new EntityTAEldritchGuardian(world);
            guardian.setPosition(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D);

            if (!canSpawnAt(guardian)) {
                continue;
            }

            guardian.onInitialSpawn(world.getDifficultyForLocation(target), null);
            guardian.setHomePosAndDistance(pos, 16);

            if (world.spawnEntity(guardian)) {
                guardian.spawnExplosionParticle();
                return;
            }
        }
    }

    private BlockPos getRandomSpawnPosition() {
        int x = MathHelper.getInt(world.rand, 4, 10) * MathHelper.getInt(world.rand, -1, 1);
        int y = MathHelper.getInt(world.rand, 0, 3) * MathHelper.getInt(world.rand, -1, 1);
        int z = MathHelper.getInt(world.rand, 4, 10) * MathHelper.getInt(world.rand, -1, 1);
        return pos.add(x, y, z);
    }

    private boolean hasSolidGround(BlockPos target) {
        return target.getY() > 0 && target.getY() < world.getHeight() && world.isBlockLoaded(target) && world.isBlockLoaded(target.down()) && world.getBlockState(target.down()).isSideSolid(world, target.down(), EnumFacing.UP);
    }

    private boolean canSpawnAt(EntityLivingBase entity) {
        AxisAlignedBB bounds = entity.getEntityBoundingBox();
        BlockPos min = new BlockPos(bounds.minX, bounds.minY, bounds.minZ);
        BlockPos max = new BlockPos(bounds.maxX, bounds.maxY, bounds.maxZ);

        if (!world.isAreaLoaded(min, max)) {
            return false;
        }

        return world.checkNoEntityCollision(bounds) && world.getCollisionBoxes(entity, bounds).isEmpty() && !world.containsAnyLiquid(bounds);
    }

    private void spawnCultistParticles(EntityLivingBase cultist) {
        PacketHandler.INSTANCE.sendToAllAround(new PacketFXCultistPortal(cultist.posX, cultist.posY, cultist.posZ, cultist.width, cultist.height),
                new NetworkRegistry.TargetPoint(world.provider.getDimension(), cultist.posX, cultist.posY, cultist.posZ, 64.0D));
    }

    private void syncCasterAugments(EntityPlayer player, ItemStack caster) {
        if (player.world.isRemote) return;
        IAugmentableItem augmentable = caster.getCapability(CapabilityAugmentableItem.AUGMENTABLE_ITEM, null);
        if (augmentable == null) return;
        int totalIndex = 0;
        for (Function<Entity, Iterable<ItemStack>> source : AugmentAPI.getAugmentableItemSources()) {
            for (ItemStack current : source.apply(player)) {
                if (current == caster) {
                    PacketAugmentableItemSync packet = new PacketAugmentableItemSync(player.getEntityId(), totalIndex, augmentable.getSyncNBT());
                    if (player instanceof EntityPlayerMP) {
                        TANetwork.INSTANCE.sendTo(packet, (EntityPlayerMP) player);
                    }
                    TANetwork.INSTANCE.sendToAllTracking(packet, player);
                    return;
                }
                ++totalIndex;
            }
        }
        player.inventoryContainer.detectAndSendChanges();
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
        compound.setInteger("portalChargeTicks", portalChargeTicks);
        compound.setByte("eyes", eyes);
        compound.setBoolean("spawnedClerics", spawnedClerics);
        compound.setBoolean("spawner", spawner);
        compound.setByte("spawntype", spawnType);
        compound.setBoolean("ritualCompleted", ritualCompleted);
        compound.setBoolean("guardianInvasion", guardianInvasion);
        compound.setInteger("clericRecruitmentCooldown", clericRecruitmentCooldown);
        return compound;
    }

    @Override
    public void readFromNBT(@NotNull NBTTagCompound compound) {
        super.readFromNBT(compound);

        portalChargeTicks = Math.max(0, compound.getInteger("portalChargeTicks"));
        eyes = (byte) MathHelper.clamp(compound.getByte("eyes"), 0, 4);
        spawnedClerics = compound.getBoolean("spawnedClerics");

        if (!compound.hasKey("spawner") && compound.hasKey("spawnerType")) {
            byte previousType = compound.getByte("spawnerType");
            spawner = previousType == SPAWN_TYPE_CRIMSON || previousType == SPAWN_TYPE_ELDRITCH;
            spawnType = previousType == SPAWN_TYPE_CRIMSON ? SPAWN_TYPE_CRIMSON : SPAWN_TYPE_ELDRITCH;
        } else {
            spawner = compound.getBoolean("spawner");
            spawnType = compound.hasKey("spawntype") ? (byte) MathHelper.clamp(compound.getByte("spawntype"), 0, 1) : SPAWN_TYPE_ELDRITCH;
        }

        ritualCompleted = compound.getBoolean("ritualCompleted");
        guardianInvasion = compound.getBoolean("guardianInvasion");
        clericRecruitmentCooldown = Math.max(0, compound.getInteger("clericRecruitmentCooldown"));

        if (ritualCompleted) {
            clericRecruitmentCooldown = 0;

            if (spawnType == SPAWN_TYPE_CRIMSON) {
                spawner = true;
            }
        }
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
    public void onLoad() {
        super.onLoad();

        if (world != null && !world.isRemote && world.provider.getDimension() == DimensionType.OVERWORLD.getId()) {
            WorldHelper.setStructurePosition(world, pos, WorldSavedDataOL.ELDRITCH_ALTAR);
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
