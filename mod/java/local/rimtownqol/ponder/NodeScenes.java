package local.rimtownqol.ponder;

import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;

/** What can be done with an aura node besides drawing vis from it. */
final class NodeScenes {
    private static final String NODE = "thaumcraft:aura_node";

    static void power(SceneBuilder scene, SceneBuildingUtil util) {
        Stage stage = new Stage(scene, util, "node_power", 5);
        BlockPos stabilizer = stage.at(1, 1, 3), node = stabilizer.above(), transducer = node.above(), redstone = transducer.above();
        BlockPos post = stage.at(3, 1, 3), relay = post.above(), table = stage.at(3, 1, 1), charger = table.above();
        stage.zoom(0.9f);
        stage.show(node, NODE, 1);
        stage.pause(20);
        stage.place(stabilizer, "thaumcraft:node_stabilizer");
        stage.say("stabilizer", stabilizer);
        stage.place(transducer, "thaumcraft:node_transducer");
        stage.say("transducer", transducer);
        stage.place(redstone, "minecraft:redstone_block");
        stage.fill(transducer, "{status:1}");
        stage.say("redstone", redstone);
        stage.succeed(node);
        stage.say("energized", node);
        stage.say("keep", transducer);
        stage.place(post, "thaumcraft:arcane_stone");
        stage.place(relay, "thaumcraft:vis_relay[facing=up]");
        stage.fill(relay, "{px:2b,py:0b,pz:0b}");
        stage.connect(node, relay, 330);
        stage.say("relay", relay);
        stage.place(table, "thaumcraft:arcane_worktable");
        stage.place(charger, "thaumcraft:vis_charge_relay");
        stage.fill(charger, "{px:0b,py:0b,pz:-2b}");
        stage.connect(relay, charger, 200);
        stage.say("charger", charger);
        stage.finish();
    }

    static void jar(SceneBuilder scene, SceneBuildingUtil util) {
        Stage stage = new Stage(scene, util, "node_jar", 5);
        BlockPos node = stage.at(2, 2, 2), jar = node.below();
        stage.zoom(0.9f);
        ElementLink<ItemElement> loose = stage.show(node, NODE, 1);
        stage.pause(20);
        for (int y = 1; y <= 3; y++) layer(stage, y, "minecraft:glass", node);
        stage.say("glass", stage.at(1, 2, 1));
        layer(stage, 4, "minecraft:oak_slab", node);
        stage.say("slabs", stage.at(1, 4, 1));
        stage.click(stage.at(1, 3, 1), Stage.WAND);
        stage.hide(loose);
        for (int y = 1; y <= 4; y++) for (BlockPos pos : BlockPos.betweenClosed(1, y, 1, 3, y, 3)) if (!pos.equals(node)) stage.crumble(pos.immutable());
        stage.pause(15);
        // looks the same, and the real one draws its node only in the world
        stage.place(jar, "thaumcraft:warded_jar");
        stage.show(jar, NODE, 0.5f);
        stage.succeed(jar);
        stage.say("wand", jar);
        stage.say("frozen", jar);
        stage.click(jar, Stage.WAND);
        stage.say("release", jar);
        stage.finish();
    }

    private static void layer(Stage stage, int y, String block, BlockPos except) {
        for (BlockPos pos : BlockPos.betweenClosed(1, y, 1, 3, y, 3)) if (!pos.equals(except)) stage.place(pos.immutable(), block);
    }

    private NodeScenes() {}
}
