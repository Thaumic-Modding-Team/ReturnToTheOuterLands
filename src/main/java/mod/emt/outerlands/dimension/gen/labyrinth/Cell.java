package mod.emt.outerlands.dimension.gen.labyrinth;

import thecodex6824.thaumicaugmentation.api.block.property.IEldritchLockType.LockType;

public class Cell {
    public boolean north;
    public boolean south;
    public boolean east;
    public boolean west;
    public boolean above;
    public boolean below;

    public byte feature;
    public byte lockType;

    public Cell() {
    }

    public Cell(short data) {
        unpack(data);
    }

    private void unpack(short data) {
        north = (data & (1)) != 0;
        south = (data & (1 << 1)) != 0;
        east = (data & (1 << 2)) != 0;
        west = (data & (1 << 3)) != 0;
        above = (data & (1 << 4)) != 0;
        below = (data & (1 << 5)) != 0;
        lockType = (byte) ((data >>> 6) & 3);
        feature = (byte) (data >> 8);
    }

    public short pack() {
        int out = 0;

        if (north) {
            out |= 1;
        }

        if (south) {
            out |= 1 << 1;
        }

        if (east) {
            out |= 1 << 2;
        }

        if (west) {
            out |= 1 << 3;
        }

        if (above) {
            out |= 1 << 4;
        }

        if (below) {
            out |= 1 << 5;
        }

        out |= (lockType & 3) << 6;
        out |= (feature & 0xFF) << 8;
        return (short) out;
    }

    public LockType getLockType() {
        return LockType.values()[lockType & 3];
    }

    public void setLockType(LockType type) {
        lockType = (byte) type.ordinal();
    }
}
