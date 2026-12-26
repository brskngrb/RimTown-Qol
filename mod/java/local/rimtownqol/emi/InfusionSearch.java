package local.rimtownqol.emi;

import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.search.EmiSearch;
import dev.emi.emi.search.Query;
import dev.tc4port.thaumcraft.api.aspect.AspectId;
import dev.tc4port.thaumcraft.aspect.AspectCatalog;
import dev.tc4port.thaumcraft.recipe.InfusionRecipe;
import java.util.ArrayList;
import local.rimtownqol.Feature;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * "'ordo14 per10" in EMI's search: what to melt down for that much essentia, the best suited first. "'" and an item's name
 * takes the amounts from that item's infusion. Only items the player has scanned. Runs on EMI's search thread.
 */
public final class InfusionSearch {
    /** Essentia already taken out of something, in forms that are no use as a source. */
    private static final Set<String> ESSENTIA = Set.of("thaumcraft:crystal_essence", "thaumcraft:essence_phial");
    /** What the search on screen asks for; null when it has no such word. */
    private static volatile Plan shown;

    /** What an infusion needs; the title is the item it makes, if that was asked for. */
    record Plan(Component title, Map<AspectId, Integer> need) {
        /** How well an item suits: how much of each aspect one of it covers, less what would go to waste. 0 if not at all. */
        double score(Map<AspectId, Integer> has) {
            double covered = 0;
            int useful = 0, total = 0;
            for (int amount : has.values()) total += amount;
            for (var n : need.entrySet()) {
                int amount = has.getOrDefault(n.getKey(), 0);
                useful += amount;
                covered += Math.min(1, amount / (double) n.getValue());
            }
            return total <= 1 ? 0 : covered / need.size() * useful / total;
        }
    }

    public static final class Word extends Query {
        private final Plan plan;
        private final boolean blank;
        private final BreakSearch.Known known = new BreakSearch.Known();

        public Word(String word) {
            String phrase = InfusionWords.phrase(word);
            blank = phrase.isEmpty();
            plan = plan(phrase);
        }

        @Override public boolean matches(EmiStack stack) {
            return blank || plan != null && plan.score(has(known, stack)) > 0;
        }
    }

    /** Equipment and rare things come after ordinary materials, however well they would suit. */
    private static boolean precious(ItemStack item) {
        return item.getMaxStackSize() == 1 || item.getRarity().ordinal() >= Rarity.RARE.ordinal();
    }

    private static Map<AspectId, Integer> has(BreakSearch.Known known, EmiStack stack) {
        ItemStack item = stack.getItemStack();
        return item.getItem() instanceof SpawnEggItem || ESSENTIA.contains(BuiltInRegistries.ITEM.getKey(item.getItem()).toString()) ? Map.of() : known.aspects(item);
    }

    private static Plan asked(String search) {
        if (!Feature.INFUSION_SEARCH.on()) return null;
        Matcher words = EmiSearch.TOKENS.matcher(InfusionWords.join(search));
        while (words.find()) if (InfusionWords.is(words.group())) return plan(InfusionWords.phrase(words.group()));
        return null;
    }

    public static void begin(String search) {
        shown = asked(search);
    }

    public static List<EmiIngredient> sort(String search, List<EmiIngredient> found) {
        Plan plan = asked(search);
        if (plan == null) return found;
        record Ranked(EmiIngredient stack, boolean precious, double score) {}
        BreakSearch.Known known = new BreakSearch.Known();
        return found.stream().map(s -> new Ranked(s, precious(s.getEmiStacks().get(0).getItemStack()), plan.score(has(known, s.getEmiStacks().get(0)))))
            .sorted(Comparator.comparing(Ranked::precious).thenComparing(Comparator.comparingDouble(Ranked::score).reversed())).map(Ranked::stack).toList();
    }

    static Plan plan(String phrase) {
        if (phrase.isEmpty()) return null;
        Map<AspectId, Integer> need = new LinkedHashMap<>();
        for (var pair : InfusionWords.pairs(phrase)) {
            AspectId aspect = aspect(pair.name());
            if (aspect == null) { need.clear(); break; }
            need.merge(aspect, pair.amount(), Integer::sum);
        }
        return need.isEmpty() ? recipe(phrase) : new Plan(null, need);
    }

    /** Every infusion and aspect by its names, in the player's language and in English. */
    private record Named(List<String> names, Plan plan) {}
    private record Index(Object level, int recipes, String language, List<Named> infusions, Map<AspectId, List<String>> aspects) {}
    private static Index index;

    private static synchronized Index index() {
        Minecraft mc = Minecraft.getInstance();
        var level = mc.level;
        if (level == null) return null;
        var recipes = level.getRecipeManager().getRecipes();
        String language = mc.getLanguageManager().getSelected();
        if (index != null && index.level() == level && index.recipes() == recipes.size() && index.language().equals(language)) return index;
        // Only needed while the names are collected; it holds every text of every mod.
        Language english = ClientLanguage.loadFrom(mc.getResourceManager(), List.of("en_us"), false);
        // Those that only alter an item share its name with the one that makes it, so they go last.
        List<Named> infusions = new ArrayList<>(), altering = new ArrayList<>();
        for (var holder : recipes) if (holder.value() instanceof InfusionRecipe recipe) {
            try {
                ItemStack result = recipe.result();
                Map<AspectId, Integer> need = recipe.aspects();
                boolean alters = result.isEmpty();
                if (alters) {
                    // Changes the item in the middle rather than making a new one.
                    var example = recipe.previewVariants(level).stream().findFirst().orElse(null);
                    if (example == null) continue;
                    result = example.output();
                    need = example.aspects().amounts();
                }
                if (result.isEmpty() || need.isEmpty()) continue;
                Component name = result.getHoverName();
                (alters ? altering : infusions).add(new Named(List.of(name.getString(), english(english, name), english.getOrDefault(result.getDescriptionId()),
                    BuiltInRegistries.ITEM.getKey(result.getItem()).getPath()), new Plan(name, Map.copyOf(need))));
            } catch (RuntimeException e) {
                LogUtils.getLogger().debug("No names for infusion {}", holder.id(), e);
            }
        }
        infusions.addAll(altering);
        Map<AspectId, List<String>> aspects = new LinkedHashMap<>();
        for (AspectId id : AspectCatalog.definitions().keySet()) {
            List<String> names = new ArrayList<>(BreakSearch.names(id));
            for (String part : english(english, AspectCatalog.description(id)).split("[,;/]")) if (!part.isBlank()) names.add(part.strip());
            aspects.put(id, names);
        }
        return index = new Index(level, recipes.size(), language, infusions, aspects);
    }

    private static String english(Language english, Component text) {
        return text.getContents() instanceof TranslatableContents t ? english.getOrDefault(t.getKey(), text.getString()) : text.getString();
    }

    /** One aspect by any of its names. When only the start is typed primal ones go first, so "per" is Perditio. */
    private static AspectId aspect(String typed) {
        Index index = index();
        if (index == null) return null;
        AspectId best = null;
        int closest = InfusionWords.NONE;
        for (var entry : index.aspects().entrySet()) for (String name : entry.getValue()) {
            int d = InfusionWords.distance(typed, name);
            if (d == InfusionWords.NONE) continue;
            if (d > 0) d = d / 1000 * 1000 + (AspectCatalog.definitions().get(entry.getKey()).primal() ? 0 : 500) + d % 1000 / 2;
            if (d < closest) { closest = d; best = entry.getKey(); }
        }
        return best;
    }

    /** The infusion making the item whose name is closest. */
    private static Plan recipe(String typed) {
        Index index = index();
        if (index == null) return null;
        Plan best = null;
        int closest = InfusionWords.NONE;
        for (Named infusion : index.infusions()) for (String name : infusion.names()) {
            int d = InfusionWords.distance(typed, name);
            if (d < closest) { closest = d; best = infusion.plan(); }
        }
        return best;
    }

    /** While such a search is on screen, an item tells how much of the need it covers. */
    public static void start() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (RenderTooltipEvent.GatherComponents e) -> {
            Plan plan = shown;
            if (plan == null || e.getItemStack().isEmpty()) return;
            var has = has(new BreakSearch.Known(), EmiStack.of(e.getItemStack()));
            if (plan.score(has) <= 0) return;
            for (Component line : lines(plan, has)) e.getTooltipElements().add(Either.left(line));
        });
    }

    static List<Component> lines(Plan plan, Map<AspectId, Integer> has) {
        List<Component> lines = new ArrayList<>();
        lines.add((plan.title() == null ? Component.translatable("rimtownqol.infusion.need") : Component.translatable("rimtownqol.infusion.need_for", plan.title())).withStyle(ChatFormatting.GRAY));
        int spare = has.values().stream().mapToInt(Integer::intValue).sum();
        for (var n : plan.need().entrySet().stream().sorted(Map.Entry.<AspectId, Integer>comparingByValue().reversed()).toList()) {
            int one = has.getOrDefault(n.getKey(), 0), count = one == 0 ? 0 : (n.getValue() + one - 1) / one;
            spare -= one;
            Component name = AspectCatalog.tooltipName(n.getKey());
            lines.add(one == 0 ? Component.translatable("rimtownqol.infusion.none", name, n.getValue()).withStyle(ChatFormatting.DARK_GRAY)
                : Component.translatable("rimtownqol.infusion.some", name, n.getValue(), one, count).withStyle(ChatFormatting.WHITE));
        }
        if (spare > 0) lines.add(Component.translatable("rimtownqol.infusion.spare", spare).withStyle(ChatFormatting.DARK_GRAY));
        return lines;
    }

    private InfusionSearch() {}
}
