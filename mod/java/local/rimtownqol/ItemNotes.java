package local.rimtownqol;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Says below the name of an item what it is for. Which items is up to the language files, see {@link NoteKeys}. */
public final class ItemNotes {
    private static final int WIDTH = 210;

    static void start() {
        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent e) -> {
            // EMI reads tooltips on its own thread to search in them: every mention of quicksilver would be found
            if (!Feature.ITEM_NOTES.on() || !Minecraft.getInstance().isSameThread()) return;
            String key = key(e.getItemStack());
            if (key != null) e.getToolTip().addAll(Math.min(1, e.getToolTip().size()), lines(Language.getInstance().getOrDefault(key)));
        });
    }

    private static String key(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return NoteKeys.find(id.getNamespace(), id.getPath(), Language.getInstance()::has);
    }

    private static List<Component> lines(String text) {
        Font font = Minecraft.getInstance().font;
        return LineBreaks.lines(text, WIDTH, (from, to) -> font.width(text.substring(from, to))).stream()
                .<Component>map(line -> Component.literal(text.substring(line[0], line[1])).withStyle(ChatFormatting.GRAY)).toList();
    }

    private ItemNotes() {}
}
