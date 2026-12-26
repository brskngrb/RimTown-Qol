package local.rimtownqol.hemomixin;

import local.rimtownqol.hemo.HemoYsm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A heavy coat is a closed film over everything. YSM faces are small and layered, so nothing of them would be left: only the drops are painted. */
@Mixin(targets = "breenihilation.hemodynamics.client.body.BloodBodyCoatPainter", remap = false)
public abstract class CoatPainterMixin {
    @Inject(method = "film", at = @At("HEAD"), cancellable = true)
    private static void rimtownqol$dropsOnly(float x, float y, float z, float density, int seed, CallbackInfoReturnable<Float> cir) {
        if (HemoYsm.painting()) cir.setReturnValue(-1F);
    }
}
