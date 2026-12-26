package local.rimtownqol.emi;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.screen.RecipeScreen;
import dev.emi.emi.screen.RecipeTab;
import local.rimtownqol.Feature;
import java.nio.file.*;
import java.util.*;
import local.rimtownqol.TabOrder;
import local.rimtownqol.mixin.RecipeTabsAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Lets the player drag EMI's recipe tabs around. The order is kept in config/rimtownqol-emi-tabs.json. */
public final class RecipeTabs {
    private static final int TAB = 24, START = 5, TURN = 600;
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("rimtownqol-emi-tabs.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static List<String> saved;
    private static RecipeTab held;
    private static boolean dragging;
    private static double fromX, fromY;
    private static long edgeSince;

    public static void start() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, RecipeTabs::pressed);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, RecipeTabs::dragged);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, RecipeTabs::released);
        NeoForge.EVENT_BUS.addListener(RecipeTabs::render);
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Closing e) -> { held = null; dragging = false; });
    }

    private static List<String> saved() {
        if (saved == null) {
            saved = List.of();
            try {
                if (Files.exists(FILE)) { String[] ids = GSON.fromJson(Files.readString(FILE), String[].class); if (ids != null) saved = Arrays.stream(ids).filter(Objects::nonNull).toList(); }
            } catch (Exception e) { LogUtils.getLogger().error("Could not read {}", FILE, e); }
        }
        return saved;
    }

    private static void save(List<String> order) {
        saved = List.copyOf(order);
        try {
            if (order.isEmpty()) Files.deleteIfExists(FILE); else Files.writeString(FILE, GSON.toJson(order));
        } catch (Exception e) { LogUtils.getLogger().error("Could not write {}", FILE, e); }
    }

    private static String id(EmiRecipeCategory category) { return category.getId().toString(); }

    private static List<String> order() {
        return TabOrder.merge(saved(), EmiApi.getRecipeManager().getCategories().stream().map(RecipeTabs::id).toList());
    }

    private static Map<String, Integer> places(List<String> order) {
        Map<String, Integer> places = new HashMap<>();
        for (String id : order) places.put(id, places.size());
        return places;
    }

    public static List<Map.Entry<EmiRecipeCategory, List<EmiRecipe>>> sorted(List<Map.Entry<EmiRecipeCategory, List<EmiRecipe>>> tabs) {
        if (!Feature.TAB_ORDER.on() || saved().isEmpty()) return tabs;
        var places = places(order());
        return tabs.stream().sorted(Comparator.comparingInt(e -> places.getOrDefault(id(e.getKey()), Integer.MAX_VALUE))).toList();
    }

    public static List<ClientTooltipComponent> hint(List<ClientTooltipComponent> lines) {
        if (!Feature.TAB_ORDER.on()) return lines;
        if (dragging) return List.of();
        List<ClientTooltipComponent> all = new ArrayList<>(lines);
        for (String key : new String[]{"rimtownqol.tabs.move", "rimtownqol.tabs.more"})
            all.add(ClientTooltipComponent.create(Component.translatable(key).withStyle(ChatFormatting.GRAY).getVisualOrderText()));
        return all;
    }

    private static void pressed(ScreenEvent.MouseButtonPressed.Pre e) {
        held = null;
        dragging = false;
        if (!Feature.TAB_ORDER.on() || !(e.getScreen() instanceof RecipeScreen screen)) return;
        RecipeTab tab = screen.getTabAt((int) e.getMouseX(), (int) e.getMouseY());
        if (tab == null) return;
        if (e.getButton() == 0) { held = tab; fromX = e.getMouseX(); fromY = e.getMouseY(); } // EMI still opens the tab
        if (e.getButton() != 1) return;
        String id = id(tab.category);
        List<String> order = order();
        apply(screen, Screen.hasControlDown() ? List.of() : TabOrder.before(order, id, Screen.hasShiftDown() ? order.getFirst() : null));
        e.setCanceled(true);
    }

    private static void dragged(ScreenEvent.MouseDragged.Pre e) {
        if (held == null || !(e.getScreen() instanceof RecipeScreen)) return;
        if (!dragging && Math.hypot(e.getMouseX() - fromX, e.getMouseY() - fromY) >= START) { dragging = true; edgeSince = 0; }
        e.setCanceled(true);
    }

    private static void released(ScreenEvent.MouseButtonReleased.Pre e) {
        RecipeTab tab = held;
        boolean drop = dragging;
        held = null;
        dragging = false;
        if (tab == null || !drop || !(e.getScreen() instanceof RecipeScreen screen)) return;
        List<RecipeTab> tabs = ((RecipeTabsAccessor) screen).rimtownqol$tabs();
        int gap = gap(screen, e.getMouseX());
        // Next to the tab it was dropped at, so hidden tabs in between keep their places.
        if (gap < tabs.size()) apply(screen, TabOrder.before(order(), id(tab.category), id(tabs.get(gap).category)));
        else if (gap > 0) apply(screen, TabOrder.after(order(), id(tab.category), id(tabs.get(gap - 1).category)));
        e.setCanceled(true);
    }

    private static int left(RecipeTabsAccessor at) { return at.rimtownqol$x() + at.rimtownqol$tabOff() + 16; }

    /** Index of the tab in front of which the mouse is. */
    private static int gap(RecipeScreen screen, double mouseX) {
        var at = (RecipeTabsAccessor) screen;
        int first = at.rimtownqol$tabPage() * at.rimtownqol$tabPageSize(), shown = Math.min(at.rimtownqol$tabPageSize(), at.rimtownqol$tabs().size() - first);
        return first + Math.clamp(Math.round((mouseX - left(at)) / TAB), 0, shown);
    }

    /** Saves the order and puts the tabs of the open screen in it, leaving the opened recipe alone. */
    private static void apply(RecipeScreen screen, List<String> order) {
        save(order);
        var at = (RecipeTabsAccessor) screen;
        List<RecipeTab> tabs = at.rimtownqol$tabs();
        if (tabs.isEmpty()) return;
        RecipeTab open = tabs.get(at.rimtownqol$tab());
        var places = places(order());
        tabs.sort(Comparator.comparingInt(t -> places.getOrDefault(id(t.category), Integer.MAX_VALUE)));
        at.rimtownqol$tab(tabs.indexOf(open));
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
    }

    private static void render(ScreenEvent.Render.Post e) {
        if (!dragging || !(e.getScreen() instanceof RecipeScreen screen)) return;
        var at = (RecipeTabsAccessor) screen;
        int left = left(at), size = at.rimtownqol$tabPageSize(), pages = (at.rimtownqol$tabs().size() - 1) / size + 1;
        // Held at either end, the next group of tabs comes up.
        int turn = e.getMouseX() < left - 2 ? -1 : e.getMouseX() > left + size * TAB + 2 ? 1 : 0;
        long now = Util.getMillis();
        if (turn == 0 || at.rimtownqol$tabPage() + turn < 0 || at.rimtownqol$tabPage() + turn >= pages) edgeSince = 0;
        else if (edgeSince == 0) edgeSince = now;
        else if (now - edgeSince > TURN) { edgeSince = now; screen.setPage(at.rimtownqol$tabPage() + turn, at.rimtownqol$tab(), at.rimtownqol$page()); }
        var g = e.getGuiGraphics();
        int line = left(at) + (gap(screen, e.getMouseX()) - at.rimtownqol$tabPage() * size) * TAB, y = at.rimtownqol$y();
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        g.fill(line - 1, y - 26, line + 1, y, 0xFF55FFFF);
        held.category.render(g, e.getMouseX() - 8, e.getMouseY() - 8, e.getPartialTick());
        g.pose().popPose();
    }

    private RecipeTabs() {}
}
