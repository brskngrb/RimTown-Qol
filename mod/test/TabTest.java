import java.util.*;
import local.rimtownqol.TabOrder;
public class TabTest {
    static int n;
    static void eq(Object got, String want) { n++; if (!String.join("", (List<String>) got).equals(want)) throw new AssertionError(got + " expected " + want); }
    static List<String> l(String s) { return s.isEmpty() ? List.of() : List.of(s.split("")); }
    public static void main(String[] a) {
        eq(TabOrder.merge(l(""), l("abcd")), "abcd"); eq(TabOrder.merge(l("dcba"), l("abcd")), "dcba");
        eq(TabOrder.merge(l("ca"), l("abcd")), "cdab"); eq(TabOrder.merge(l("bxc"), l("abc")), "abc"); eq(TabOrder.merge(l("bb"), l("ab")), "ab");
        eq(TabOrder.before(l("abcd"), "a", null), "bcda"); eq(TabOrder.before(l("abcd"), "d", "b"), "adbc"); eq(TabOrder.before(l("abcd"), "a", "a"), "abcd"); eq(TabOrder.before(l("abcd"), "x", "b"), "abcd");
        eq(TabOrder.after(l("abcd"), "a", "d"), "bcda"); eq(TabOrder.after(l("abcd"), "d", "a"), "adbc"); eq(TabOrder.after(l("abcd"), "b", "b"), "abcd");
        Random r = new Random(1);
        for (int i = 0; i < 3000; i++) { List<String> std = new ArrayList<>(l("abcdefghij")), sv = new ArrayList<>(std); Collections.shuffle(sv, r); sv = sv.subList(0, r.nextInt(11)); var m = TabOrder.merge(sv, std);
            n++; if (m.size() != 10 || !new HashSet<>(m).equals(new HashSet<>(std))) throw new AssertionError(sv + " " + m); var k = new ArrayList<>(m); k.retainAll(sv); if (!k.equals(sv)) throw new AssertionError(sv + " " + m); if (!TabOrder.merge(m, std).equals(m)) throw new AssertionError("again"); }
        System.out.println(n + " tab checks OK");
    }
}
