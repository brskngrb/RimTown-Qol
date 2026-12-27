package local.townsfolkzhtw;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns the English sentences of Townsfolk into Chinese ones. Knows nothing of the game.
 *
 * A line of the tables is "English => Chinese". {} stands for anything, and is translated in turn; {1} is the first of them.
 * {n} number, {t} clock time, {h} time of day, {i} item or creature, {l} list, {k} counted list, {a} with an article,
 * {c} begins in lower case for no reason, {p} place, {v} one word, {x} whatever is left.
 */
public final class Phrases {
    /** Around the id of an item's name, for each player to read in their own language. */
    public static final char OPEN = '\uE000', SHUT = '\uE001';
    private static final String NUMBER = "[-+]?\\d+(?:[.,]\\d+)*", PLACES = "at the graveyard|at the church|at the town hall|round the bell|in the square|at their home|at the bell";
    private static final Pattern TIGHT = Pattern.compile("(?<=[\\u4e00-\\u9fff])(?=\\d)|(?<=\\d)(?=[\\u4e00-\\u9fff])");
    private static final Pattern SLOT = Pattern.compile("\\{(\\w?)}"), SENTENCE = Pattern.compile("(?<=[.!?]) +(?=\\S)"), COUNTED = Pattern.compile("(\\d+) (.+)"), TIMES = Pattern.compile("(.+) x(\\d+)");

    private record Rule(Pattern english, String part, int weight, String kinds, String chinese) {}

    private final Map<String, String> exact = new HashMap<>(), loose = new HashMap<>();
    private final List<Rule> rules = new ArrayList<>();
    private final Map<String, String> first = new HashMap<>(), last = new HashMap<>(), place = new HashMap<>(), known = new ConcurrentHashMap<>();
    private final Set<String> firsts, lasts;
    private final Function<String, String> item;
    private final Predicate<String> player;

    /** Item gives the id of the name of an item or creature, or null. Player tells names that belong to a real person. */
    public Phrases(Function<String, String> item, Predicate<String> player) {
        this.item = item;
        this.player = player;
        for (String file : new String[]{"dialogue", "village", "people", "screens"}) for (String line : lines(file)) {
            int at = line.indexOf(" => ");
            if (at > 0 && !line.startsWith("#")) add(line.substring(0, at).strip(), line.substring(at + 4));
        }
        rules.sort(Comparator.comparingInt((Rule r) -> -r.weight));
        names();
        firsts = Set.copyOf(first.values());
        lasts = Set.copyOf(last.values());
    }

    private static List<String> lines(String file) {
        try (InputStream in = Phrases.class.getResourceAsStream("/townsfolkzhtw/" + file + ".txt"); BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            return r.lines().toList();
        } catch (Exception e) { throw new IllegalStateException("missing table " + file, e); }
    }

    private static String even(String s) { return s.replaceAll(" +", " "); }

    private void add(String english, String chinese) {
        Matcher m = SLOT.matcher(english);
        StringBuilder regex = new StringBuilder(), kinds = new StringBuilder();
        String part = "";
        int from = 0, weight = 0;
        while (true) {
            boolean more = m.find();
            String text = english.substring(from, more ? m.start() : english.length());
            weight += text.length();
            if (text.length() > part.length()) part = text;
            for (String word : text.split("(?<= )(?=\\S)|(?<=\\S)(?= )")) regex.append(word.isBlank() ? word.isEmpty() ? "" : " +" : Pattern.quote(word.strip()) + (word.endsWith(" ") ? " +" : ""));
            if (!more) break;
            char kind = m.group(1).isEmpty() ? '*' : m.group(1).charAt(0);
            kinds.append(kind);
            regex.append('(').append(switch (kind) { case 'n' -> NUMBER; case 't' -> "\\d{1,2}:\\d\\d"; case 'h' -> "\\d{1,2}(?::\\d\\d)?[ap]m"; case 'p' -> PLACES; case 'v' -> "\\w+"; case 'x' -> ".*"; default -> ".+?"; }).append(')');
            from = m.end();
        }
        if (kinds.isEmpty()) {
            exact.putIfAbsent(even(english), chinese);
            loose.putIfAbsent(even(english).toLowerCase(Locale.ROOT), chinese);
        } else rules.add(new Rule(Pattern.compile(regex.toString(), Pattern.CASE_INSENSITIVE), even(part).strip().toLowerCase(Locale.ROOT), weight, kinds.toString(), chinese));
    }

    private void names() {
        Map<String, String> pre = new LinkedHashMap<>(), suf = new LinkedHashMap<>(), into = null;
        for (String line : lines("names")) {
            if (line.startsWith("@")) { into = switch (line) { case "@first" -> first; case "@last" -> last; case "@place" -> place; case "@pre" -> pre; default -> suf; }; continue; }
            String[] w = line.strip().split(" +");
            for (int i = 0; i + 1 < w.length; i += 2) into.put(w[i].toLowerCase(Locale.ROOT), w[i + 1]);
        }
        pre.forEach((a, x) -> suf.forEach((b, y) -> place.putIfAbsent(a + b, x + y)));
    }

    /** The Chinese for this, or the very same text if there is none. */
    public String translate(String text) {
        if (text == null) return null;
        if (letters(text) < 2) return dotted(text);
        String done = known.get(text);
        if (done != null) return done;
        int begin = 0, end = text.length();
        while (begin < end && text.charAt(begin) == ' ') begin++;
        while (end > begin && text.charAt(end - 1) == ' ') end--;
        // An entry of the history that ends in a stop, quoted in a sentence that adds its own.
        String core = text.substring(begin, end).replaceAll("(?<!\\.)\\.\\.(?!\\.)", "."), found = find(core);
        done = found.equals(core) ? text : text.substring(0, begin) + found;
        if (known.size() > 6000) known.clear();
        known.put(text, done);
        return done;
    }

    /** A name whose two halves a server has already translated: the game puts a space between them. */
    private String dotted(String s) {
        int gap = s.indexOf(' ');
        return gap > 0 && firsts.contains(s.substring(0, gap)) && lasts.contains(s.substring(gap + 1)) ? s.substring(0, gap) + "·" + s.substring(gap + 1) : s;
    }

    private static int letters(String s) {
        int n = 0;
        boolean id = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == OPEN) id = true; else if (c == SHUT) id = false; else if (!id && (c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z')) n++;
        }
        return n;
    }

    private String find(String s) {
        String t = exact.get(even(s));
        if (t == null) t = loose.get(even(s).toLowerCase(Locale.ROOT));
        if (t == null) t = name(s);
        if (t != null) return t;
        if (s.length() > 2 && s.startsWith("\"") && s.endsWith("\"") && s.indexOf('"', 1) == s.length() - 1) {
            String inner = translate(s.substring(1, s.length() - 1));
            return inner.equals(s.substring(1, s.length() - 1)) ? s : "「" + inner + "」";
        }
        if (s.endsWith(":")) {
            String who = translate(s.substring(0, s.length() - 1));
            if (letters(who) == 0) return who + "：";
        }
        String best = s, low = even(s).toLowerCase(Locale.ROOT);
        int left = letters(s) * 4;
        for (Rule rule : rules) {
            if (left == 0) return best;
            if (!low.contains(rule.part)) continue;
            Matcher m = rule.english.matcher(s);
            if (!m.matches()) continue;
            String made = fill(rule, m);
            int l = letters(made) * 4 + strain(rule, m);
            if (l < left) { left = l; best = made; }
        }
        Matcher cut = SENTENCE.matcher(s);
        while (left > 0 && cut.find()) {
            String made = join(translate(s.substring(0, cut.start())), translate(s.substring(cut.end())));
            if (letters(made) * 4 < left) { left = letters(made) * 4; best = made; }
        }
        if (left > 0 && s.endsWith(".") && !s.endsWith("..") && !SENTENCE.matcher(s).find()) {
            String made = translate(s.substring(0, s.length() - 1));
            if (letters(made) * 4 < left) { left = letters(made) * 4; best = made + "。"; }
        }
        for (String[] mark : new String[][]{{"  -  ", "  －  "}, {" - ", "－"}, {": ", "："}}) {
            int at = s.indexOf(mark[0]);
            if (left == 0 || at <= 0) continue;
            String made = translate(s.substring(0, at)) + mark[1] + translate(s.substring(at + mark[0].length()).strip());
            if (letters(made) * 4 < left) { left = letters(made) * 4; best = made; }
        }
        return best;
    }

    /** Of two ways to read a text, the one whose blanks do not run on into the next sentence is right. */
    private static int strain(Rule rule, Matcher m) {
        for (int g = 1; g <= m.groupCount(); g++) if (rule.kinds.charAt(g - 1) == '*' && (SENTENCE.matcher(m.group(g)).find() || m.group(g).contains(" - ") || m.group(g).endsWith(".") && !m.group(g).endsWith(".."))) return 1;
        return 0;
    }

    private static String join(String a, String b) {
        char c = a.isEmpty() ? '。' : a.charAt(a.length() - 1);
        return c > 0x2000 ? a + b : a + " " + b;
    }

    private String fill(Rule rule, Matcher m) {
        StringBuilder out = new StringBuilder();
        String zh = rule.chinese;
        for (int i = 0; i < zh.length(); i++) {
            if (zh.charAt(i) == '{' && i + 2 < zh.length() && zh.charAt(i + 2) == '}') {
                int g = zh.charAt(i + 1) - '0';
                out.append(slot(rule.kinds.charAt(g - 1), m.group(g).strip()));
                i += 2;
            } else out.append(zh.charAt(i));
        }
        return TIGHT.matcher(out).replaceAll(" ");
    }

    private String slot(char kind, String s) {
        return switch (kind) {
            case 'n', 't' -> s;
            case 'i' -> thing(s);
            case 'a' -> translate(s.replaceFirst("(?i)^an? ", ""));
            case 'c' -> translate(s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1));
            case 'l' -> list(s);
            case 'k' -> counted(s);
            default -> translate(s);
        };
    }

    private String thing(String s) {
        String bare = s.replaceFirst("(?i)^an? ", ""), id = item.apply(bare.toLowerCase(Locale.ROOT));
        return id != null ? OPEN + id + SHUT : translate(s);
    }

    private String list(String s) {
        boolean more = s.endsWith(" and more");
        List<String> all = new ArrayList<>();
        for (String one : (more ? s.substring(0, s.length() - 9) : s).split(", | and ")) {
            Matcher m = COUNTED.matcher(one);
            all.add(m.matches() ? m.group(1) + " 個" + thing(m.group(2)) : thing(one));
        }
        return String.join("、", all) + (more ? "等等" : "");
    }

    private String counted(String s) {
        List<String> all = new ArrayList<>();
        for (String one : s.split(", ")) {
            Matcher m = TIMES.matcher(one);
            all.add(m.matches() ? translate(m.group(1)) + " ×" + m.group(2) : translate(one));
        }
        return String.join("、", all);
    }

    /** People and villages by sound. */
    private String name(String s) {
        if (player.test(s)) return null;
        String low = s.toLowerCase(Locale.ROOT);
        String t = first.get(low);
        if (t == null) t = place.get(low);
        if (t == null) t = last.get(low);
        if (t != null) return t;
        int gap = low.lastIndexOf(' ');
        if (gap <= 0) return null;
        String a = low.substring(0, gap), b = low.substring(gap + 1);
        if (first.containsKey(a) && last.containsKey(b)) return first.get(a) + "·" + last.get(b);
        if (place.containsKey(a) && b.matches("\\d+")) return place.get(a) + " " + b;
        String[] two = s.split(" and ", 2);
        if (two.length == 2) {
            String x = name(two[0]), y = name(two[1]);
            if (x != null && y != null) return x + "與" + y;
        }
        return null;
    }
}
