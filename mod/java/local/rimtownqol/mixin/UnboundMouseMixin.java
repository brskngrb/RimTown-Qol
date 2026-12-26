package local.rimtownqol.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** libIPN stores mouse buttons as -100 and up, so it takes an unbound key (-1) for mouse button 99, which does not exist. */
@Pseudo
@Mixin(targets = "org.anti_ad.mc.common.input.GlobalInputHandler", remap = false)
abstract class UnboundMouseMixin {
    @Inject(method = "isKeyDown(IJ)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void rimtownqol$unbound(int key, long window, CallbackInfoReturnable<Boolean> info) {
        if (key == -1) info.setReturnValue(false);
    }
}
