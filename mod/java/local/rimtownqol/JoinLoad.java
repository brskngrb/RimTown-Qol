package local.rimtownqol;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ChunkTrackingView;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * After joining a world the player waits behind this until everything around has arrived and been built. Meanwhile the world is drawn
 * behind it to all sides in turn, as only what can be seen gets built, and that also loads what the things standing there need.
 * A server goes on without waiting, so being hurt ends it.
 */
public final class JoinLoad extends Screen {
    private static final long QUIET = 4_000_000_000L, LOST = 60_000_000_000L;
    /** Yaw and pitch of each look. */
    private static final float[][] LOOKS = {{0, 10}, {90, 10}, {180, 10}, {270, 10}, {0, 85}, {0, -60}};
    /** Frames in a row without anything left to build: each side was looked at several times. */
    private static final int SETTLED = LOOKS.length * 4;

    /** When the world was joined, 0 if nothing is to be done. */
    private static long joined;
    private static volatile boolean active;
    private static final boolean SEAMLESS = ModList.get().isLoaded("seamless_loading_screen");

    private final long since = System.nanoTime();
    private long arrived = since;
    private int here, all = 1, settled, look;
    private boolean complete;

    private JoinLoad() { super(Component.translatable("rimtownqol.join.title")); }

    static void start() {
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn e) -> joined = Feature.JOIN_LOAD.on() ? System.nanoTime() : 0);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> joined = 0);
        NeoForge.EVENT_BUS.addListener((RenderFrameEvent.Pre e) -> frame());
        NeoForge.EVENT_BUS.addListener((ViewportEvent.ComputeCameraAngles e) -> {
            if (!(Minecraft.getInstance().screen instanceof JoinLoad load)) return;
            e.setYaw(LOOKS[load.look][0]);
            e.setPitch(LOOKS[load.look][1]);
            e.setRoll(0);
        });
        // InvMove lets the player walk while a screen it does not know is open. It has done so by now.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (MovementInputUpdateEvent e) -> { if (active) hold(e.getInput()); });
        NeoForge.EVENT_BUS.addListener((ViewportEvent.ComputeFov e) -> {
            if (active && e.usedConfiguredFov()) e.setFOV(110);
        });
    }

    private static void hold(Input input) {
        KeyMapping.releaseAll();
        input.forwardImpulse = input.leftImpulse = 0;
        input.up = input.down = input.left = input.right = input.jumping = input.shiftKeyDown = false;
    }

    /** Whether terrain is to be built as fast as possible, however long a frame takes. */
    public static boolean active() { return active; }

    private static void frame() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof JoinLoad load) load.step();
        else if (joined != 0 && mc.level != null && mc.player != null && (mc.screen == null || SEAMLESS && SeamlessShot.waiting(mc.screen)) && mc.getOverlay() == null) {
            // Another screen may have been there for long, and the player been playing since.
            boolean late = System.nanoTime() - joined > LOST;
            joined = 0;
            if (late || mc.player.isDeadOrDying()) return;
            JoinLoad load = new JoinLoad();
            mc.setScreen(load);
            // Counts what is there already: the first frame can take a second.
            if (mc.screen == load) load.step();
        }
    }

    private void step() {
        LocalPlayer player = minecraft.player;
        long now = System.nanoTime();
        if (player == null || minecraft.level == null || player.hurtTime > 0 || player.isDeadOrDying() || now - since > PlusConfig.JOIN_SECONDS.get() * 1_000_000_000L) {
            onClose();
            return;
        }
        look = (look + 1) % LOOKS.length;
        if (!complete) {
            int[] count = new int[2];
            ChunkTrackingView.of(player.chunkPosition(), minecraft.options.getEffectiveRenderDistance()).forEach(at -> {
                count[0]++;
                if (minecraft.level.getChunkSource().hasChunk(at.x, at.z)) count[1]++;
            });
            if (count[1] != here) arrived = now;
            all = Math.max(1, count[0]);
            here = count[1];
            // Some servers send less than they say.
            complete = here >= all || now - arrived > QUIET;
        }
        settled = complete && minecraft.levelRenderer.hasRenderedAllSections() ? settled + 1 : 0;
        if (settled >= SETTLED) onClose();
    }

    @Override protected void init() { active = true; }

    @Override public void removed() { active = false; }

    /** A world of one's own can wait, but only once it has nothing left to send. */
    @Override public boolean isPauseScreen() { return complete; }

    @Override public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, 0xFF14161A);
        if (SEAMLESS && SeamlessShot.draw(this, g)) g.fill(0, height / 2 - 34, width, height / 2 + 36, 0xA014161A);
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        int middle = width / 2, y = height / 2, half = Math.min(100, width / 3);
        g.drawCenteredString(font, title, middle, y - 24, 0xFFFFFF);
        g.fill(middle - half, y - 6, middle + half, y, 0xFF33373F);
        g.fill(middle - half, y - 6, middle - half + (complete ? 2 * half : 2 * half * here / all), y, 0xFF6FB36B);
        g.drawCenteredString(font, complete ? Component.translatable("rimtownqol.join.building") : Component.translatable("rimtownqol.join.chunks", here, all), middle, y + 6, 0xB0B4BC);
        g.drawCenteredString(font, Component.translatable("rimtownqol.join.skip"), middle, y + 20, 0x80848C);
    }
}
