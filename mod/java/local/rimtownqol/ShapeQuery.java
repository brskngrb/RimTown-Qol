package local.rimtownqol;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;

/** For whom the shape of a block is asked. */
public final class ShapeQuery {
    public static boolean byPlayer(CollisionContext context) {
        return context instanceof EntityCollisionContext of && of.getEntity() == Minecraft.getInstance().player;
    }

    private ShapeQuery() {}
}
