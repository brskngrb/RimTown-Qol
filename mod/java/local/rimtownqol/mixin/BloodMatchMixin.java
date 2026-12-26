package local.rimtownqol.mixin;

import breenihilation.hemodynamics.client.body.BloodBodyDraw;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import local.rimtownqol.BloodMatch;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Hemodynamics compares every face of a model with every side of every body box. It gets to see only the ones that will matter. */
@Pseudo
@Mixin(targets = "breenihilation.hemodynamics.client.body.BloodAttachmentOverlay", remap = false)
abstract class BloodMatchMixin {
    @Shadow @Final private BloodBodyDraw body;
    @Shadow @Final private float[] quad;
    @Shadow @Final private float[] texture;
    @Shadow @Final private RenderType drawn;
    @Shadow @Final private float reach;
    @Shadow @Final private int declaredArm;
    @Shadow @Final private int declaredLimb;
    @Shadow @Final private VertexConsumer[] bladeInner;

    @Unique private final BloodMatch rimtownqol$match = new BloodMatch();

    /** The first time it asks for the boxes it only wants to know whether there are any. */
    @ModifyExpressionValue(method = "emit", at = @At(value = "INVOKE", target = "Lbreenihilation/hemodynamics/client/body/BloodBodyFitting;boxes()Ljava/util/List;", ordinal = 1), remap = false)
    private List<?> rimtownqol$deciding(List<?> all) {
        return bladeInner == null ? rimtownqol$match.of(body, drawn, all, quad, texture, reach, declaredArm, declaredLimb) : all;
    }
}
