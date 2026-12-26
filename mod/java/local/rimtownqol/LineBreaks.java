package local.rimtownqol;

import java.util.ArrayList;
import java.util.List;

/** Where a line may end in Chinese and Japanese text, which has no spaces between its words. */
public final class LineBreaks {
    private static final String NOT_FIRST = "，。、；：！？）」』】》〉〕］｝”’…—～·・％℃ー々ぁぃぅぇぉっゃゅょゎァィゥェォッャュョヮ,.;:!?)]}%";
    private static final String NOT_LAST = "（「『【《〈〔［｛“‘([{";

    /** Characters that stand for themselves rather than being part of a longer word. */
    private static boolean alone(int c) {
        return c >= 0x2E80 && c <= 0x312F || c >= 0x31A0 && c <= 0x9FFF || c >= 0xF900 && c <= 0xFAFF
                || c >= 0xFF00 && c <= 0xFF9F || c >= 0x20000 && c <= 0x3FFFF;
    }

    public static boolean needed(String s) { return s.codePoints().anyMatch(LineBreaks::alone); }

    /** Whether a line may end before this character; spaces are left to the caller. */
    static boolean between(int before, int after) {
        return !Character.isWhitespace(before) && !Character.isWhitespace(after) && (alone(before) || alone(after))
                && NOT_FIRST.indexOf(after) < 0 && NOT_LAST.indexOf(before) < 0;
    }

    /** The text in the pieces that have to stay together. Put back together, they are the text. */
    public static List<String> pieces(String s) {
        List<String> pieces = new ArrayList<>();
        int start = 0;
        for (int i = 0, before = -1, c; i < s.length(); i += Character.charCount(c), before = c) {
            c = s.codePointAt(i);
            if (before < 0 || !between(before, c)) continue;
            pieces.add(s.substring(start, i));
            start = i;
        }
        if (start < s.length()) pieces.add(s.substring(start));
        return pieces;
    }

    public interface Width { float of(int from, int to); }

    /** Fits text into lines, given as from and to. Lines end at spaces, which are left out, or between pieces. */
    public static List<int[]> lines(String s, float width, Width measure) {
        List<int[]> lines = new ArrayList<>();
        int from = 0, fits = -1, next = -1, before = -1;
        for (int i = 0; i < s.length(); ) {
            int c = s.codePointAt(i), after = i + Character.charCount(c);
            if (c == '\n') {
                lines.add(new int[] {from, i});
                from = i = after;
                fits = before = -1;
                continue;
            }
            if (c == ' ') {
                if (before != ' ') fits = i;
                next = after;
            } else {
                if (before >= 0 && between(before, c)) fits = next = i;
                if (i > from && measure.of(from, after) > width) {
                    if (fits <= from) fits = next = i; // one piece wider than the line
                    lines.add(new int[] {from, fits});
                    from = i = next;
                    fits = before = -1;
                    continue;
                }
            }
            before = c;
            i = after;
        }
        lines.add(new int[] {from, s.length()});
        return lines;
    }

    private LineBreaks() {}
}
