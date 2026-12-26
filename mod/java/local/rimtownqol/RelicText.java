package local.rimtownqol;

import it.hurts.sskirillss.relics.client.screen.description.misc.TextJustificator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

/** Relics ends lines at spaces only, so that whole Chinese sentences move to the next line. */
public final class RelicText {
    /** Lines of a text with Chinese in it, or null to leave it to the game. */
    public static List<FormattedCharSequence> split(Font font, FormattedText text, int width) {
        String s = text.getString();
        if (!LineBreaks.needed(s) || s.indexOf('\u00a7') >= 0) return null;
        List<Style> styles = new ArrayList<>(s.length());
        text.visit((style, part) -> {
            for (int i = 0; i < part.length(); i++) styles.add(style);
            return Optional.empty();
        }, Style.EMPTY);
        if (styles.size() != s.length()) return null;
        List<FormattedCharSequence> lines = new ArrayList<>();
        for (int[] line : LineBreaks.lines(s, width, (from, to) -> font.getSplitter().stringWidth(part(s, styles, from, to))))
            lines.add(Language.getInstance().getVisualOrder(part(s, styles, line[0], line[1])));
        return lines;
    }

    private static FormattedText part(String s, List<Style> styles, int from, int to) {
        List<FormattedText> parts = new ArrayList<>();
        for (int i = from, start = from; i < to; i++)
            if (i + 1 == to || !styles.get(i + 1).equals(styles.get(start))) {
                parts.add(FormattedText.of(s.substring(start, i + 1), styles.get(start)));
                start = i + 1;
            }
        return FormattedText.composite(parts);
    }

    /** Puts the pieces of each line back together: every word is drawn at a whole pixel, which would space them out. */
    public static void join(List<TextJustificator.LayoutLine> lines) {
        for (TextJustificator.LayoutLine line : lines) {
            List<TextJustificator.Word> words = line.words();
            for (int i = words.size() - 1; i > 0; i--) {
                TextJustificator.Word a = words.get(i - 1), b = words.get(i);
                if (a.isDynamic || b.isDynamic || a.isSpace() || b.isSpace() || !a.component.getStyle().equals(b.component.getStyle())) continue;
                words.set(i - 1, new TextJustificator.Word(Component.literal(a.component.getString() + b.component.getString()).withStyle(a.component.getStyle()), false));
                words.remove(i);
            }
        }
    }

    private RelicText() {}
}
