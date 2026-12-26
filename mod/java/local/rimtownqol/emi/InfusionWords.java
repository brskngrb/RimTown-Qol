package local.rimtownqol.emi;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The "'" part of a search: "'ordo14 per10" or "'boots of the traveller". It runs until "|", "&" or a word with a sign of its own. */
public final class InfusionWords {
    /** Stands for a space inside the phrase, so that EMI takes it as one word. */
    static final char SPACE = '\u0001';
    private static final String MARKS = "'\u2018\u2019\uFF07", SIGNS = "@#$,\uFF0C\"/-";
    private static final Pattern PAIR = Pattern.compile("([^\\d\\s]+?)\\s*[x*:\u00D7\uFF1A]?\\s*(\\d{1,4})(?!\\d)[\\s,\uFF0C\u3001+]*");

    public record Pair(String name, int amount) {}

    public static boolean is(String word) {
        return !word.isEmpty() && MARKS.indexOf(word.charAt(0)) >= 0;
    }

    /** The search with every such phrase made one word. */
    public static String join(String search) {
        StringBuilder out = new StringBuilder(search);
        boolean inside = false, start = true;
        for (int i = 0; i < out.length(); i++) {
            char c = out.charAt(i);
            if (c == '|' || c == '&') { inside = false; start = true; continue; }
            if (Character.isWhitespace(c)) {
                char next = i + 1 < out.length() ? out.charAt(i + 1) : ' ';
                if (inside && (next == '|' || next == '&' || SIGNS.indexOf(next) >= 0 || is(String.valueOf(next)))) inside = false;
                if (inside) out.setCharAt(i, SPACE); else start = true;
                continue;
            }
            if (start && !inside && (is(String.valueOf(c)) || c == '-' && i + 1 < out.length() && is(String.valueOf(out.charAt(i + 1))))) inside = true;
            start = false;
        }
        return out.toString();
    }

    /** The phrase as typed, without its mark. */
    static String phrase(String word) {
        return word.substring(1).replace(SPACE, ' ').replace("\"", "").strip();
    }

    /** "ordo14 per10" taken apart; empty when it is anything else. */
    public static List<Pair> pairs(String phrase) {
        List<Pair> pairs = new ArrayList<>();
        Matcher m = PAIR.matcher(phrase);
        int at = 0;
        while (at < phrase.length()) {
            if (!m.find(at) || m.start() != at) return List.of();
            int amount = Integer.parseInt(m.group(2));
            if (amount > 0) pairs.add(new Pair(m.group(1), amount));
            at = m.end();
        }
        return pairs;
    }

    /** No match at all. */
    public static final int NONE = Integer.MAX_VALUE;

    /**
     * How far a name is from what was typed, 0 being the same: then a name starting with it, holding it, holding its words
     * in any order, holding its letters in order close together, and last one or two typing errors.
     */
    public static int distance(String typed, String name) {
        String want = plain(typed), has = plain(name);
        if (want.isEmpty() || has.isEmpty()) return NONE;
        int longer = Math.min(999, Math.abs(has.length() - want.length()));
        if (has.equals(want)) return 0;
        if (has.startsWith(want)) return 1000 + longer;
        if (has.contains(want)) return 2000 + longer;
        String[] words = typed.strip().split("\\s+");
        int wrong = 0;
        for (String word : words) {
            String w = plain(word);
            if (w.isEmpty() || has.contains(w)) continue;
            int errors = errors(w, has), allowed = allowed(w);
            if (errors > allowed) { wrong = -1; break; }
            wrong += errors;
        }
        if (words.length > 1 && wrong >= 0) return 3000 + 1000 * Math.min(1, wrong) + longer;
        int span = span(want, has);
        if (span <= (wide(want) ? want.length() * 3 : want.length() * 3 / 2)) return 5000 + 10 * (span - want.length()) + Math.min(9, longer);
        int errors = errors(want, has);
        return errors <= allowed(want) ? 6000 + 1000 * errors + longer : NONE;
    }

    /** Letters and digits only. */
    private static String plain(String s) {
        StringBuilder out = new StringBuilder();
        s = s.replaceAll("\u00A7.", "").toLowerCase(java.util.Locale.ROOT);
        for (int i = 0; i < s.length(); i++) if (Character.isLetterOrDigit(s.charAt(i))) out.append(s.charAt(i));
        return out.toString();
    }

    private static boolean wide(String s) {
        return s.charAt(0) >= 0x2E80;
    }

    private static int allowed(String word) {
        return wide(word) ? word.length() >= 3 ? 1 : 0 : word.length() >= 8 ? 2 : word.length() >= 4 ? 1 : 0;
    }

    /** The shortest stretch of the name that holds all letters in order. */
    private static int span(String want, String has) {
        int best = NONE;
        if (want.length() < 2) return best;
        for (int from = has.indexOf(want.charAt(0)); from >= 0; from = has.indexOf(want.charAt(0), from + 1)) {
            int at = from;
            for (int i = 1; i < want.length() && at >= 0; i++) at = has.indexOf(want.charAt(i), at + 1);
            if (at < 0) break;
            best = Math.min(best, at - from + 1);
        }
        return best;
    }

    /** Fewest wrong, missing or extra letters against any stretch of the name. */
    private static int errors(String want, String has) {
        int[] last = new int[has.length() + 1];
        for (int i = 1; i <= want.length(); i++) {
            int[] row = new int[last.length];
            row[0] = i;
            for (int j = 1; j < row.length; j++)
                row[j] = Math.min(Math.min(row[j - 1], last[j]) + 1, last[j - 1] + (want.charAt(i - 1) == has.charAt(j - 1) ? 0 : 1));
            last = row;
        }
        int best = NONE;
        for (int e : last) best = Math.min(best, e);
        return best;
    }

    private InfusionWords() {}
}
