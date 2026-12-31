import java.util.Locale;
import local.rimtownqol.SmallCounts;

public class CountTest {
    static void same(Object got, Object want) { if (!java.util.Objects.equals(got, want)) throw new AssertionError(got + " is not " + want); }
    public static void main(String[] a) {
        for (int n = 0; n < 10_000; n++) same(SmallCounts.text(n, 4), String.format(Locale.ROOT, "%,d", n));
        same(SmallCounts.text(10_000, 4), null);
        same(SmallCounts.text(-1, 4), null);
        same(SmallCounts.text(1234, 3), null);
        System.out.println("10000 count checks OK");
    }
}
