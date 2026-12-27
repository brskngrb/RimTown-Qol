package local.rimtownqol;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.AABB;

/**
 * RuOK draws only the 64 block entities nearest to the camera, and counts every barrel and hopper among them though those have
 * nothing to draw. This says which are not to be counted, and which are to be drawn no matter how many are nearer.
 */
public final class BlocksKept {
    /** Wider than what NeoForge gives a chest, of which there can be hundreds. */
    private static final double LARGE = 3.1;

    /** Whether RuOK is to leave this one out of its count. Those to be drawn all the same go to kept. */
    public static boolean uncounted(BlockEntity block, boolean listed, List<BlockEntity> kept) {
        BlockEntityRenderer<BlockEntity> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(block);
        if (renderer == null || !near(renderer, block)) return true;
        // RuOK skips what is on its list of blocks to keep, and then never draws it.
        if (!listed && !maid(block.getType()) && !large(renderer, block)) return false;
        kept.add(block);
        return true;
    }

    /** Without those that have nothing to draw. */
    public static List<BlockEntity> drawable(List<BlockEntity> all) {
        var renderers = Minecraft.getInstance().getBlockEntityRenderDispatcher();
        List<BlockEntity> some = new ArrayList<>();
        for (BlockEntity block : all) if (renderers.getRenderer(block) != null) some.add(block);
        return some;
    }

    /** Whether the block's own renderer would draw it from here. */
    private static boolean near(BlockEntityRenderer<BlockEntity> renderer, BlockEntity block) {
        try { return renderer.shouldRender(block, Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()); }
        catch (RuntimeException e) { return true; }
    }

    public static List<BlockEntity> join(List<BlockEntity> nearest, List<BlockEntity> kept) {
        if (kept.isEmpty()) return nearest;
        List<BlockEntity> all = new ArrayList<>(nearest.size() + kept.size());
        all.addAll(nearest);
        all.addAll(kept);
        return all;
    }

    private static boolean maid(BlockEntityType<?> type) {
        var id = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type);
        return id != null && id.getNamespace().equals("touhou_little_maid");
    }

    /** One block that draws the model of a whole structure: it is missed from afar, and by many blocks of its own structure nearer. */
    private static boolean large(BlockEntityRenderer<BlockEntity> renderer, BlockEntity block) {
        try {
            if (renderer.shouldRenderOffScreen(block)) return true;
            AABB box = renderer.getRenderBoundingBox(block);
            return box.getXsize() > LARGE || box.getYsize() > LARGE || box.getZsize() > LARGE;
        } catch (RuntimeException e) { return false; } // asked on RuOK's own thread, which not every mod expects
    }

    private BlocksKept() {}
}
