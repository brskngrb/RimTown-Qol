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
    UPDATE_NOTICE(Section.UPDATES, "updateNotice", false, "", ""),
    RESEARCH_TABLE(Section.THAUMCRAFT, "researchTable", false, "thaumcraft", ""),
    BOOK_SCALE(Section.THAUMCRAFT, "scaleThaumonomicon", false, "thaumcraft", ""),
    BOOK_FILL(Section.THAUMCRAFT, "expandTree", false, "thaumcraft", ""),
    RESEARCH_HINTS(Section.THAUMCRAFT, "researchHints", false, "thaumcraft", ""),
    RISK(Section.THAUMCRAFT, "instabilityNumber", false, "thaumcraft", ""),
    INFUSION_CHECK(Section.THAUMCRAFT, "infusionCheck", false, "thaumcraft", ""),
    AUTO_CLAIM(Section.THAUMCRAFT, "autoClaim", false, "thaumcraft", ""),
    BREAK_ODDS(Section.THAUMCRAFT, "deconstructionOdds", false, "thaumcraft", ""),
    WAND_PARTS(Section.THAUMCRAFT, "wandParts", false, "thaumcraft", ""),
    ITEM_NOTES(Section.THAUMCRAFT, "itemNotes", false, "thaumcraft", ""),
    PONDER_SCENES(Section.THAUMCRAFT, "ponderScenes", false, "thaumcraft,ponder", ""),
    SCAN_STATUS(Section.THAUMCRAFT, "scanStatus", false, "thaumcraft,salisarcana", ""),
    VIS_JOURNAL(Section.THAUMCRAFT, "visInLootJournal", false, "thaumcraft,loot_journal", ""),
    LENS_NAMES(Section.THAUMCRAFT, "lensNames", true, "thaumcraft", ""),
    BREAK_SEARCH(Section.EMI, "deconstructionSearch", false, "emi,thaumcraft", ""),
    INFUSION_SEARCH(Section.EMI, "infusionSearch", false, "emi,thaumcraft", ""),
    TAB_ORDER(Section.EMI, "recipeTabOrder", false, "emi", ""),
    SCROLL_PAGES(Section.EMI, "scrollingPages", true, "emi", "JemiRecipeMixin"),
    CHIPPED_PAGES(Section.EMI, "chippedPages", true, "emi", "JemiSlotBuilderMixin"),
    JEI_PAGES(Section.EMI, "jeiPages", true, "emi", "JemiTooltipMixin,JemiTextMixin,JemiExtrasMixin"),
    MISSING_MARKS(Section.EMI, "missingMarks", true, "emi", "JemiMissingMixin"),
    ACCEPTS_ONCE(Section.EMI, "acceptsOnce", true, "emi", "AcceptsTooltipMixin"),
    RELICS_SCALE(Section.RELICS, "relicsScale", false, "relics", ""),
    RELIC_LINES(Section.RELICS, "relicLines", true, "relics", "JustifiedTextMixin,RelicTooltipMixin"),
    GLITCHY_MANTLE(Section.RELICS, "glitchyMantle", true, "relics", "AirWalkMixin"),
    HELIUM_FLAMINGO(Section.RELICS, "heliumFlamingo", true, "reliquified_artifacts", "FlamingoMixin"),
    RECIPE_TRAY(Section.HANDS_ON_VANILLA, "recipeTray", false, "handson_vanilla,polymorph,diegesis", "OptionAccessor,RecipeChoiceMixin,ChoosingStationMixin"),
    WEAPON_POSES(Section.YES_STEVE_MODEL, "weaponPoses", false, "yes_steve_model,kuvalich", ""),
    WEAPON_ATTACKS(Section.YES_STEVE_MODEL, "weaponAttacks", false, "yes_steve_model,kuvalich", ""),
    YSM_BLOOD(Section.YES_STEVE_MODEL, "ysmBlood", false, "yes_steve_model,hemodynamics", ""),
    PISTOL_POSES(Section.YES_STEVE_MODEL, "pistolPoses", true, "yes_steve_model,kuvalich,tacz", "GunKindMixin"),
    BOTH_HANDS(Section.KUVA_LICH, "bothHands", false, "kuvalich", ""),
    SBW_CURIOS(Section.SUPERB_WARFARE, "curioLookups", true, "superbwarfare", "WarfareCurioMixin"),
    SBW_TRACE(Section.SUPERB_WARFARE, "lookTrace", true, "superbwarfare", "LookTraceMixin,LookTwiceMixin"),
    SBW_PARACHUTE(Section.SUPERB_WARFARE, "parachuteStage", true, "superbwarfare", "ParachuteStageMixin"),
    SBW_TOWING(Section.SUPERB_WARFARE, "towingChain", true, "superbwarfare", "TowingChainMixin"),
    SBW_VEHICLE_HITS(Section.SUPERB_WARFARE, "vehicleHits", true, "superbwarfare", "VehicleHitMixin"),
    JOIN_LOAD(Section.OTHER_MODS, "joinLoad", false, "", ""),
    VRAM_REPORT(Section.OTHER_MODS, "vramReport", false, "", "TargetOwnerMixin"),
    BETTER_COMBAT(Section.OTHER_MODS, "betterCombatLookups", true, "bettercombat", "TwoHandCheckMixin,WeaponLookupMixin"),
    TACZ_WORKBENCH(Section.OTHER_MODS, "taczWorkbench", true, "tacz", "TableRendererMixin,ModelFlushMixin"),
    AETHER_CAPES(Section.OTHER_MODS, "aetherCapes", true, "aether", "CapeLookupMixin"),
    CATS(Section.OTHER_MODS, "catOutlines", true, "laowu", "CatIndicatorsMixin,GlowMarkMixin,GlowSearchMixin,CreateLoadedMixin"),
    XAERO(Section.OTHER_MODS, "xaeroUploads", true, "xaeroworldmap", "MapUploadMixin"),
    RADAR(Section.OTHER_MODS, "radarTeams", true, "xaerominimap", "RadarInvisibleMixin"),
    CURIO_KEYS(Section.OTHER_MODS, "curioKeys", true, "curios", "CurioKeyMixin"),
    BUILDING_SHAPES(Section.OTHER_MODS, "buildingShapes", true, "clienttweaks", "PaneShapeMixin,ChainShapeMixin"),
    SINKING(Section.OTHER_MODS, "sinkingItems", true, "artifacts", "SinkingMixin"),
    VORTEX_NAMES(Section.OTHER_MODS, "vortexNames", true, "timevortex", "VortexNameMixin"),
    ITEM_BORDERS(Section.OTHER_MODS, "itemBorders", true, "itemborders", "HotbarBordersMixin,ItemBordersMixin"),
    BLOCKS_KEPT(Section.OTHER_MODS, "blocksKept", true, "ruokmod", "BlocksKeptMixin,BlocksFoundMixin"),
    BOTTLED_MIMICS(Section.OTHER_MODS, "bottledMimics", true, "chromeware,mobbottle", "BottledMimicMixin,BottledBodyMixin"),
    BOTTLED_YSM(Section.OTHER_MODS, "bottledYsm", true, "chromeware,mobbottle,yes_steve_model", ""),
    MONOWIRES(Section.OTHER_MODS, "monowires", true, "chromeware", "IdleWireMixin"),
    RAIN(Section.OTHER_MODS, "particleRain", true, "particlerain", "RainBiomeMixin,WindMixin,WindTrackedMixin,ParticleStateAccessor"),
    MILLENAIRE(Section.OTHER_MODS, "millenaireFile", true, "millenaire", "CatalogJobMixin"),
    CONTINUITY(Section.OTHER_MODS, "continuityModels", true, "continuity", "ContinuityWrapMixin,ContinuityGlowListMixin"),
    LEAVE_CRASH(Section.OTHER_MODS, "leavingCrash", true, "seamless_loading_screen", "LeaveShotMixin"),
    SMALL_FONTS(Section.OTHER_MODS, "smallFonts", true, "immediatelyfast", "FontPagesMixin"),
    BLOOD_FITTING(Section.OTHER_MODS, "bloodFitting", true, "hemodynamics", "BloodMatchMixin"),
    BLOOD_STAINS(Section.OTHER_MODS, "bloodStains", true, "hemodynamics", "BloodStainMixin,BloodSpaceMixin,BloodStainsMixin"),
    DRAGON_MODELS(Section.OTHER_MODS, "dragonModels", true, "uranus,acceleratedrendering", "UranusMeshMixin"),
    KUVA_OUTLINES(Section.OTHER_MODS, "kuvaOutlines", true, "kuvalich,acceleratedrendering", "KuvaHullMixin"),
    IDLE_CANVASES(Section.OTHER_MODS, "idleCanvases", true, "", "EffectCanvasMixin,EffectPassMixin"),
    OPTIONS_BACKUP(Section.OTHER_MODS, "optionsBackup", true, "", "PackResetMixin,BrokenStartMixin"),
    BACKPACK_LOOKS(Section.OTHER_MODS, "backpackLooks", true, "sophisticatedbackpacks", "BackpackLooksMixin"),
    STORAGE_SLOTS(Section.OTHER_MODS, "storageSlots", true, "sophisticatedcore", "StorageSlotsMixin,SmallCountMixin"),
    CREATE_SOUNDS(Section.OTHER_MODS, "createSounds", true, "create", "CreateSoundsMixin"),
    ENCHANTMENT_NOTES(Section.OTHER_MODS, "enchantmentNotes", true, "enchdesc,astralsorcery", "EnchantmentNotesMixin"),
    UNBOUND_KEYS(Section.OTHER_MODS, "unboundKeys", true, "", "UnboundKeyMixin,UnboundMouseMixin");

    /** A page of the settings, and the mod without which there is nothing on it. */
    public enum Section {
        UPDATES("updates", ""),
        THAUMCRAFT("thaumcraft", "thaumcraft"),
        EMI("emi", "emi"),
        RELICS("relics", "relics"),
        HANDS_ON_VANILLA("hands_on_vanilla", "handson_vanilla"),
        YES_STEVE_MODEL("yes_steve_model", "yes_steve_model"),
        KUVA_LICH("kuva_lich", "kuvalich"),
        SUPERB_WARFARE("superb_warfare", "superbwarfare"),
        OTHER_MODS("other_mods", "");

        public final String key, mod;

        Section(String key, String mod) { this.key = key; this.mod = mod; }
    }

    public final Section section;
    public final String key;
    /** Repairs or speeds up something that is there, rather than adding to it. */
    public final boolean fix;
    public final List<String> mods, mixins;
    /** The setting itself, once it is there. */
    BooleanSupplier setting;

    Feature(Section section, String key, boolean fix, String mods, String mixins) {
        this.section = section;
        this.key = key;
        this.fix = fix;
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

    /** Asking a server for updates, or waiting after joining, is for the player to turn on. */
    boolean normal() { return this != UPDATE_NOTICE && this != JOIN_LOAD; }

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
