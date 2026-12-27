package local.rimtownqol.armixin;

import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.IAcceleratedBufferSource;
import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.IAccelerationHolder;
import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.builders.AcceleratedBufferBuilder;
import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.builders.VertexConsumerExtension;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Supplier;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Accelerated Rendering takes whatever a buffer source hands out for one of the buffers it knows, and crashes the game when another mod
 * has put something around it, as Hemodynamics does to draw blood on a body in the inventory. Those are now left as they are.
 */
@Mixin(value = VertexConsumerExtension.class, remap = false)
abstract class HolderMixin {
    @Inject(method = "getHolder", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rimtownqol$unknown(VertexConsumer in, CallbackInfoReturnable<IAccelerationHolder> info) {
        if (!(in instanceof IAccelerationHolder)) info.setReturnValue(new IAccelerationHolder() {
            @Override public VertexConsumer initAcceleration(RenderType type, Supplier<IAcceleratedBufferSource> source) { return in; }
            @Override public AcceleratedBufferBuilder getAccelerated() { return null; }
        });
    }
}
