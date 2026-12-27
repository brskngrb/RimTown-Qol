package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.emi.emi.jemi.impl.extras.JemiTextWidget;
import dev.emi.emi.jemi.impl.extras.JemiWidgetBuilder;
import java.util.List;
import local.rimtownqol.emi.PageText;
import mezz.jei.api.gui.widgets.ITextWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** EMI's bridge hands out a text for the page to fill in, and then forgets about it. */
@Pseudo
@Mixin(targets = "dev.emi.emi.jemi.impl.extras.JemiRecipeExtrasBuilder", remap = false)
abstract class JemiExtrasMixin {
    @Shadow(remap = false) public List<JemiWidgetBuilder> widgets;

    @ModifyReturnValue(method = "addText(Ljava/util/List;II)Lmezz/jei/api/gui/widgets/ITextWidget;", at = @At("RETURN"), remap = false)
    private ITextWidget rimtownqol$keepText(ITextWidget made) {
        if (made instanceof JemiTextWidget text) {
            PageText.defaults(text);
            // The page still moves and colors the text after this; it is laid out once the page is done.
            widgets.add(new JemiWidgetBuilder(text.getWidth(), text.getHeight(), (self, holder) -> holder.add(new PageText(text))));
        }
        return made;
    }
}
