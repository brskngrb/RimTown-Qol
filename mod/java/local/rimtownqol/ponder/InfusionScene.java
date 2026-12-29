package local.rimtownqol.ponder;

import java.util.List;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;

/** Building an infusion altar, and what has to be around it. */
final class InfusionScene {
    private static final String PEDESTAL = "thaumcraft:arcane_pedestal";

    private record Pillar(BlockPos foot, String orientation) {}

    static void altar(SceneBuilder scene, SceneBuildingUtil util) {
        Stage stage = new Stage(scene, util, "infusion", 7);
        BlockPos center = stage.at(3, 1, 3), matrix = center.above(2);
        List<Pillar> pillars = List.of(new Pillar(stage.at(2, 1, 2), "north_west"), new Pillar(stage.at(4, 1, 2), "north_east"),
                new Pillar(stage.at(2, 1, 4), "south_west"), new Pillar(stage.at(4, 1, 4), "south_east"));
        List<BlockPos> pedestals = List.of(stage.at(0, 1, 3), stage.at(6, 1, 3), stage.at(3, 1, 0), stage.at(3, 1, 6));
        List<BlockPos> jars = List.of(stage.at(0, 1, 0), stage.at(6, 1, 0), stage.at(0, 1, 6), stage.at(6, 1, 6));
        List<BlockPos> candles = List.of(stage.at(1, 1, 1), stage.at(5, 1, 1), stage.at(1, 1, 5), stage.at(5, 1, 5));

        stage.place(center, PEDESTAL);
        for (Pillar pillar : pillars) stage.place(pillar.foot(), "thaumcraft:arcane_stone_bricks");
        for (Pillar pillar : pillars) stage.place(pillar.foot().above(), "thaumcraft:arcane_stone");
        stage.say("pillars", pillars.getFirst().foot().above());
        stage.show(matrix, "thaumcraft:runic_matrix", 1);
        stage.pause(20);
        stage.say("matrix", matrix);
        stage.click(matrix, Stage.WAND);
        for (Pillar pillar : pillars) {
            // the finished pillar is one model, two blocks tall
            stage.change(pillar.foot(), "thaumcraft:infusion_pillar[orientation=" + pillar.orientation() + "]");
            stage.change(pillar.foot().above(), "minecraft:air");
        }
        stage.succeed(matrix);
        stage.say("wake", matrix);

        stage.putOnPedestal(center, "minecraft:diamond");
        stage.say("center", center);
        for (BlockPos pedestal : pedestals) stage.place(pedestal, PEDESTAL);
        for (BlockPos pedestal : pedestals) stage.putOnPedestal(pedestal, "minecraft:amethyst_shard");
        stage.say("ingredients", pedestals.getFirst());
        for (BlockPos jar : jars) {
            stage.place(jar, "thaumcraft:warded_jar");
            stage.fill(jar, "{Aspect:\"praecantatio\",Amount:64}");
        }
        stage.say("essentia", jars.getFirst());
        for (BlockPos candle : candles) stage.place(candle, "thaumcraft:white_tallow_candle");
        stage.say("symmetry", candles.getFirst());

        stage.click(matrix, Stage.WAND);
        stage.rise(stage.top(center), ParticleTypes.ENCHANT, 200);
        for (BlockPos jar : jars) stage.fill(jar, "{Amount:40}");
        stage.say("start", matrix);
        for (BlockPos pedestal : pedestals) {
            stage.fill(pedestal, "{Items:[]}");
            stage.pause(10);
        }
        stage.succeed(center);
        stage.say("danger", pedestals.getFirst());
        stage.finish();
    }

    private InfusionScene() {}
}
