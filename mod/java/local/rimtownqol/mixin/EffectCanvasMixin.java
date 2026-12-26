package local.rimtownqol.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import java.util.Map;
import local.rimtownqol.IdleCanvases;
import net.minecraft.client.renderer.PostChain;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PostChain.class)
abstract class EffectCanvasMixin {
    @Shadow @Final private Map<String, RenderTarget> customRenderTargets;

    @Inject(method = "addTempTarget", at = @At("RETURN"))
    private void rimtownqol$made(String name, int width, int height, CallbackInfo info) { IdleCanvases.made(customRenderTargets.get(name)); }

    @Inject(method = "getTempTarget", at = @At("RETURN"))
    private void rimtownqol$asked(String name, CallbackInfoReturnable<RenderTarget> info) { IdleCanvases.asked(info.getReturnValue()); }

    @Inject(method = "process", at = @At("HEAD"))
    private void rimtownqol$used(float tick, CallbackInfo info) {
        for (RenderTarget canvas : customRenderTargets.values()) IdleCanvases.used(canvas);
    }
}
