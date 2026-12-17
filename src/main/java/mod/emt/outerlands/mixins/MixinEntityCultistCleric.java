package mod.emt.outerlands.mixins;

import mod.emt.outerlands.entity.AIReturnToRitual;
import mod.emt.outerlands.entity.IRitualCleric;
import mod.emt.outerlands.registry.ModSoundsOL;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import thaumcraft.common.entities.monster.cult.EntityCultistCleric;

@Mixin(value = EntityCultistCleric.class, remap = false)
public abstract class MixinEntityCultistCleric implements IRitualCleric {
    @Unique
    private BlockPos outerlands$ritualPosition;

    @Override
    public BlockPos outerlands$getRitualPosition() {
        return outerlands$ritualPosition;
    }

    @Override
    public void outerlands$setRitualPosition(BlockPos pos) {
        outerlands$ritualPosition = pos;
    }

    @Inject(method = "initEntityAI()V", at = @At("TAIL"), remap = true)
    private void outerlands$initRitualAI(CallbackInfo ci) {
        EntityCultistCleric cleric = (EntityCultistCleric) (Object) this;
        cleric.tasks.addTask(1, new AIReturnToRitual(cleric));
    }

    @Inject(
            method = "getAmbientSound()Lnet/minecraft/util/SoundEvent;",
            at = @At("HEAD"),
            cancellable = true,
            remap = true
    )
    private void outerlands$ritualSound(CallbackInfoReturnable<SoundEvent> cir) {
        EntityCultistCleric cleric = (EntityCultistCleric) (Object) this;

        if (cleric.getIsRitualist()) {
            cir.setReturnValue(ModSoundsOL.ENTITY_CULTIST_CLERIC_EMPOWERED.getSoundEvent());
        }
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"), remap = true)
    private void outerlands$writeRitualData(NBTTagCompound par1NBTTagCompound, CallbackInfo ci) {
        if (outerlands$ritualPosition != null) {
            par1NBTTagCompound.setLong("OuterLandsRitualPos", outerlands$ritualPosition.toLong());
        }
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"), remap = true)
    private void outerlands$readRitualData(NBTTagCompound par1NBTTagCompound, CallbackInfo ci) {
        outerlands$ritualPosition = par1NBTTagCompound.hasKey("OuterLandsRitualPos") ? BlockPos.fromLong(par1NBTTagCompound.getLong("OuterLandsRitualPos")) : null;
    }
}