package local.rimtownqol;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * GT New Horizons' split: aspects leaning to order on the left, to entropy on the right, products always below their
 * components. Ported from AspectTree in thaumcraft-research-tweaks (MIT).
 */
public final class AspectSides {
    /** Thaumcraft 4's own aspect order, which decides where evenly balanced aspects go. */
    private static final List<String> ORIGINAL = List.of(("aer terra ignis aqua ordo perditio vacuos lux tempestas motus gelum vitreus victus venenum "
            + "potentia permutatio metallum mortuus volatus tenebrae spiritus sano iter alienis praecantatio auram vitium limus herba arbor bestia "
            + "corpus exanimis cognitio sensus humanus messis perfodio instrumentum meto telum tutamen fames lucrum fabrico pannus machina vinculum").split(" "));
    private static final Map<String, Integer> PRIMAL_RANK = Map.of("ordo", 10, "terra", 12, "aqua", 14, "perditio", 11, "ignis", 13, "aer", 15);
    private static final Set<String> ORDERLY = Set.of("ordo", "terra", "aqua");
    private static final Set<String> CHAOTIC = Set.of("perditio", "ignis", "aer");

    public final List<String> left, right;

    /** components: full id to its two components, or an empty list for primals. */
    public AspectSides(Map<String, List<String>> components) {
        List<String> all = new ArrayList<>(components.keySet());
        all.sort(Comparator.comparingInt(AspectSides::original).thenComparing(Comparator.naturalOrder()));
        Map<String, Set<String>> products = new LinkedHashMap<>();
        Map<String, Integer> rank = new LinkedHashMap<>();
        Map<String, Double> order = new LinkedHashMap<>();
        for (String id : all) {
            for (String part : components.get(id)) products.computeIfAbsent(part, k -> new LinkedHashSet<>()).add(id);
        }
        Set<String> open = new LinkedHashSet<>();
        for (String id : all) {
            if (!components.get(id).isEmpty()) continue;
            String name = name(id);
            rank.put(id, PRIMAL_RANK.getOrDefault(name, 16));
            order.put(id, ORDERLY.contains(name) ? 1.0 : CHAOTIC.contains(name) ? 0.0 : 0.5);
            open.addAll(products.getOrDefault(id, Set.of()));
        }
        while (!open.isEmpty()) {
            List<String> ready = open.stream().filter(id -> rank.keySet().containsAll(components.get(id))).toList();
            if (ready.isEmpty()) break;
            for (String id : ready) {
                String a = components.get(id).getFirst(), b = components.get(id).getLast();
                rank.put(id, rank.get(a) + rank.get(b));
                order.put(id, (order.get(a) + order.get(b)) / 2);
            }
            Set<String> next = new LinkedHashSet<>(open);
            ready.forEach(next::remove);
            for (String id : ready) {
                for (String product : products.getOrDefault(id, Set.of())) if (!rank.containsKey(product)) next.add(product);
            }
            open = next;
        }
        // An add-on aspect made from something unknown still has to be shown.
        for (String id : all) {
            if (rank.putIfAbsent(id, Integer.MAX_VALUE) == null) order.put(id, 0.5);
        }

        left = new ArrayList<>();
        right = new ArrayList<>();
        List<String> even = new ArrayList<>();
        order.forEach((id, value) -> (value > 0.5 ? left : value < 0.5 ? right : even).add(id));
        List<String> shorter = left.size() < right.size() ? left : right;
        int gap = Math.min(even.size(), Math.abs(left.size() - right.size()));
        shorter.addAll(even.subList(0, gap));
        List<String> rest = even.subList(gap, even.size());
        left.addAll(rest.subList(0, rest.size() / 2));
        right.addAll(rest.subList(rest.size() / 2, rest.size()));
        left.sort(Comparator.comparing(rank::get));
        right.sort(Comparator.comparing(rank::get));
    }

    private static int original(String id) {
        int index = ORIGINAL.indexOf(name(id));
        return index < 0 ? ORIGINAL.size() : index;
    }

    private static String name(String id) {
        return id.substring(id.indexOf(':') + 1);
    }
}
