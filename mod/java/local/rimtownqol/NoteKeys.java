package local.rimtownqol;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Which text explains an item. Items that only differ in color, element or metal share the text of their family, so that
 * the language files need one entry for all shards rather than one for each.
 */
public final class NoteKeys {
    private static final String PREFIX = "rimtownqol.about.";
    private static final Set<String> ARMOR = Set.of("helmet", "chestplate", "leggings", "boots");
    private static final Set<String> TOOLS = Set.of("sword", "shovel", "pickaxe", "axe", "hoe");

    /** The key of the closest text there is, or null. */
    public static String find(String namespace, String path, Predicate<String> exists) {
        return candidates(path).stream().map(name -> PREFIX + namespace + "." + name).filter(exists).findFirst().orElse(null);
    }

    /** From the item itself to its widest family: void_sword, void_tool; light_blue_candle, blue_candle, candle. */
    static List<String> candidates(String path) {
        List<String> names = new ArrayList<>();
        names.add(path);
        int last = path.lastIndexOf('_');
        if (last > 0) {
            String set = path.substring(0, last), kind = path.substring(last + 1);
            if (ARMOR.contains(kind)) names.add(set + "_armor");
            if (TOOLS.contains(kind)) names.add(set + "_tool");
        }
        for (int cut = path.indexOf('_'); cut >= 0; cut = path.indexOf('_', cut + 1)) names.add(path.substring(cut + 1));
        return names;
    }

    private NoteKeys() {}
}
