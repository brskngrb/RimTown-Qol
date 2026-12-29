import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.*;

/** Every step of the Ponder scenes has its text, and every text its step. */
public class TutorialTest {
    static final String KEY = "rimtownqol.ponder.";
    static Stream<String> found(String pattern, String text) { return Pattern.compile(pattern).matcher(text).results().map(m -> m.group(1)); }
    static Set<String> told() throws Exception {
        Set<String> keys = new TreeSet<>(Set.of(KEY + "tag.thaumcraft", KEY + "tag.thaumcraft.description"));
        try (Stream<Path> files = Files.list(Path.of("java/local/rimtownqol/ponder"))) {
            for (Path file : files.toList()) {
                // each scene names itself first, and tells its steps after
                for (String scene : Files.readString(file).split("(?=new Stage\\(scene, util, )")) {
                    Optional<String> id = found("^new Stage\\(scene, util, \"(\\w+)\"", scene).findFirst();
                    if (id.isEmpty()) continue;
                    keys.add(KEY + id.get() + ".header");
                    found("stage\\.say\\(\"(\\w+)\"", scene).forEach(step -> keys.add(KEY + "shared." + id.get() + "." + step));
                }
            }
        }
        return keys;
    }
    public static void main(String[] a) throws Exception {
        String texts = Files.readString(Path.of("res/assets/rimtownqol/lang/en_us.json"));
        Set<String> written = found("\"(rimtownqol\\.ponder\\.[^\"]+)\": ", texts).collect(Collectors.toCollection(TreeSet::new));
        if (!written.equals(told())) throw new AssertionError("texts " + written + "\nsteps " + told());
        // the game reads % as the place of a number
        if (texts.lines().anyMatch(line -> line.contains("\"" + KEY) && line.contains("%"))) throw new AssertionError("% in a tutorial");
        System.out.println("tutorial checks OK");
    }
}
