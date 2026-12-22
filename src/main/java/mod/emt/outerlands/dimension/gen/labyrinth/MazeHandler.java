package mod.emt.outerlands.dimension.gen.labyrinth;

import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossRoomRegistry;
import mod.emt.outerlands.dimension.gen.labyrinth.boss.GenBossChamber;
import mod.emt.outerlands.registry.ModDimensionsOL;
import mod.emt.outerlands.tiles.TileEldritchPortal;
import mod.emt.outerlands.utils.helpers.LogHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

import javax.annotation.Nullable;
import java.util.*;

public final class MazeHandler {
    public static final int ROOM_Y = 50;

    private MazeHandler() {
    }

    public static void putToHashMap(World world, CellLoc key, Cell cell) {
        putToHashMapRaw(world, key, cell.pack());
    }

    public static void putToHashMapRaw(World world, CellLoc key, short cell) {
        MazeSavedData data = MazeSavedData.get(world);
        if (cell > 0) {
            data.getLabyrinth().put(key, cell);
        } else {
            data.getLabyrinth().remove(key);
        }
        data.markDirty();
    }

    @Nullable
    public static Cell getFromHashMap(World world, CellLoc key) {
        short data = getFromHashMapRaw(world, key);
        return data > 0 ? new Cell(data) : null;
    }

    public static short getFromHashMapRaw(World world, CellLoc key) {
        return MazeSavedData.get(world).getLabyrinth().getOrDefault(key, (short) 0);
    }

    public static void removeFromHashMap(World world, CellLoc key) {
        MazeSavedData data = MazeSavedData.get(world);
        if (data.getLabyrinth().remove(key) != null) {
            data.markDirty();
        }
    }

    public static void clearHashMap(World world) {
        MazeSavedData data = MazeSavedData.get(world);
        data.getLabyrinth().clear();
        data.clearBossEncounters();
        data.markDirty();
    }

    public static boolean mazesInRange(World world, int chunkX, int chunkZ, int w, int h) {
        Map<CellLoc, Short> labyrinth = MazeSavedData.get(world).getLabyrinth();

        for (int x = -w; x <= w; ++x) {
            for (int z = -h; z <= h; ++z) {
                CellLoc loc = new CellLoc(chunkX + x, chunkZ + z);

                if (labyrinth.containsKey(loc)) {
                    return true;
                }
            }
        }

        return false;
    }

    public static boolean hasEntrance(World world, int chunkX, int chunkZ) {
        Cell cell = getFromHashMap(world, new CellLoc(chunkX, chunkZ));
        return cell != null && cell.feature == 1;
    }

    public static boolean generateMaze(World world, int chunkX, int chunkZ, int w, int h, long seed) {
        if (world.isRemote || world.provider.getDimension() != DimensionType.OVERWORLD.getId()) {
            return false;
        }

        if (w < 8 || h < 8) {
            return false;
        }

        if (hasEntrance(world, chunkX, chunkZ)) {
            return true;
        }

        if (getFromHashMap(world, new CellLoc(chunkX, chunkZ)) != null) {
            LogHelper.debug("Entrance at chunk {}, {} overlaps an existing labyrinth", chunkX, chunkZ);
            return false;
        }

        if (BossRoomRegistry.size() == 0) {
            LogHelper.error("No boss rooms have been registered");
            return false;
        }

        MazeThread task = new MazeThread(chunkX, chunkZ, w, h, seed);
        task.run();
        Map<CellLoc, Short> blueprint = task.getBlueprint();

        if (blueprint == null || blueprint.isEmpty()) {
            LogHelper.debug("Failed to generate labyrinth blueprint at chunk {}, {} with dimensions {} x {}", chunkX, chunkZ, w, h);
            return false;
        }

        if (!publishMaze(world, chunkX, chunkZ, blueprint)) {
            LogHelper.debug("Labyrinth blueprint rejected at chunk {}, {}", chunkX, chunkZ);
            return false;
        }

        return true;
    }

    private static boolean publishMaze(World world, int chunkX, int chunkZ, Map<CellLoc, Short> blueprint) {
        MazeSavedData data = MazeSavedData.get(world);
        Map<CellLoc, Short> labyrinth = data.getLabyrinth();
        Short entrance = blueprint.get(new CellLoc(chunkX, chunkZ));

        if (entrance == null || new Cell(entrance).feature != 1) {
            return false;
        }

        for (Map.Entry<CellLoc, Short> entry : blueprint.entrySet()) {
            if (entry.getValue() <= 0) {
                return false;
            }

            CellLoc loc = entry.getKey();

            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    CellLoc adjacent = new CellLoc(loc.x + dx, loc.z + dz);

                    if (labyrinth.containsKey(adjacent)) {
                        LogHelper.debug("Labyrinth overlap at chunk {}, {}", adjacent.x, adjacent.z);
                        return false;
                    }
                }
            }
        }

        Map<CellLoc, ResourceLocation> assignments = assignBosses(data, blueprint, new Random(world.getSeed() ^ ((long) chunkX << 32) ^ (chunkZ & 0xffffffffL) ^ 0x51B055L));
        if (assignments == null) {
            return false;
        }

        labyrinth.putAll(blueprint);
        data.registerBossAssignments(assignments);
        data.markDirty();
        LogHelper.debug("Labyrinth registered at chunk {}, {} with {} cells and {} boss assignments", chunkX, chunkZ, blueprint.size(), assignments.size());
        return true;
    }

    @Nullable
    private static Map<CellLoc, ResourceLocation> assignBosses(MazeSavedData data, Map<CellLoc, Short> cells, Random random) {
        List<CellLoc> rooms = new ArrayList<>();

        for (Map.Entry<CellLoc, Short> entry : cells.entrySet()) {
            if (new Cell(entry.getValue()).feature == 2) {
                rooms.add(entry.getKey());
            }
        }

        rooms.sort(Comparator.comparingInt((CellLoc c) -> c.x).thenComparingInt(c -> c.z));
        List<ResourceLocation> pool = BossRoomRegistry.createBossPool();
        Map<CellLoc, ResourceLocation> result = new HashMap<>();

        for (CellLoc room : rooms) {
            ResourceLocation assigned = data.getBossAssignment(room);

            if (assigned != null) {
                pool.remove(assigned);
                result.put(room, assigned);
            }
        }

        Collections.shuffle(pool, random);

        // Prioritize unused bosses, duplicates are only allowed if there are not enough unique bosses registered but there are more boss rooms
        for (CellLoc room : rooms) {
            if (!result.containsKey(room)) {
                if (pool.isEmpty()) {
                    pool.addAll(BossRoomRegistry.createBossPool());

                    if (pool.isEmpty()) {
                        return null;
                    }

                    Collections.shuffle(pool, random);
                }

                result.put(room, pool.remove(pool.size() - 1));
            }
        }

        return result;
    }

    // Upgrade an existing connected labyrinth without rerolling saved bosses
    @Nullable
    public static ResourceLocation resolveBossAssignment(World world, CellLoc room) {
        MazeSavedData data = MazeSavedData.get(world);
        ResourceLocation existing = data.getBossAssignment(room);

        if (existing != null) {
            return existing;
        }

        Map<CellLoc, Short> component = new HashMap<>();
        Deque<CellLoc> pending = new ArrayDeque<>();
        pending.add(room);

        while (!pending.isEmpty()) {
            CellLoc loc = pending.removeFirst();

            if (component.containsKey(loc)) {
                continue;
            }

            Short packed = data.getLabyrinth().get(loc);

            if (packed == null || packed <= 0) {
                continue;
            }

            component.put(loc, packed);
            Cell cell = new Cell(packed);

            if (cell.north) {
                pending.add(new CellLoc(loc.x, loc.z - 1));
            }

            if (cell.south) {
                pending.add(new CellLoc(loc.x, loc.z + 1));
            }

            if (cell.east) {
                pending.add(new CellLoc(loc.x + 1, loc.z));
            }

            if (cell.west) {
                pending.add(new CellLoc(loc.x - 1, loc.z));
            }
        }

        Map<CellLoc, ResourceLocation> assignments = assignBosses(data, component, world.rand);

        if (assignments == null) {
            return null;
        }

        data.registerBossAssignments(assignments);
        return data.getBossAssignment(room);
    }

    @Nullable
    public static CellLoc findBossRoom(World world, BlockPos lockPos) {
        if (world.isRemote || world.provider.getDimension() != ModDimensionsOL.OUTER_LANDS.getId()) {
            return null;
        }

        int cx = lockPos.getX() >> 4;
        int cz = lockPos.getZ() >> 4;
        Cell cell = getFromHashMap(world, new CellLoc(cx, cz));

        if (cell == null) {
            return null;
        }

        switch (cell.feature) {
            case 2:
                break;
            case 3:
                --cx;
                break;
            case 4:
                --cz;
                break;
            case 5:
                --cx;
                --cz;
                break;
            default:
                return null;
        }

        for (int z = 0; z < 2; ++z) {
            for (int x = 0; x < 2; ++x) {
                Cell quadrant = getFromHashMap(world, new CellLoc(cx + x, cz + z));
                int expected = 2 + x + z * 2;

                if (quadrant == null || quadrant.feature != expected) {
                    return null;
                }
            }
        }

        return new CellLoc(cx, cz);
    }

    public static boolean prepareBossRoom(WorldServer world, CellLoc room) {
        if (world.provider.getDimension() != ModDimensionsOL.OUTER_LANDS.getId()) {
            return false;
        }

        // Load empty chamber
        for (int x = 0; x <= 2; ++x) {
            for (int z = 0; z <= 2; ++z) {
                world.getChunkProvider().provideChunk(room.x + x, room.z + z);
            }
        }

        for (int x = 0; x < 2; ++x) {
            for (int z = 0; z < 2; ++z) {
                Chunk chunk = world.getChunkProvider().getLoadedChunk(room.x + x, room.z + z);

                if (chunk == null || !chunk.isTerrainPopulated()) {
                    return false;
                }
            }
        }

        return true;
    }

    public static void generateEldritch(World world, Random random, int cx, int cz) {
        if (world.isRemote || world.provider.getDimension() != ModDimensionsOL.OUTER_LANDS.getId()) {
            return;
        }

        Cell cell = getFromHashMap(world, new CellLoc(cx, cz));
        if (cell == null) {
            return;
        }

        GenCommon.clearDecorations(world);

        try {
            switch (cell.feature) {
                case 1:
                    GenPortal.generatePortal(world, cx, cz, ROOM_Y, cell);
                    break;
                case 2:
                case 3:
                case 4:
                case 5:
                    GenBossChamber.generateRoom(world, random, cx, cz, ROOM_Y, cell);
                    break;
                case 6:
                    GenKeyRoom.generateRoom(world, random, cx, cz, ROOM_Y, cell);
                    break;
                case 7:
                    GenNestRoom.generateRoom(world, random, cx, cz, ROOM_Y, cell);
                    break;
                case 8:
                    GenLibraryRoom.generateRoom(world, random, cx, cz, ROOM_Y, cell);
                    break;
                case 9:
                case 10:
                    GenTurretRoom.generateRoom(world, random, cx, cz, ROOM_Y, cell);
                    break;
                case 11:
                    GenPassageRoom.generateRoom(world, random, cx, cz, ROOM_Y, cell);
                    break;
                default:
                    generatePassage(world, random, cx, cz, ROOM_Y, cell);
                    break;
            }

            GenStarfield.generate(world, cx, cz, ROOM_Y);
            GenCommon.processPunctures(world, cx, cz);
            GenCommon.processDecorations(world);
            world.getChunk(cx, cz).markDirty();
        } finally {
            GenCommon.clearDecorations(world);
        }
    }

    @Nullable
    public static BlockPos prepareEntrance(WorldServer world, int chunkX, int chunkZ) {
        if (world.provider.getDimension() != ModDimensionsOL.OUTER_LANDS.getId()) {
            return null;
        }

        if (!hasEntrance(world, chunkX, chunkZ)) {
            return null;
        }

        for (int x = 0; x <= 1; ++x) {
            for (int z = 0; z <= 1; ++z) {
                world.getChunkProvider().provideChunk(chunkX + x, chunkZ + z);
            }
        }

        Chunk chunk = world.getChunkProvider().getLoadedChunk(chunkX, chunkZ);
        if (chunk == null || !chunk.isTerrainPopulated()) {
            return null;
        }

        BlockPos portalPos = GenPortal.getPortalPos(chunkX, chunkZ);
        if (world.getTileEntity(portalPos) instanceof TileEldritchPortal) {
            return portalPos;
        }

        return null;
    }

    private static void generatePassage(World world, Random random, int cx, int cz, int y, Cell cell) {
        GenPassage.generateDefaultPassage(world, random, cx, cz, y, cell);
    }
}
