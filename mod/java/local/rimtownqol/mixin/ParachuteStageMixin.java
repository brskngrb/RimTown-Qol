package local.rimtownqol.mixin;

import local.rimtownqol.PerTick;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** SuperbWarfare searches the curio slots at every render stage and only then looks whether it is the stage it draws in. */
@Pseudo
@Mixin(targets = "com.atsuishio.superbwarfare.client.renderer.curio.ParachuteRenderer$Companion", remap = false)
abstract class ParachuteStageMixin {
    @Inject(method = "onRenderLevelStage", at = @At("HEAD"), cancellable = true, remap = false)
    private void rimtownqol$onlyItsStage(RenderLevelStageEvent event, CallbackInfo ci) {
        if (PerTick.on && (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS
                || Minecraft.getInstance().options.getCameraType() != CameraType.FIRST_PERSON)) ci.cancel();
    }
}
