package local.rimtownqol.hemomixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import local.rimtownqol.hemo.ReadBack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** YSM writes a model straight into the memory of a plain buffer, but hands it over corner by corner to anything else, such as what Hemodynamics listens with. */
@Pseudo
@Mixin(targets = "com.elfmcys.yesstevemodel.OoooOoo0o0000O0o00o0O0Oo", remap = false)
public abstract class YsmBufferMixin {
    private static final String DRAW = "oOo0OO0O0o000OO0O000oo0o(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lcom/elfmcys/yesstevemodel/O0OOo0OoOoo0o0o0oO000o00;[F[FIIIIFFFF)V";

    @ModifyVariable(method = DRAW, at = @At("HEAD"), argsOnly = true, ordinal = 0, remap = false)
    private static VertexConsumer rimtownqol$plain(VertexConsumer to) { return ReadBack.before(to); }

    @Inject(method = DRAW, at = @At("RETURN"), remap = false)
    private static void rimtownqol$read(CallbackInfo info) { ReadBack.after(); }
}
