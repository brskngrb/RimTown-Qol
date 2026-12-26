package local.rimtownqol;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.FittingMultiLineTextWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** What the newer releases bring, with the ways to deal with them. */
final class UpdateScreen extends Screen {
    private final Screen parent;
    private final String current;
    private final List<Releases.Release> newer;

    UpdateScreen(Screen parent, String current, List<Releases.Release> newer) {
        super(Component.translatable("rimtownqol.update.title", newer.getFirst().version()));
        this.parent = parent;
        this.current = current;
        this.newer = newer;
    }

    @Override
    protected void init() {
        int w = Math.min(400, width - 20), x = (width - w) / 2, half = (w - 4) / 2, y = height - 48;
        addRenderableWidget(new FittingMultiLineTextWidget(x, 34, w, y - 40, notes(), font));
        addRenderableWidget(Button.builder(Component.translatable("rimtownqol.update.open"), b -> Util.getPlatform().openUri(UpdateNotice.PAGE)).bounds(x, y, half, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("rimtownqol.update.later"), b -> onClose()).bounds(x + w - half, y, half, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("rimtownqol.update.skip"), b -> { UpdateNotice.skip(newer.getFirst().version()); onClose(); })
            .tooltip(Tooltip.create(Component.translatable("rimtownqol.update.skip.tooltip"))).bounds(x, y + 23, half, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("rimtownqol.update.off"), b -> { UpdateNotice.turnOff(); onClose(); })
            .tooltip(Tooltip.create(Component.translatable("rimtownqol.update.off.tooltip"))).bounds(x + w - half, y + 23, half, 20).build());
    }

    private Component notes() {
        MutableComponent text = Component.empty();
        for (var release : newer) {
            if (release != newer.getFirst()) text.append("\n\n");
            text.append(Component.literal("v" + release.version()).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            for (var line : release.notes()) {
                var said = Component.literal(line.text());
                text.append("\n").append(line.heading() ? said.withStyle(ChatFormatting.YELLOW) : said);
            }
        }
        return text;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, 8, 0xFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("rimtownqol.update.current", current), width / 2, 20, 0xA0A0A0);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
