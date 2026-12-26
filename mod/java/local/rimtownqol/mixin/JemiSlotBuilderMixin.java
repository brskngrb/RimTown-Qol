package local.rimtownqol.mixin;

import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Newer JEI has this method, EMI's bridge does not: all of Chipped's workbench pages failed to load because of it. */
@Pseudo
@Mixin(targets = "dev.emi.emi.jemi.impl.JemiRecipeSlotBuilder", remap = false)
abstract class JemiSlotBuilderMixin {
    @Shadow(remap = false) public abstract IRecipeSlotBuilder setPosition(int x, int y);
    @Shadow(remap = false) public abstract int getWidth();
    @Shadow(remap = false) public abstract int getHeight();

    public IRecipeSlotBuilder setPosition(int x, int y, int width, int height, HorizontalAlignment horizontal, VerticalAlignment vertical) {
        return setPosition(x + horizontal.getXPos(width, getWidth()), y + vertical.getYPos(height, getHeight()));
    }
}
