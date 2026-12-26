package local.rimtownqol;

import java.util.*;

/** The order of recipe tabs: the player's own, with tabs the player never saw put where they belong by default. */
public final class TabOrder {
    /** Every id of standard once, in the saved order; an unsaved one follows the id it follows by default. */
    public static List<String> merge(List<String> saved, List<String> standard) {
        Set<String> known = new HashSet<>(standard);
        List<String> result = new ArrayList<>(new LinkedHashSet<>(saved));
        result.removeIf(id -> !known.contains(id));
        Set<String> have = new HashSet<>(result);
        String before = null;
        for (String id : standard) {
            if (have.add(id)) result.add(before == null ? 0 : result.indexOf(before) + 1, id);
            before = id;
        }
        return result;
    }

    /** Moves one id in front of another; without the other, behind everything. */
    public static List<String> before(List<String> order, String id, String next) {
        List<String> result = new ArrayList<>(order);
        if (id.equals(next) || !result.remove(id)) return result;
        int at = next == null ? -1 : result.indexOf(next);
        result.add(at < 0 ? result.size() : at, id);
        return result;
    }

    /** Moves one id right behind another. */
    public static List<String> after(List<String> order, String id, String previous) {
        List<String> result = new ArrayList<>(order);
        if (id.equals(previous) || !result.remove(id)) return result;
        result.add(result.indexOf(previous) + 1, id);
        return result;
    }

    private TabOrder() {}
}
