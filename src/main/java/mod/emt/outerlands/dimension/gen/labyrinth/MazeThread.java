package mod.emt.outerlands.dimension.gen.labyrinth;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

public class MazeThread implements Runnable {
    private static final int MAX_ATTEMPTS = 256;

    private final int x;
    private final int z;
    private final int w;
    private final int h;
    private final long seed;

    @Nullable
    private Map<CellLoc, Short> blueprint;

    public MazeThread(int x, int z, int w, int h, long seed) {
        if (w < 8 || h < 8) {
            throw new IllegalArgumentException("Maze dimensions must be at least 8x8");
        }

        this.x = x;
        this.z = z;
        this.w = w;
        this.h = h;
        this.seed = seed;
    }

    @Override
    public void run() {
        blueprint = null;
        int bossRoomCount = MazeGenerator.selectBossRoomCount(seed);

        for (int attempt = 0; attempt < MAX_ATTEMPTS; ++attempt) {
            if (Thread.currentThread().isInterrupted()) {
                return;
            }

            MazeGenerator generator = new MazeGenerator(w, h, seed + attempt, bossRoomCount);

            if (generator.generate()) {
                blueprint = createBlueprint(generator);
                return;
            }
        }
    }

    private Map<CellLoc, Short> createBlueprint(MazeGenerator generator) {
        Map<CellLoc, Short> cells = new LinkedHashMap<>();
        int col = x - (1 + w / 2);
        int row = z - (1 + h / 2);

        for (int a = 0; a < w; ++a) {
            for (int b = 0; b < h; ++b) {
                int data = generator.grid[b][a];
                if (data > 0) {
                    CellLoc loc = new CellLoc(a + col, b + row);
                    cells.put(loc, (short) data);
                }
            }
        }

        return cells;
    }

    @Nullable
    public Map<CellLoc, Short> getBlueprint() {
        return blueprint;
    }
}
