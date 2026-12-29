package local.rimtownqol;

import local.rimtownqol.polymorph.HandsOnPolymorph;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Client-side comforts for the RimTown pack. Each part stays off when the mods it extends are missing. */
@Mod(value = RimTownQoL.ID, dist = Dist.CLIENT)
public final class RimTownQoL {
    static final String ID = "rimtownqol";

    public RimTownQoL(IEventBus bus, ModContainer container) {
        boolean thaumcraft = ModList.get().isLoaded("thaumcraft"), relics = ModList.get().isLoaded("relics");
        SettingsFile.regroup(SettingsFile.path(), PlusConfig.layout());
        container.registerConfig(ModConfig.Type.CLIENT, PlusConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory) SettingsScreen::open);
        UpdateNotice.start(container.getModInfo().getVersion().toString());
        JoinLoad.start();
        if (Feature.OPTIONS_BACKUP.on()) ResetNotice.start();
        if (thaumcraft) GuiPlus.start(bus);
        if (thaumcraft) WandParts.start();
        if (thaumcraft) ItemNotes.start();
        if (thaumcraft && ModList.get().isLoaded("ponder")) local.rimtownqol.ponder.ThaumcraftTutorials.start(bus);
        if (thaumcraft) AutoClaim.start();
        if (thaumcraft) InfusionCheck.start(bus);
        if (thaumcraft) {
            BreakTooltip.start(bus);
            if (ModList.get().isLoaded("emi")) local.rimtownqol.emi.InfusionSearch.start();
        }
        if (thaumcraft && ModList.get().isLoaded("loot_journal") && ModList.get().isLoaded("curios")) VisJournal.start();
        if (thaumcraft && ModList.get().isLoaded("salisarcana")) ScanStatus.start();
        if (relics) RelicsScale.register();
        if (ModList.get().isLoaded("emi")) local.rimtownqol.emi.RecipeTabs.start();
        if (Feature.RECIPE_TRAY.on()) HandsOnPolymorph.start();
        if (Feature.IDLE_CANVASES.on()) IdleCanvases.start();
        if (Feature.VRAM_REPORT.on()) VramReport.start();
        if (ModList.get().isLoaded("yes_steve_model")) local.rimtownqol.ysm.HeldPoses.start(bus);
        if (ModList.get().isLoaded("chromeware") && ModList.get().isLoaded("mobbottle") && local.rimtownqol.ysmmixin.OnlyKnownVersion.known()) local.rimtownqol.ysm.YsmLooks.start();
        if (local.rimtownqol.hemomixin.OnlyWhenNeeded.needed()) local.rimtownqol.hemo.HemoYsm.start();
    }
}
