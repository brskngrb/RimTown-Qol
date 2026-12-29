package local.rimtownqol.ponder;

import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Building an infernal furnace: three layers around a block of lava, with bars on one side as the way out. */
final class FurnaceScene {
    private static final String CORNER = "minecraft:nether_bricks", EDGE = "minecraft:obsidian", BARS = "minecraft:iron_bars[east=true]", LAVA = "minecraft:lava";
    private static final int SIZE = 3, LAVA_PART = 0, OUTLET_PART = 10;

    static void infernal(SceneBuilder scene, SceneBuildingUtil util) {
        Stage stage = new Stage(scene, util, "infernal_furnace", 5);
        BlockPos corner = stage.at(1, 1, 1), lava = corner.offset(1, 1, 1), outlet = lava.west(), opening = lava.above();
        layer(stage, corner, 0);
        stage.say("base", corner);
        layer(stage, corner, 1);
        stage.say("lava", outlet);
        layer(stage, corner, 2);
        stage.say("top", corner.above(2));
        stage.click(corner.above(2), Stage.WAND);
        for (int y = 0; y < SIZE; y++) for (int z = 0; z < SIZE; z++) for (int x = 0; x < SIZE; x++) {
            String block = material(x, y, z);
            if (block != null) stage.change(corner.offset(x, y, z), "thaumcraft:infernal_furnace[part=" + part(block, x, z) + "]");
        }
        stage.succeed(opening);
        stage.say("wand", outlet);
        stage.drop(opening, "minecraft:raw_iron");
        stage.pause(20);
        stage.eject(Vec3.atCenterOf(outlet).add(-0.7, 0, 0), new Vec3(-0.08, 0.05, 0), "minecraft:iron_ingot");
        stage.say("smelt", outlet);
        stage.say("speed", outlet);
        stage.finish();
    }

    private static void layer(Stage stage, BlockPos corner, int y) {
        for (int z = 0; z < SIZE; z++) for (int x = 0; x < SIZE; x++) {
            String block = material(x, y, z);
            if (block != null) stage.place(corner.offset(x, y, z), block);
        }
    }

    /** What belongs at a place, or null in the opening at the top. */
    private static String material(int x, int y, int z) {
        if (x == 1 && z == 1) return y == 0 ? EDGE : y == 1 ? LAVA : null;
        if (x == 0 && y == 1 && z == 1) return BARS;
        return x != 1 && z != 1 ? CORNER : EDGE;
    }

    /** The finished furnace counts its blocks from 1 in each layer, except the lava and the way out. */
    private static int part(String material, int x, int z) {
        return switch (material) {
            case LAVA -> LAVA_PART;
            case BARS -> OUTLET_PART;
            default -> 1 + z * SIZE + x;
        };
    }

    private FurnaceScene() {}
}
