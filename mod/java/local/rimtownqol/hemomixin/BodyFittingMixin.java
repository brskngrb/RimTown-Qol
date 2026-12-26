package local.rimtownqol.hemomixin;

import local.rimtownqol.hemo.HemoYsm;
import local.rimtownqol.hemo.YsmFit;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "breenihilation.hemodynamics.client.body.BloodBodyFitting", remap = false)
public abstract class BodyFittingMixin {
    @Inject(method = "of", at = @At("RETURN"))
    private static void rimtownqol$followYsm(LivingEntity entity, EntityModel<?> model, ModelPart[] only, Matrix4f frame, int light,
                                          CallbackInfoReturnable<Object> cir) {
        HemoYsm.Drawing drawing = HemoYsm.drawing();
        if (drawing != null && drawing.player == entity && cir.getReturnValue() != null) YsmFit.refit(cir.getReturnValue(), drawing, frame);
    }
}
