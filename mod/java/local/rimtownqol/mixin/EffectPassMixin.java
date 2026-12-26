package local.rimtownqol.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import local.rimtownqol.IdleCanvases;
import net.minecraft.client.renderer.PostPass;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** For mods that run the steps of an effect themselves. */
@Mixin(PostPass.class)
abstract class EffectPassMixin {
    @Shadow @Final public RenderTarget inTarget;
    @Shadow @Final public RenderTarget outTarget;

    @Inject(method = "process", at = @At("HEAD"))
    private void rimtownqol$used(float tick, CallbackInfo info) {
        IdleCanvases.used(inTarget);
        IdleCanvases.used(outTarget);
    }
}
