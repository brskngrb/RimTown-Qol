package local.rimtownqol;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Keeps SuperbWarfare's search for the looked at entity on this side of the block that ends the view. */
public final class LookTrace {
    /** How far a vehicle may reach out of its own bounding box; SuperbWarfare itself adds 8 more. */
    private static final double MARGIN = 10;
    /** Whether a block ended the last camera search before its full distance. */
    public static boolean blocked;

    /** The part of the box that the ray crosses before {@code distanceSqr}, or null when there is none. */
    public static AABB upToBlock(AABB box, Vec3 from, Vec3 to, double distanceSqr) {
        double reachSqr = from.distanceToSqr(to);
        blocked = distanceSqr > 0 && distanceSqr < reachSqr * 0.999;
        if (!blocked) return box;
        AABB ray = new AABB(from, from.lerp(to, Math.sqrt(distanceSqr / reachSqr))).inflate(MARGIN);
        return box.intersects(ray) ? box.intersect(ray) : null;
    }

    private LookTrace() {}
}
