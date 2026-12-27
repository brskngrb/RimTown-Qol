package local.rimtownqol;

import com.minenash.seamless_loading_screen.FadeScreen;
import com.minenash.seamless_loading_screen.ScreenshotLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

/** Seamless Loading Screen's picture of where the player left. Only to be touched when that mod is there. */
final class SeamlessShot {
    /** Its own short wait, which would show the world before ours begins. */
    static boolean waiting(Screen screen) { return screen instanceof FadeScreen; }

    static boolean draw(Screen screen, GuiGraphics g) {
        if (!ScreenshotLoader.loaded) return false;
        ScreenshotLoader.render(screen, g);
        return true;
    }

    private SeamlessShot() {}
}
