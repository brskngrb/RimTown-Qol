package local.townsfolkzhtw;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** What Townsfolk's code is made to call in place of the game's own methods, see Rewire. Never lets an error through to it. */
public final class Tr {
    private static final boolean CLIENT = FMLEnvironment.dist == Dist.CLIENT;
    private static final Phrases PHRASES = new Phrases(Tr::itemId, Tr::isPlayer);
    private static Map<String, String> items;

    /** On a server always, in a game only while it is set to Traditional Chinese. */
    private static boolean on() { return !CLIENT || OnClient.chinese(); }

    private static String raw(String text) {
        try { return on() ? PHRASES.translate(text) : text; } catch (RuntimeException e) { return text; }
    }

    public static String text(String text) {
        String t = raw(text);
        if (t == null || t.indexOf(Phrases.OPEN) < 0) return t;
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < t.length(); i++) {
            int end = t.charAt(i) == Phrases.OPEN ? t.indexOf(Phrases.SHUT, i) : -1;
            if (end < 0) { out.append(t.charAt(i)); continue; }
            String id = t.substring(i + 1, end), name = CLIENT ? null : Messages.item(id);
            out.append(name != null ? name : Language.getInstance().getOrDefault(id));
            i = end;
        }
        return out.toString();
    }

    /** Items stay translatable here, so that everybody reads them in their own language. */
    public static MutableComponent literal(String text) {
        String t = raw(text);
        if (t == null || t.indexOf(Phrases.OPEN) < 0) return Component.literal(t);
        MutableComponent out = Component.empty();
        int from = 0;
        for (int at; (at = t.indexOf(Phrases.OPEN, from)) >= 0; ) {
            int end = t.indexOf(Phrases.SHUT, at);
            if (at > from) out.append(Component.literal(t.substring(from, at)));
            out.append(Component.translatable(t.substring(at + 1, end)));
            from = end + 1;
        }
        return from < t.length() ? out.append(Component.literal(t.substring(from))) : out;
    }

    /** Messages from a server, for players who have no Chinese file for Townsfolk. */
    public static MutableComponent translatable(String key) { return translatable(key, new Object[0]); }

    public static MutableComponent translatable(String key, Object[] args) {
        String chinese = CLIENT || !key.startsWith("message.townsfolk.") ? null : Messages.get(key);
        return chinese == null ? Component.translatable(key, args) : Component.translatableWithFallback("townsfolkzhtw." + key, chinese, args);
    }

    public static String lines(String said) {
        if (said == null) return null;
        String[] all = said.split("\n", -1);
        for (int i = 0; i < all.length; i++) all[i] = all[i].startsWith("- ") ? "- " + text(all[i]).replaceFirst("^- ", "") : text(all[i]);
        return String.join("\n", all);
    }

    /** One notice of the board. Its kind stays, the screen goes by it. */
    public static String notice(String packed) { return fields(packed, "\t", 1, 3, 8); }

    /** The ledger's sections. The kinds of events stay, the screen goes by them. */
    public static String ledger(String report) {
        String mark = "\n---\n";
        String[] part = report.split(mark, -1);
        int[][] which = {{0, 4}, {1, 2}, {0, 1, 3, 6, 7, 8}, {0, 1}, {2}, {0, 2, 3}};
        for (int i = 0; i < part.length && i < which.length; i++) {
            String[] rows = part[i].split("\n", -1);
            for (int r = 0; r < rows.length; r++) {
                rows[r] = fields(rows[r], ";", which[i]);
                // Of the states of the law the screen knows two, by how they begin.
                if (i == 5 && !rows[r].matches("[^;]*;(Wanted|In the).*")) rows[r] = fields(rows[r], ";", 1);
            }
            part[i] = String.join("\n", rows);
        }
        return String.join(mark, part);
    }

    private static String fields(String row, String mark, int... which) { return fields(row, mark, mark, which); }

    static String fields(String row, String regex, String mark, int... which) {
        String[] f = row.split(regex, -1);
        for (int i : which) if (i < f.length) f[i] = text(f[i]);
        return String.join(mark, f);
    }

    private static boolean isPlayer(String name) {
        if (CLIENT && OnClient.isPlayer(name)) return true;
        var server = ServerLifecycleHooks.getCurrentServer();
        return server != null && server.getPlayerList() != null && server.getPlayerList().getPlayerByName(name) != null;
    }

    private static synchronized String itemId(String name) {
        if (items == null) {
            Function<String, String> english = CLIENT ? OnClient.english() : Language.getInstance()::getOrDefault;
            Map<String, String> all = new HashMap<>();
            BuiltInRegistries.ITEM.forEach(i -> all.putIfAbsent(english.apply(i.getDescriptionId()).toLowerCase(Locale.ROOT), i.getDescriptionId()));
            BuiltInRegistries.ENTITY_TYPE.forEach(i -> all.putIfAbsent(english.apply(i.getDescriptionId()).toLowerCase(Locale.ROOT), i.getDescriptionId()));
            items = all;
        }
        return items.get(name);
    }

    private Tr() {}
}
