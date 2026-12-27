package local.rimtownqol;

import com.mojang.logging.LogUtils;
import java.nio.file.Path;
import java.time.LocalDateTime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * When resources fail to load, Minecraft drops all resource packs and saves its options. While the game starts, that is before the keys of mods
 * are read, so those are lost too. Keeps the options as they were, and says so on the title screen.
 */
public final class ResetNotice {
    private static volatile Path kept;

    static void start() {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> show());
    }

    /** Must never throw: the game is in the middle of saving itself. */
    public static void beforeReset() {
        try {
            Path copy = OptionsBackup.keep(Minecraft.getInstance().gameDirectory.toPath().resolve("options.txt"), LocalDateTime.now());
            if (copy == null) return;
            kept = copy;
            LogUtils.getLogger().warn("Resources failed to load, Minecraft resets its resource packs. The options from before are in {}", copy);
        } catch (Exception e) {
            LogUtils.getLogger().error("Could not keep the options from before the reset", e);
        }
    }

    private static void show() {
        Minecraft mc = Minecraft.getInstance();
        if (kept == null || !(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
        Screen title = mc.screen;
        Component text = Component.translatable("rimtownqol.reset.text", kept.getFileName().toString());
        kept = null;
        mc.setScreen(new AlertScreen(() -> mc.setScreen(title), Component.translatable("rimtownqol.reset.title"), text));
    }

    private ResetNotice() {}
}
