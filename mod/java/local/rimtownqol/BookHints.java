package local.rimtownqol;

import dev.tc4port.thaumcraft.api.research.ResearchKey;
import dev.tc4port.thaumcraft.data.PlayerKnowledgeData;
import dev.tc4port.thaumcraft.research.ResearchCatalog;
import dev.tc4port.thaumcraft.research.ResearchEntryDefinition;
import dev.tc4port.thaumcraft.research.ResearchFlag;
import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.EnchantmentNames;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

/** Names what a locked research in the Thaumonomicon still needs, and where to begin. */
public final class BookHints {
    private static final int STARTS = 3;

    public static List<Component> lines(ResearchEntryDefinition research, PlayerKnowledgeData knowledge, boolean obscure) {
        List<Component> lines = new ArrayList<>();
        Set<ResearchKey> needed = needed(research);
        if (needed.isEmpty()) return lines;
        lines.add(Component.translatable("rimtownqol.needs").withStyle(ChatFormatting.GRAY));
        boolean ready = false;
        for (ResearchKey key : needed) {
            ResearchEntryDefinition entry = ResearchCatalog.get(key);
            boolean done = knowledge.hasCompletedResearch(key), now = !done && startable(entry, knowledge);
            ready |= now;
            MutableComponent line = Component.literal(done ? "✔ " : "✘ ").withStyle(done ? ChatFormatting.DARK_GREEN : ChatFormatting.RED);
            if (!done && undiscovered(entry, knowledge)) line.append(Component.translatable(clue(entry) ? "rimtownqol.needs.scan" : "rimtownqol.needs.unknown").withStyle(ChatFormatting.DARK_PURPLE));
            else line.append(name(key, obscure && !done && entry != null && !entry.requirementsMet(knowledge)));
            if (entry != null && !entry.category().equals(research.category()))
                line.append(Component.literal(" [").append(Component.translatable("tc.research_category." + entry.category().serialized())).append("]").withStyle(ChatFormatting.DARK_GRAY));
            if (now) line.append(CommonComponents.SPACE).append(Component.translatable("rimtownqol.needs.now").withStyle(ChatFormatting.GREEN));
            lines.add(line);
        }
        if (ready) return lines;
        List<ResearchEntryDefinition> starts = starts(research, knowledge);
        if (starts.isEmpty()) return lines;
        lines.add(Component.translatable("rimtownqol.needs.start").withStyle(ChatFormatting.GRAY));
        for (ResearchEntryDefinition entry : starts.subList(0, Math.min(STARTS, starts.size())))
            lines.add(Component.literal("➤ ").withStyle(ChatFormatting.GREEN).append(name(entry.key(), false))
                    .append(Component.literal(" [").append(Component.translatable("tc.research_category." + entry.category().serialized())).append("]").withStyle(ChatFormatting.DARK_GRAY)));
        return lines;
    }

    /** The name as the book shows it; symbols are the same ones its own title for that research has. */
    private static Component name(ResearchKey key, boolean obscure) {
        if (obscure) {
            EnchantmentNames.getInstance().initSeed(key.toString().hashCode());
            return Component.literal(EnchantmentNames.getInstance().getRandomName(Minecraft.getInstance().font, 86).getString()).withStyle(Style.EMPTY.withColor(0x808080).withFont(Minecraft.ALT_FONT));
        }
        String name = key.nameTranslationKey();
        return (Language.getInstance().has(name) ? Component.translatable(name) : Component.literal(key.serialized())).withStyle(ChatFormatting.WHITE);
    }

    private static Set<ResearchKey> needed(ResearchEntryDefinition research) {
        Set<ResearchKey> needed = new LinkedHashSet<>(research.parents());
        needed.addAll(research.hiddenParents());
        return needed;
    }

    /** The nearest unfinished researches that can be begun right away, going back from this one. */
    static List<ResearchEntryDefinition> starts(ResearchEntryDefinition research, PlayerKnowledgeData knowledge) {
        List<ResearchEntryDefinition> found = new ArrayList<>();
        Set<ResearchKey> seen = new HashSet<>(Set.of(research.key()));
        Deque<ResearchKey> open = new ArrayDeque<>(needed(research));
        while (!open.isEmpty()) {
            ResearchKey key = open.poll();
            ResearchEntryDefinition entry = seen.add(key) && !knowledge.hasCompletedResearch(key) ? ResearchCatalog.get(key) : null;
            if (entry == null) continue;
            if (startable(entry, knowledge)) found.add(entry); else open.addAll(needed(entry));
        }
        return found;
    }

    private static boolean startable(ResearchEntryDefinition entry, PlayerKnowledgeData knowledge) {
        return entry != null && !entry.hasFlag(ResearchFlag.VIRTUAL) && !undiscovered(entry, knowledge) && entry.requirementsMet(knowledge);
    }

    private static boolean undiscovered(ResearchEntryDefinition entry, PlayerKnowledgeData knowledge) {
        return entry != null && (entry.hasFlag(ResearchFlag.HIDDEN) || entry.hasFlag(ResearchFlag.LOST)) && !knowledge.hasDiscoveredResearch(entry.key());
    }

    private static boolean clue(ResearchEntryDefinition entry) {
        return !entry.objectTriggers().isEmpty() || !entry.entityTriggers().isEmpty() || !entry.aspectTriggers().isEmpty();
    }

    private BookHints() {}
}
