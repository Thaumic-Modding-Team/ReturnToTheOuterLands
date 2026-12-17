package mod.emt.outerlands.entity;

import mod.emt.outerlands.registry.ModBlocksOL;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.math.BlockPos;
import thaumcraft.common.entities.monster.cult.EntityCultistCleric;

public class AIReturnToRitual extends EntityAIBase {
    private final EntityCultistCleric cleric;
    private final IRitualCleric ritualCleric;
    private int pathCooldown;

    public AIReturnToRitual(EntityCultistCleric cleric) {
        this.cleric = cleric;
        this.ritualCleric = (IRitualCleric) cleric;
        this.setMutexBits(7);
    }

    @Override
    public boolean shouldExecute() {
        return ritualCleric.outerlands$getRitualPosition() != null && !cleric.getIsRitualist() && cleric.getAttackTarget() == null && hasValidAltar();
    }

    @Override
    public boolean shouldContinueExecuting() {
        return shouldExecute();
    }

    @Override
    public void startExecuting() {
        pathCooldown = 0;
    }

    @Override
    public void resetTask() {
        cleric.getNavigator().clearPath();
    }

    @Override
    public void updateTask() {
        BlockPos pos = ritualCleric.outerlands$getRitualPosition();

        if (pos == null) {
            return;
        }

        if (getRitualDistanceSq() <= 0.25D) {
            cleric.getNavigator().clearPath();
            cleric.setIsRitualist(true);
            return;
        }

        if (--pathCooldown <= 0) {
            pathCooldown = 10;
            cleric.getNavigator().tryMoveToXYZ(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 1.0D);
        }
    }

    private boolean hasValidAltar() {
        BlockPos home = cleric.getHomePosition();
        return cleric.hasHome() && home != null && cleric.world.isBlockLoaded(home) && cleric.world.getBlockState(home).getBlock() == ModBlocksOL.ELDRITCH_ALTAR;
    }

    private double getRitualDistanceSq() {
        BlockPos pos = ritualCleric.outerlands$getRitualPosition();

        if (pos == null) {
            return Double.MAX_VALUE;
        }

        return cleric.getDistanceSq(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
    }
}