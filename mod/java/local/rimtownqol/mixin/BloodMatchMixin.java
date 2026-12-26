package local.rimtownqol.mixin;

import breenihilation.hemodynamics.client.body.BloodBodyDraw;
import breenihilation.hemodynamics.client.body.BloodHandBlood;
import breenihilation.hemodynamics.client.render.BloodSolidTexels;
import breenihilation.hemodynamics.client.mixin.BloodBufferBuilderAccessor;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import local.rimtownqol.BloodMatch;
import local.rimtownqol.hemo.ReadBack;
import net.minecraft.client.renderer.RenderType;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hemodynamics compares every face of a model with every side of every body box, in every frame. It gets to see only the ones that will matter,
 * and most of the time none at all: then the face gets what it got last time.
 */
@Pseudo
@Mixin(targets = "breenihilation.hemodynamics.client.body.BloodAttachmentOverlay", remap = false)
abstract class BloodMatchMixin implements ReadBack.Reader {
    @Shadow @Final private BloodBodyDraw body;
    @Shadow @Final private float[] quad;
    @Shadow @Final private float[] texture;
    @Shadow @Final private RenderType drawn;
    @Shadow @Final private float reach;
    @Shadow @Final private int declaredArm;
    @Shadow @Final private int declaredLimb;
    @Shadow @Final private boolean declaredBlade;
    @Shadow @Final private boolean armSkin;
    @Shadow @Final private BloodHandBlood coat;
    @Shadow @Final private int shape;
    @Shadow private int corners;
    @Shadow @Final private int passes;
    @Shadow @Final private VertexConsumer[] inner;
    @Shadow @Final private VertexConsumer[] bladeInner;
    @Shadow @Final private BloodSolidTexels.Texels texels;

    @Shadow private RenderType layer(boolean gloss) { throw new AssertionError(); }
    @Shadow private VertexConsumer buffer(VertexConsumer[] buffers, int pass, RenderType layer, int light) { throw new AssertionError(); }

    @Unique private final BloodMatch rimtownqol$match = new BloodMatch();
    @Unique private boolean rimtownqol$known, rimtownqol$asked;

    @Shadow private void emit() { throw new AssertionError(); }

    @Override public boolean rimtownqol$ready() {
        if (coat != null || declaredBlade || armSkin || bladeInner != null || shape != 4 || corners != 0) return false;
        for (int pass = 0; pass < passes; pass++) buffer(inner, pass, layer(pass == 1), 0);
        for (int pass = 0; pass < passes; pass++) if (!(inner[pass] instanceof BufferBuilder b) || !((BloodBufferBuilderAccessor) b).hemodynamics$building()) return false;
        return true;
    }

    @Override public void rimtownqol$read(long at, int count, int size, int place) {
        List<?> all = rimtownqol$match.boxes(body);
        if (all.isEmpty()) return;
        for (long end = at + (long) (count - 3) * size, face = at; face < end; face += 4L * size) {
            for (int i = 0; i < 4; i++) {
                texture[i * 2] = MemoryUtil.memGetFloat(face + i * size + place);
                texture[i * 2 + 1] = MemoryUtil.memGetFloat(face + i * size + place + 4);
            }
            boolean known = rimtownqol$match.next(body, drawn, all, texture, reach, declaredArm, declaredLimb, texels);
            if (known && rimtownqol$match.pieces() == null) continue;
            for (int i = 0; i < 4; i++) for (int j = 0; j < 3; j++) quad[i * 3 + j] = MemoryUtil.memGetFloat(face + i * size + j * 4);
            if (known) rimtownqol$again();
            else {
                rimtownqol$asked = true;
                emit();
            }
        }
    }

    /** The first time it asks for the boxes it only wants to know whether there are any. */
    @ModifyExpressionValue(method = "emit", at = @At(value = "INVOKE", target = "Lbreenihilation/hemodynamics/client/body/BloodBodyFitting;boxes()Ljava/util/List;", ordinal = 0), remap = false)
    private List<?> rimtownqol$known(List<?> all) {
        if (rimtownqol$asked) {
            rimtownqol$asked = rimtownqol$known = false;
            return all;
        }
        rimtownqol$known = !all.isEmpty() && !armSkin && bladeInner == null
            && rimtownqol$match.next(body, drawn, all, texture, reach, declaredArm, declaredLimb, texels);
        return all;
    }

    @ModifyExpressionValue(method = "emit", at = @At(value = "INVOKE", target = "Lbreenihilation/hemodynamics/client/body/BloodBodyFitting;boxes()Ljava/util/List;", ordinal = 1), remap = false)
    private List<?> rimtownqol$deciding(List<?> all) {
        if (bladeInner != null) return all;
        if (!rimtownqol$known) return rimtownqol$match.deciding(all, quad, reach);
        rimtownqol$again();
        // Nothing left to find, so nothing more is drawn.
        return List.of();
    }

    @Unique private void rimtownqol$again() {
        float[] pieces = rimtownqol$match.pieces();
        if (pieces == null) return;
        float[] places = rimtownqol$match.places(), q = quad;
        int light = rimtownqol$match.light(), n = 0;
        for (int pass = 0; pass < passes; pass++) {
            boolean gloss = pass == 1;
            VertexConsumer to = buffer(inner, pass, layer(gloss), light);
            for (int at = 0; at < pieces.length; at += 4) {
                float a = pieces[at], b = pieces[at + 1], c = pieces[at + 2], d = pieces[at + 3];
                to.addVertex(a * q[0] + b * q[3] + c * q[6] + d * q[9], a * q[1] + b * q[4] + c * q[7] + d * q[10], a * q[2] + b * q[5] + c * q[8] + d * q[11])
                    .setColor(255, 255, 255, 255).setUv(places[n++], places[n++]);
                if (gloss) to.setLight(light);
            }
        }
    }

    @ModifyExpressionValue(method = "emit", at = @At(value = "INVOKE", target = "Lbreenihilation/hemodynamics/client/render/BloodSolidTexels;pieces(Lbreenihilation/hemodynamics/client/render/BloodSolidTexels$Texels;[F)[F"), remap = false)
    private float[] rimtownqol$cut(float[] pieces) { return rimtownqol$match.cut(pieces); }

    @WrapOperation(method = "emit", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setUv(FF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"), remap = false)
    private VertexConsumer rimtownqol$place(VertexConsumer to, float u, float v, Operation<VertexConsumer> set) {
        rimtownqol$match.place(u, v);
        return set.call(to, u, v);
    }

    @Inject(method = "emit", at = @At("RETURN"), remap = false)
    private void rimtownqol$noted(CallbackInfo info) { rimtownqol$match.noted(); }
}
