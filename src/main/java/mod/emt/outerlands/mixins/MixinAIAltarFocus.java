package mod.emt.outerlands.mixins;

import mod.emt.outerlands.entity.IRitualCleric;
import mod.emt.outerlands.registry.ModBlocksOL;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import thaumcraft.api.blocks.BlocksTC;
import thaumcraft.common.entities.ai.misc.AIAltarFocus;
import thaumcraft.common.entities.monster.cult.EntityCultistCleric;

@Mixin(value = AIAltarFocus.class, remap = false)
public abstract class MixinAIAltarFocus {
    @Shadow
    private EntityCultistCleric entity;

    @Shadow
    private World world;

    @Inject(method = "updateTask", at = @At("HEAD"), cancellable = true, remap = true)
    private void outerlands$updateTask(CallbackInfo ci) {
        ci.cancel();

        BlockPos home = entity.getHomePosition();

        if (home == null || home.equals(BlockPos.ORIGIN)) {
            return;
        }

        IRitualCleric ritualCleric = (IRitualCleric) entity;
        BlockPos ritualPos = ritualCleric.outerlands$getRitualPosition();

        if (ritualPos != null) {
            if (entity.ticksExisted % 10 != 0) {
                return;
            }

            if (!world.isBlockLoaded(home)) {
                return;
            }

            if (world.getBlockState(home).getBlock() != ModBlocksOL.ELDRITCH_ALTAR) {
                ritualCleric.outerlands$setRitualPosition(null);
                entity.setIsRitualist(false);
                return;
            }

            double distanceSq = entity.getDistanceSq(ritualPos.getX() + 0.5D, ritualPos.getY(), ritualPos.getZ() + 0.5D);
            if (distanceSq > 1.0D) {
                entity.setIsRitualist(false);
            }

            return;
        }

        if (entity.ticksExisted % 40 == 0) {
            Block block = world.getBlockState(home).getBlock();
            boolean validAltar = block == BlocksTC.eldritch || block == ModBlocksOL.ELDRITCH_ALTAR;

            if (!validAltar || home.distanceSq(entity.posX, entity.posY, entity.posZ) > 16.0D) {
                entity.setIsRitualist(false);
            }
        }
    }
}