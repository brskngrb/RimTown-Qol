package local.rimtownqol.emi;

import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.Widget;
import dev.emi.emi.jemi.impl.extras.JemiTextWidget;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

/** Text on a page made for JEI, laid out as JEI does. EMI only takes note of it and never draws it. */
public final class PageText extends Widget {
    private static final String CUT = "...";
    private final JemiTextWidget text;
    private final List<FormattedText> lines = new ArrayList<>();
    private boolean cut;

    /** What JEI starts from; pages change it afterwards. */
    public static void defaults(JemiTextWidget text) {
        text.color = 0xFF000000;
        text.shadow = false;
        text.spacing = 2;
    }

    public PageText(JemiTextWidget text) {
        this.text = text;
        Font font = Minecraft.getInstance().font;
        int width = text.getWidth(), most = Math.max(0, (text.getHeight() + text.spacing) / lineHeight());
        for (FormattedText line : text.text) lines.addAll(font.getSplitter().splitLines(line, width, Style.EMPTY));
        if (lines.size() <= most) return;
        cut = true;
        lines.subList(most, lines.size()).clear();
        if (most > 0) lines.set(most - 1, FormattedText.composite(font.substrByWidth(lines.get(most - 1), width - font.width(CUT)), FormattedText.of(CUT)));
    }

    private int lineHeight() { return Minecraft.getInstance().font.lineHeight + text.spacing; }

    @Override public Bounds getBounds() { return new Bounds(text.x, text.y, text.getWidth(), text.getHeight()); }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        Font font = Minecraft.getInstance().font;
        int y = text.y + text.vertical.getYPos(text.getHeight(), lineHeight() * lines.size() - text.spacing - 1);
        for (FormattedText line : lines) {
            int x = text.horizontal == HorizontalAlignment.LEFT ? 0 : text.horizontal.getXPos(text.getWidth(), font.width(line));
            graphics.drawString(font, Language.getInstance().getVisualOrder(line), text.x + x, y, text.color, text.shadow);
            y += lineHeight();
        }
    }

    @Override public List<ClientTooltipComponent> getTooltip(int mouseX, int mouseY) {
        if (!cut) return List.of();
        return text.text.stream().map(line -> ClientTooltipComponent.create(Language.getInstance().getVisualOrder(line))).toList();
    }
}
