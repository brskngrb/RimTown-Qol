package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.platform.Window;
import local.rimtownqol.RelicsScale;
import org.spongepowered.asm.mixin.Mixin;

/** Relics cancels these three methods at their head, so they are wrapped as a whole. */
@Mixin(Window.class)
abstract class WindowScaleMixin {
    @WrapMethod(method = "getGuiScale")
    private double rimtownqol$scale(Operation<Double> original) {
        double chosen = RelicsScale.chosen((Window) (Object) this);
        return chosen > 0 ? chosen : original.call();
    }

    @WrapMethod(method = "getGuiScaledWidth")
    private int rimtownqol$width(Operation<Integer> original) {
        double chosen = RelicsScale.chosen((Window) (Object) this);
        return chosen > 0 ? (int) Math.ceil(((Window) (Object) this).getWidth() / chosen) : original.call();
    }

    @WrapMethod(method = "getGuiScaledHeight")
    private int rimtownqol$height(Operation<Integer> original) {
        double chosen = RelicsScale.chosen((Window) (Object) this);
        return chosen > 0 ? (int) Math.ceil(((Window) (Object) this).getHeight() / chosen) : original.call();
    }
}
