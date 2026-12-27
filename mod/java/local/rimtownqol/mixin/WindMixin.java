package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import local.rimtownqol.Lingering;
import local.rimtownqol.Tweaks;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Particle Rain keeps a list of particles for its wind, and asks for each of them whether there is a thunderstorm. A particle that another mod
 * kept from the game never ages, so it stays in that list for five minutes.
 */
@Pseudo
@Mixin(targets = "pigcart.particlerain.WindManager", remap = false)
abstract class WindMixin {
    @Unique private static final int rimtownqol$CHECK_TICKS = 40;
    @Shadow(remap = false) @Final private static List<?> TRACKED;
    @Unique private static ClientLevel rimtownqol$asked;
    @Unique private static boolean rimtownqol$thunder;
    @Unique private static int rimtownqol$ticks;

    @Inject(method = "tick", at = @At("HEAD"), remap = false)
    private static void rimtownqol$newTick(ClientLevel level, CallbackInfo info) {
        rimtownqol$asked = null;
        if (!Tweaks.ON || ++rimtownqol$ticks < rimtownqol$CHECK_TICKS) return;
        rimtownqol$ticks = 0;
        TRACKED.removeIf(tracked -> tracked instanceof Lingering l && l.rimtownqol$unchanged());
    }

    @WrapOperation(method = "windMultiplier", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;isThundering()Z"), remap = false)
    private static boolean rimtownqol$askOnce(ClientLevel level, Operation<Boolean> original) {
        if (!Tweaks.ON) return original.call(level);
        if (rimtownqol$asked != level) {
            rimtownqol$thunder = original.call(level);
            rimtownqol$asked = level;
        }
        return rimtownqol$thunder;
    }
}
