package local.rimtownqol.mixin;

import mezz.jei.api.gui.placement.IPlaceable;
import mezz.jei.api.gui.widgets.ITextWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Mods built for newer JEI ask for this with another return type than EMI's bridge has: Time Vortex's machine pages lost their text. */
@Pseudo
@Mixin(targets = "dev.emi.emi.jemi.impl.extras.JemiTextWidget", remap = false)
abstract class JemiTextMixin {
    public ITextWidget setPosition(int x, int y) {
        ((IPlaceable<?>) this).setPosition(x, y);
        return (ITextWidget) this;
    }
}
