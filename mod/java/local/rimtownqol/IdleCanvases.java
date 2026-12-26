package local.rimtownqol;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL30C;

/**
 * Every full-screen effect keeps canvases as large as the window for itself, about 40 MB each at 2880 x 1683, whether it is
 * seen or not. Those that nothing has drawn with for a while are given back, and made again the moment they are needed.
 * Render thread only.
 */
public final class IdleCanvases {
    private static final long IDLE = 30_000_000_000L;
    /** The callers known to ask for a canvas anew each time. Anyone else may keep it, so what they ask for is left alone. */
    private static final String[] ASK_EVERY_TIME = {"com.chromeware.client.sandevistan.SandevistanEffects", "com.atsuishio.superbwarfare.client.shader.ThermalShaderHandler"};

    private static final class Use {
        long last = System.nanoTime();
        boolean kept, asked, freed;
    }

    private static final Map<RenderTarget, Use> USES = new WeakHashMap<>();
    private static int ticks;

    static void start() {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> { if (++ticks % 40 == 0) free(IDLE); });
    }

    public static void made(RenderTarget canvas) {
        if (canvas != null) USES.put(canvas, new Use());
    }

    /** About to be drawn with. */
    public static void used(RenderTarget canvas) {
        Use use = USES.get(canvas);
        if (use == null) return;
        use.last = System.nanoTime();
        if (!use.freed) return;
        use.freed = false;
        if (canvas.frameBufferId < 0) make(canvas);
    }

    /** Handed out to another class. */
    public static void asked(RenderTarget canvas) {
        Use use = canvas == null ? null : USES.get(canvas);
        if (use == null) return;
        if (!use.asked) {
            use.asked = true;
            String caller = StackWalker.getInstance().walk(frames -> frames.map(StackWalker.StackFrame::getClassName)
                .filter(n -> !n.equals(IdleCanvases.class.getName()) && !n.equals("net.minecraft.client.renderer.PostChain")).findFirst().orElse(""));
            use.kept = true;
            for (String known : ASK_EVERY_TIME) if (caller.startsWith(known)) use.kept = false;
        }
        used(canvas);
    }

    /** Gives back what has not been used for this many nanoseconds; tells how many. */
    static int free(long idle) {
        long now = System.nanoTime();
        int count = 0;
        for (var e : USES.entrySet()) {
            RenderTarget canvas = e.getKey();
            Use use = e.getValue();
            if (use.kept || canvas.frameBufferId < 0 || now - use.last < idle) continue;
            canvas.destroyBuffers();
            use.freed = true;
            count++;
        }
        if (count > 0) Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
        return count;
    }

    /** Making one binds and clears it; whoever is drawing right now must not notice. */
    private static void make(RenderTarget canvas) {
        int draw = GL11C.glGetInteger(GL30C.GL_DRAW_FRAMEBUFFER_BINDING), read = GL11C.glGetInteger(GL30C.GL_READ_FRAMEBUFFER_BINDING);
        int texture = GL11C.glGetInteger(GL11C.GL_TEXTURE_BINDING_2D), filter = canvas.filterMode;
        int[] view = new int[4];
        float[] clear = new float[4];
        GL11C.glGetIntegerv(GL11C.GL_VIEWPORT, view);
        GL11C.glGetFloatv(GL11C.GL_COLOR_CLEAR_VALUE, clear);
        canvas.createBuffers(canvas.width, canvas.height, Minecraft.ON_OSX);
        canvas.setFilterMode(filter);
        GlStateManager._glBindFramebuffer(GL30C.GL_DRAW_FRAMEBUFFER, draw);
        GlStateManager._glBindFramebuffer(GL30C.GL_READ_FRAMEBUFFER, read);
        GlStateManager._bindTexture(texture);
        GlStateManager._viewport(view[0], view[1], view[2], view[3]);
        GlStateManager._clearColor(clear[0], clear[1], clear[2], clear[3]);
    }

    private IdleCanvases() {}
}
