package local.townsfolkzhtw;

import com.google.gson.Gson;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import net.neoforged.fml.ModList;

/** Chinese files, which a server does not load by itself: ours, and what other mods call their items. */
final class Messages {
    private static final Map<?, ?> ALL = read(Messages.class.getResourceAsStream("/assets/townsfolk/lang/zh_tw.json"));
    private static Map<String, String> items;

    private static Map<?, ?> read(InputStream file) {
        try (var in = new InputStreamReader(file, StandardCharsets.UTF_8)) { return new Gson().fromJson(in, Map.class); }
        catch (Exception e) { return Map.of(); }
    }

    /** The Chinese name of an item or creature on a server, or null. */
    static synchronized String item(String id) {
        if (items == null) {
            Map<String, String> all = new HashMap<>();
            take(all, read(Messages.class.getResourceAsStream("/townsfolkzhtw/items.json")));
            for (var mod : ModList.get().getMods()) {
                var file = mod.getOwningFile().getFile().findResource("assets", mod.getNamespace(), "lang", "zh_tw.json");
                if (Files.exists(file)) try { take(all, read(Files.newInputStream(file))); } catch (Exception e) { /* its items stay English */ }
            }
            items = all;
        }
        return items.get(id);
    }

    private static void take(Map<String, String> all, Map<?, ?> from) {
        if (from != null) from.forEach((k, v) -> { if (k instanceof String key && v instanceof String name && key.matches("(item|block|entity)\\.[^.]+\\.[^.]+")) all.put(key, name); });
    }

    static String get(String key) { return ALL.get(key) instanceof String s ? s : null; }

    private Messages() {}
}
