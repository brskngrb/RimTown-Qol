package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import local.rimtownqol.JoinLoad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Sodium builds and uploads only as much terrain in a frame as leaves it smooth. While nobody sees the frames it may take much more. */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager", remap = false)
abstract class JoinBudgetMixin {
    @ModifyArg(method = "updateChunks", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/executor/ChunkBuilder;getTotalRemainingDuration(J)J"), remap = false)
    private long rimtownqol$build(long frame) { return JoinLoad.active() ? Math.max(frame, 200_000_000L) : frame; }

    @ModifyExpressionValue(method = "updateChunks", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(JJ)J"), remap = false)
    private long rimtownqol$upload(long time) { return JoinLoad.active() ? Math.max(time, 40_000_000L) : time; }
}
