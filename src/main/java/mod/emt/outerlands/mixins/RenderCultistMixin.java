package mod.emt.outerlands.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import thaumcraft.client.renderers.entity.mob.RenderCultist;

@Mixin(value = RenderCultist.class, remap = false)
public abstract class RenderCultistMixin {
    @Redirect(method = "drawFloatyLine", at = @At(value = "INVOKE", target = "Ljava/lang/System;nanoTime()J"))
    private long outerlands$drawFloatyLine() {
        // Fixes weird behavior with the cleric's ritual particles
        return Math.floorMod(System.nanoTime(), 32767L * 30000000L * 100L);
    }
}