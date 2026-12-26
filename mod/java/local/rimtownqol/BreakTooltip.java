package local.rimtownqol;

import com.mojang.datafixers.util.Either;
import dev.tc4port.thaumcraft.api.aspect.AspectQueryApi;
import dev.tc4port.thaumcraft.aspect.AspectCatalog;
import dev.tc4port.thaumcraft.client.AspectGuiRender;
import dev.tc4port.thaumcraft.client.DeconstructionTableScreen;
import dev.tc4port.thaumcraft.common.PlayerKnowledgeService;
import dev.tc4port.thaumcraft.common.ScannedObjectKnowledge;
import dev.tc4port.thaumcraft.common.TCClientConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Below an item's aspects: what a deconstruction table would make of it, and how likely. */
public final class BreakTooltip implements TooltipComponent, ClientTooltipComponent {
    private static final int CELL = 18, LINE = 10;
    /** While EMI's search asks for deconstruction, the odds are shown without a key as well. */
    public static volatile boolean searching;
    public final BreakOdds odds;
    private final Component title, chance;

    static void start(IEventBus bus) {
        bus.addListener((RegisterClientTooltipComponentFactoriesEvent e) -> e.register(BreakTooltip.class, t -> t));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (RenderTooltipEvent.GatherComponents e) -> {
            BreakTooltip tip = create(e.getItemStack());
            if (tip != null) e.getTooltipElements().add(Either.right(tip));
        });
    }

    /** Shown together with Thaumcraft's own aspects, and never for something not scanned yet. At the table no key is needed. */
    public static BreakTooltip create(ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        if (stack.isEmpty() || mc.player == null || mc.mouseHandler.isMouseGrabbed() || !PlusConfig.BREAK_ODDS.get()) return null;
        if (!searching && !(mc.screen instanceof DeconstructionTableScreen) && Screen.hasShiftDown() == TCClientConfig.showTags()) return null;
        if (!ScannedObjectKnowledge.hasScanned(mc.player, stack)) return null;
        var known = PlayerKnowledgeService.get(mc.player);
        if (!AspectQueryApi.item(stack).amounts().keySet().stream().allMatch(known::knowsAspect)) return null;
        BreakOdds odds = BreakOdds.of(stack);
        return odds.primals().isEmpty() ? null : new BreakTooltip(odds);
    }

    private BreakTooltip(BreakOdds odds) {
        this.odds = odds;
        title = Component.translatable("rimtownqol.break.total", odds.total()).withStyle(ChatFormatting.GRAY);
        Component success = Component.literal(BreakOdds.percent(odds.success())).withStyle(odds.success() >= .75 ? ChatFormatting.GREEN : odds.success() >= .25 ? ChatFormatting.YELLOW : ChatFormatting.RED);
        chance = (odds.primals().size() == 1
            ? Component.translatable("rimtownqol.break.one", success, AspectCatalog.tooltipName(odds.primals().getFirst().aspect()))
            : Component.translatable("rimtownqol.break.each", success, Component.literal(BreakOdds.percent(odds.each())).withStyle(ChatFormatting.WHITE))).withStyle(ChatFormatting.GRAY);
    }

    @Override public int getWidth(Font font) {
        return Math.max(odds.primals().size() * CELL, Math.max(font.width(title), font.width(chance)));
    }

    @Override public int getHeight() { return LINE + CELL + LINE + 2; }

    @Override public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        graphics.drawString(font, title, x, y + 1, -1);
        for (int i = 0; i < odds.primals().size(); i++) {
            var primal = odds.primals().get(i);
            AspectGuiRender.blit(graphics, primal.aspect(), x + i * CELL, y + LINE + 1, 1);
            String amount = Integer.toString(primal.amount());
            float scale = AspectGuiRender.amountScale(font.width(amount) + 2, CELL, .5F);
            graphics.pose().pushPose();
            graphics.pose().translate(x + i * CELL + 17, y + LINE + 18, 1);
            graphics.pose().scale(scale, scale, 1);
            int left = -font.width(amount), top = -9;
            for (int[] d : new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) graphics.drawString(font, amount, left + d[0], top + d[1], 0xFF000000, false);
            graphics.drawString(font, amount, left, top, -1, false);
            graphics.pose().popPose();
        }
        graphics.drawString(font, chance, x, y + LINE + CELL + 1, -1);
        graphics.flush();
    }
}
