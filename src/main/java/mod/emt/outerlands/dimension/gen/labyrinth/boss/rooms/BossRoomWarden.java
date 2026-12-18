package mod.emt.outerlands.dimension.gen.labyrinth.boss.rooms;

import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossRoomBase;
import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossRoomContext;
import mod.emt.outerlands.registry.ModBlocksOL;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import thaumcraft.api.blocks.BlocksTC;

public final class BossRoomWarden extends BossRoomBase {
    @Override
    public boolean generate(BossRoomContext context) {
        World world = context.getWorld();
        BlockPos lockPos = context.getLockPos();
        BlockPos center = context.getCenter();
        EnumFacing forward = context.getForward();
        EnumFacing sideways = context.getSideways();

        // Pathways
        for (int depth = -11; depth <= 4; ++depth) {
            for (int width = -2; width <= 2; ++width) {
                BlockPos floor = center.offset(forward, depth).offset(sideways, width).down();
                IBlockState state = Math.abs(width) == 2 ? ANCIENT_RUNES : SMOOTH_ANCIENT_BRICKS;
                world.setBlockState(floor, state, 2);
            }
        }

        // Obelisks + Loot
        for (int side = -8; side <= 8; side += 16) {
            for (int depth : new int[]{-3, 8}) {
                BlockPos obelisk = center.offset(sideways, side).offset(forward, depth);
                generateObelisk(world, obelisk);
                generateObeliskLoot(world, obelisk);
            }
        }

        // Ancient Pedestals
        for (int side = -4; side <= 4; side += 8) {
            for (int depth : new int[]{-7, 0}) {
                BlockPos pedestal = center.offset(sideways, side).offset(forward, depth);
                world.setBlockState(pedestal, BlocksTC.pedestalAncient.getDefaultState(), 2);
            }
        }

        // Platform
        BlockPos sanctuary = center.offset(forward, 8);
        generatePlatform(world, sanctuary, forward);

        EntityLiving entity = createBoss(context);
        if (!(entity instanceof EntityMob)) {
            return false;
        }

        EntityMob boss = (EntityMob) entity;

        if (!spawnBoss(world, boss, sanctuary.up(2), lockPos, center)) {
            return false;
        }

        return true;
    }

    private static void generateObeliskLoot(World world, BlockPos pos) {
        for (int a = -1; a <= 1; a += 2) {
            for (int b = -1; b <= 1; b += 2) {
                BlockPos lootPos = pos.add(a, 0, b);
                if (world.isAirBlock(lootPos) && world.rand.nextFloat() < 0.90F) {
                    float rarity = world.rand.nextFloat();
                    int type = rarity < 0.10F ? 2 : rarity < 0.30F ? 1 : 0;
                    placeUrn(world, lootPos, type);
                }
            }
        }
    }

    private static void generatePlatform(World world, BlockPos center, EnumFacing forward) {
        EnumFacing sideways = forward.rotateY();

        for (int width = -3; width <= 3; ++width) {
            for (int depth = -2; depth <= 2; ++depth) {
                BlockPos pos = center.offset(sideways, width).offset(forward, depth);
                world.setBlockState(pos, ANCIENT_STONE, 2);
                IBlockState state = Math.abs(width) == 3 || Math.abs(depth) == 2 ? ANCIENT_RUNES : SMOOTH_ANCIENT_BRICKS;
                world.setBlockState(pos.up(), state, 2);
            }
        }

        // Stairs
        IBlockState stairs = ANCIENT_STAIRS.withProperty(BlockStairs.FACING, forward).withProperty(BlockStairs.HALF, BlockStairs.EnumHalf.BOTTOM);

        for (int width = -2; width <= 2; ++width) {
            BlockPos step = center.offset(sideways, width).offset(forward, -3);
            world.setBlockState(step, ANCIENT_STONE, 2);
            world.setBlockState(step.up(), stairs, 2);
            world.setBlockState(step.offset(forward, -1), stairs, 2);
        }

        world.setBlockState(center.up(), GLOWING_CRUSTED_STONE, 2);

        // Totems
        BlockPos top = center.up(2);
        generateTotem(world, top.offset(sideways, -3).offset(forward, 2), 4, ModBlocksOL.ELDRITCH_TOTEM_WRATH.getDefaultState());
        generateTotem(world, top.offset(sideways, 3).offset(forward, 2), 4, ModBlocksOL.ELDRITCH_TOTEM_DEITY.getDefaultState());
        generateTotem(world, top.offset(sideways, -3).offset(forward, -2), 2, ModBlocksOL.ELDRITCH_TOTEM_WISDOM.getDefaultState());
        generateTotem(world, top.offset(sideways, 3).offset(forward, -2), 2, ModBlocksOL.ELDRITCH_TOTEM_GUARDIAN.getDefaultState());
    }

    private static void generateTotem(World world, BlockPos pos, int height, IBlockState head) {
        IBlockState pole = ModBlocksOL.ELDRITCH_TOTEM_POLE.getDefaultState();

        for (int y = 0; y < height - 1; ++y) {
            world.setBlockState(pos.up(y), pole, 2);
        }

        world.setBlockState(pos.up(height - 1), head, 2);
    }
}
