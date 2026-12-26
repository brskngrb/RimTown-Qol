package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.hurts.sskirillss.relics.client.screen.description.misc.TextJustificator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import local.rimtownqol.LineBreaks;
import local.rimtownqol.RelicText;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Hands Relics its Chinese text in pieces, so that it can end a line after any of them. */
@Pseudo
@Mixin(targets = "it.hurts.sskirillss.relics.client.screen.description.misc.TextJustificator", remap = false)
abstract class JustifiedTextMixin {
    @WrapMethod(method = "tokenizeLiteral", remap = false)
    private static void rimtownqol$words(String text, Style style, List<TextJustificator.Word> words, Operation<Void> original) {
        for (String piece : LineBreaks.pieces(text)) original.call(piece, style, words);
    }

    @WrapMethod(method = "lambda$justifyStyledText$0", remap = false)
    private static Optional<?> rimtownqol$tokens(ArrayList<?> tokens, Style style, String text, Operation<Optional<?>> original) {
        for (String piece : LineBreaks.pieces(text)) original.call(tokens, style, piece);
        return Optional.empty();
    }

    @WrapMethod(method = "layoutJustifiedLines", remap = false)
    private static List<TextJustificator.LayoutLine> rimtownqol$lines(Font font, List<TextJustificator.LineEntry> entries, List<MutableComponent> values, int width, Operation<List<TextJustificator.LayoutLine>> original) {
        List<TextJustificator.LayoutLine> lines = original.call(font, entries, values, width);
        RelicText.join(lines);
        return lines;
    }
}
