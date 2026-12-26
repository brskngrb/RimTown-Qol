package local.rimtownqol.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** An unbound key (-1) is never down. Find Me asks for one every tick, and each question logs three "Invalid key" lines. */
@Mixin(InputConstants.class)
abstract class UnboundKeyMixin {
    @Inject(method = "isKeyDown", at = @At("HEAD"), cancellable = true)
    private static void rimtownqol$unbound(long window, int key, CallbackInfoReturnable<Boolean> info) {
        if (key == -1) info.setReturnValue(false);
    }
}
