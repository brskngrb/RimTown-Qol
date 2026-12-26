import local.rimtownqol.Releases;

public class ReleaseTest {
    static void same(Object got, Object want) { if (!got.equals(want)) throw new AssertionError(got + " is not " + want); }
    static String release(String tag, boolean draft, boolean pre, String body) {
        return "{\"tag_name\":\"" + tag + "\",\"draft\":" + draft + ",\"prerelease\":" + pre + ",\"body\":" + body + "}";
    }
    public static void main(String[] a) {
        String json = "[" + String.join(",", release("v1.9.1", false, false, "null"), release("v1.13.0", false, false, "\"## New\\r\\n\\r\\n- **One**: `x` [page](https://a.b)\\n|a|b|\\n|---|---|\\n\""),
            release("v1.10.0", false, false, "\"\""), release("v2.0.0", true, false, "\"\""), release("v3.0.0-beta", false, true, "\"\""), release("nightly", false, false, "\"\"")) + "]";
        var newer = Releases.newer(json, "1.9.1");
        same(newer.stream().map(Releases.Release::version).toList().toString(), "[1.13.0, 1.10.0]");
        same(newer.get(0).notes().toString(), "[Line[text=New, heading=true], Line[text=, heading=false], Line[text=\u2022 One: x page, heading=false], Line[text=a\uFF1Ab, heading=false]]");
        same(Releases.newer(json, "1.13.0").size(), 0);
        same(Releases.compare("1.10.0", "1.9.9") > 0 && Releases.compare("1.10", "1.10.0") == 0, true);
        System.out.println("release checks OK");
    }
}
