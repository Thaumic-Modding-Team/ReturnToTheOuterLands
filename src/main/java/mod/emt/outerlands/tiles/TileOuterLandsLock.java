package mod.emt.outerlands.tiles;

import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossEncounterManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import thecodex6824.thaumicaugmentation.common.tile.TileEldritchLock;
import thecodex6824.thaumicaugmentation.common.tile.TileRiftBarrier;

// Needed so the Outer Lands can generate content into the boss chamber
public class TileOuterLandsLock extends TileEldritchLock {
    @Override
    public void open() {
        if (!isClosed()) {
            return;
        }

        super.open();

        if (!world.isRemote) {
            markDirty();
        }
    }

    @Override
    public void update() {
        if (world == null || isInvalid()) {
            return;
        }

        if (!world.isRemote && openTicks == 1) {
            if (!BossEncounterManager.initialize(world, pos)) {
                return;
            }
        }

        boolean opening = !isClosed();
        super.update();

        if (!world.isRemote && opening && !isInvalid()) {
            markDirty();
        }
    }

    @Override
    protected void checkAndPlaceBarriers(EnumFacing face) {
        super.checkAndPlaceBarriers(face);

        boolean xAxis = face.getAxis() == EnumFacing.Axis.X;
        for (int a = -2; a <= 2; ++a) {
            for (int b = -2; b <= 2; ++b) {
                BlockPos barrierPos = pos.add(xAxis ? 0 : a, b, xAxis ? a : 0);
                if (!world.isBlockLoaded(barrierPos)) {
                    continue;
                }

                TileEntity tile = world.getTileEntity(barrierPos);
                if (tile instanceof TileRiftBarrier) {
                    TileRiftBarrier barrier = (TileRiftBarrier) tile;

                    if (!pos.equals(barrier.getLock())) {
                        barrier.setLock(pos);
                        barrier.markDirty();
                    }
                }
            }
        }
    }
}