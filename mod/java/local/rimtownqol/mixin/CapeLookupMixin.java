package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Spliterator;
import java.util.stream.Stream;
import local.rimtownqol.Tweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The Aether starts worker threads to read the first of one or two cape slots, several times per player and frame. */
@Pseudo
@Mixin(targets = "com.aetherteam.aether.mixin.AetherMixinHooks", remap = false)
abstract class CapeLookupMixin {
    @WrapOperation(method = "isCapeVisible", at = @At(value = "INVOKE", target = "Ljava/util/stream/StreamSupport;stream(Ljava/util/Spliterator;Z)Ljava/util/stream/Stream;"), remap = false)
    private static Stream<?> rimtownqol$here(Spliterator<?> slots, boolean parallel, Operation<Stream<?>> original) {
        return original.call(slots, parallel && !Tweaks.ON);
    }
}
