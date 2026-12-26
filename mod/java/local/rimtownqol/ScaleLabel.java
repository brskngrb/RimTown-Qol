package local.rimtownqol;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** The short "GUI scale" note at the top of a screen after its scale was changed. */
final class ScaleLabel {
    static String number(double shown) {
        return shown == Math.rint(shown) ? Integer.toString((int) shown) : Double.toString(shown);
    }

    static void draw(ScreenEvent.Render.Post e, Component text) {
        var font = Minecraft.getInstance().font;
        int w = font.width(text) + 10, x = (e.getScreen().width - w) / 2;
        var graphics = e.getGuiGraphics();
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 500);
        graphics.fill(x, 4, x + w, 20, 0xD0100010);
        graphics.drawString(font, text, x + 5, 8, -1);
        graphics.pose().popPose();
    }

    private ScaleLabel() {}
}
