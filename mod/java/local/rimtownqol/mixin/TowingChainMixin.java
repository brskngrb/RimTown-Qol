package local.rimtownqol.mixin;

import local.rimtownqol.PerTick;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** SuperbWarfare searches all entities around for towing vehicles in every frame, also when there is no vehicle at all. */
@Pseudo
@Mixin(targets = "com.atsuishio.superbwarfare.client.renderer.special.TowingChainRenderer", remap = false)
abstract class TowingChainMixin {
    @Inject(method = "onRenderLevelStage", at = @At("HEAD"), cancellable = true, remap = false)
    private void rimtownqol$nothingToTow(RenderLevelStageEvent event, CallbackInfo ci) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || PerTick.mayTow()) return;
        Minecraft.getInstance().renderBuffers().bufferSource().endBatch(); // it always ends with this, so what others left there is still drawn now
        ci.cancel();
    }
}
