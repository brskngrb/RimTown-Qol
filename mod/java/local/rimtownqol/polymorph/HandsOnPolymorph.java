package local.rimtownqol.polymorph;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/** Draws Polymorph's button into Hands-On Vanilla's stations. Without either of them it does nothing. */
public final class HandsOnPolymorph {
    public static final Logger LOG = LogUtils.getLogger();

    public static void start() {
        for (String mod : new String[]{"polymorph", "handson_vanilla", "diegesis"}) if (!ModList.get().isLoaded(mod)) return;
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, (ScreenEvent.MouseButtonPressed.Pre e) -> {
            Tray tray = Tray.active();
            if (tray != null && tray.clicked(e.getMouseX(), e.getMouseY(), e.getButton())) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Render.Post e) -> {
            Tray tray = Tray.active();
            if (tray != null) tray.tooltip(e.getGuiGraphics(), e.getMouseX(), e.getMouseY());
        });
    }

    private HandsOnPolymorph() {}
}
