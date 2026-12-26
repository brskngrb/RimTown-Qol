package local.rimtownqol.emi;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.Widget;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.emi.emi.jemi.JemiPlugin;
import dev.emi.emi.jemi.JemiRecipe;
import dev.emi.emi.jemi.JemiUtil;
import dev.emi.emi.jemi.impl.JemiRecipeLayoutBuilder;
import dev.emi.emi.jemi.impl.JemiRecipeSlot;
import dev.emi.emi.jemi.impl.JemiRecipeSlotBuilder;
import dev.emi.emi.jemi.widget.JemiSlotWidget;
import dev.emi.emi.jemi.widget.JemiTankWidget;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

/**
 * JEI pages built on its scroll grid (tags, Chipped's workbench, Thaumcraft's aspect sources). EMI's JEI bridge only
 * stubs that grid out, so every slot is drawn at (0, 0). This lays the same slots out in a real scrolling grid.
 */
public final class ScrollGridPage {
    private static final int COLUMNS = 7, ROWS = 5, CELL = 18, TEXT = 0xFF505050;
    private static Grid hovered;
    private static long hoveredAt;

    static {
        NeoForge.EVENT_BUS.addListener((ScreenEvent.MouseScrolled.Pre e) -> {
            if (hovered != null && Util.getMillis() - hoveredAt < 250 && hovered.maxScroll > 0) {
                hovered.scrollTo(hovered.scroll - (int) Math.signum(e.getScrollDeltaY()));
                e.setCanceled(true);
            }
        });
    }

    /** What to put above the grid; slots of the grid role go into the grid, any other slot stays on top. */
    private record Header(RecipeIngredientRole grid, boolean slotCentered, List<? extends FormattedText> lines, List<Integer> colors) {}

    private static Header header(JemiRecipe<?> page) {
        return switch (page.category.getClass().getName()) {
            case "mezz.jei.library.plugins.jei.tags.TagInfoRecipeCategory" -> Tags.header(page.recipe);
            case "earth.terrarium.chipped.common.compat.jei.WorkbenchCategory" -> new Header(RecipeIngredientRole.OUTPUT, true, List.of(), List.of());
            case "dev.tc4port.thaumcraft.compat.jei.AspectSourceRecipeCategory" -> Aspects.header(page.recipe);
            default -> null;
        };
    }

    /** Own classes, so that a missing mod is only looked up when its page is shown. */
    private static final class Aspects {
        static Header header(Object recipe) {
            var aspect = ((dev.tc4port.thaumcraft.compat.jei.AspectSourceJeiRecipe) recipe).aspect();
            return new Header(RecipeIngredientRole.INPUT, false, List.of(dev.tc4port.thaumcraft.aspect.AspectCatalog.name(aspect), dev.tc4port.thaumcraft.aspect.AspectCatalog.description(aspect)), List.of(TEXT, TEXT));
        }
    }

    private static final class Tags {
        static Header header(Object recipe) {
            var tag = ((mezz.jei.library.plugins.jei.tags.ITagInfoRecipe) recipe).getTag();
            String id = tag.location().toString();
            return new Header(RecipeIngredientRole.RENDER_ONLY, false, List.of(Component.translatableWithFallback(net.neoforged.neoforge.common.Tags.getTagTranslationKey(tag), "#" + id), Component.literal(id)), List.of(TEXT, 0xFF7F7F7F));
        }
    }

    /** Returns false, with nothing added, for pages that have no scroll grid. */
    public static <T> boolean add(JemiRecipe<T> page, WidgetHolder widgets) {
        Header header = header(page);
        if (header == null) return false;
        JemiRecipeLayoutBuilder builder = new JemiRecipeLayoutBuilder();
        page.category.setRecipe(builder, page.recipe, JemiPlugin.runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup());
        List<SlotWidget> gridSlots = new ArrayList<>();
        SlotWidget lone = null;
        int width = page.getDisplayWidth(), gridWidth = COLUMNS * CELL + 8;
        int left = Math.max(0, (width - gridWidth) / 2), top = page.getDisplayHeight() - ROWS * CELL;
        for (JemiRecipeSlotBuilder slot : builder.slots) {
            slot.acceptor.coerceStacks(slot.tooltipCallback, slot.renderers);
            boolean inGrid = slot.acceptor.role == header.grid;
            slot.setPosition(inGrid ? 1 : header.slotCentered ? (width - CELL) / 2 + 1 : left + 1, 1);
            if (inGrid) slot.setStandardSlotBackground();
            JemiRecipeSlot built = new JemiRecipeSlot(slot);
            boolean fluid = built.tankInfo != null && !built.getIngredients(JemiUtil.getFluidType()).toList().isEmpty();
            SlotWidget widget = fluid ? new JemiTankWidget(built, page) : new JemiSlotWidget(built, page);
            if (inGrid) gridSlots.add(widget);
            else lone = widget;
        }

        // Everything above can fail on an unexpected EMI version; nothing has been added to the page until here.
        IDrawable background = page.category.getBackground();
        if (background != null) widgets.addDrawable(0, 0, width, page.getDisplayHeight(), (g, x, y, delta) -> background.draw(g));
        if (lone != null) widgets.add(lone);
        Font font = Minecraft.getInstance().font;
        int textX = lone == null ? 0 : left + 22, textWidth = width - textX;
        List<FormattedCharSequence> lines = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        for (int i = 0; i < header.lines.size(); i++) {
            FormattedText text = header.lines.get(i);
            if (lone == null && font.width(text) > textWidth) text = FormattedText.of(font.substrByWidth(text, textWidth - font.width("...")).getString() + "...");
            for (FormattedCharSequence line : font.split(text, textWidth)) {
                lines.add(line);
                colors.add(header.colors.get(i));
            }
        }
        int shown = Math.min(2, lines.size());
        for (int i = 0; i < shown; i++) {
            FormattedCharSequence line = lines.get(i);
            widgets.addText(line, textX + (textWidth - font.width(line)) / 2, (20 - shown * 9) / 2 + i * 9, colors.get(i), false);
        }
        if (shown > 0) widgets.addTooltipText(header.lines.stream().map(t -> (Component) Component.literal(t.getString())).toList(), textX, 0, textWidth, 19);
        Grid grid = new Grid(gridSlots, left, top);
        widgets.add(grid);
        for (int i = 0; i < COLUMNS * ROWS && i < gridSlots.size(); i++) widgets.add(new Cell(grid, i));
        return true;
    }

    /** Scroll state and scroll bar; hit area is the bar only, so it never covers the slots. */
    private static final class Grid extends Widget {
        final List<SlotWidget> sources;
        final int x, y, maxScroll;
        int scroll;
        private boolean dragging;

        Grid(List<SlotWidget> sources, int x, int y) {
            this.sources = sources;
            this.x = x;
            this.y = y;
            maxScroll = Math.max(0, (sources.size() + COLUMNS - 1) / COLUMNS - ROWS);
        }

        void scrollTo(int row) {
            scroll = Math.clamp(row, 0, maxScroll);
        }

        @Override
        public Bounds getBounds() {
            return new Bounds(x + COLUMNS * CELL + 1, y, 7, ROWS * CELL);
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
            if (new Bounds(x, y, COLUMNS * CELL + 8, ROWS * CELL).contains(mouseX, mouseY)) {
                hovered = this;
                hoveredAt = Util.getMillis();
            }
            if (maxScroll == 0) return;
            int track = ROWS * CELL, knob = Math.max(10, track * ROWS / (ROWS + maxScroll));
            if (dragging) {
                dragging = GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
                scrollTo(Math.round((mouseY - y - knob / 2F) * maxScroll / (track - knob)));
            }
            int barX = x + COLUMNS * CELL + 2, knobY = y + (track - knob) * scroll / maxScroll;
            g.fill(barX, y, barX + 5, y + track, 0xFF8B8B8B);
            g.fill(barX, knobY, barX + 5, knobY + knob, 0xFF373737);
            g.fill(barX, knobY, barX + 4, knobY + knob - 1, 0xFFE8E8E8);
        }

        @Override
        public boolean mouseClicked(int mouseX, int mouseY, int button) {
            return dragging = button == GLFW.GLFW_MOUSE_BUTTON_LEFT && maxScroll > 0;
        }
    }

    /** One fixed place in the grid, showing whichever source is scrolled into it. */
    private static final class Cell extends SlotWidget {
        private final Grid grid;
        private final int place;

        Cell(Grid grid, int place) {
            super(EmiStack.EMPTY, grid.x + place % COLUMNS * CELL, grid.y + place / COLUMNS * CELL);
            this.grid = grid;
            this.place = place;
        }

        private SlotWidget source() {
            int index = place + grid.scroll * COLUMNS;
            return index < grid.sources.size() ? grid.sources.get(index) : null;
        }

        @Override
        public EmiIngredient getStack() {
            SlotWidget source = source();
            return source == null ? EmiStack.EMPTY : source.getStack();
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
            SlotWidget source = source();
            if (source == null) return;
            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            source.render(g, mouseX - x, mouseY - y, delta);
            g.pose().popPose();
        }

        @Override
        public List<ClientTooltipComponent> getTooltip(int mouseX, int mouseY) {
            SlotWidget source = source();
            return source == null ? List.of() : source.getTooltip(mouseX - x, mouseY - y);
        }
    }

    private ScrollGridPage() {}
}
