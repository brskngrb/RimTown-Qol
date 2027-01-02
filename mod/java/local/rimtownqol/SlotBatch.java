package local.rimtownqol;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.neoforged.fml.ModList;
import net.raphimc.immediatelyfast.feature.batching.BatchingBuffers;

/** Draws the items of many slots together, the way ImmediatelyFast does for the hotbar, and their borders after them. */
public final class SlotBatch {
    /** Off draws every slot on its own again; only for measuring the difference. */
    public static boolean on = true;
    private static final boolean ITEMS = ModList.get().isLoaded("immediatelyfast"), BORDERS = ModList.get().isLoaded("itemborders");
    private static MultiBufferSource.BufferSource before;
    private static boolean open;

    public static void begin(GuiGraphics graphics) {
        // Without ImmediatelyFast the items would be drawn at once and the borders still later, which looks the same.
        if (!on || open || ITEMS && BatchingBuffers.isHudBatching()) return;
        open = true;
        if (BORDERS) BorderBatch.begin();
        if (ITEMS) before = BatchingBuffers.beginHudBatching(graphics);
    }

    public static void end(GuiGraphics graphics) {
        if (!open) return;
        open = false;
        try {
            if (ITEMS) BatchingBuffers.endHudBatching(graphics, before);
        } finally {
            before = null;
            if (BORDERS) BorderBatch.draw();
        }
    }

    private SlotBatch() {}
}
