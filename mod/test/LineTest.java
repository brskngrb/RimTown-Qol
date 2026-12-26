import java.util.stream.Collectors;
import local.rimtownqol.LineBreaks;

public class LineTest {
    static int n;
    static void same(Object got, Object want) { n++; if (!got.equals(want)) throw new AssertionError(got + " is not " + want); }
    static void pieces(String in, String want) { same(String.join("|", LineBreaks.pieces(in)), want); same(String.join("", LineBreaks.pieces(in)), in); }
    /** Chinese is two wide, the rest one. */
    static void lines(String in, int width, String want) {
        same(LineBreaks.lines(in, width, (a, b) -> in.substring(a, b).chars().map(c -> c > 0x2E7F ? 2 : 1).sum())
                .stream().map(l -> in.substring(l[0], l[1])).collect(Collectors.joining("|")), want);
    }
    public static void main(String[] a) {
        pieces("", "");
        pieces("absorbing leaves, 1 block", "absorbing leaves, 1 block");
        pieces("格內的樹葉。吸收", "格|內|的|樹|葉。|吸|收");
        pieces("傷害，1 格「樹葉」", "傷|害，|1 格|「樹|葉」");
        pieces("恢復10%魔力", "恢|復|10%|魔|力");
        lines("one two three", 7, "one two|three");
        lines("one  two", 4, "one|two");
        lines("abcdefgh", 3, "abc|def|gh");
        lines("樹葉吸收。傷害", 8, "樹葉吸|收。傷害");
        lines("半徑 8 格內的樹葉", 8, "半徑 8|格內的樹|葉");
        lines("半徑\n格內", 20, "半徑|格內");
        lines("共 12345 格", 4, "共|1234|5 格");
        lines("", 10, "");
        for (int w = 1; w < 40; w++) { // nothing gets lost
            String s = "當受到致命傷害時，遺物佩戴者（wearer）透過吸收半徑 8 格內的樹葉來避免死亡。";
            same(LineBreaks.lines(s, w, (x, y) -> y - x).stream().map(l -> s.substring(l[0], l[1])).collect(Collectors.joining()).replace(" ", ""), s.replace(" ", ""));
        }
        System.out.println("lines: " + n + " OK");
    }
}
