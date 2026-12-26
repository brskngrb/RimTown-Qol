package local.rimtownqol.mixin;

import local.rimtownqol.Tweaks;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A reeled-in monowire is three centimetres long, yet gets the full rope simulation. Once at rest, just carry it along. */
@Pseudo
@Mixin(targets = "com.chromeware.monowire.MonowirePhysics", remap = false)
abstract class IdleWireMixin {
    @Shadow @Final private Vec3[] points;
    @Shadow @Final private Vec3[] previous;
    @Shadow @Final private Vec3[] renderedPrevious;
    @Shadow private boolean initialized;
    @Shadow private boolean launchPending;
    @Shadow private double length;
    @Shadow private double lastLength;
    @Unique private int rimtownqol$idle;

    @Shadow public abstract boolean slashing();
    @Shadow public abstract boolean standby();

    @Inject(method = "tick(Lnet/minecraft/world/phys/Vec3;DLnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/level/Level;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void rimtownqol$carry(Vec3 root, double feed, Vec3 grip, Level level, CallbackInfo info) {
        if (!Tweaks.ON || !initialized || level == null || !level.isClientSide || grip != null || launchPending || slashing() || !standby() || length != lastLength || points[0].distanceToSqr(root) > 16) { rimtownqol$idle = 0; return; }
        if (rimtownqol$idle < 20) { rimtownqol$idle++; return; }
        Vec3 way = root.subtract(points[0]);
        System.arraycopy(points, 0, renderedPrevious, 0, points.length);
        for (int i = 0; i < points.length; i++) previous[i] = points[i] = points[i].add(way);
        info.cancel();
    }
}
