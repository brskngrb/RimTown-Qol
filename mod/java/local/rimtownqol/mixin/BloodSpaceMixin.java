package local.rimtownqol.mixin;

import local.rimtownqol.NearStains;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "breenihilation.hemodynamics.client.world.BloodStainSpace", remap = false)
abstract class BloodSpaceMixin {
    @Inject(method = {"accept", "remove", "removeChunk", "clear"}, at = @At("HEAD"), remap = false)
    private void rimtownqol$changed(CallbackInfo info) { NearStains.changed(); }
}
