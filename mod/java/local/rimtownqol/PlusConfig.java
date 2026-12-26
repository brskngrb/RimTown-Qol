package local.rimtownqol;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class PlusConfig {
    public static boolean heldPoses() { return !SPEC.isLoaded() || HELD_POSES.get(); }
    public static boolean ysmBlood() { return !SPEC.isLoaded() || YSM_BLOOD.get(); }

    enum Order { GTNH, NAME, AMOUNT }

    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue ENABLED, FIT, BOOK, EXPAND_TREE, RISK_NUMBER, VIS_JOURNAL, AUTO_CLAIM, BREAK_ODDS, HELD_POSES, YSM_BLOOD;
    static final ModConfigSpec.DoubleValue ZOOM, TABLE_GUI, READING_GUI, TREE_GUI, TREE_ZOOM, RELICS_GUI;
    static final ModConfigSpec.EnumValue<Order> ORDER;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        ENABLED = b.comment("Use the resizable research table. false = Thaumcraft's own screen.").translation("rimtownqol.config.enabled").define("enabled", true);
        FIT = b.comment("Size the note to the free space automatically.").translation("rimtownqol.config.fit").define("fitNote", true);
        ZOOM = b.comment("Note zoom used when fitNote is false.").translation("rimtownqol.config.zoom").defineInRange("noteZoom", 1.0, NoteView.MIN, NoteView.MAX);
        ORDER = b.comment("Aspect order. GTNH = order on the left, entropy on the right, simple aspects first.").translation("rimtownqol.config.order").defineEnum("aspectArrangement", Order.GTNH);
        TABLE_GUI = b.comment("GUI scale of the research table. 0 = automatic.").translation("rimtownqol.config.table_gui").defineInRange("tableGuiScale", 0.0, 0.0, 16.0);
        BOOK = b.comment("Scale the Thaumonomicon.").translation("rimtownqol.config.book").define("scaleThaumonomicon", true);
        READING_GUI = b.comment("GUI scale of open Thaumonomicon pages. 0 = as large as the window allows.").translation("rimtownqol.config.reading_gui").defineInRange("readingGuiScale", 0.0, 0.0, 16.0);
        TREE_GUI = b.comment("GUI scale of the research tree. 0 = the game's GUI scale, reduced when the book would not fit.").translation("rimtownqol.config.tree_gui").defineInRange("treeGuiScale", 0.0, 0.0, 16.0);
        TREE_ZOOM = b.comment("Zoom of the research tree inside the book.").translation("rimtownqol.config.tree_zoom").defineInRange("treeZoom", 1.0, TreeZoom.MIN, TreeZoom.MAX);
        EXPAND_TREE = b.comment("Let the research tree fill the window.").translation("rimtownqol.config.expand_tree").define("expandTree", true);
        RISK_NUMBER = b.comment("Show infusion instability as a number.").translation("rimtownqol.config.risk_number").define("instabilityNumber", true);
        RELICS_GUI = b.comment("GUI scale of the Relics description screens. 0 = chosen by Relics. Even scales are the sharpest.").translation("rimtownqol.config.relics_gui").defineInRange("relicsGuiScale", 0.0, 0.0, 16.0);
        VIS_JOURNAL = b.comment("Show vis that wands and amulets take up in Loot Journal.").translation("rimtownqol.config.vis_journal").define("visInLootJournal", true);
        AUTO_CLAIM = b.comment("Take finished aspects out of deconstruction tables within reach, without opening them").translation("rimtownqol.config.auto_claim").define("autoClaim", true);
        BREAK_ODDS = b.comment("Show the primal aspects a deconstruction table can get out of an item, and the odds").translation("rimtownqol.config.break_odds").define("deconstructionOdds", true);
        HELD_POSES = b.comment("Yes Steve Model players hold Kuva Lich weapons each in its own way").translation("rimtownqol.config.held_poses").define("heldPoses", true);
        YSM_BLOOD = b.comment("Hemodynamics blood also shows on Yes Steve Model players; needs blood turned on in Hemodynamics").translation("rimtownqol.config.ysm_blood").define("ysmBlood", true);
        SPEC = b.build();
    }

    public static boolean riskNumber() {
        return RISK_NUMBER.get();
    }

    public static double treeZoom() {
        return BOOK.get() ? TREE_ZOOM.get() : 1;
    }

    private PlusConfig() {}
}
