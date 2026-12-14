package mod.emt.outerlands.dimension.gen.labyrinth;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import thaumcraft.api.blocks.BlocksTC;
import thaumcraft.common.entities.monster.boss.EntityCultistPortalGreater;
import thaumcraft.common.entities.monster.boss.EntityTaintacleGiant;
import thaumcraft.common.entities.monster.tainted.EntityTaintacle;
import thaumcraft.common.lib.utils.BlockUtils;
import thaumcraft.common.lib.utils.EntityUtils;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.IUrnType;
import thecodex6824.thaumicaugmentation.common.entity.EntityTAEldritchGolem;
import thecodex6824.thaumicaugmentation.common.entity.EntityTAEldritchWarden;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// TODO: Less hardcoded way to get more bosses in?
// TODO: Crimson Praetor lacks a generated name and champion attribute like TA's Eldritch Warden
// TODO: The research notes drop should be removed from Eldritch Golems and Eldritch Wardens while here, we're not in The Emptiness anymore
public final class GenBossEncounter extends GenCommon {
    public static final byte GOLEM = 0;
    public static final byte WARDEN = 1;
    public static final byte CRIMSON = 2;
    public static final byte TAINT = 3;

    private static final int Y = MazeHandler.ROOM_Y;
    private static final int FLAGS = 2;

    private GenBossEncounter() {
    }

    public static List<Byte> createBossPool() {
        return new ArrayList<>(Arrays.asList(GOLEM, WARDEN, CRIMSON, TAINT));
    }

    public static boolean isImplemented(byte type) {
        return type == GOLEM || type == WARDEN || type == CRIMSON || type == TAINT;
    }

    public static boolean canInitialize(World world, BlockPos lockPos) {
        if (!(world instanceof WorldServer)) {
            return false;
        }

        if (world.getDifficulty() == EnumDifficulty.PEACEFUL) {
            return false;
        }

        CellLoc room = MazeHandler.findBossRoom(world, lockPos);

        return room != null && (MazeSavedData.get(world).hasBossEncounter(room) || isImplemented(MazeHandler.resolveBossAssignment(world, room)))
                && MazeHandler.prepareBossRoom((WorldServer) world, room);
    }

    public static boolean initialize(World world, BlockPos lockPos) {
        if (!(world instanceof WorldServer)) {
            return false;
        }

        CellLoc room = MazeHandler.findBossRoom(world, lockPos);

        if (room == null) {
            return false;
        }

        MazeSavedData data = MazeSavedData.get(world);

        if (data.hasBossEncounter(room)) {
            return true;
        }

        if (world.getDifficulty() == EnumDifficulty.PEACEFUL) {
            return false;
        }

        if (!MazeHandler.prepareBossRoom((WorldServer) world, room)) {
            return false;
        }

        Cell entrance = MazeHandler.getFromHashMap(world, new CellLoc(lockPos.getX() >> 4, lockPos.getZ() >> 4));

        if (entrance == null) {
            return false;
        }

        byte type = MazeHandler.resolveBossAssignment(world, room);

        if (!isImplemented(type)) {
            return false;
        }

        int x = room.x * 16 + 16;
        int z = room.z * 16 + 16;
        boolean success;

        switch (type) {
            case GOLEM:
                success = spawnGolemBossRoom(world, lockPos, x, z, entrance.feature);
                break;
            case WARDEN:
                success = spawnWardenBossRoom(world, lockPos, x, z, entrance.feature);
                break;
            case CRIMSON:
                success = spawnCultistBossRoom(world, lockPos, x, z);
                break;
            case TAINT:
                success = spawnTaintBossRoom(world, lockPos, x, z);
                break;
            default:
                return false;
        }

        if (!success) {
            return false;
        }

        data.registerBossEncounter(room, type, data.getBossCount() + 1);

        for (int a = 0; a < 2; ++a) {
            for (int b = 0; b < 2; ++b) {
                world.getChunk(room.x + a, room.z + b).markDirty();
            }
        }

        return true;
    }

    // TODO: Add the fourth obelisk?
    private static boolean spawnGolemBossRoom(World world, BlockPos lockPos, int x, int z, int exit) {
        int dx = getOppositeX(exit);
        int dz = getOppositeZ(exit);
        BlockPos center = new BlockPos(x, Y + 2, z);

        // Obelisks
        generateObelisk(world, center.add(dx, 0, dz));
        generateObelisk(world, center.add(-dx, 0, dz));
        generateObelisk(world, center.add(dx, 0, -dz));

        // Central Platform
        generatePlatform(world, center);

        // Scattered Loot
        for (int a = -10; a <= 10; ++a) {
            for (int b = -10; b <= 10; ++b) {
                if (Math.abs(a) <= 2 || Math.abs(b) <= 2) {
                    continue;
                }

                BlockPos lootPos = center.add(a, 0, b);

                if (world.rand.nextFloat() < 0.15F && world.isAirBlock(lootPos)) {
                    float rarity = world.rand.nextFloat();
                    int type = rarity < 0.05F ? 2 : rarity < 0.20F ? 1 : 0;

                    if (world.rand.nextFloat() < 0.30F) {
                        placeCrate(world, lootPos, type);
                    } else {
                        placeUrn(world, lootPos, type);
                    }
                }
            }
        }

        EntityTAEldritchGolem boss = new EntityTAEldritchGolem(world);
        if (!spawnBoss(world, boss, center.up(), lockPos, null)) {
            return false;
        }

        announce(world, lockPos, "tc.boss.golem");
        return true;
    }

    // TODO: Add more obelisks?
    private static boolean spawnWardenBossRoom(World world, BlockPos lockPos, int x, int z, int exit) {
        int dx = getOppositeX(exit);
        int dz = getOppositeZ(exit);
        BlockPos center = new BlockPos(x, Y + 2, z);
        BlockPos obeliskA = center.add(dx, 0, 0);
        BlockPos obeliskB = center.add(0, 0, dz);

        generateObelisk(world, obeliskA);
        generateObelisk(world, obeliskB);

        // Loot urns surrounding obelisks
        generateObeliskLoot(world, obeliskA);
        generateObeliskLoot(world, obeliskB);

        // Central Ancient Pedestals
        for (int a = -2; a <= 2; a += 4) {
            for (int b = -2; b <= 2; b += 4) {
                world.setBlockState(center.add(a, 0, b), BlocksTC.pedestalAncient.getDefaultState(), FLAGS);
            }
        }

        // Warden platform
        BlockPos platform = center.add(dx, 0, dz);
        generatePlatform(world, platform);
        EntityTAEldritchWarden boss = new EntityTAEldritchWarden(world);

        if (!spawnBoss(world, boss, platform.up(), lockPos, center)) {
            return false;
        }

        announce(world, lockPos, "tc.boss.warden");
        return true;
    }

    private static boolean spawnCultistBossRoom(World world, BlockPos lockPos, int x, int z) {
        Random random = world.rand;
        BlockPos center = new BlockPos(x, Y + 2, z);

        // Irregular central floor pattern
        for (int a = -4; a <= 4; ++a) {
            for (int b = -4; b <= 4; ++b) {
                if ((Math.abs(a) != 2 && Math.abs(b) != 2 || !random.nextBoolean()) && (Math.abs(a) != 3 && Math.abs(b) != 3 || random.nextFloat() <= 0.33F)
                        && (Math.abs(a) != 4 && Math.abs(b) != 4 || random.nextFloat() <= 0.25F)) {
                    world.setBlockState(center.add(b, -1, a), ANCIENT_ROCK, FLAGS);
                }
            }
        }

        IBlockState slab = BlocksTC.slabAncient.getDefaultState().withProperty(BlockSlab.HALF, BlockSlab.EnumBlockHalf.BOTTOM);
        IBlockState lowerSlab = slab.withProperty(BlockSlab.HALF, BlockSlab.EnumBlockHalf.BOTTOM);
        IBlockState upperSlab = slab.withProperty(BlockSlab.HALF, BlockSlab.EnumBlockHalf.TOP);

        // Pillars
        for (int a = 0; a < 5; ++a) {
            for (int b = 0; b < 5; ++b) {
                if (a != 0 && a != 4
                        && b != 0 && b != 4) {
                    continue;
                }

                BlockPos pillar = center.add(-8 + b * 4, 0, -8 + a * 4);

                // Floor
                world.setBlockState(pillar, ANCIENT_RUNES, FLAGS);
                world.setBlockState(pillar.up(), ANCIENT_GLYPHS, FLAGS);
                world.setBlockState(pillar.up(2), lowerSlab, FLAGS);

                // Ceiling
                world.setBlockState(pillar.up(8), ANCIENT_RUNES, FLAGS);
                world.setBlockState(pillar.up(7), ANCIENT_GLYPHS, FLAGS);
                world.setBlockState(pillar.up(6), upperSlab, FLAGS);
            }
        }

        EntityCultistPortalGreater boss = new EntityCultistPortalGreater(world);
        boss.setLocationAndAngles(center.getX() + 0.5D, center.getY(), center.getZ() + 0.5D, 0.0F, 0.0F);
        boss.enablePersistence();

        if (!world.spawnEntity(boss)) {
            return false;
        }

        announce(world, lockPos, "tc.boss.crimson");
        return true;
    }

    private static boolean spawnTaintBossRoom(World world, BlockPos lockPos, int x, int z) {
        Random random = world.rand;
        BlockPos center = new BlockPos(x, Y + 2, z);
        IBlockState rock = BlocksTC.taintCrust.getDefaultState();
        IBlockState soil = BlocksTC.taintSoil.getDefaultState();

        int[][] offsets = {{0, 0}, {3, 3}, {-3, 3}, {3, -3}, {-3, -3}};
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
                if (spawnArea || ((Math.abs(a) != 4 && Math.abs(b) != 4 || !random.nextBoolean()) && (Math.abs(a) < 5 && Math.abs(b) < 5 || random.nextFloat() <= 0.33F) && (Math.abs(a) < 7 && Math.abs(b) < 7 || random.nextFloat() <= 0.25F))) {
                    world.setBlockState(base.down(), soil, FLAGS);
                }

                if (!spawnArea && random.nextFloat() < 0.15F && world.isAirBlock(base)) {
                    world.setBlockState(base, rock, FLAGS);
                    if (random.nextFloat() < 0.20F && world.isAirBlock(base.up())) {
                        world.setBlockState(base.up(), rock, FLAGS);
                    }
                }

                if (!spawnArea) {
                    for (int c = 0; c < 9; ++c) {
                        BlockPos p = base.up(c);

                        if (world.isAirBlock(p) && BlockUtils.isAdjacentToSolidBlock(world, p) && random.nextInt(3) != 0) {
                            world.setBlockState(p, BlocksTC.taintFibre.getDefaultState(), FLAGS);
                        }
                    }
                }
            }
        }

        boolean pairA = random.nextBoolean();
        boolean pairB = random.nextBoolean();
        boolean[] giants = {world.getDifficulty() == EnumDifficulty.HARD, pairA, !pairA, pairB, !pairB};
        List<EntityTaintacle> spawned = new ArrayList<>();

        for (int i = 0; i < offsets.length; ++i) {
            BlockPos p = center.add(offsets[i][0], 0, offsets[i][1]);
            EntityTaintacle boss = giants[i] ? new EntityTaintacleGiant(world) : new EntityTaintacle(world);
            boss.setLocationAndAngles(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, 0.0F, 0.0F);
            boss.onInitialSpawn(world.getDifficultyForLocation(p), null);
            if (!giants[i]) {
                EntityUtils.makeChampion(boss, true);
            }
            boss.enablePersistence();
            if (!world.spawnEntity(boss)) {
                boss.setDead();
                for (EntityTaintacle previous : spawned) {
                    previous.setDead();
                }
                return false;
            }

            spawned.add(boss);
        }

        announce(world, lockPos, "tc.boss.taint");
        return true;
    }

    private static void generateObelisk(World world, BlockPos pos) {
        world.setBlockState(pos, ELDRITCH_CAPSTONE, FLAGS);
        GenObelisk.generate(world, pos.up(2));
    }

    private static void generateObeliskLoot(World world, BlockPos pos) {
        for (int a = -1; a <= 1; a += 2) {
            for (int b = -1; b <= 1; b += 2) {
                if (world.rand.nextFloat() < 0.90F) {
                    float rarity = world.rand.nextFloat();
                    int type = rarity < 0.10F ? 2 : rarity < 0.30F ? 1 : 0;
                    placeUrn(world, pos.add(a, 0, b), type);
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static void generatePlatform(World world, BlockPos center) {
        for (int a = -1; a <= 1; ++a) {
            for (int b = -1; b <= 1; ++b) {
                BlockPos pos = center.add(a, 0, b);

                if (a == 0 && b == 0) {
                    world.setBlockState(pos, GLOWING_CRUSTED_STONE, FLAGS);
                } else {
                    int meta;

                    if (a == -1) {
                        meta = 0;
                    } else if (a == 1) {
                        meta = 1;
                    } else if (b == -1) {
                        meta = 2;
                    } else {
                        meta = 3;
                    }

                    world.setBlockState(pos, TABlocks.STAIRS_ANCIENT.getStateFromMeta(meta), FLAGS);
                }
            }
        }
    }

    private static void placeUrn(World world, BlockPos pos, int rarity) {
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

        world.setBlockState(pos, TABlocks.URN.getDefaultState().withProperty(IUrnType.URN_TYPE, type), FLAGS);
    }

    private static void placeCrate(World world, BlockPos pos, int rarity) {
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

        world.setBlockState(pos, crate.getDefaultState(), FLAGS);
    }

    private static boolean spawnBoss(World world, EntityMob boss, BlockPos spawnPos, BlockPos lockPos, BlockPos home) {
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

        if (home != null) {
            boss.setHomePosAndDistance(home, 32);
        }

        boss.enablePersistence();
        return world.spawnEntity(boss);
    }

    private static int getOppositeX(int exit) {
        return exit == 2 || exit == 4 ? 8 : -8;
    }

    private static int getOppositeZ(int exit) {
        return exit == 2 || exit == 3 ? 8 : -8;
    }

    private static void announce(World world, BlockPos pos, String translation) {
        for (EntityPlayer player : world.playerEntities) {
            if (player.getDistanceSq(pos) < 300.0D) {
                player.sendMessage(new TextComponentTranslation(translation));
            }
        }
    }
}
