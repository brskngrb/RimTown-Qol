package local.rimtownqol.armixin;

import com.github.argon4w.acceleratedrendering.core.CoreFeature;
import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.builders.*;
import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.renderers.IAcceleratedRenderer;
import com.github.argon4w.acceleratedrendering.core.meshes.IMesh;
import com.github.argon4w.acceleratedrendering.features.entities.AcceleratedEntityRenderingFeature;
import com.github.argon4w.acceleratedrendering.features.mods.ModsFeature;
import com.iafenvoy.uranus.client.model.AdvancedModelBox;
import com.iafenvoy.uranus.client.model.TabulaModelRenderUtils.ModelBox;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.mojang.blaze3d.vertex.*;
import it.unimi.dsi.fastutil.objects.ObjectList;
import java.util.*;
import org.joml.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

/** Keeps every bone of a Uranus model on the graphics card, the way Accelerated Rendering does it for GeckoLib. */
@Pseudo
@Mixin(targets = "com.iafenvoy.uranus.client.model.AdvancedModelBox", remap = false)
abstract class UranusMeshMixin implements IAcceleratedRenderer<Void> {
    @Shadow public ObjectList<ModelBox> cubeList;
    @Unique private final Map<Object, IMesh> rimtownqol$meshes = new HashMap<>();
    @Unique private final Map<Object, IMesh> rimtownqol$same = new HashMap<>();

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lcom/iafenvoy/uranus/client/model/AdvancedModelBox;doRender(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"))
    private void rimtownqol$onCard(AdvancedModelBox self, PoseStack.Pose pose, VertexConsumer out, int light, int overlay, int color, Operation<Void> original) {
        if (cubeList.isEmpty()) return;
        if (CoreFeature.isLoaded() && AcceleratedEntityRenderingFeature.isEnabled() && AcceleratedEntityRenderingFeature.shouldUseAcceleratedPipeline() && ModsFeature.isEnabled()
            && (CoreFeature.isRenderingLevel() || CoreFeature.isRenderingGui() && AcceleratedEntityRenderingFeature.shouldAccelerateInGui())) {
            var fast = VertexConsumerExtension.getAccelerated(out);
            if (fast.isAccelerated()) { fast.doRender(this, null, pose.pose(), pose.normal(), light, overlay, color); return; }
        }
        original.call(self, pose, out, light, overlay, color);
    }

    @Override public void render(VertexConsumer out, Void context, Matrix4f transform, Matrix3f normal, int light, int overlay, int color) {
        var fast = VertexConsumerExtension.getAccelerated(out);
        IMesh mesh = rimtownqol$meshes.get(fast);
        fast.beginTransform(transform, normal);
        if (mesh == null) {
            var collector = CoreFeature.createMeshCollector(fast);
            var corners = fast.decorate(collector);
            for (var box : cubeList) for (var quad : box.quads) for (var v : quad.vertexPositions)
                corners.addVertex(v.position().x() / 16F, v.position().y() / 16F, v.position().z() / 16F, -1, v.textureU(), v.textureV(), overlay, 0, quad.normal.x(), quad.normal.y(), quad.normal.z());
            collector.flush();
            var data = collector.getData();
            mesh = rimtownqol$same.get(data);
            if (mesh == null) mesh = AcceleratedEntityRenderingFeature.getMeshType().getBuilder().build(collector);
            else { collector.getBuffer().discard(); collector.getBuffer().close(); }
            rimtownqol$meshes.put(fast, mesh);
            rimtownqol$same.put(data, mesh);
        }
        mesh.write(fast, color, light, overlay);
        fast.endTransform();
    }
}
