package local.rimtownqol.hemomixin;

import breenihilation.hemodynamics.client.body.BloodBodyDraw;
import breenihilation.hemodynamics.client.render.BloodSolidTexels;
import local.rimtownqol.hemo.HemoYsm;
import local.rimtownqol.hemo.LayerNames;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BloodBodyDraw.class, remap = false)
public abstract class BodyDrawMixin {
    @Unique
    private static boolean rimtownqol$isBody(RenderType layer, HemoYsm.Drawing drawing) {
        String name = LayerNames.of(layer);
        // YSM's own layer does not name its texture, which is why Hemodynamics skips it.
        return name.startsWith("entity_translucent_ysm")
                || name.contains("entity_cutout_no_cull") && (name.contains("[" + drawing.texture + "]") || name.contains("[" + drawing.worn() + "]"));
    }

    @Inject(method = "texture(Lnet/minecraft/client/renderer/RenderType;)Ljava/lang/String;", at = @At("HEAD"), cancellable = true)
    private static void rimtownqol$nameBody(RenderType layer, CallbackInfoReturnable<String> cir) {
        HemoYsm.Drawing drawing = HemoYsm.drawing();
        if (drawing == null || !rimtownqol$isBody(layer, drawing)) return;
        BloodBodyDraw draw = BloodBodyDraw.current(drawing.player);
        if (draw == null) return;
        draw.fitFrom(drawing.frame());
        cir.setReturnValue(drawing.texture);
    }

    /** The original masks the texture with vanilla's skin layout, which YSM textures do not follow. */
    @Inject(method = "texels", at = @At("HEAD"), cancellable = true)
    private void rimtownqol$ownTexels(RenderType layer, CallbackInfoReturnable<Object> cir) {
        HemoYsm.Drawing drawing = HemoYsm.drawing();
        if (drawing != null && rimtownqol$isBody(layer, drawing)) cir.setReturnValue(BloodSolidTexels.of(drawing.worn()));
    }
}
