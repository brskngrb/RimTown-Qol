package local.rimtownqol;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** What an infusion asks for against what is there. */
public final class InfusionStock {
    public record Row<A>(A aspect, int have, int need) {
        public int missing() { return Math.max(0, need - have); }
    }

    /** One line per aspect needed: those falling short first, then the larger amounts. */
    public static <A> List<Row<A>> rows(Map<A, Integer> need, Map<A, Integer> have) {
        List<Row<A>> rows = new ArrayList<>();
        need.forEach((aspect, amount) -> { if (amount > 0) rows.add(new Row<>(aspect, have.getOrDefault(aspect, 0), amount)); });
        rows.sort(Comparator.<Row<A>>comparingInt(r -> r.missing() > 0 ? 0 : 1).thenComparing(Comparator.<Row<A>>comparingInt(Row::need).reversed()));
        return rows;
    }

    public static <A> int missing(List<Row<A>> rows) {
        int sum = 0;
        for (Row<A> row : rows) sum += row.missing();
        return sum;
    }

    public static long total(Map<?, Integer> have) {
        long sum = 0;
        for (int amount : have.values()) sum += amount;
        return sum;
    }

    /** What is there and not asked for, the most first. */
    public static <A> Map<A, Integer> others(Map<A, Integer> need, Map<A, Integer> have) {
        Map<A, Integer> others = new LinkedHashMap<>();
        have.entrySet().stream().filter(e -> e.getValue() > 0 && need.getOrDefault(e.getKey(), 0) <= 0)
            .sorted(Map.Entry.<A, Integer>comparingByValue().reversed()).forEach(e -> others.put(e.getKey(), e.getValue()));
        return others;
    }

    private InfusionStock() {}
}
