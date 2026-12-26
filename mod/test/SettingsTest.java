import java.util.*;
import local.rimtownqol.SettingsFile;

public class SettingsTest {
    static void same(Object got, Object want) { if (!got.equals(want)) throw new AssertionError(got + " is not " + want); }
    public static void main(String[] a) {
        Map<String, Map<String, String>> layout = new LinkedHashMap<>();
        layout.put("one", new LinkedHashMap<>(Map.of("researchTable", "true")));
        layout.get("one").put("zoom", "1.0");
        layout.put("two", new LinkedHashMap<>(Map.of("fresh", "true")));
        same(SettingsFile.regroup(List.of("#a = b", "enabled = false", "# Range: 0 ~ 1", "zoom = 4.5", "gone = 3"), layout),
            "[one]\n\tresearchTable = false\n\tzoom = 4.5\n[two]\n\tfresh = true\n");
        if (SettingsFile.regroup(List.of("[one]", "\tzoom = 2.0"), layout) != null || SettingsFile.regroup(List.of(), layout) != null) throw new AssertionError("newer file touched");
        same(SettingsFile.regroup(List.of("[other.one]", "\tzoom = 2.0"), layout), "[one]\n\tresearchTable = true\n\tzoom = 2.0\n[two]\n\tfresh = true\n");
        same(SettingsFile.off(List.of("[one]", "\tzoom = 2.0", "\tfirst = false", "#second = false", "third = true")), Set.of("first"));
        System.out.println("settings checks OK");
    }
}
