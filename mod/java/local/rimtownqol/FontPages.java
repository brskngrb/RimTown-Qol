package local.rimtownqol;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.font.FontTexture;
import net.neoforged.fml.ModList;
import net.raphimc.immediatelyfast.ImmediatelyFast;

/**
 * ImmediatelyFast makes every font page 2048 pixels wide, 16 MB, and every font has a page from the start, used or not.
 * Kuva Lich alone brings 64 fonts. Here a font starts on the game's own small page and gets a large one once that is full.
 */
public final class FontPages {
    private static final boolean ON = ModList.get().isLoaded("immediatelyfast") && !"false".equals(System.getProperty("rimtownqol.fontpages"));
    /** The fonts nearly all text is drawn with keep their single large page. */
    private static final List<String> MAIN = List.of("minecraft:default", "minecraft:uniform");

    public static FontTexture make(String font, boolean first, Supplier<FontTexture> original) {
        return ON && first && !MAIN.contains(font) ? Small.make(original) : original.get();
    }

    /** Apart, so that nothing of ImmediatelyFast is looked for without it. */
    private static final class Small {
        static FontTexture make(Supplier<FontTexture> original) {
            boolean before = ImmediatelyFast.runtimeConfig.font_atlas_resizing;
            ImmediatelyFast.runtimeConfig.font_atlas_resizing = false;
            try { return original.get(); } finally { ImmediatelyFast.runtimeConfig.font_atlas_resizing = before; }
        }
    }

    private FontPages() {}
}
