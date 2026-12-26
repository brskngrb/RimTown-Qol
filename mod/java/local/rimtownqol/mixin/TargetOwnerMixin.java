package local.rimtownqol.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import local.rimtownqol.TargetOwners;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only for /rimtownqol vram: remembers who made each screen-sized picture. Runs when one is made or resized. */
@Mixin(RenderTarget.class)
abstract class TargetOwnerMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void rimtownqol$owner(boolean depth, CallbackInfo info) {
        TargetOwners.made((RenderTarget) (Object) this);
    }
}
