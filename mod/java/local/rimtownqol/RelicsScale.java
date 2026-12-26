package local.rimtownqol;

import com.mojang.blaze3d.platform.Window;
import it.hurts.sskirillss.relics.client.screen.base.IAutoScaledScreen;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

/**
 * Lets the player choose the GUI scale of the Relics description screens. Relics already answers the window's scale
 * questions itself while they are open, always with an even scale; WindowScaleMixin asks here first.
 */
public final class RelicsScale {
    /** The part of Relics' 418x256 canvas that holds anything but sky, measured from its centre. */
    private static final int WIDTH = 330, HEIGHT = 212;

    private static boolean active;
    private static long labelUntil;

    static void register() {
        active = true;
        NeoForge.EVENT_BUS.addListener((ScreenEvent.MouseScrolled.Pre e) -> {
            int direction = (int) Math.signum(e.getScrollDeltaY());
            if (direction == 0 || !Screen.hasControlDown() || !ours(e.getScreen())) return;
            change(e.getScreen(), direction);
            e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.KeyPressed.Pre e) -> {
            if (e.getKeyCode() != GLFW.GLFW_KEY_0 && e.getKeyCode() != GLFW.GLFW_KEY_KP_0) return;
            if (!Screen.hasControlDown() || !ours(e.getScreen())) return;
            change(e.getScreen(), 0);
            e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Render.Post e) -> {
            if (Util.getMillis() >= labelUntil || !ours(e.getScreen())) return;
            String scale = ScaleLabel.number(Minecraft.getInstance().getWindow().getGuiScale());
            ScaleLabel.draw(e, Component.translatable(PlusConfig.RELICS_GUI.get() == 0 ? "rimtownqol.scale.auto" : "rimtownqol.scale", scale));
        });
    }

    private static boolean ours(Screen screen) { return screen instanceof IAutoScaledScreen && Feature.RELICS_SCALE.on(); }

    /** The scale chosen for the open screen, or 0 to leave the answer to Relics and the game. */
    public static double chosen(Window window) {
        if (!active || !ours(Minecraft.getInstance().screen) || !PlusConfig.SPEC.isLoaded()) return 0;
        double chosen = PlusConfig.RELICS_GUI.get();
        return chosen <= 0 ? 0 : Math.clamp(chosen, 1, largest(window));
    }

    private static double largest(Window window) {
        return ScaleMath.largest(window.getWidth(), window.getHeight(), WIDTH, HEIGHT);
    }

    private static void change(Screen screen, int steps) {
        Minecraft mc = Minecraft.getInstance();
        Window window = mc.getWindow();
        PlusConfig.RELICS_GUI.set(steps == 0 ? 0 : Math.clamp((Math.round(window.getGuiScale() / ScaleMath.STEP) + steps) * ScaleMath.STEP, 1, largest(window)));
        PlusConfig.RELICS_GUI.save();
        screen.resize(mc, window.getGuiScaledWidth(), window.getGuiScaledHeight());
        labelUntil = Util.getMillis() + 1500;
    }

    private RelicsScale() {}
}
