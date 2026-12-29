package local.rimtownqol.ponder;

import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

/** Turning things into essentia, and essentia into other things. */
final class AlchemyScenes {
    private static final String WATER = "{Tank:{Fluid:{id:\"minecraft:water\",amount:1000}},Heat:200s}";

    static void crucible(SceneBuilder scene, SceneBuildingUtil util) {
        Stage stage = new Stage(scene, util, "crucible", 5);
        BlockPos heat = stage.at(2, 1, 2), pot = heat.above();
        stage.place(heat, "minecraft:magma_block");
        stage.place(pot, "minecraft:cauldron");
        stage.pause(15);
        stage.click(pot, Stage.WAND);
        stage.change(pot, "thaumcraft:crucible");
        stage.succeed(pot);
        stage.say("wand", pot);
        stage.say("heat", heat);
        stage.click(pot, "minecraft:water_bucket");
        stage.fill(pot, WATER);
        stage.rise(stage.top(pot), ParticleTypes.BUBBLE_POP, 400);
        stage.say("water", pot);
        for (String item : new String[] {"minecraft:coal", "minecraft:torch", "minecraft:blaze_powder"}) stage.drop(pot, item);
        stage.fill(pot, "{Aspects:[{key:\"ignis\",amount:12},{key:\"lux\",amount:6},{key:\"potentia\",amount:8}]}");
        stage.say("dissolve", pot);
        stage.drop(pot, "minecraft:glowstone_dust");
        stage.fill(pot, "{Aspects:[{key:\"ignis\",amount:9},{key:\"lux\",amount:3},{key:\"potentia\",amount:5}]}");
        stage.eject(stage.top(pot), new Vec3(-0.08, 0.25, 0), "thaumcraft:nitor");
        stage.say("catalyst", pot);
        stage.say("leftover", pot);
        stage.sneakClick(pot, Stage.WAND);
        stage.change(pot, "minecraft:air");
        stage.change(pot, "thaumcraft:crucible");
        stage.say("empty", pot);
        stage.finish();
    }

    static void distilling(SceneBuilder scene, SceneBuildingUtil util) {
        Stage stage = new Stage(scene, util, "distilling", 5);
        BlockPos furnace = stage.at(2, 1, 2), alembic = furnace.above(), second = alembic.above(), jar = stage.at(1, 1, 1);
        stage.place(furnace, "thaumcraft:alchemical_furnace");
        stage.pause(10);
        stage.click(furnace, "minecraft:coal");
        stage.change(furnace, "thaumcraft:alchemical_furnace[lit=true]");
        stage.say("furnace", furnace);
        stage.change(furnace, "thaumcraft:alchemical_furnace[lit=true,filled=true]");
        stage.place(alembic, "thaumcraft:arcane_alembic");
        stage.place(second, "thaumcraft:arcane_alembic");
        stage.pause(10);
        stage.fill(alembic, "{aspect:\"ignis\",amount:32}");
        stage.fill(second, "{aspect:\"potentia\",amount:32}");
        stage.say("alembics", alembic);
        stage.click(alembic, "thaumcraft:warded_jar");
        stage.fill(alembic, "{aspect:\"ignis\",amount:0}");
        stage.place(jar, "thaumcraft:warded_jar");
        stage.fill(jar, "{Aspect:\"ignis\",Amount:32}");
        stage.say("jar", jar);
        stage.click(jar, "thaumcraft:jar_label");
        stage.fill(jar, "{AspectFilter:\"ignis\"}");
        stage.say("label", jar);
        stage.finish();
    }

    static void thaumatorium(SceneBuilder scene, SceneBuildingUtil util) {
        Stage stage = new Stage(scene, util, "thaumatorium", 5);
        BlockPos heat = stage.at(2, 1, 2), pot = heat.above(), lower = pot.above(), upper = lower.above();
        BlockPos stand = heat.west(), jar = stand.above(), tube = jar.above(), matrix = lower.east();
        stage.zoom(0.9f);
        stage.place(heat, "minecraft:magma_block");
        stage.place(pot, "thaumcraft:crucible");
        stage.place(lower, "thaumcraft:alchemical_construct");
        stage.place(upper, "thaumcraft:alchemical_construct");
        stage.say("build", lower);
        stage.click(upper, Stage.WAND);
        stage.change(lower, "thaumcraft:thaumatorium[facing=north]");
        stage.change(upper, "thaumcraft:thaumatorium_top[facing=north]");
        stage.succeed(upper);
        stage.say("wand", lower);
        stage.say("heat", heat);
        stage.place(stand, "thaumcraft:arcane_stone");
        stage.place(jar, "thaumcraft:warded_jar");
        stage.fill(jar, "{Aspect:\"ignis\",Amount:64}");
        stage.place(tube, "thaumcraft:essentia_tube");
        stage.pause(20);
        stage.refresh(tube);
        stage.say("tubes", tube);
        stage.click(upper, "minecraft:glowstone_dust");
        stage.say("recipe", lower);
        stage.eject(Vec3.atCenterOf(lower).add(0, 0, -0.7), new Vec3(0, 0.1, -0.08), "thaumcraft:nitor");
        stage.say("output", lower);
        stage.place(matrix, "thaumcraft:mnemonic_matrix[facing=west]");
        stage.say("matrix", matrix);
        stage.finish();
    }

    private AlchemyScenes() {}
}
