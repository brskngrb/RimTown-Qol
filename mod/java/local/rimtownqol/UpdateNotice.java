package local.rimtownqol;

import com.mojang.logging.LogUtils;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/** If the player wants it, asks GitHub once per start whether there is a newer release, and says so on the title screen. Sends nothing but the request. */
final class UpdateNotice {
    static final String PAGE = "https://github.com/brskngrb/RimTown-Qol/releases/latest";
    private static final String LIST = "https://api.github.com/repos/brskngrb/RimTown-Qol/releases?per_page=20";
    private static String current;
    private static boolean asked;
    private static volatile List<Releases.Release> found = List.of();

    static void start(String version) {
        current = version;
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> show());
    }

    private static void ask(String version) {
        asked = true;
        Thread thread = new Thread(() -> {
            try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).followRedirects(HttpClient.Redirect.NORMAL).build()) {
                var request = HttpRequest.newBuilder(URI.create(LIST)).timeout(Duration.ofSeconds(15)).header("User-Agent", "RimTownQoL").header("Accept", "application/vnd.github+json").build();
                var answer = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (answer.statusCode() != 200) throw new java.io.IOException("GitHub answered " + answer.statusCode());
                found = Releases.newer(answer.body(), version);
            } catch (Exception e) {
                LogUtils.getLogger().info("RimTownQoL could not look for updates: {}", e.toString());
            }
        }, "RimTownQoL update check");
        thread.setDaemon(true);
        thread.start();
    }

    /** Asks as soon as that is turned on; tells once per start, when the title screen is there. */
    private static void show() {
        Minecraft mc = Minecraft.getInstance();
        if (!Feature.UPDATE_NOTICE.on()) return;
        if (!asked) ask(current);
        if (found.isEmpty() || !(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
        List<Releases.Release> newer = found;
        found = List.of();
        if (!newer.getFirst().version().equals(PlusConfig.SKIPPED.get())) mc.setScreen(new UpdateScreen(mc.screen, current, newer));
    }

    static void skip(String version) {
        PlusConfig.SKIPPED.set(version);
        PlusConfig.SKIPPED.save();
    }

    static void turnOff() {
        PlusConfig.UPDATE_NOTICE.set(false);
        PlusConfig.UPDATE_NOTICE.save();
    }

    private UpdateNotice() {}
}
