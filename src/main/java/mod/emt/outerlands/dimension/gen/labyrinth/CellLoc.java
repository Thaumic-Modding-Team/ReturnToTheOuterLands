package mod.emt.outerlands.dimension.gen.labyrinth;

public final class CellLoc implements Comparable<CellLoc> {
    public final int x;
    public final int z;

    public CellLoc() {
        this(0, 0);
    }

    public CellLoc(int x, int z) {
        this.x = x;
        this.z = z;
    }

    public CellLoc(CellLoc cell) {
        this(cell.x, cell.z);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof CellLoc)) {
            return false;
        }

        CellLoc other = (CellLoc) obj;
        return x == other.x && z == other.z;
    }

    @Override
    public int hashCode() {
        return 31 * x + z;
    }

    @Override
    public int compareTo(CellLoc other) {
        int result = Integer.compare(z, other.z);
        return result == 0 ? Integer.compare(x, other.x) : result;
    }

    public float getDistanceSquared(int x, int z) {
        float dx = (float) ((long) this.x - x);
        float dz = (float) ((long) this.z - z);
        return dx * dx + dz * dz;
    }

    public float getDistanceSquaredToChunkCoordinates(CellLoc other) {
        return getDistanceSquared(other.x, other.z);
    }

    @Override
    public String toString() {
        return "Pos{x=" + x + ", z=" + z + '}';
    }
}