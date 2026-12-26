package local.rimtownqol.armixin;

import com.github.argon4w.acceleratedrendering.features.mods.ModsFeature;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Kuva Lich draws outlines as a slightly bigger copy of the model. The copies kept on the card have one size, so the outline is drawn the old way. */
@Pseudo
@Mixin(targets = "pers.roinflam.kuvalich.client.renderer.AbstractKuvaRenderer", remap = false)
abstract class KuvaHullMixin {
    @Unique private boolean rimtownqol$bigger;

    @Inject(method = "setHull", at = @At("HEAD"))
    private void rimtownqol$oldWay(float inflate, float push, CallbackInfo ci) {
        if (inflate > 0 == rimtownqol$bigger) return;
        rimtownqol$bigger = inflate > 0;
        if (rimtownqol$bigger) ModsFeature.disableGeckoAcceleration(); else ModsFeature.resetGeckoAcceleration();
    }
}
