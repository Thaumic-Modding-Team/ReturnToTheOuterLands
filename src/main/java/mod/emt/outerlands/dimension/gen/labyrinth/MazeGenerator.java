package mod.emt.outerlands.dimension.gen.labyrinth;

import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossRoomRegistry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MazeGenerator {
    public static final int N = 1;
    public static final int S = 2;
    public static final int E = 4;
    public static final int W = 8;
    public static final int A = 16;
    public static final int B = 32;

    private static final int TEMP_FEATURE = 99;

    public static final int MIN_BOSS_ROOMS = 1;
    public static final int MAX_BOSS_ROOMS = 4;

    private final int bossRoomCount;

    private final int width;
    private final int height;
    private final long seed;
    private final Random rand;
    public final int[][] grid;

    public MazeGenerator(int width, int height, long seed) {
        this(width, height, seed, selectBossRoomCount(seed));
    }

    public MazeGenerator(int width, int height, long seed, int bossRoomCount) {
        if (width < 8 || height < 8) {
            throw new IllegalArgumentException("Maze dimensions must be at least 8x8");
        }

        if (bossRoomCount < MIN_BOSS_ROOMS || bossRoomCount > MAX_BOSS_ROOMS) {
            throw new IllegalArgumentException("Boss room count must be between 1 and 4");
        }

        this.width = width;
        this.height = height;
        this.seed = seed;
        this.rand = new Random(seed);
        this.grid = new int[height][width];
        this.bossRoomCount = bossRoomCount;
    }

    public static int getOPP(int direction) {
        switch (direction) {
            case N:
                return S;
            case S:
                return N;
            case E:
                return W;
            case W:
                return E;
            default:
                return -99;
        }
    }

    public static int getDX(int direction) {
        switch (direction) {
            case N:
            case S:
                return 0;
            case E:
                return 1;
            case W:
                return -1;
            default:
                return -99;
        }
    }

    public static int getDY(int direction) {
        switch (direction) {
            case N:
                return -1;
            case S:
                return 1;
            case E:
            case W:
                return 0;
            default:
                return -99;
        }
    }

    public boolean generate() {
        rand.setSeed(seed);

        for (int[] row : grid) {
            Arrays.fill(row, 0);
        }

        // Boss Chambers
        List<Loc> bosses = reserveBossRooms();

        // Entrance Portal
        int px = 1 + width / 2;
        int py = 1 + height / 2;
        grid[py][px] = 1 << 8;

        // Temporary Blocked Areas
        reserveBlockedAreas();
        List<Integer> directions = Arrays.asList(N, S, E, W);

        // Generate Main Labyrinth
        if (!generatePassages(px, py, directions)) {
            return false;
        }

        // Remove Temporary Blocked Areas
        clearBlockedAreas();

        // Additional Entrance Connections
        connectEntrance(px, py, directions);

        // Connect Boss Chambers
        Collections.shuffle(bosses, rand);
        for (Loc boss : bosses) {
            if (!connectBossRoom(boss, directions) && !carveBossConnection(boss, directions)) {
                return false;
            }

            clearTemporaryFeatures();
        }

        // Key Rooms and Dead-End Rooms
        if (!assignDeadEndRooms(bosses)) {
            return false;
        }

        // Remaining Special Rooms
        assignPassageFeatures();
        return validateLayout(px, py, bosses, directions);
    }

    private List<Loc> reserveBossRooms() {
        List<Loc> corners = new ArrayList<>(Arrays.asList(new Loc(0, 0), new Loc(width - 2, 0), new Loc(0, height - 2), new Loc(width - 2, height - 2)));

        Collections.shuffle(corners, rand);

        List<Loc> bosses = new ArrayList<>(corners.subList(0, bossRoomCount));
        List<Integer> locks = Arrays.asList(0, 1, 2, 3);
        Collections.shuffle(locks, rand);

        for (int i = 0; i < bosses.size(); ++i) {
            Loc boss = bosses.get(i);

            for (int y = 0; y < 2; ++y) {
                for (int x = 0; x < 2; ++x) {
                    grid[boss.y + y][boss.x + x] = ((2 + x + y * 2) << 8) | (locks.get(i) << 6);
                }
            }
        }

        return bosses;
    }

    private void reserveBlockedAreas() {
        int count = (width + height) / 4;

        for (int i = 0; i < count; ++i) {
            int size = 1 + rand.nextInt(3);

            if (size > 2) {
                --count;
            }

            int startX = rand.nextInt(width - size);
            int startY = rand.nextInt(height - size);

            for (int x = startX; x < startX + size; ++x) {
                for (int y = startY; y < startY + size; ++y) {
                    if (grid[y][x] == 0) {
                        grid[y][x] = -1;
                    }
                }
            }
        }
    }

    public static int selectBossRoomCount(long seed) {
        if (BossRoomRegistry.size() == 0) {
            throw new IllegalStateException("No boss rooms have been registered");
        }

        int min = Math.max(MIN_BOSS_ROOMS, Math.min(MAX_BOSS_ROOMS, 4)); // TODO: Min boss room config
        int max = Math.max(min, Math.min(MAX_BOSS_ROOMS, 4)); // TODO: Max boss room config

        return min + new Random(seed ^ 0xB055L).nextInt(max - min + 1);
    }

    private boolean generatePassages(int px, int py, List<Integer> directions) {
        List<Loc> cells = new ArrayList<>();
        Collections.shuffle(directions, rand);

        int direction = 0;
        int xx = px, yy = py;
        for (int dir : directions) {
            int nx = px + getDX(dir);
            int ny = py + getDY(dir);

            if (isInterior(nx, ny) && grid[ny][nx] <= 0) {
                direction = dir;
                xx = nx;
                yy = ny;
                break;
            }
        }

        if (direction == 0) return false;
        grid[yy][xx] = 0;
        connectCells(px, py, xx, yy, direction);
        cells.add(new Loc(xx, yy));
        boolean success = false;

        while (!cells.isEmpty()) {
            int index = getNextIndex(cells.size());
            Loc current = cells.get(index);
            Collections.shuffle(directions, rand);
            boolean carved = false;

            for (int dir : directions) {
                int nx = current.x + getDX(dir);
                int ny = current.y + getDY(dir);

                if (!isInterior(nx, ny)) {
                    continue;
                }

                if (grid[ny][nx] != 0) {
                    continue;
                }

                connectCells(current.x, current.y, nx, ny, dir);
                cells.add(new Loc(nx, ny));
                carved = true;
                success = true;
                break;
            }

            if (!carved) {
                cells.remove(index);
            }
        }

        return success;
    }

    private void clearBlockedAreas() {
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                if (grid[y][x] < 0) {
                    grid[y][x] = 0;
                }
            }
        }
    }

    private void connectEntrance(int px, int py, List<Integer> directions) {
        Collections.shuffle(directions, rand);

        for (int dir : directions) {
            int nx = px + getDX(dir);
            int ny = py + getDY(dir);

            if (isInterior(nx, ny) && grid[ny][nx] > 0 && getFeature(nx, ny) == 0 && rand.nextBoolean()) {
                connectCells(px, py, nx, ny, dir);
            }
        }
    }

    private boolean connectBossRoom(Loc boss, List<Integer> directions) {
        Collections.shuffle(directions, rand);

        for (int ax = 0; ax < 2; ++ax) {
            for (int ay = 0; ay < 2; ++ay) {
                int x = boss.x + ax;
                int y = boss.y + ay;

                for (int dir : directions) {
                    int nx = x + getDX(dir);
                    int ny = y + getDY(dir);

                    if (!isInterior(nx, ny)) {
                        continue;
                    }

                    if (grid[ny][nx] > 0 && getFeature(nx, ny) == 0) {
                        connectCells(x, y, nx, ny, dir);

                        return true;
                    }
                }
            }
        }

        return false;
    }

    private boolean carveBossConnection(Loc boss, List<Integer> directions) {
        List<Integer> bossDirections = Arrays.asList(N, S, E, W);
        Collections.shuffle(bossDirections, rand);

        for (int ax = 0; ax < 2; ++ax) {
            for (int ay = 0; ay < 2; ++ay) {
                int bx = boss.x + ax;
                int by = boss.y + ay;

                for (int dir : bossDirections) {
                    int qx = bx + getDX(dir);
                    int qy = by + getDY(dir);

                    if (!isInterior(qx, qy)) {
                        continue;
                    }

                    if (grid[qy][qx] != 0) {
                        continue;
                    }

                    if (carveBossPassage(bx, by, qx, qy, dir, directions)) {
                        return true;
                    }

                    clearFailedBossPassages();
                }
            }
        }

        return false;
    }

    private boolean carveBossPassage(int bx, int by, int qx, int qy, int bossDirection, List<Integer> directions) {
        List<Loc> cells = new ArrayList<>();
        grid[qy][qx] = TEMP_FEATURE << 8;
        cells.add(new Loc(qx, qy));

        while (!cells.isEmpty()) {
            int index = getNextIndex(cells.size());
            Loc current = cells.get(index);
            Collections.shuffle(directions, rand);
            boolean carved = false;

            for (int dir : directions) {
                int nx = current.x + getDX(dir);
                int ny = current.y + getDY(dir);

                if (!isInterior(nx, ny)) {
                    continue;
                }

                if (grid[ny][nx] == 0) {
                    grid[ny][nx] = TEMP_FEATURE << 8;
                    connectCells(current.x, current.y, nx, ny, dir);
                    cells.add(new Loc(nx, ny));
                    carved = true;
                    break;
                } else if (getFeature(nx, ny) == 0) {
                    // Connect to Existing Labyrinth
                    connectCells(current.x, current.y, nx, ny, dir);

                    // Connect to Boss Chamber
                    connectCells(bx, by, qx, qy, bossDirection);
                    return true;
                }
            }

            if (!carved) {
                cells.remove(index);
            }
        }

        return false;
    }

    private void clearFailedBossPassages() {
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                if (getFeature(x, y) == TEMP_FEATURE) {
                    grid[y][x] = 0;
                }
            }
        }
    }

    private void clearTemporaryFeatures() {
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                if (getFeature(x, y) == TEMP_FEATURE) {
                    setFeature(x, y, 0);
                }
            }
        }
    }

    private boolean assignDeadEndRooms(List<Loc> bosses) {
        List<Loc> deadEnds = new ArrayList<>();

        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                Cell cell = new Cell((short) grid[y][x]);
                int exits = (cell.north ? 1 : 0) + (cell.south ? 1 : 0) + (cell.east ? 1 : 0) + (cell.west ? 1 : 0);

                if (exits == 1 && cell.feature == 0) {
                    deadEnds.add(new Loc(x, y));
                }
            }
        }

        if (deadEnds.size() < bosses.size()) {
            return false;
        }

        // Assign Keys Outside Boss Chambers
        List<Integer> locks = new ArrayList<>();

        for (Loc boss : bosses) {
            locks.add((grid[boss.y][boss.x] >>> 6) & 3);
        }

        Collections.shuffle(locks, rand);

        for (int lock : locks) {
            Loc keyRoom = deadEnds.remove(rand.nextInt(deadEnds.size()));
            setFeature(keyRoom.x, keyRoom.y, 6);
            grid[keyRoom.y][keyRoom.x] |= lock << 6;
        }

        int remaining = (int) Math.ceil(deadEnds.size() * 0.75F);

        for (int assigned = 0; assigned < remaining; ++assigned) {
            int index = rand.nextInt(deadEnds.size());
            Loc room = deadEnds.remove(index);
            int feature;

            switch (rand.nextInt(5)) {
                case 0:
                    feature = 7;
                    break;
                case 1:
                    feature = 8;
                    break;
                case 2:
                    feature = 9;
                    break;
                default:
                    feature = 11;
                    break;
            }

            setFeature(room.x, room.y, feature);
        }

        return true;
    }

    private void assignPassageFeatures() {
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                Cell cell = new Cell((short) grid[y][x]);

                if (cell.feature != 0) {
                    continue;
                }

                if (!(cell.north || cell.south || cell.east || cell.west)) {
                    continue;
                }

                if (!rand.nextBoolean()) {
                    continue;
                }

                int feature;

                switch (rand.nextInt(10)) {
                    case 0:
                        feature = 8;
                        break;
                    case 1:
                    case 2:
                        feature = 10;
                        break;
                    case 3:
                        feature = 21;
                        break;
                    case 4:
                        feature = 22;
                        break;
                    case 5:
                        feature = 23;
                        break;
                    case 6:
                        feature = 24;
                        break;
                    default:
                        feature = 11;
                        break;
                }

                setFeature(x, y, feature);
            }
        }
    }

    private boolean validateLayout(int px, int py, List<Loc> bosses, List<Integer> directions) {
        if (bosses.size() != bossRoomCount) {
            return false;
        }

        boolean[][] visited = new boolean[height][width];
        List<Loc> queue = new ArrayList<>();
        queue.add(new Loc(px, py));
        visited[py][px] = true;
        int keys = 0;

        for (int i = 0; i < queue.size(); ++i) {
            Loc loc = queue.get(i);
            int value = grid[loc.y][loc.x];

            if (getFeature(loc.x, loc.y) == 6) {
                int bit = 1 << ((value >>> 6) & 3);

                if ((keys & bit) != 0) {
                    return false;
                }

                keys |= bit;
            }

            for (int dir : directions) {
                if ((value & dir) == 0) {
                    continue;
                }

                int nx = loc.x + getDX(dir);
                int ny = loc.y + getDY(dir);

                if (nx < 0 || nx >= width || ny < 0 || ny >= height || (grid[ny][nx] & getOPP(dir)) == 0) {
                    return false;
                }

                int feature = getFeature(nx, ny);

                if (feature >= 2 && feature <= 5) {
                    continue;
                }

                if (!visited[ny][nx]) {
                    visited[ny][nx] = true;
                    queue.add(new Loc(nx, ny));
                }
            }
        }

        int locks = 0;

        for (Loc boss : bosses) {
            int lock = (grid[boss.y][boss.x] >>> 6) & 3;

            if ((locks & (1 << lock)) != 0) {
                return false;
            }

            locks |= 1 << lock;
            int exits = 0;

            for (int y = boss.y; y < boss.y + 2; ++y) {
                for (int x = boss.x; x < boss.x + 2; ++x) {
                    if (getFeature(x, y) != 2 + x - boss.x + 2 * (y - boss.y) || ((grid[y][x] >>> 6) & 3) != lock) {
                        return false;
                    }

                    for (int dir : directions) {
                        if ((grid[y][x] & dir) == 0) {
                            continue;
                        }

                        int nx = x + getDX(dir);
                        int ny = y + getDY(dir);

                        if (nx < 0 || nx >= width || ny < 0 || ny >= height || !visited[ny][nx] || (grid[ny][nx] & getOPP(dir)) == 0) {
                            return false;
                        }

                        ++exits;
                    }
                }
            }

            if (exits != 1) {
                return false;
            }
        }

        return keys == locks;
    }

    private void connectCells(int x, int y, int nx, int ny, int direction) {
        grid[y][x] |= direction;
        grid[ny][nx] |= getOPP(direction);
    }

    private boolean isInterior(int x, int y) {
        return x > 0 && x < width - 1 && y > 0 && y < height - 1;
    }

    private int getFeature(int x, int y) {
        return (grid[y][x] >>> 8) & 0xFF;
    }

    private void setFeature(int x, int y, int feature) {
        grid[y][x] = (grid[y][x] & 0xFF) | ((feature & 0xFF) << 8);
    }

    private int getNextIndex(int size) {
        float r = rand.nextFloat();

        if (r <= 0.45F) {
            return size - 1;
        }

        return r <= 0.9F ? rand.nextInt(size) : 0;
    }

    private static final class Loc {
        private final int x;
        private final int y;

        private Loc(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
}
