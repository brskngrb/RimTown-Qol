package local.rimtownqol;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads GitHub's list of releases. */
public final class Releases {
    private static final Pattern VERSION = Pattern.compile("v?(\\d+(?:\\.\\d+)*)");

    /** One release and what its page says, a line each. */
    public record Release(String version, List<Line> notes) {}
    public record Line(String text, boolean heading) {}

    /** The finished releases newer than this version, the newest first. */
    public static List<Release> newer(String json, String current) {
        List<Release> newer = new ArrayList<>();
        JsonArray all = JsonParser.parseString(json).getAsJsonArray();
        for (var element : all) {
            JsonObject release = element.getAsJsonObject();
            if (release.get("draft").getAsBoolean() || release.get("prerelease").getAsBoolean()) continue;
            Matcher version = VERSION.matcher(release.get("tag_name").getAsString());
            if (!version.matches() || compare(version.group(1), current) <= 0) continue;
            newer.add(new Release(version.group(1), release.get("body").isJsonNull() ? List.of() : lines(release.get("body").getAsString())));
        }
        newer.sort((a, b) -> compare(b.version(), a.version()));
        return newer;
    }

    public static int compare(String a, String b) {
        String[] x = a.split("[^0-9]+"), y = b.split("[^0-9]+");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int c = Integer.compare(number(x, i), number(y, i));
            if (c != 0) return c;
        }
        return 0;
    }

    private static int number(String[] parts, int i) {
        if (i >= parts.length || parts[i].isEmpty() || parts[i].length() > 9) return 0;
        return Integer.parseInt(parts[i]);
    }

    /** Markdown as plain lines. */
    static List<Line> lines(String body) {
        List<Line> lines = new ArrayList<>();
        for (String raw : body.split("\\R")) {
            String line = raw.replaceAll("!\\[[^]]*]\\([^)]*\\)|<[^>]*>|\u00A7", "").replaceAll("\\[([^]]*)]\\([^)]*\\)", "$1").replaceAll("\\*\\*|__|`", "").stripTrailing();
            if (line.matches("[\\s|:-]*-[\\s|:-]*") || line.isBlank()) {
                if (!lines.isEmpty() && !lines.getLast().text().isEmpty()) lines.add(new Line("", false));
                continue;
            }
            boolean heading = line.startsWith("#");
            if (heading) line = line.replaceFirst("^#+\\s*", "");
            else if (line.startsWith("|")) line = line.replaceAll("^\\|\\s*|\\s*\\|$", "").replaceAll("\\s*\\|\\s*", "\uFF1A");
            else line = line.replaceFirst("^(\\s*)[-*+]\\s+", "$1\u2022 ");
            lines.add(new Line(line, heading));
        }
        while (!lines.isEmpty() && lines.getLast().text().isEmpty()) lines.removeLast();
        return lines;
    }

    private Releases() {}
}
