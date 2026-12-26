import java.util.*;
import local.rimtownqol.InfusionStock;

public class StockTest {
    static int n;
    static void same(Object got, Object want) { n++; if (!got.toString().equals(want.toString())) throw new AssertionError(got + " is not " + want); }
    public static void main(String[] a) {
        Map<String, Integer> need = new LinkedHashMap<>(), have = new LinkedHashMap<>();
        need.put("iter", 25); need.put("volatus", 30); need.put("ordo", 5); need.put("paid", 0);
        have.put("iter", 24); have.put("volatus", 64); have.put("ordo", 5); have.put("ignis", 7); have.put("aqua", 9); have.put("paid", 3); have.put("gone", 0);
        var rows = InfusionStock.rows(need, have);
        same(rows.stream().map(r -> r.aspect() + r.missing()).toList(), "[iter1, volatus0, ordo0]");
        same(InfusionStock.missing(rows), 1);
        same(InfusionStock.total(have), 112);
        same(InfusionStock.others(need, have), "{aqua=9, ignis=7, paid=3}");
        same(InfusionStock.missing(InfusionStock.rows(need, Map.of())), 60);
        same(InfusionStock.rows(Map.of(), have), "[]");
        System.out.println(n + " stock checks OK");
    }
}
