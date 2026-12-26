package local.rimtownqol;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.tc4port.thaumcraft.api.aspect.AspectDefinition;
import dev.tc4port.thaumcraft.api.aspect.AspectId;
import dev.tc4port.thaumcraft.api.client.ResearchAspectScreen;
import dev.tc4port.thaumcraft.api.client.ResearchTableRendering;
import dev.tc4port.thaumcraft.api.research.ResearchKey;
import dev.tc4port.thaumcraft.api.research.ResearchTableApi;
import dev.tc4port.thaumcraft.api.research.ResearchTableLayout;
import dev.tc4port.thaumcraft.api.research.ResearchTableNote;
import dev.tc4port.thaumcraft.aspect.AspectCatalog;
import dev.tc4port.thaumcraft.block.entity.ResearchTableBlockEntity;
import dev.tc4port.thaumcraft.client.AspectGuiRender;
import dev.tc4port.thaumcraft.client.PlayerNotificationOverlay;
import dev.tc4port.thaumcraft.common.PlayerKnowledgeService;
import dev.tc4port.thaumcraft.common.ResearchDataService;
import dev.tc4port.thaumcraft.data.PlayerKnowledgeData;
import dev.tc4port.thaumcraft.menu.ResearchTableMenu;
import dev.tc4port.thaumcraft.registry.TCSounds;
import dev.tc4port.thaumcraft.api.ThaumcraftTags;
import dev.tc4port.thaumcraft.research.HexCoordinate;
import dev.tc4port.thaumcraft.research.ResearchCatalog;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import local.rimtownqol.TableLayout.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.lwjgl.glfw.GLFW;

/** Thaumcraft's research table in GT New Horizons' arrangement, with a note that can be zoomed. */
public final class PlusScreen extends AbstractContainerScreen<ResearchTableMenu> implements ResearchAspectScreen {
    /** EMI keeps its search bar and buttons in a strip along the bottom of every container screen. */
    static final int RESERVED = ModList.get().isLoaded("emi") ? 22 : 0;
    static final int MIN_WIDTH = TableLayout.WIDTH + 8, MIN_HEIGHT = TableLayout.HEIGHT + 4 + RESERVED;

    private static final ResourceLocation TABLE = ResourceLocation.fromNamespaceAndPath(RimTownQoL.ID, "textures/gui/research_table.png");
    private static final ResourceLocation PANEL = ResourceLocation.fromNamespaceAndPath("thaumcraft", "textures/gui/guiresearchtable2.png");
    private static final ResearchKey EXPERTISE = ResearchKey.parse("RESEARCHER1");
    private static final ResearchKey MASTERY = ResearchKey.parse("RESEARCHER2");
    private static final ResearchKey DUPLICATE = ResearchKey.parse("RESEARCHDUPE");
    private static final int HEX = 9, BATCH = 10, OUTSIDE = -10000;

    private final ResearchTableRendering rendering = new ResearchTableRendering();
    private final NoteView view = new NoteView(PlusConfig.ZOOM.get(), PlusConfig.FIT.get());
    private AspectSides sides;
    private long sidesGeneration;
    private TableLayout layout;
    private List<AspectId> aspects = List.of();
    private int scroll;
    private AspectId dragged;
    private boolean panning;
    private long copyReadyAt;

    public PlusScreen(ResearchTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = TableLayout.WIDTH;
        imageHeight = TableLayout.HEIGHT;
    }

    // ---- layout ----

    @Override
    protected void init() {
        super.init();
        topPos = Math.max(0, (height - RESERVED - imageHeight) / 2);
        menu.applyLayout(new ResearchTableLayout(TableLayout.TOOLS_X, TableLayout.SLOT_Y, TableLayout.NOTES_X, TableLayout.SLOT_Y,
                TableLayout.INVENTORY_X + 8, TableLayout.INVENTORY_Y + 7));
        relayout();
        view.area(layout.note);
    }

    private List<List<AspectId>> sortedSides() {
        PlayerKnowledgeData knowledge = pools();
        List<AspectId> known = knowledge.aspectPools().keySet().stream().filter(AspectCatalog.definitions()::containsKey)
                .sorted(Comparator.comparing(AspectId::serialized)).toList();
        if (PlusConfig.ORDER.get() == PlusConfig.Order.GTNH) {
            if (sides == null || sidesGeneration != AspectCatalog.generation()) {
                sidesGeneration = AspectCatalog.generation();
                Map<String, List<String>> components = new LinkedHashMap<>();
                AspectCatalog.definitions().forEach((id, definition) -> components.put(id.serialized(),
                        definition.compound() ? AspectCatalog.componentIds(definition).stream().map(AspectId::serialized).toList() : List.of()));
                sides = new AspectSides(components);
            }
            return List.of(pick(sides.left, known), pick(sides.right, known));
        }
        if (PlusConfig.ORDER.get() == PlusConfig.Order.AMOUNT) {
            known = known.stream().sorted(Comparator.<AspectId>comparingInt(a -> -knowledge.aspectPool(a))).toList();
        }
        int half = (known.size() + 1) / 2;
        return List.of(known.subList(0, half), known.subList(half, known.size()));
    }

    private static List<AspectId> pick(List<String> order, List<AspectId> known) {
        return known.stream().filter(a -> order.contains(a.serialized())).sorted(Comparator.comparingInt(a -> order.indexOf(a.serialized()))).toList();
    }

    /** Aspects can be discovered while the screen is open, so this also runs every tick. */
    private void relayout() {
        List<List<AspectId>> both = sortedSides();
        aspects = new ArrayList<>(both.get(0));
        aspects.addAll(both.get(1));
        layout = new TableLayout(leftPos, topPos, both.get(0).size(), both.get(1).size());
        scroll = Mth.clamp(scroll, 0, layout.maxScroll);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        relayout();
        if (dragged != null && total(dragged) <= 0) dragged = null;
    }

    @Override
    public void removed() {
        super.removed();
        PlusConfig.FIT.set(view.fitted());
        if (!view.fitted()) PlusConfig.ZOOM.set(view.zoom());
        PlusConfig.SPEC.save();
    }

    // ---- drawing ----

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {}

    private void table(GuiGraphics graphics, int x, int y, int u, int v, int w, int h) {
        graphics.blit(TABLE, leftPos + x, topPos + y, u, v, w, h, 342, 245);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        table(graphics, 0, 0, 0, 0, TableLayout.WIDTH, TableLayout.TABLE_HEIGHT);
        graphics.blit(PANEL, leftPos + TableLayout.INVENTORY_X, topPos + TableLayout.INVENTORY_Y, 0, 167, 176, 88);
        table(graphics, 111, 6, researched(EXPERTISE) ? 76 : 51, 220, 24, 24);
        ResearchTableNote note = menu.note();
        if (researched(DUPLICATE)) table(graphics, 207, 6, copyReady(note) ? 26 : 1, 220, 24, 24);

        PlayerKnowledgeData pools = pools();
        // Each number is five strings, sent to the graphics card one by one unless they are collected first.
        graphics.drawManaged(() -> {
            for (int i = 0; i < aspects.size(); i++) {
                Rect r = layout.aspect(i, scroll);
                if (r == null) continue;
                AspectId id = aspects.get(i);
                ResearchTableRendering.drawAspect(graphics, id, r.x(), r.y(), total(id) <= 0 ? 0.33F : 1, pools.aspectPool(id), menu.bonusAmount(id));
            }
        });
        scrollbar(graphics, layout.left);
        scrollbar(graphics, layout.right);

        Rect area = layout.note;
        if (note.research().isEmpty()) {
            var lines = font.split(Component.translatable("rimtownqol.empty"), area.w() - 20);
            for (int i = 0; i < lines.size(); i++) {
                graphics.drawCenteredString(font, lines.get(i), area.x() + area.w() / 2, area.y() + area.h() / 2 - 5 * lines.size() + 10 * i, 0xFFB9A58C);
            }
            return;
        }
        boolean inside = area.contains(mouseX, mouseY);
        graphics.enableScissor(area.x(), area.y(), area.x() + area.w(), area.y() + area.h());
        graphics.pose().pushPose();
        graphics.pose().translate(view.originX(), view.originY(), 0);
        graphics.pose().scale((float) view.zoom(), (float) view.zoom(), 1);
        rendering.renderNote(graphics, note, ResearchDataService.read(minecraft.player).aspectPools().keySet(), 0, 0,
                inside ? Mth.floor(view.noteX(mouseX)) : OUTSIDE, inside ? Mth.floor(view.noteY(mouseY)) : OUTSIDE);
        graphics.pose().popPose();
        graphics.disableScissor();
    }

    private void scrollbar(GuiGraphics graphics, Rect panel) {
        if (layout.maxScroll == 0) return;
        int size = Math.max(8, panel.h() * TableLayout.ROWS / (TableLayout.ROWS + layout.maxScroll));
        int x = panel.x() + panel.w() + 1, y = panel.y() + (panel.h() - size) * scroll / layout.maxScroll;
        graphics.fill(x, panel.y(), x + 2, panel.y() + panel.h(), 0x80000000);
        graphics.fill(x, y, x + 2, y + size, 0xFFB9A58C);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        PlayerNotificationOverlay.render(graphics);
        renderTooltip(graphics, mouseX, mouseY);
        if (dragged != null) {
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 300);
            AspectDefinition definition = AspectCatalog.get(dragged);
            ResearchTableRendering.drawPulsingOrb(graphics, mouseX - 8, mouseY - 8, definition == null ? 0xFFFFFF : definition.color());
            AspectGuiRender.blit(graphics, dragged, mouseX - 8, mouseY - 8, 1);
            graphics.pose().popPose();
        }
        ResearchTableNote note = menu.note();
        if (note.complete() && researched(DUPLICATE) && layout.copy.contains(mouseX, mouseY)) {
            duplicateCost(graphics, note, mouseX, mouseY);
        } else if (layout.hint.contains(mouseX, mouseY)) {
            List<Component> lines = new ArrayList<>(List.of(Component.translatable("rimtownqol.hint"), Component.translatable("rimtownqol.hint.drag"),
                    Component.translatable("rimtownqol.hint.right")));
            if (researched(EXPERTISE)) lines.add(Component.translatable("rimtownqol.hint.batch"));
            if (researched(MASTERY)) lines.add(Component.translatable("rimtownqol.hint.derive"));
            lines.add(Component.translatable("rimtownqol.hint.zoom"));
            graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
        }

        AspectHit hit = aspectUnderMouse(mouseX, mouseY);
        AspectId hovered = hit == null ? null : hit.aspect();
        if (hovered == null && dragged == null) {
            ResearchTableNote.Cell cell = cellAt(note, mouseX, mouseY);
            if (cell != null) hovered = cell.aspect().filter(pools()::knowsAspect).orElse(null);
        }
        if (hovered != null) {
            graphics.renderComponentTooltip(font, List.of(AspectCatalog.name(hovered), AspectCatalog.description(hovered)), mouseX, mouseY - 8);
            AspectDefinition definition = AspectCatalog.get(hovered);
            if (definition != null && definition.compound() && researched(EXPERTISE)) {
                List<AspectId> parts = AspectCatalog.componentIds(definition);
                graphics.pose().pushPose();
                graphics.pose().translate(0, 0, 400);
                graphics.fill(mouseX + 6, mouseY + 10, mouseX + 44, mouseY + 30, 0xE0100010);
                AspectGuiRender.blit(graphics, parts.get(0), mouseX + 8, mouseY + 12, 1);
                AspectGuiRender.blit(graphics, parts.get(1), mouseX + 26, mouseY + 12, 1);
                graphics.pose().popPose();
            }
        } else if (dragged == null && note.research().isPresent() && !note.complete() && outOfInk()) {
            List<Component> lines = List.of(Component.translatable("tile.researchtable.noink.0"), Component.translatable("tile.researchtable.noink.1"));
            int w = lines.stream().mapToInt(font::width).max().orElse(0);
            graphics.renderComponentTooltip(font, lines, layout.note.x() + (layout.note.w() - w) / 2 - 12, layout.note.y() + layout.note.h() / 2 + 6);
        }
    }

    private void duplicateCost(GuiGraphics graphics, ResearchTableNote note, int mouseX, int mouseY) {
        var research = ResearchCatalog.get(note.research().orElseThrow());
        if (research == null) return;
        List<Map.Entry<AspectId, Integer>> costs = new ArrayList<>(research.aspects().entrySet());
        costs.sort(Map.Entry.comparingByKey());
        Component text = Component.translatable("tc.research.copy");
        int w = Math.max(font.width(text), 48 + costs.size() * 18) + 8;
        int x = Mth.clamp(mouseX - w / 2, 2, Math.max(2, width - w - 2)), y = mouseY - 42;
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 400);
        graphics.fill(x, y, x + w, y + 34, 0xF0100010);
        graphics.drawString(font, text, x + 4, y + 4, -1);
        graphics.blit(PANEL, x + 2, y + 15, 184, 224, 48, 16);
        for (int i = 0; i < costs.size(); i++) {
            int amount = (int) Math.min(Integer.MAX_VALUE, ResearchTableBlockEntity.copyAspectCost(costs.get(i).getValue(), note.copies()));
            ResearchTableRendering.drawAspect(graphics, costs.get(i).getKey(), x + 52 + i * 18, y + 15, 1, amount, 0);
        }
        graphics.pose().popPose();
    }

    // ---- input ----

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (dragged != null) {
            if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) use(dragged, x, y);
            return true;
        }
        if (menu.getCarried().isEmpty() && clicked(x, y, button)) return true;
        return super.mouseClicked(x, y, button);
    }

    private boolean clicked(double x, double y, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return false;
        ResearchTableNote note = menu.note();
        if (layout.copy.contains(x, y) && researched(DUPLICATE)) {
            if (copyReady(note)) {
                copyReadyAt = System.nanoTime() + 500_000_000L;
                ResearchTableApi.requestDuplicate(menu.tablePosition());
                play(TCSounds.CAMERA_CLACK, 0.4F, 1);
            }
            return true;
        }
        int index = layout.aspectAt(x, y, scroll);
        if (index >= 0) {
            AspectId aspect = aspects.get(index);
            if (hasShiftDown()) {
                AspectDefinition definition = AspectCatalog.get(aspect);
                if (definition != null && definition.compound() && researched(MASTERY)) {
                    List<AspectId> parts = AspectCatalog.componentIds(definition);
                    combine(parts.get(0), parts.get(1));
                }
            } else if (total(aspect) > 0) {
                dragged = aspect;
                play(TCSounds.HHOFF, 0.2F, pitch());
            }
            return true;
        }
        if (layout.note.contains(x, y)) {
            ResearchTableNote.Cell cell = cellAt(note, x, y);
            if (cell != null && cell.kind() == ResearchTableNote.Kind.PLACED && !note.complete()) {
                ResearchTableApi.requestEraseAspect(menu.tablePosition(), cell.q(), cell.r());
                play(TCSounds.HHON, 0.3F, 1);
                return play(TCSounds.ERASE, 0.2F, pitch());
            }
            panning = true;
            return true;
        }
        return false;
    }

    /** Writes the aspect into the hex, or combines it with the listed aspect, under the pointer. */
    private void use(AspectId aspect, double x, double y) {
        if (total(aspect) <= 0) return;
        ResearchTableNote.Cell cell = cellAt(menu.note(), x, y);
        if (cell != null) {
            if (cell.kind() != ResearchTableNote.Kind.BLANK) return;
            ResearchTableApi.requestPlaceAspect(menu.tablePosition(), cell.q(), cell.r(), aspect);
            play(TCSounds.HHON, 0.3F, 1);
            play(TCSounds.WRITE, 0.2F, 1);
            return;
        }
        int index = layout.aspectAt(x, y, scroll);
        if (index >= 0 && !aspects.get(index).equals(aspect)) combine(aspect, aspects.get(index));
    }

    /** The table uses both aspects up even when they make nothing, so a batch is only sent for a pair that does. */
    private void combine(AspectId a, AspectId b) {
        int most = a.equals(b) ? total(a) / 2 : Math.min(total(a), total(b));
        boolean batch = hasControlDown() && researched(EXPERTISE) && AspectCatalog.combination(a, b).isPresent();
        int count = Math.min(most, batch ? BATCH : 1);
        if (count <= 0) return;
        for (int i = 0; i < count; i++) ResearchTableApi.requestCombine(menu.tablePosition(), a, b);
        play(TCSounds.HHON, 0.3F, 1);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (panning) {
            view.pan(dx, dy);
            return true;
        }
        return dragged != null || super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (dragged != null) {
            if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                AspectId aspect = dragged;
                dragged = null;
                use(aspect, x, y);
            }
            return true;
        }
        if (panning && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            panning = false;
            return true;
        }
        return super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        int direction = (int) Math.signum(scrollY);
        if (direction != 0 && !hasControlDown()) { // with Ctrl, ScreenScale resizes the whole screen
            if (layout.note.contains(x, y)) {
                view.step(direction, x, y);
                return true;
            }
            if (layout.left.contains(x, y) || layout.right.contains(x, y)) {
                scroll = Mth.clamp(scroll - direction, 0, layout.maxScroll);
                return true;
            }
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        double x = layout.note.x() + layout.note.w() / 2.0, y = layout.note.y() + layout.note.h() / 2.0;
        switch (key) {
            case GLFW.GLFW_KEY_EQUAL, GLFW.GLFW_KEY_KP_ADD -> view.step(1, x, y);
            case GLFW.GLFW_KEY_MINUS, GLFW.GLFW_KEY_KP_SUBTRACT -> view.step(-1, x, y);
            case GLFW.GLFW_KEY_0, GLFW.GLFW_KEY_KP_0 -> view.fit();
            default -> {
                return super.keyPressed(key, scan, modifiers);
            }
        }
        return true;
    }

    // ---- queries ----

    @Override
    public AspectHit aspectUnderMouse(double x, double y) {
        int index = layout.aspectAt(x, y, scroll);
        if (index < 0) return null;
        Rect r = layout.aspect(index, scroll);
        return new AspectHit(aspects.get(index), r.x(), r.y(), r.w(), r.h());
    }

    private ResearchTableNote.Cell cellAt(ResearchTableNote note, double x, double y) {
        if (note.research().isEmpty() || !layout.note.contains(x, y)) return null;
        HexCoordinate hex = HexCoordinate.fromPixel(view.noteX(x), view.noteY(y), HEX);
        for (ResearchTableNote.Cell cell : note.cells()) {
            if (cell.q() == hex.q() && cell.r() == hex.r()) return cell;
        }
        return null;
    }

    private boolean copyReady(ResearchTableNote note) {
        if (!note.complete() || note.research().isEmpty() || System.nanoTime() < copyReadyAt) return false;
        var research = ResearchCatalog.get(note.research().get());
        PlayerKnowledgeData pools = pools();
        return research != null && carries(ThaumcraftTags.RESEARCH_NOTE_COPY_PAPER) && carries(ThaumcraftTags.RESEARCH_NOTE_COPY_INK)
                && research.aspects().entrySet().stream().allMatch(cost ->
                        pools.aspectPool(cost.getKey()) >= ResearchTableBlockEntity.copyAspectCost(cost.getValue(), note.copies()));
    }

    private boolean carries(TagKey<Item> tag) {
        return minecraft.player.getInventory().items.stream().anyMatch(stack -> stack.is(tag));
    }

    private boolean outOfInk() {
        ItemStack tools = menu.getSlot(0).getItem();
        return tools.isEmpty() || tools.getDamageValue() >= tools.getMaxDamage();
    }

    private int total(AspectId aspect) {
        return pools().aspectPool(aspect) + menu.bonusAmount(aspect);
    }

    private PlayerKnowledgeData pools() {
        return PlayerKnowledgeService.get(minecraft.player);
    }

    private boolean researched(ResearchKey key) {
        return ResearchDataService.read(minecraft.player).hasCompletedResearch(key);
    }

    private boolean play(Supplier<SoundEvent> sound, float volume, float pitch) {
        minecraft.player.playSound(sound.get(), volume, pitch);
        return true;
    }

    private float pitch() {
        return 1 + minecraft.level.random.nextFloat() * 0.1F;
    }
}
