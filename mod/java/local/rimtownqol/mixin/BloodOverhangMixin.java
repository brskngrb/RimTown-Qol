package local.rimtownqol.mixin;

import local.rimtownqol.BloodSides;
import local.rimtownqol.Overhang;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hemodynamics measures every face of a model against every body box, up to seven times over. Once is enough: the result is the same. */
@Pseudo
@Mixin(targets = "breenihilation.hemodynamics.client.body.BloodAttachmentOverlay", remap = false)
abstract class BloodOverhangMixin {
    @Shadow @Final private Vector3f[] local;

    @Unique private final float[] rimtownqol$past = new float[3];
    @Unique private boolean rimtownqol$measured;

    /** The next box, or the next face, is about to be looked at. */
    @Inject(method = "emit", at = @At(value = "INVOKE", target = "Lbreenihilation/hemodynamics/client/body/BloodAttachmentOverlay;beyond(Lbreenihilation/hemodynamics/client/body/BloodBodyFitting$Box;Lorg/joml/Vector3f;F)Z"), remap = false)
    private void rimtownqol$next(CallbackInfo info) { rimtownqol$measured = false; }

    @Inject(method = "overhang", at = @At("HEAD"), cancellable = true, remap = false)
    private void rimtownqol$once(@Coerce Object box, Direction side, CallbackInfoReturnable<Float> info) {
        if (!rimtownqol$measured) {
            Overhang.measure(((BloodSides) box).rimtownqol$sides(), local, rimtownqol$past);
            rimtownqol$measured = true;
        }
        info.setReturnValue(Overhang.beside(rimtownqol$past, side.getAxis().ordinal()));
    }
}
