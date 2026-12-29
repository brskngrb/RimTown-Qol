import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import local.rimtownqol.NoteKeys;

public class NoteTest {
    static void same(Object got, Object want) { if (!Objects.equals(got, want)) throw new AssertionError(got + " is not " + want); }
    static String find(String path, String... texts) { return NoteKeys.find("m", path, Set.of(Arrays.stream(texts).map(t -> "rimtownqol.about.m." + t).toArray())::contains); }
    static Set<String> keys(String language) throws Exception {
        Set<String> keys = new TreeSet<>();
        Matcher m = Pattern.compile("^  \"(rimtownqol\\.[^\"]+)\": ", Pattern.MULTILINE).matcher(Files.readString(Path.of("res/assets/rimtownqol/lang/" + language + ".json")));
        while (m.find()) keys.add(m.group(1));
        return keys;
    }
    public static void main(String[] a) throws Exception {
        String at = "rimtownqol.about.m.";
        same(find("air_shard", "shard"), at + "shard");
        same(find("balanced_shard", "shard", "balanced_shard"), at + "balanced_shard"); // its own text comes first
        same(find("light_blue_tallow_candle", "tallow_candle", "candle"), at + "tallow_candle"); // then the closest family
        same(find("void_fortress_helmet", "void_armor", "fortress_armor", "void_fortress_armor"), at + "void_fortress_armor");
        same(find("void_sword", "void_tool", "void_armor"), at + "void_tool");
        same(find("shard_box", "shard"), null);
        same(find("boots", "armor"), null);
        same(keys("zh_tw"), keys("en_us"));
        same(keys("zh_cn"), keys("en_us"));
        System.out.println("note checks OK");
    }
}
