package mod.emt.outerlands.dimension.gen.labyrinth.boss.rooms;

import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossRoomBase;
import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossRoomContext;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class BossRoomGolem extends BossRoomBase {
    @Override
    public boolean generate(BossRoomContext context) {
        World world = context.getWorld();
        BlockPos lockPos = context.getLockPos();
        BlockPos center = context.getCenter();

        // Floor Runes
        for (int a = -8; a <= 8; ++a) {
            for (int b = -8; b <= 8; ++b) {
                BlockPos floor = center.add(a, -1, b);

                if (Math.abs(a) == 8 || Math.abs(b) == 8) {
                    world.setBlockState(floor, ANCIENT_RUNES, 2);
                } else if (Math.abs(a) <= 1 || Math.abs(b) <= 1) {
                    world.setBlockState(floor, SMOOTH_ANCIENT_BRICKS, 2);
                }
            }
        }

        // Obelisks
        for (int a = -8; a <= 8; a += 16) {
            for (int b = -8; b <= 8; b += 16) {
                generateObelisk(world, center.add(a, 0, b));
            }
        }

        // Loot
        generateVaultLoot(context);

        // Central Platform
        generatePlatform(world, center, 2);

        EntityLiving entity = createBoss(context);
        if (!(entity instanceof EntityMob)) {
            return false;
        }

        EntityMob boss = (EntityMob) entity;
        return spawnBoss(world, boss, center.up(), lockPos, null);
    }

    private static void generatePlatform(World world, BlockPos center, int radius) {
        for (int a = -radius; a <= radius; ++a) {
            for (int b = -radius; b <= radius; ++b) {
                BlockPos pos = center.add(a, 0, b);

                if (a == 0 && b == 0) {
                    world.setBlockState(pos, GLOWING_CRUSTED_STONE, 2);
                    continue;
                }

                if (Math.abs(a) < radius && Math.abs(b) < radius) {
                    world.setBlockState(pos, SMOOTH_ANCIENT_BRICKS, 2);
                    continue;
                }

                EnumFacing facing;

                if (a == -radius) {
                    facing = EnumFacing.EAST;
                } else if (a == radius) {
                    facing = EnumFacing.WEST;
                } else if (b == -radius) {
                    facing = EnumFacing.SOUTH;
                } else {
                    facing = EnumFacing.NORTH;
                }

                IBlockState stairs = ANCIENT_STAIRS.withProperty(BlockStairs.FACING, facing).withProperty(BlockStairs.HALF, BlockStairs.EnumHalf.BOTTOM);
                world.setBlockState(pos, stairs, 2);
            }
        }
    }

    private static void generateVaultLoot(BossRoomContext context) {
        World world = context.getWorld();
        List<BlockPos> positions = new ArrayList<>();

        for (int x = -11; x <= 11; ++x) {
            for (int z = -11; z <= 11; ++z) {
                if (Math.abs(x) <= 3 && Math.abs(z) <= 3) {
                    continue;
                }

                BlockPos pos = context.getRelativePos(x, 0, z);

                if (world.isAirBlock(pos)) {
                    positions.add(pos);
                }
            }
        }

        Collections.shuffle(positions, world.rand);
        int attempts = Math.min(64, positions.size());

        for (int i = 0; i < attempts; ++i) {
            BlockPos pos = positions.get(i);

            if (world.rand.nextFloat() >= 0.4F) {
                continue;
            }

            float rarity = world.rand.nextFloat();
            int type = rarity < 0.05F ? 2 : rarity < 0.2F ? 1 : 0;

            if (world.rand.nextFloat() < 0.3F) {
                placeCrate(world, pos, type);
            } else {
                placeUrn(world, pos, type);
            }
        }
    }
}