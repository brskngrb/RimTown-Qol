package local.rimtownqol.mixin;

import local.rimtownqol.BloodSides;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "breenihilation.hemodynamics.client.body.BloodBodyFitting$Box", remap = false)
abstract class BloodBoxMixin implements BloodSides {
    @Shadow @Final private float[] drawn;

    @Override public float[] rimtownqol$sides() { return drawn; }
}
