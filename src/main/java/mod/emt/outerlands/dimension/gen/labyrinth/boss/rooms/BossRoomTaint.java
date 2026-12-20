package mod.emt.outerlands.dimension.gen.labyrinth.boss.rooms;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossRoomBase;
import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossRoomContext;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import thaumcraft.api.blocks.BlocksTC;
import thaumcraft.common.entities.monster.boss.EntityTaintacleGiant;
import thaumcraft.common.entities.monster.tainted.EntityTaintacle;
import thaumcraft.common.lib.utils.BlockUtils;
import thaumcraft.common.lib.utils.EntityUtils;

public final class BossRoomTaint extends BossRoomBase {
    @Override
    public boolean generate(BossRoomContext context) {
        World world = context.getWorld();
        Random random = context.getRandom();
        BlockPos center = context.getCenter();
        IBlockState rock = BlocksTC.taintCrust.getDefaultState();
        IBlockState soil = BlocksTC.taintSoil.getDefaultState();
        EntityLiving boss = createBoss(context);

        if (boss == null) {
            return false;
        }

        boolean taintacleEncounter = boss instanceof EntityTaintacleGiant;
        List<int[]> offsets = new ArrayList<>();

        offsets.add(new int[]{0, 0});

        if (taintacleEncounter) {
            offsets.add(new int[]{3, 3});
            offsets.add(new int[]{-3, 3});
            offsets.add(new int[]{3, -3});
            offsets.add(new int[]{-3, -3});
        }

        int bossCount = offsets.size();

        if (taintacleEncounter) {
            for (int attempt = 0; attempt < 128 && offsets.size() < bossCount + 6; ++attempt) {
                int x = random.nextInt(21) - 10;
                int z = random.nextInt(21) - 10;

                if (Math.abs(x) <= 5 && Math.abs(z) <= 5) {
                    continue;
                }

                boolean tooClose = false;

                for (int[] offset : offsets) {
                    int dx = x - offset[0];
                    int dz = z - offset[1];

                    if (dx * dx + dz * dz < 16) {
                        tooClose = true;
                        break;
                    }
                }

                if (!tooClose) {
                    offsets.add(new int[]{x, z});
                }
            }
        }

        for (int a = -12; a <= 12; ++a) {
            for (int b = -12; b <= 12; ++b) {
                BlockPos base = center.add(b, 0, a);
                boolean spawnArea = false;

                for (int[] offset : offsets) {
                    if (Math.abs(b - offset[0]) <= 1 && Math.abs(a - offset[1]) <= 1) {
                        spawnArea = true;
                        break;
                    }
                }

                // ITS ALL TAINT!!!!
                if (spawnArea || ((Math.abs(a) != 4 && Math.abs(b) != 4 || !random.nextBoolean())
                        && (Math.abs(a) < 5 && Math.abs(b) < 5 || random.nextFloat() <= 0.33F)
                        && (Math.abs(a) < 7 && Math.abs(b) < 7 || random.nextFloat() <= 0.25F))) {
                    world.setBlockState(base.down(), soil, 2);
                } else {
                    world.setBlockState(base.down(), ANCIENT_ROCK, 2);
                }

                if (!spawnArea && random.nextFloat() < 0.15F && world.isAirBlock(base)) {
                    world.setBlockState(base, rock, 2);
                    if (random.nextFloat() < 0.20F && world.isAirBlock(base.up())) {
                        world.setBlockState(base.up(), rock, 2);
                    }
                }

                if (!spawnArea) {
                    for (int c = 0; c < 9; ++c) {
                        BlockPos p = base.up(c);

                        if (world.isAirBlock(p) && BlockUtils.isAdjacentToSolidBlock(world, p) && random.nextInt(3) != 0) {
                            world.setBlockState(p, BlocksTC.taintFibre.getDefaultState(), 2);
                        }
                    }
                }
            }
        }

        // Taintacles have their own special spawns, otherwise the boss spawns in the middle if it's from a custom entry
        // Spawn Boss
        if (!taintacleEncounter) {
            return spawnBoss(world, boss, center, context.getLockPos(), null);
        }

        // Taintacle Encounter
        boolean pairA = random.nextBoolean();
        boolean pairB = random.nextBoolean();
        boolean[] giants = {true, pairA, !pairA, pairB, !pairB};
        List<EntityTaintacle> spawned = new ArrayList<>();

        for (int i = 0; i < offsets.size(); ++i) {
            int[] offset = offsets.get(i);
            BlockPos p = center.add(offset[0], 0, offset[1]);
            boolean bossTaintacle = i < bossCount;
            boolean giant = bossTaintacle && giants[i];
            EntityTaintacle taintacle = i == 0 ? (EntityTaintacleGiant) boss : giant ? new EntityTaintacleGiant(world) : new EntityTaintacle(world);
            taintacle.setLocationAndAngles(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, context.getEntranceYaw(), 0.0F);
            taintacle.onInitialSpawn(world.getDifficultyForLocation(p), null);
            taintacle.rotationYawHead = taintacle.rotationYaw;
            taintacle.renderYawOffset = taintacle.rotationYaw;

            if (bossTaintacle && !giant) {
                EntityUtils.makeChampion(taintacle, true);
            }

            taintacle.enablePersistence();

            if (!world.spawnEntity(taintacle)) {
                taintacle.setDead();
                for (EntityTaintacle previous : spawned) {
                    previous.setDead();
                }
                return false;
            }

            spawned.add(taintacle);
        }

        return true;
    }
}