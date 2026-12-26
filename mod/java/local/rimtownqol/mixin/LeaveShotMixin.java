package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Seamless Loading Screen only names its screenshot when a world is picked from a menu; without a name, leaving crashes. */
@Pseudo
@Mixin(targets = "com.minenash.seamless_loading_screen.OnLeaveHelper", remap = false)
abstract class LeaveShotMixin {
    @ModifyExpressionValue(method = "takeScreenShot", remap = false, at = @At(value = "INVOKE", target = "Lcom/minenash/seamless_loading_screen/ScreenshotLoader;getFileName()Ljava/lang/String;"))
    private static String rimtownqol$named(String name) {
        return name == null || name.isEmpty() ? "screenshots/worlds/unnamed.png" : name;
    }
}
