package local.rimtownqol;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;

/**
 * Everything this mod does that can be switched off, by the mod it is for. Those that name mixins are switched when the game
 * starts: their mixins are not applied at all. The others follow the setting at once. Read before the game's own classes
 * may be touched, so this uses none of them.
 */
public enum Feature {
    UPDATE_NOTICE(Section.UPDATES, "updateNotice", "", ""),
    RESEARCH_TABLE(Section.THAUMCRAFT, "researchTable", "thaumcraft", ""),
    BOOK_SCALE(Section.THAUMCRAFT, "scaleThaumonomicon", "thaumcraft", ""),
    BOOK_FILL(Section.THAUMCRAFT, "expandTree", "thaumcraft", ""),
    RESEARCH_HINTS(Section.THAUMCRAFT, "researchHints", "thaumcraft", ""),
    RISK(Section.THAUMCRAFT, "instabilityNumber", "thaumcraft", ""),
    AUTO_CLAIM(Section.THAUMCRAFT, "autoClaim", "thaumcraft", ""),
    BREAK_ODDS(Section.THAUMCRAFT, "deconstructionOdds", "thaumcraft", ""),
    WAND_PARTS(Section.THAUMCRAFT, "wandParts", "thaumcraft", ""),
    SCAN_STATUS(Section.THAUMCRAFT, "scanStatus", "thaumcraft,salisarcana", ""),
    VIS_JOURNAL(Section.THAUMCRAFT, "visInLootJournal", "thaumcraft,loot_journal", ""),
    BREAK_SEARCH(Section.EMI, "deconstructionSearch", "emi,thaumcraft", ""),
    INFUSION_SEARCH(Section.EMI, "infusionSearch", "emi,thaumcraft", ""),
    TAB_ORDER(Section.EMI, "recipeTabOrder", "emi", ""),
    RELICS_SCALE(Section.RELICS, "relicsScale", "relics", ""),
    RECIPE_TRAY(Section.HANDS_ON_VANILLA, "recipeTray", "handson_vanilla,polymorph,diegesis", "OptionAccessor,RecipeChoiceMixin,ChoosingStationMixin"),
    WEAPON_POSES(Section.YES_STEVE_MODEL, "weaponPoses", "yes_steve_model,kuvalich", ""),
    WEAPON_ATTACKS(Section.YES_STEVE_MODEL, "weaponAttacks", "yes_steve_model,kuvalich", ""),
    YSM_BLOOD(Section.YES_STEVE_MODEL, "ysmBlood", "yes_steve_model,hemodynamics", ""),
    BOTH_HANDS(Section.KUVA_LICH, "bothHands", "kuvalich", ""),
    VRAM_REPORT(Section.GAME, "vramReport", "", "TargetOwnerMixin"),
    LENS_NAMES(Section.FIX_THAUMCRAFT, "lensNames", "thaumcraft", ""),
    SCROLL_PAGES(Section.FIX_EMI, "scrollingPages", "emi", "JemiRecipeMixin"),
    CHIPPED_PAGES(Section.FIX_EMI, "chippedPages", "emi", "JemiSlotBuilderMixin"),
    MISSING_MARKS(Section.FIX_EMI, "missingMarks", "emi", "JemiMissingMixin"),
    ACCEPTS_ONCE(Section.FIX_EMI, "acceptsOnce", "emi", "AcceptsTooltipMixin"),
    GLITCHY_MANTLE(Section.FIX_RELICS, "glitchyMantle", "relics", "AirWalkMixin"),
    HELIUM_FLAMINGO(Section.FIX_RELICS, "heliumFlamingo", "reliquified_artifacts", "FlamingoMixin"),
    PISTOL_POSES(Section.FIX_YES_STEVE_MODEL, "pistolPoses", "yes_steve_model,kuvalich,tacz", "GunKindMixin"),
    SBW_CURIOS(Section.FIX_SUPERB_WARFARE, "curioLookups", "superbwarfare", "WarfareCurioMixin"),
    SBW_TRACE(Section.FIX_SUPERB_WARFARE, "lookTrace", "superbwarfare", "LookTraceMixin,LookTwiceMixin"),
    SBW_PARACHUTE(Section.FIX_SUPERB_WARFARE, "parachuteStage", "superbwarfare", "ParachuteStageMixin"),
    SBW_TOWING(Section.FIX_SUPERB_WARFARE, "towingChain", "superbwarfare", "TowingChainMixin"),
    BETTER_COMBAT(Section.FIX_OTHER_MODS, "betterCombatLookups", "bettercombat", "TwoHandCheckMixin,WeaponLookupMixin"),
    TACZ_WORKBENCH(Section.FIX_OTHER_MODS, "taczWorkbench", "tacz", "TableRendererMixin,ModelFlushMixin"),
    AETHER_CAPES(Section.FIX_OTHER_MODS, "aetherCapes", "aether", "CapeLookupMixin"),
    CATS(Section.FIX_OTHER_MODS, "catOutlines", "laowu", "CatIndicatorsMixin,CreateLoadedMixin"),
    XAERO(Section.FIX_OTHER_MODS, "xaeroUploads", "xaeroworldmap", "MapUploadMixin"),
    ITEM_BORDERS(Section.FIX_OTHER_MODS, "itemBorders", "itemborders", "HotbarBordersMixin,ItemBordersMixin"),
    MONOWIRES(Section.FIX_OTHER_MODS, "monowires", "chromeware", "IdleWireMixin"),
    RAIN(Section.FIX_OTHER_MODS, "particleRain", "particlerain", "RainBiomeMixin"),
    MILLENAIRE(Section.FIX_OTHER_MODS, "millenaireFile", "millenaire", "CatalogJobMixin"),
    CONTINUITY(Section.FIX_OTHER_MODS, "continuityModels", "continuity", "ContinuityWrapMixin,ContinuityGlowListMixin"),
    LEAVE_CRASH(Section.FIX_OTHER_MODS, "leavingCrash", "seamless_loading_screen", "LeaveShotMixin"),
    SMALL_FONTS(Section.FIX_OTHER_MODS, "smallFonts", "immediatelyfast", "FontPagesMixin"),
    UNBOUND_KEYS(Section.FIX_OTHER_MODS, "unboundKeys", "", "UnboundKeyMixin,UnboundMouseMixin");

    /** A page of the settings, and the mod without which there is nothing on it. */
    public enum Section {
        UPDATES("", "updates", ""),
        THAUMCRAFT("features", "thaumcraft", "thaumcraft"),
        EMI("features", "emi", "emi"),
        RELICS("features", "relics", "relics"),
        HANDS_ON_VANILLA("features", "hands_on_vanilla", "handson_vanilla"),
        YES_STEVE_MODEL("features", "yes_steve_model", "yes_steve_model"),
        KUVA_LICH("features", "kuva_lich", "kuvalich"),
        GAME("features", "game", ""),
        FIX_THAUMCRAFT("fixes", "thaumcraft", "thaumcraft"),
        FIX_EMI("fixes", "emi", "emi"),
        FIX_RELICS("fixes", "relics", "relics"),
        FIX_YES_STEVE_MODEL("fixes", "yes_steve_model", "yes_steve_model"),
        FIX_SUPERB_WARFARE("fixes", "superb_warfare", "superbwarfare"),
        FIX_OTHER_MODS("fixes", "other_mods", "");

        /** "features", "fixes" or nothing for a page of its own. */
        public final String group, key, mod;

        Section(String group, String key, String mod) { this.group = group; this.key = key; this.mod = mod; }

        /** As it is called in the file. */
        String path() { return group.isEmpty() ? key : group + '.' + key; }
    }

    public final Section section;
    public final String key;
    public final List<String> mods, mixins;
    /** The setting itself, once it is there. */
    BooleanSupplier setting;

    Feature(Section section, String key, String mods, String mixins) {
        this.section = section;
        this.key = key;
        this.mods = split(mods);
        this.mixins = split(mixins);
    }

    private static List<String> split(String s) { return s.isEmpty() ? List.of() : List.of(s.split(",")); }

    /** Switched off in the file when the game started. */
    private static final Set<String> OFF = SettingsFile.off(SettingsFile.path());
    private static final Map<String, Feature> BY_MIXIN = new HashMap<>(), BY_KEY = new HashMap<>();
    static {
        for (Feature f : values()) {
            BY_KEY.put(f.key, f);
            for (String mixin : f.mixins) BY_MIXIN.put(mixin, f);
        }
    }

    /** Asking a server for updates is for the player to turn on. */
    boolean normal() { return this != UPDATE_NOTICE; }

    public boolean restart() { return !mixins.isEmpty(); }

    public boolean on() {
        return restart() || setting == null ? !OFF.contains(key) : setting.getAsBoolean();
    }

    /** Whether a mixin, by its full class name, is to be applied. */
    public static boolean applies(String mixin) {
        Feature f = BY_MIXIN.get(mixin.substring(mixin.lastIndexOf('.') + 1));
        return f == null || f.on();
    }

    /** Whether the mods it is for are there. */
    boolean possible() { return mods.stream().allMatch(net.neoforged.fml.ModList.get()::isLoaded); }

    static Feature of(String key) { return BY_KEY.get(key); }

    static List<Feature> in(Section section) { return Arrays.stream(values()).filter(f -> f.section == section).toList(); }
}
