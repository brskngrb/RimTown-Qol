package local.rimtownqol.mixin;

import local.rimtownqol.KuvaGrip;
import local.rimtownqol.PlusConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** In first person Kuva Lich takes its two-handed weapons in both hands only to strike; this keeps the free hand on them, as it does itself for the Caustacyst. */
@Pseudo
@Mixin(targets = "pers.roinflam.kuvalich.client.motion.MeleeTrack", remap = false)
abstract class BothHandsMixin {
    @Shadow private double last;
    @Shadow private double start;
    @Shadow private float duration;

    @Unique private float rimtownqol$raised;
    @Unique private double rimtownqol$raisedAt;

    /** Two-handed swords keep the second hand below the first, out of sight, so between strikes they are held a little higher. */
    @Inject(method = "advance", at = @At("RETURN"), cancellable = true, remap = false)
    private void rimtownqol$raise(CallbackInfoReturnable<Object> info) {
        var player = Minecraft.getInstance().player;
        boolean rest = PlusConfig.heldPoses() && player != null && player.getOffhandItem().isEmpty() && KuvaGrip.restingSword(this);
        float passed = (float) Math.clamp(last - rimtownqol$raisedAt, 0, 2);
        rimtownqol$raisedAt = last;
        rimtownqol$raised = Mth.clamp(rimtownqol$raised + (rest ? passed : -passed) / 4, 0, 1);
        if (rimtownqol$raised > 0) info.setReturnValue(KuvaGrip.raise(info.getReturnValue(), rimtownqol$raised * rimtownqol$raised * (3 - 2 * rimtownqol$raised)));
    }

    @Inject(method = "offGrip(Z)F", at = @At("RETURN"), cancellable = true, remap = false)
    private void rimtownqol$keepHolding(boolean free, CallbackInfoReturnable<Float> info) {
        if (!free || !PlusConfig.heldPoses() || info.getReturnValueF() >= 1) return;
        float hold = KuvaGrip.of(this, (float) (last - start), duration);
        if (hold > info.getReturnValueF()) info.setReturnValue(hold);
    }
}
