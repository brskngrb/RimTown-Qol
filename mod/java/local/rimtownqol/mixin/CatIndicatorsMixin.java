package local.rimtownqol.mixin;

import local.rimtownqol.PerTick;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The cat mod looks through all entities for glowing ones in every frame. Having found none, it need not look again this tick. */
@Pseudo
@Mixin(targets = "cn.laowu.mod.client.CatPerformanceOutline", remap = false)
abstract class CatIndicatorsMixin {
    @Unique private static Object rimtownqol$none;
    @Unique private static long rimtownqol$when;

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(method = "indicators", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rimtownqol$stillNone(float partial, CallbackInfoReturnable cir) {
        if (PerTick.on && rimtownqol$none != null && rimtownqol$when == PerTick.now()) cir.setReturnValue(rimtownqol$none);
    }

    @SuppressWarnings("rawtypes")
    @Inject(method = "indicators", at = @At("RETURN"), remap = false)
    private static void rimtownqol$remember(float partial, CallbackInfoReturnable cir) {
        Object found = cir.getReturnValue();
        rimtownqol$none = found != null && PerTick.noIndicators(found) ? found : null;
        rimtownqol$when = PerTick.now();
    }
}
