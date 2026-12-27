package local.rimtownqol;

import dev.tc4port.thaumcraft.api.aspect.*;
import dev.tc4port.thaumcraft.client.AspectGuiRender;
import dev.tc4port.thaumcraft.common.ScanManager;
import dev.tc4port.thaumcraft.research.ScanTarget;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Salis Arcana shows the same "Scanning..." over every item and never says how it ended. This says so. */
public final class ScanStatus {
    private static final int SILENT = 40, GOOD = 0xFF55FF55, BAD = 0xFFFF7777, CELL = 18, ROW = 8;
    private static Slot slot;
    private static ItemStack item = ItemStack.EMPTY;
    private static int since;
    static Component text;
    private static int color;
    /** What is in a scanned item, most first. Seeing them says that it was scanned. */
    static List<Map.Entry<AspectId, Integer>> known = List.of();

    static void start() { NeoForge.EVENT_BUS.addListener(ScanStatus::render); }

    /** Called every tick with the slot being scanned, if any. Returns the slot Salis Arcana should go on with. */
    public static Slot check(Slot now, boolean sent) {
        text = null;
        known = List.of();
        if (!Feature.SCAN_STATUS.on()) { slot = null; return now; }
        if (now == null) { slot = null; return null; }
        if (now != slot || !ItemStack.isSameItemSameComponents(item, now.getItem())) { slot = now; item = now.getItem().copy(); since = 0; sent = false; }
        since = sent ? since + 1 : 0;
        var player = Minecraft.getInstance().player;
        var aspects = new LinkedHashMap<AspectId, Integer>(AspectQueryApi.item(item).amounts());
        var target = new ScanTarget(ScanTarget.Kind.OBJECT, Integer.toString(ScanManager.itemHash(item)), aspects, item.getHoverName(), item, null, null, null, false);
        if (ScanManager.hasBeenScanned(player, target)) {
            known = aspects.entrySet().stream().sorted(Map.Entry.<AspectId, Integer>comparingByValue().reversed()).toList();
            // Items may give something else than aspects when scanned.
            if (known.isEmpty()) say(GOOD, Component.translatable("rimtownqol.scan.done"));
            return null;
        }
        // Only once the server was asked: it may know aspects this side does not.
        if (since < 5) return now;
        AspectId missing = ScanManager.firstMissingParent(player, target);
        if (aspects.isEmpty()) say(BAD, Component.translatable("rimtownqol.scan.empty"));
        else if (missing != null) { AspectDefinition of = AspectApi.get(missing); say(BAD, Component.translatable("rimtownqol.scan.missing", of == null ? missing.toString() : of.name(), Component.translatable("tc.aspect.help." + missing.serialized()))); }
        else if (since > SILENT) say(BAD, Component.translatable("rimtownqol.scan.silent"));
        return now;
    }

    private static void say(int c, Component t) { color = c; text = t; }

    private static void render(ScreenEvent.Render.Post event) {
        if (!known.isEmpty()) { aspects(event); return; }
        if (text == null) return;
        var g = event.getGuiGraphics();
        var font = Minecraft.getInstance().font;
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        int w = font.width(text), x = Math.max(4, Math.min(event.getMouseX(), g.guiWidth() - w - 4)), y = Math.max(4, event.getMouseY() - 30);
        g.fill(x - 3, y - 3, x + w + 3, y + 11, 0xE0100010);
        g.drawString(font, text, x, y, color, true);
        g.pose().popPose();
    }

    private static void aspects(ScreenEvent.Render.Post event) {
        var g = event.getGuiGraphics();
        var font = Minecraft.getInstance().font;
        int w = Math.min(known.size(), ROW) * CELL, h = (known.size() + ROW - 1) / ROW * CELL;
        int x = Math.max(4, Math.min(event.getMouseX(), g.guiWidth() - w - 4)), y = Math.max(4, event.getMouseY() - 20 - h);
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        g.fill(x - 3, y - 3, x + w + 2, y + h + 2, 0xE0100010);
        for (int i = 0; i < known.size(); i++) {
            int left = x + i % ROW * CELL, top = y + i / ROW * CELL;
            AspectGuiRender.blit(g, known.get(i).getKey(), left, top, 1);
            String amount = Integer.toString(known.get(i).getValue());
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.drawString(font, amount, left + 17 - font.width(amount), top + 9, 0xFFFFFFFF, true);
            g.pose().popPose();
        }
        g.pose().popPose();
    }

    private ScanStatus() {}
}
