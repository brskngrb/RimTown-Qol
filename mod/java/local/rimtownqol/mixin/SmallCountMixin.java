package local.rimtownqol.mixin;

import local.rimtownqol.SmallCounts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The numbers on barrels and slots are written anew for every frame. */
@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedcore.util.CountAbbreviator", remap = false)
abstract class SmallCountMixin {
    @Inject(method = "abbreviate(II)Ljava/lang/String;", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void rimtownqol$plain(int count, int maxCharacters, CallbackInfoReturnable<String> info) {
        String text = SmallCounts.text(count, maxCharacters);
        if (text != null) info.setReturnValue(text);
    }
}
