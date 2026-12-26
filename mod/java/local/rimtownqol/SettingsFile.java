package local.rimtownqol;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The settings file, read by hand where NeoForge has not come to it yet. Keys are unique in the whole file. */
public final class SettingsFile {
    private static final Pattern LINE = Pattern.compile("^\\s*([A-Za-z]\\w*)\\s*=\\s*(.+?)\\s*$");

    static Path path() { return net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("rimtownqol-client.toml"); }

    private static Map<String, String> values(List<String> lines) {
        Map<String, String> values = new HashMap<>();
        for (String line : lines) {
            Matcher m = LINE.matcher(line);
            if (m.matches()) values.put(m.group(1), m.group(2));
        }
        return values;
    }

    /** All that is set to false. */
    public static Set<String> off(List<String> lines) {
        Set<String> off = new HashSet<>();
        values(lines).forEach((key, value) -> { if (value.equals("false")) off.add(key); });
        return off;
    }

    static Set<String> off(Path file) {
        try {
            return Files.exists(file) ? off(Files.readAllLines(file)) : Set.of();
        } catch (Exception e) { return Set.of(); }
    }

    /**
     * Up to 1.12 the file had no sections, and others may come. Gives the text of such a file with its values in the sections of today, or null
     * when it has just those. The layout is section, key and default, in the order they are shown.
     */
    public static String regroup(List<String> lines, Map<String, Map<String, String>> layout) {
        List<String> sections = lines.stream().map(String::strip).filter(l -> l.startsWith("[")).toList();
        if (!sections.isEmpty() && sections.stream().allMatch(l -> layout.containsKey(l.substring(1, l.length() - 1)))) return null;
        Map<String, String> old = values(lines);
        if (old.isEmpty()) return null;
        if (old.containsKey("enabled")) old.put("researchTable", old.get("enabled"));
        StringBuilder text = new StringBuilder();
        layout.forEach((section, keys) -> {
            text.append('[').append(section).append("]\n");
            keys.forEach((key, normal) -> text.append('\t').append(key).append(" = ").append(old.getOrDefault(key, normal)).append('\n'));
        });
        return text.toString();
    }

    static void regroup(Path file, Map<String, Map<String, String>> layout) {
        try {
            if (!Files.exists(file)) return;
            String text = regroup(Files.readAllLines(file), layout);
            if (text == null) return;
            Files.copy(file, file.resolveSibling("rimtownqol-client.old.toml"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            Files.writeString(file, text);
        } catch (Exception e) { com.mojang.logging.LogUtils.getLogger().error("Could not carry the old settings over", e); }
    }

    private SettingsFile() {}
}
