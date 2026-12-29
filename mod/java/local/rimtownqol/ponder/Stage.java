package local.rimtownqol.ponder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.instruction.FadeOutOfSceneInstruction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * One scene being written: every step in words that fit Thaumcraft. All scenes stand on the same plate; their blocks come from
 * the code. The texts are in the language files, as {@code rimtownqol.ponder.shared.<scene>.<step>}.
 */
final class Stage {
    static final String WAND = "thaumcraft:wand";
    private static final int READING = 100, FADE = 15, FALL = 12;

    private final SceneBuilder scene;
    private final SceneBuildingUtil util;
    private final String id;

    Stage(SceneBuilder scene, SceneBuildingUtil util, String id, int size) {
        this.scene = scene;
        this.util = util;
        this.id = id;
        scene.title(id, id);
        scene.configureBasePlate(0, 0, size);
        scene.showBasePlate();
        scene.idle(10);
    }

    BlockPos at(int x, int y, int z) { return util.grid().at(x, y, z); }

    void pause(int ticks) { scene.idle(ticks); }

    /** Makes the scene smaller, for tall ones. */
    void zoom(float factor) { scene.scaleSceneView(factor); }

    /** Lets a block come down into its place. */
    void place(BlockPos pos, String block) {
        scene.world().setBlock(pos, Things.block(block), false);
        scene.world().showSection(util.select().position(pos), Direction.DOWN);
        scene.idle(3);
    }

    /** Changes a block that is already there. */
    void change(BlockPos pos, String block) { scene.world().setBlock(pos, Things.block(block), false); }

    /** Breaks a block into particles. */
    void crumble(BlockPos pos) { scene.world().destroyBlock(pos); }

    /** Draws a block again whose looks depend on its neighbours. */
    void refresh(BlockPos pos) { scene.world().modifyBlock(pos, state -> state, false); }

    /** Adds saved data to what a block holds. */
    void fill(BlockPos pos, String data) {
        scene.world().modifyBlockEntityNBT(util.select().position(pos), BlockEntity.class, tag -> tag.merge(Things.data(data)));
    }

    void putOnPedestal(BlockPos pos, String item) { fill(pos, "{Items:[{Slot:0b,id:\"" + item + "\",count:1}]}"); }

    /** Shows an item's model, a size of 1 filling a block. */
    ElementLink<ItemElement> show(BlockPos pos, String item, float size) {
        ShowItem step = new ShowItem(FADE, new ItemElement(Things.item(item), util.vector().centerOf(pos), size));
        scene.addInstruction(step);
        return step.createLink(scene.getScene());
    }

    void hide(ElementLink<ItemElement> item) { scene.addInstruction(new FadeOutOfSceneInstruction<>(FADE, Direction.UP, item)); }

    /** Drops an item onto a block, where it is gone. */
    void drop(BlockPos onto, String item) {
        ElementLink<EntityElement> falling = scene.world().createItemEntity(util.vector().topOf(onto).add(0, 1.5, 0), Vec3.ZERO, Things.item(item));
        scene.idle(FALL);
        scene.world().modifyEntity(falling, Entity::discard);
    }

    /** Lets an item fly out of a block. */
    void eject(Vec3 from, Vec3 motion, String item) { scene.world().createItemEntity(from, motion, Things.item(item)); }

    void rise(Vec3 from, ParticleOptions particle, int ticks) {
        scene.effects().emitParticles(from, scene.effects().simpleParticleEmitter(particle, new Vec3(0, 0.05, 0)), 1, ticks);
    }

    void succeed(BlockPos pos) { scene.effects().indicateSuccess(pos); }

    void connect(BlockPos from, BlockPos to, int ticks) {
        scene.overlay().showBigLine(PonderPalette.BLUE, util.vector().centerOf(from), util.vector().centerOf(to), ticks);
    }

    /** Shows a right click with an item on top of a block. */
    void click(BlockPos pos, String item) {
        scene.overlay().showControls(top(pos), Pointing.DOWN, 40).rightClick().withItem(Things.item(item));
        scene.idle(15);
    }

    void sneakClick(BlockPos pos, String item) {
        scene.overlay().showControls(top(pos), Pointing.DOWN, 40).rightClick().whileSneaking().withItem(Things.item(item));
        scene.idle(15);
    }

    /** Explains a block, and waits until that is read. */
    void say(String step, BlockPos pos) {
        scene.overlay().showText(READING).sharedText(id + "." + step).pointAt(side(pos)).placeNearTarget().attachKeyFrame();
        scene.idle(READING + 10);
    }

    void finish() { scene.markAsFinished(); }

    Vec3 top(BlockPos pos) { return util.vector().topOf(pos); }

    Vec3 side(BlockPos pos) { return util.vector().blockSurface(pos, Direction.WEST); }
}
