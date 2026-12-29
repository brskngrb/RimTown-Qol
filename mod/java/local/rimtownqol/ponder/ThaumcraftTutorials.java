package local.rimtownqol.ponder;

import java.util.List;
import java.util.stream.Stream;
import local.rimtownqol.Feature;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.createmod.ponder.api.scene.PonderStoryBoard;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** Shows with Ponder what is hard to tell in words: how Thaumcraft's structures are built and what to do with them. */
public final class ThaumcraftTutorials implements PonderPlugin {
    /** The items to ponder about, the first being the one that stands for them, and the scene they show. */
    private record Tutorial(PonderStoryBoard scene, List<ResourceLocation> items) {
        Tutorial(PonderStoryBoard scene, String... names) {
            this(scene, Stream.of(names).map(name -> ResourceLocation.fromNamespaceAndPath("thaumcraft", name)).toList());
        }
    }

    private static final String PLATE = "plate";
    /** What a wand makes can be looked up on the wand too. The thaumatorium and the infernal furnace are no items themselves. */
    private static final List<Tutorial> TUTORIALS = List.of(
            new Tutorial(AlchemyScenes::crucible, "crucible", "wand"),
            new Tutorial(AlchemyScenes::distilling, "alchemical_furnace", "arcane_alembic", "warded_jar", "jar_label"),
            new Tutorial(InfusionScene::altar, "runic_matrix", "arcane_pedestal", "wand"),
            new Tutorial(AlchemyScenes::thaumatorium, "alchemical_construct", "mnemonic_matrix", "wand"),
            new Tutorial(FurnaceScene::infernal, "wand"),
            new Tutorial(NodeScenes::jar, "node_jar_item", "wand"),
            new Tutorial(NodeScenes::power, "node_transducer", "node_stabilizer", "vis_relay", "vis_charge_relay"));

    public static void start(IEventBus bus) {
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            if (Feature.PONDER_SCENES.on()) PonderIndex.addPlugin(new ThaumcraftTutorials());
        }));
    }

    @Override
    public String getModId() { return "rimtownqol"; }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        for (Tutorial tutorial : TUTORIALS) helper.forComponents(tutorial.items()).addStoryBoard(PLATE, tutorial.scene());
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = ResourceLocation.fromNamespaceAndPath(getModId(), "thaumcraft");
        helper.registerTag(tag).addToIndex().item(Things.item("thaumcraft:runic_matrix").getItem(), true, false).title("Thaumcraft").description("Thaumcraft").register();
        for (Tutorial tutorial : TUTORIALS) helper.addToTag(tag).add(tutorial.items().getFirst());
    }
}
