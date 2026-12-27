package local.townsfolkzhtw;

import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.common.NeoForge;

/** The part only a player's game has. */
public final class OnClient {
    static void listen() { NeoForge.EVENT_BUS.addListener(OnClient::heard); }

    static boolean chinese() {
        var languages = Minecraft.getInstance().getLanguageManager();
        return languages != null && languages.getSelected().equals("zh_tw");
    }

    static boolean isPlayer(String name) {
        var connection = Minecraft.getInstance().getConnection();
        return connection != null && connection.getPlayerInfo(name) != null;
    }

    static Function<String, String> english() { return ClientLanguage.loadFrom(Minecraft.getInstance().getResourceManager(), List.of("en_us"), false)::getOrDefault; }

    /** What a server without this mod says. All that Townsfolk says is coloured, what people type is not. */
    private static void heard(ClientChatReceivedEvent.System event) {
        Component said = event.getMessage();
        if (!chinese() || !(said.getContents() instanceof PlainTextContents text) || said.getStyle().getColor() == null) return;
        MutableComponent made = Tr.literal(text.text());
        boolean changed = !made.getString().equals(text.text());
        for (Component more : said.getSiblings()) {
            if (!(more.getContents() instanceof PlainTextContents part) || !more.getSiblings().isEmpty()) return;
            MutableComponent next = Tr.literal(part.text());
            changed |= !next.getString().equals(part.text());
            made.append(next.withStyle(more.getStyle()));
        }
        if (changed) event.setMessage(made.withStyle(said.getStyle()));
    }

    public static int drawString(GuiGraphics g, Font font, String s, int x, int y, int colour) { return g.drawString(font, Tr.text(s), x, y, colour); }
    public static int drawString(GuiGraphics g, Font font, String s, int x, int y, int colour, boolean shadow) { return g.drawString(font, Tr.text(s), x, y, colour, shadow); }
    public static void drawCenteredString(GuiGraphics g, Font font, String s, int x, int y, int colour) { g.drawCenteredString(font, Tr.text(s), x, y, colour); }
    public static int width(Font font, String s) { return font.width(Tr.text(s)); }

    private OnClient() {}
}
