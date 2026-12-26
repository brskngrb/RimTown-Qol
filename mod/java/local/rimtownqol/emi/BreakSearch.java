package local.rimtownqol.emi;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.search.EmiSearch;
import dev.emi.emi.search.Query;
import dev.tc4port.thaumcraft.api.aspect.AspectId;
import dev.tc4port.thaumcraft.api.aspect.AspectList;
import dev.tc4port.thaumcraft.api.aspect.AspectQueryApi;
import dev.tc4port.thaumcraft.aspect.AspectCatalog;
import dev.tc4port.thaumcraft.common.PlayerKnowledgeService;
import dev.tc4port.thaumcraft.common.ScanManager;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.regex.Matcher;
import local.rimtownqol.BreakOdds;
import local.rimtownqol.BreakTooltip;
import local.rimtownqol.Feature;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/**
 * ",ignis" in EMI's search: what a deconstruction table can turn into Ignis, the likeliest first. "," alone takes any
 * aspect. Only items the player has scanned, as everywhere else. Runs on EMI's search thread.
 */
public final class BreakSearch {
    public static boolean is(String token) {
        return Feature.BREAK_SEARCH.on() && (token.startsWith(",") || token.startsWith("，"));
    }

    /** One "," word of a search. */
    public static final class Word extends Query {
        private final Set<AspectId> wanted;
        private final boolean any;
        private final Known known = new Known();

        public Word(String token) {
            any = token.length() == 1;
            wanted = any ? Set.of() : primals(token.substring(1));
        }

        @Override public boolean matches(EmiStack stack) {
            BreakOdds odds = known.odds(stack);
            return odds != null && (any || odds.kinds(wanted) > 0);
        }
    }

    /** What the player may know about; taken once per search. */
    static final class Known {
        private final Set<String> scanned;
        private final Set<AspectId> aspects = new HashSet<>();

        Known() {
            var player = Minecraft.getInstance().player;
            var data = player == null ? null : PlayerKnowledgeService.get(player);
            scanned = data == null ? Set.of() : data.scannedObjects();
            if (data != null) for (AspectId a : AspectCatalog.definitions().keySet()) if (data.knowsAspect(a)) aspects.add(a);
        }

        /** Empty for what the player has not scanned or cannot read. */
        Map<AspectId, Integer> aspects(ItemStack item) {
            if (item.isEmpty() || scanned.isEmpty() || !scanned.contains("@" + ScanManager.itemHash(item))) return Map.of();
            Map<AspectId, Integer> amounts = AspectQueryApi.item(item).amounts();
            return aspects.containsAll(amounts.keySet()) ? amounts : Map.of();
        }

        BreakOdds odds(EmiStack stack) {
            ItemStack item = stack.getItemStack();
            if (aspects(item).isEmpty()) return null;
            BreakOdds odds = BreakOdds.of(item);
            return odds.primals().isEmpty() ? null : odds;
        }
    }

    /** Called as a search begins, also an empty one. */
    public static void begin(String search) {
        Matcher words = EmiSearch.TOKENS.matcher(search);
        boolean any = false;
        while (words.find()) any |= is(words.group());
        BreakTooltip.searching = any;
    }

    /** Puts the results of a search with "," words in order; others are left as they are. */
    public static List<EmiIngredient> sort(String search, List<EmiIngredient> found) {
        Set<AspectId> wanted = new HashSet<>();
        boolean any = false;
        Matcher words = EmiSearch.TOKENS.matcher(search);
        while (words.find()) if (is(words.group())) {
            any = true;
            wanted.addAll(primals(words.group().substring(1)));
        }
        if (!any) return found;
        record Ranked(EmiIngredient stack, double chance, double success, int total) {}
        Known known = new Known();
        List<Ranked> ranked = new ArrayList<>();
        for (EmiIngredient stack : found) {
            BreakOdds odds = known.odds(stack.getEmiStacks().get(0));
            ranked.add(odds == null ? new Ranked(stack, -1, 0, 0)
                : new Ranked(stack, wanted.isEmpty() ? odds.success() : odds.each() * odds.kinds(wanted), odds.success(), odds.total()));
        }
        ranked.sort(Comparator.comparingDouble(Ranked::chance).thenComparingDouble(Ranked::success).thenComparingInt(Ranked::total).reversed());
        return ranked.stream().map(Ranked::stack).toList();
    }

    /** The primal aspects meant by a name, Latin or translated; a compound aspect stands for what it is made of. */
    public static Set<AspectId> primals(String name) {
        String wanted = name.toLowerCase(Locale.ROOT).replace("\"", "").strip();
        if (wanted.isEmpty()) return Set.of();
        List<BiPredicate<String, String>> ways = List.of(String::equals, String::startsWith, String::contains);
        for (var way : ways) {
            Set<AspectId> primal = new LinkedHashSet<>(), compound = new LinkedHashSet<>();
            AspectCatalog.definitions().forEach((id, aspect) -> {
                for (String called : names(id)) if (way.test(called, wanted)) { (aspect.primal() ? primal : compound).add(id); break; }
            });
            if (!primal.isEmpty()) return primal;
            if (compound.isEmpty()) continue;
            Set<AspectId> parts = new LinkedHashSet<>();
            for (AspectId id : compound) parts.addAll(AspectCatalog.reduceToPrimals(new AspectList().add(id, 1), false).aspects());
            return parts;
        }
        return Set.of();
    }

    static List<String> names(AspectId id) {
        List<String> names = new ArrayList<>(List.of(id.value().getPath(), AspectCatalog.name(id).getString().toLowerCase(Locale.ROOT)));
        for (String part : AspectCatalog.description(id).getString().toLowerCase(Locale.ROOT).split("[、,，;；/]")) if (!part.isBlank()) names.add(part.strip());
        return names;
    }

    private BreakSearch() {}
}
