package local.rimtownqol;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import java.util.LinkedHashMap;
import java.util.Map;
import net.neoforged.neoforge.common.ModConfigSpec;

/** The settings: a section for each mod, in it a switch for each feature and the numbers that go with it. */
public final class PlusConfig {
    enum Order { GTNH, NAME, AMOUNT }

    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue FIT, UPDATE_NOTICE;
    /** The release the player does not want to hear about; not on the screen. */
    static final ModConfigSpec.ConfigValue<String> SKIPPED;
    static final ModConfigSpec.DoubleValue ZOOM, TABLE_GUI, READING_GUI, TREE_GUI, TREE_ZOOM, RELICS_GUI;
    static final ModConfigSpec.EnumValue<Order> ORDER;
    static final ModConfigSpec.IntValue JOIN_SECONDS;

    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    static {
        open(Feature.Section.UPDATES);
        UPDATE_NOTICE = add(Feature.UPDATE_NOTICE);
        SKIPPED = named("skippedVersion", "The release not to be told about.").define("skippedVersion", "");
        rest(Feature.Section.UPDATES);
        open(Feature.Section.THAUMCRAFT);
        add(Feature.RESEARCH_TABLE);
        FIT = named("fitNote", "Size the note to the free space automatically.").define("fitNote", true);
        ZOOM = named("noteZoom", "Note zoom used when fitNote is false.").defineInRange("noteZoom", 1.0, NoteView.MIN, NoteView.MAX);
        ORDER = named("aspectArrangement", "Aspect order. GTNH = order on the left, entropy on the right, simple aspects first.").defineEnum("aspectArrangement", Order.GTNH);
        TABLE_GUI = scale("tableGuiScale", "GUI scale of the research table. 0 = automatic.");
        add(Feature.BOOK_SCALE);
        READING_GUI = scale("readingGuiScale", "GUI scale of open Thaumonomicon pages. 0 = as large as the window allows.");
        TREE_GUI = scale("treeGuiScale", "GUI scale of the research tree. 0 = the game's GUI scale, reduced when the book would not fit.");
        add(Feature.BOOK_FILL);
        TREE_ZOOM = named("treeZoom", "Zoom of the research tree inside the book.").defineInRange("treeZoom", 1.0, TreeZoom.MIN, TreeZoom.MAX);
        rest(Feature.Section.THAUMCRAFT);
        open(Feature.Section.EMI);
        rest(Feature.Section.EMI);
        open(Feature.Section.RELICS);
        add(Feature.RELICS_SCALE);
        RELICS_GUI = scale("relicsGuiScale", "GUI scale of the Relics description screens. 0 = chosen by Relics. Even scales are the sharpest.");
        rest(Feature.Section.RELICS);
        for (Feature.Section section : Feature.Section.values()) {
            if (section.compareTo(Feature.Section.RELICS) <= 0 || section == Feature.Section.OTHER_MODS) continue;
            open(section);
            rest(section);
        }
        open(Feature.Section.OTHER_MODS);
        add(Feature.JOIN_LOAD);
        JOIN_SECONDS = named("joinLoadSeconds", "The longest to wait after joining a world, in seconds.").defineInRange("joinLoadSeconds", 30, 5, 120);
        rest(Feature.Section.OTHER_MODS);
        SPEC = B.build();
    }

    private static void open(Feature.Section section) {
        B.translation("rimtownqol.section." + section.key).push(section.key);
    }

    private static ModConfigSpec.Builder named(String key, String comment) {
        return B.comment(comment).translation("rimtownqol.config." + key);
    }

    private static ModConfigSpec.DoubleValue scale(String key, String comment) {
        return named(key, comment).defineInRange(key, 0.0, 0.0, 16.0);
    }

    private static ModConfigSpec.BooleanValue add(Feature feature) {
        ModConfigSpec.Builder b = B.translation("rimtownqol.config." + feature.key);
        if (feature.restart()) b.comment("Takes effect when the game starts.").gameRestart();
        ModConfigSpec.BooleanValue value = b.define(feature.key, feature.normal());
        feature.setting = () -> PlusConfig.SPEC.isLoaded() ? value.get() : feature.normal();
        return value;
    }

    /** The features of this section that have not been added yet; closes it. */
    private static void rest(Feature.Section section) {
        for (Feature feature : Feature.in(section)) if (feature.setting == null) add(feature);
        B.pop();
    }

    /** Section, key and default as written in the file, in the order of the settings screen. */
    static Map<String, Map<String, String>> layout() {
        Map<String, Map<String, String>> layout = new LinkedHashMap<>();
        for (var section : SPEC.getSpec().entrySet()) {
            Map<String, String> keys = new LinkedHashMap<>();
            for (var entry : ((UnmodifiableConfig) section.getRawValue()).entrySet()) {
                Object normal = ((ModConfigSpec.ValueSpec) entry.getRawValue()).getDefault();
                keys.put(entry.getKey(), normal instanceof Enum<?> || normal instanceof String ? '"' + normal.toString() + '"' : String.valueOf(normal));
            }
            layout.put(section.getKey(), keys);
        }
        return layout;
    }

    public static double treeZoom() {
        return Feature.BOOK_SCALE.on() ? TREE_ZOOM.get() : 1;
    }

    private PlusConfig() {}
}
