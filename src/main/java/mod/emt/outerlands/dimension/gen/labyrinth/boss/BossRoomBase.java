package mod.emt.outerlands.dimension.gen.labyrinth.boss;

import javax.annotation.Nullable;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.dimension.gen.labyrinth.GenCommon;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import thaumcraft.api.blocks.BlocksTC;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.IUrnType;

public class BossRoomBase extends GenCommon {
    public boolean generate(BossRoomContext context) {
        World world = context.getWorld();
        BlockPos center = context.getCenter();

        // Spawn Boss
        EntityLiving boss = createBoss(context);

        if (boss == null) {
            return false;
        }

        return spawnBoss(world, boss, center, context.getLockPos(), null);
    }

    @Nullable
    protected static EntityLiving createBoss(BossRoomContext context) {
        try {
            EntityLiving boss = context.getEntry().getBossFactory().apply(context.getWorld());

            // Used to prevent cheesing by killing a summoned boss outside the boss room
            if (boss != null) {
                boss.getEntityData().setBoolean("OuterLandsBoss", true);
            }

            return boss;
        } catch (RuntimeException e) {
            OuterLands.LOGGER.error("Failed to create boss: {}", context.getEntry().getId(), e);
            return null;
        }
    }

    protected static void generateBrickWalls(World world, BlockPos center) {
        for (EnumFacing facing : EnumFacing.HORIZONTALS) {
            EnumFacing sideways = facing.rotateY();
            BlockPos wall = center.offset(facing, 13);

            for (int offset = -13; offset <= 13; ++offset) {
                for (int y = 0; y <= 8; ++y) {
                    BlockPos pos = wall.offset(sideways, offset).up(y);

                    if (world.getBlockState(pos).equals(ANCIENT_ROCK)) {
                        world.setBlockState(pos, ANCIENT_BRICKS, 2);
                    }
                }
            }
        }
    }

    protected static void generateObelisk(World world, BlockPos pos) {
        world.setBlockState(pos, ELDRITCH_CAPSTONE, 2);
        genObelisk(world, pos.up(2));
    }

    protected static void placeCrate(World world, BlockPos pos, int rarity) {
        Block crate;

        switch (rarity) {
            case 2:
                crate = BlocksTC.lootCrateRare;
                break;
            case 1:
                crate = BlocksTC.lootCrateUncommon;
                break;
            default:
                crate = BlocksTC.lootCrateCommon;
                break;
        }

        world.setBlockState(pos, crate.getDefaultState(), 2);
    }

    protected static void placeUrn(World world, BlockPos pos, int rarity) {
        IUrnType.UrnType type;

        switch (rarity) {
            case 2:
                type = IUrnType.UrnType.URN_RARE;
                break;
            case 1:
                type = IUrnType.UrnType.URN_UNCOMMON;
                break;
            default:
                type = IUrnType.UrnType.URN_COMMON;
                break;
        }

        world.setBlockState(pos, TABlocks.URN.getDefaultState().withProperty(IUrnType.URN_TYPE, type), 2);
    }

    protected static boolean spawnBoss(World world, EntityLiving boss, BlockPos spawnPos, BlockPos lockPos, @Nullable BlockPos home) {
        double x = spawnPos.getX() + 0.5D;
        double y = spawnPos.getY();
        double z = spawnPos.getZ() + 0.5D;
        double dx = lockPos.getX() - x;
        double dy = lockPos.getY() - (y + boss.getEyeHeight());
        double dz = lockPos.getZ() - z;
        double distance = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, distance));

        boss.setLocationAndAngles(x, y, z, yaw, pitch);
        boss.rotationYawHead = boss.rotationYaw;
        boss.renderYawOffset = boss.rotationYaw;
        boss.onInitialSpawn(world.getDifficultyForLocation(spawnPos), null);

        if (home != null && boss instanceof EntityCreature) {
            ((EntityCreature) boss).setHomePosAndDistance(home, 32);
        }

        boss.enablePersistence();
        return world.spawnEntity(boss);
    }
}