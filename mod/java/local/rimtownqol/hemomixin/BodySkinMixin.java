package local.rimtownqol.hemomixin;

import local.rimtownqol.hemo.HemoYsm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Blood is multiplied with what is below it, which turns the blue or dark hair of many YSM models black: it is thinner there. */
@Mixin(targets = "breenihilation.hemodynamics.client.body.BloodBodySkin", remap = false)
public abstract class BodySkinMixin {
    @ModifyVariable(method = "paint", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private float rimtownqol$thinner(float opacity) { return HemoYsm.painting() ? opacity * .7F : opacity; }
}
