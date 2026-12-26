package local.rimtownqol.mixin;

import com.mojang.logging.LogUtils;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.emi.emi.jemi.JemiRecipe;
import local.rimtownqol.emi.ScrollGridPage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "dev.emi.emi.jemi.JemiRecipe", remap = false)
abstract class JemiRecipeMixin {
    @Inject(method = "addWidgets", at = @At("HEAD"), cancellable = true, remap = false)
    private void rimtownqol$scrollGrids(WidgetHolder widgets, CallbackInfo info) {
        JemiRecipe<?> self = (JemiRecipe<?>) (Object) this;
        try {
            if (ScrollGridPage.add(self, widgets)) info.cancel();
        } catch (LinkageError | RuntimeException e) {
            LogUtils.getLogger().error("Scroll grid page left to EMI", e);
        }
    }
}
