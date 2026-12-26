package local.rimtownqol;

import com.mojang.blaze3d.platform.Window;
import dev.tc4port.thaumcraft.api.client.ThaumonomiconAccess;
import dev.tc4port.thaumcraft.api.client.ThaumonomiconReading;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

/**
 * Gives the Thaumonomicon and the research table their own GUI scale while they are open. Changing the window's scale
 * keeps mouse positions, clipping and recipe viewer overlays consistent without patching either screen.
 */
final class ScreenScale {
    private static final int BOOK_W = 344, BOOK_H = 240, TREE_W = 316, TREE_H = 240;

    private static double original, applied;
    private static long labelUntil;
    private static boolean labelZoom;

    static void register() {
        NeoForge.EVENT_BUS.addListener((RenderFrameEvent.Pre e) -> sync());
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Closing e) -> {
            if (applied != 0 && target(e.getScreen()) != null) restore();
        });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.MouseScrolled.Post e) -> scrolled(e));
        NeoForge.EVENT_BUS.addListener((ScreenEvent.KeyPressed.Post e) -> pressed(e));
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Render.Post e) -> label(e));
    }

    static boolean fits(Window window, int w, int h) {
        return window.getWidth() >= w && window.getHeight() >= h;
    }

    private record Target(ModConfigSpec.DoubleValue chosen, int needW, int needH, boolean fill) {}

    private static Target target(Screen screen) {
        if (screen instanceof PlusScreen) return new Target(PlusConfig.TABLE_GUI, PlusScreen.MIN_WIDTH, PlusScreen.MIN_HEIGHT, false);
        if (screen instanceof ThaumonomiconAccess book && PlusConfig.BOOK.get()) {
            return book.layout().reading()
                    ? new Target(PlusConfig.READING_GUI, BOOK_W, BOOK_H, true)
                    : new Target(PlusConfig.TREE_GUI, TREE_W, TREE_H, false);
        }
        return null;
    }

    private static double largest(Target t) {
        Window window = Minecraft.getInstance().getWindow();
        return ScaleMath.largest(window.getWidth(), window.getHeight(), t.needW, t.needH);
    }

    private static void sync() {
        Minecraft mc = Minecraft.getInstance();
        Window window = mc.getWindow();
        Screen screen = mc.screen;
        Target target = screen == null ? null : target(screen);
        if (target == null) {
            if (applied != 0) {
                restore();
                if (screen != null) screen.resize(mc, window.getGuiScaledWidth(), window.getGuiScaledHeight());
            }
            return;
        }
        if (window.getWidth() <= 0 || window.getHeight() <= 0) return; // minimised
        double current = window.getGuiScale();
        if (current != applied) original = current; // first use, or the game reset it after a window resize
        double wanted = ScaleMath.pick(target.chosen.get(), target.fill ? 0 : original, largest(target));
        applied = wanted;
        if (current != wanted) {
            window.setGuiScale(wanted);
            screen.resize(mc, window.getGuiScaledWidth(), window.getGuiScaledHeight());
        }
        if (screen instanceof ThaumonomiconAccess book && PlusConfig.EXPAND_TREE.get()) {
            // 24px category tabs hang off both sides of the tree.
            int w = Math.max(256, screen.width - 60), h = Math.max(230, screen.height - 10);
            book.setTreeBounds((screen.width - w) / 2, (screen.height - h) / 2, w, h);
        }
    }

    private static void restore() {
        Window window = Minecraft.getInstance().getWindow();
        if (window.getGuiScale() == applied) window.setGuiScale(original);
        applied = 0;
        labelUntil = 0;
    }

    private static void change(Target target, int steps) {
        double next = steps == 0 ? 0 : Math.clamp((Math.round(applied / ScaleMath.STEP) + steps) * ScaleMath.STEP, 1, largest(target));
        target.chosen.set(next);
        target.chosen.save();
        labelZoom = false;
        labelUntil = Util.getMillis() + 1500;
    }

    /** Zooms the research tree inside the book's frame; 0 steps resets it. */
    private static void zoom(TreeZoom tree, int steps, double x, double y) {
        PlusConfig.TREE_ZOOM.set(steps == 0 ? 1 : Math.clamp((Math.round(PlusConfig.TREE_ZOOM.get() / TreeZoom.STEP) + steps) * TreeZoom.STEP, TreeZoom.MIN, TreeZoom.MAX));
        PlusConfig.TREE_ZOOM.save();
        tree.rimtownqol$zoomAt(x, y);
        labelZoom = true;
        labelUntil = Util.getMillis() + 1500;
    }

    private static void scrolled(ScreenEvent.MouseScrolled.Post e) {
        Target target = target(e.getScreen());
        int direction = (int) Math.signum(e.getScrollDeltaY());
        if (target == null || direction == 0) return;
        if (Screen.hasControlDown()) {
            change(target, direction);
        } else if (e.getScreen() instanceof ThaumonomiconAccess book) {
            if (book.layout().reading()) book.reading().map(ThaumonomiconReading::firstPage).ifPresent(page -> book.showSpread(page - 2 * direction));
            else if (book instanceof TreeZoom tree) zoom(tree, direction, e.getMouseX(), e.getMouseY());
        }
    }

    private static void pressed(ScreenEvent.KeyPressed.Post e) {
        Screen screen = e.getScreen();
        Target target = target(screen);
        if (target == null || screen instanceof PlusScreen || screen.getFocused() instanceof EditBox) return;
        if (e.getKeyCode() != GLFW.GLFW_KEY_0 && e.getKeyCode() != GLFW.GLFW_KEY_KP_0) return;
        if (Screen.hasControlDown()) change(target, 0);
        else if (screen instanceof TreeZoom tree && !((ThaumonomiconAccess) screen).layout().reading()) zoom(tree, 0, screen.width / 2.0, screen.height / 2.0);
        else return;
        e.setCanceled(true);
    }

    private static void label(ScreenEvent.Render.Post e) {
        if (Util.getMillis() >= labelUntil) return;
        Target target = target(e.getScreen());
        if (target == null) return;
        double shown = labelZoom ? PlusConfig.TREE_ZOOM.get() : applied;
        ScaleLabel.draw(e, Component.translatable(labelZoom ? "rimtownqol.zoom" : target.chosen.get() == 0 ? "rimtownqol.scale.auto" : "rimtownqol.scale", ScaleLabel.number(shown)));
    }

    private ScreenScale() {}
}
