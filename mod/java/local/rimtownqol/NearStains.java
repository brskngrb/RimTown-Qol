package local.rimtownqol;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import net.minecraft.world.phys.Vec3;

/**
 * Hemodynamics walks every stain in the loaded world every frame, only to let go once more of those too far to be drawn.
 * They all get their turn once a second, when a stain comes or goes, and before a far one can have come near. In between only the near ones do.
 */
public final class NearStains {
    /** A stain, as far as it matters here. */
    public interface Spot {
        /** Where it is, or null if that can change. */
        Vec3 rimtownqol$place();
    }

    private static final double SPARE = 8;
    private static final int TURN = 1000, FEW = 64;
    private static int changes, seen;
    private static Object world;
    private static int size;
    private static double far;
    private static long next;
    private static Vec3 from = Vec3.ZERO;
    private static ObjectArrayList<Object> near = new ObjectArrayList<>();

    public static void changed() { changes++; }

    /** @param distance beyond this a stain is let go */
    public static <T> ObjectCollection<T> of(Long2ObjectMap<T> stains, ObjectCollection<T> all, Vec3 camera, double distance) {
        if (stains.size() < FEW) return all;
        long now = System.currentTimeMillis();
        if (stains == world && changes == seen && stains.size() == size && distance == far && now < next && now > next - 2 * TURN
            && camera.distanceToSqr(from) < SPARE * SPARE) {
            @SuppressWarnings("unchecked") ObjectCollection<T> same = (ObjectCollection<T>) near;
            return same;
        }
        ObjectArrayList<Object> found = new ObjectArrayList<>();
        double reach = (distance + SPARE) * (distance + SPARE);
        for (T stain : all) {
            Vec3 at = ((Spot) stain).rimtownqol$place();
            if (at == null || at.distanceToSqr(camera) <= reach) found.add(stain);
        }
        if (found.size() == stains.size()) return all;
        world = stains; seen = changes; size = stains.size(); far = distance; next = now + TURN; from = camera; near = found;
        return all;
    }

    private NearStains() {}
}
