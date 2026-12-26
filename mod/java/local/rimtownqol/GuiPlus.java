package local.rimtownqol;

import com.mojang.logging.LogUtils;
import dev.tc4port.thaumcraft.api.client.ResearchTableScreenApi;
import dev.tc4port.thaumcraft.api.research.ResearchTableView;
import dev.tc4port.thaumcraft.client.ResearchTableScreen;
import dev.tc4port.thaumcraft.menu.ResearchTableMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import org.slf4j.Logger;

/** The Thaumcraft 4R half: research table, Thaumonomicon. Only touched when Thaumcraft is installed. */
final class GuiPlus {
    private static final Logger LOG = LogUtils.getLogger();

    static void start(IEventBus bus) {
        ScreenScale.register();
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            try {
                ResearchTableScreenApi.register(ResourceLocation.fromNamespaceAndPath(RimTownQoL.ID, "table"), GuiPlus::create);
            } catch (IllegalStateException | LinkageError e) {
                LOG.warn("Research table screen not replaced: {}", e.toString());
            }
        }));
    }

    private static AbstractContainerScreen<?> create(ResearchTableView table, Inventory inventory, Component title) {
        ResearchTableMenu menu = (ResearchTableMenu) table.menu();
        var window = Minecraft.getInstance().getWindow();
        if (Feature.RESEARCH_TABLE.on() && ScreenScale.fits(window, PlusScreen.MIN_WIDTH, PlusScreen.MIN_HEIGHT)) {
            try {
                return new PlusScreen(menu, inventory, title);
            } catch (LinkageError e) {
                LOG.error("This Thaumcraft version is not supported, using its own screen", e);
            }
        }
        return new ResearchTableScreen(menu, inventory, title);
    }

    private GuiPlus() {}
}
