package local.rimtownqol;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;

/** Whether a TaCZ workbench is being drawn that can wait for the game to draw everything of its kind together. */
public final class TableBatch {
    /** Off lets TaCZ draw at once again; only for measuring the difference. */
    public static boolean on = true;
    public static boolean waits;
    public static int waited;

    /** Only the game's own buffer is certainly drawn later by whoever asked for the workbench. */
    public static boolean canWait(MultiBufferSource buffer) {
        return on && buffer == Minecraft.getInstance().renderBuffers().bufferSource();
    }

    private TableBatch() {}
}
