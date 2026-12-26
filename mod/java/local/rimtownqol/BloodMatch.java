package local.rimtownqol;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.LoggerFactory;

/**
 * Hemodynamics draws blood on a face of a model by looking for the body box, and the side of it, that the face lies on.
 * This finds the same ones, with the same sums in the same order, and leaves it only those to look at: none for a face that would stay clean.
 */
public final class BloodMatch {
    private static final String BODY = "breenihilation.hemodynamics.client.body.";
    private static final MethodHandle FITTING, SKIN, PAINTED, KEY, INVERSE, DRAWN, ARM, LIMB, ENTITY;
    private static final Direction[] SIDES = Direction.values();
    /** By side, in the order of {@link Direction}. */
    private static final int[] AXIS = {1, 1, 2, 2, 0, 0};
    private static final boolean[] UP = {false, true, false, true, false, true};
    private static final int[][] SIDE = {{4, 5}, {0, 1}, {2, 3}};

    static {
        MethodHandle[] h = new MethodHandle[9];
        try {
            Class<?> fitting = Class.forName(BODY + "BloodBodyFitting"), box = Class.forName(BODY + "BloodBodyFitting$Box");
            h[1] = open(fitting, "skin", Object.class);
            h[2] = open(Class.forName(BODY + "BloodBodySkin"), "painted", boolean.class, int.class, String.class, Direction.class);
            h[3] = open(box, "key", String.class);
            h[4] = open(box, "inverse", Matrix4f.class);
            h[5] = open(box, "drawn", float[].class);
            h[6] = open(box, "arm", int.class);
            h[7] = open(box, "limb", int.class);
            h[8] = open(Class.forName(BODY + "BloodBodyDraw"), "entity", Object.class);
            h[0] = open(Class.forName(BODY + "BloodBodyDraw"), "fitting", Object.class);
        } catch (Throwable other) {
            LoggerFactory.getLogger("RimTownQoL").warn("Hemodynamics has changed, blood on bodies is drawn its own way", other);
        }
        FITTING = h[0]; SKIN = h[1]; PAINTED = h[2]; KEY = h[3]; INVERSE = h[4]; DRAWN = h[5]; ARM = h[6]; LIMB = h[7]; ENTITY = h[8];
    }

    private static MethodHandle open(Class<?> owner, String name, Class<?> result, Class<?>... args) throws Exception {
        Method m = owner.getDeclaredMethod(name, args);
        m.setAccessible(true);
        return MethodHandles.lookup().unreflect(m).asType(MethodType.methodType(result, args).insertParameterTypes(0, Object.class));
    }

    /** Kept from what is only an estimate, in pixels: far more than rounding can amount to. */
    private static final float SLACK = .05F;

    /** Boxes that move together: one place in it serves them all. */
    private static final class Space {
        final Matrix4f inverse;
        final Vector3f middle = new Vector3f(), a = new Vector3f(), b = new Vector3f(), c = new Vector3f(), d = new Vector3f();
        int middleOf, cornersOf;

        Space(Matrix4f inverse) { this.inverse = inverse; }

        Vector3f middle(int face, float x, float y, float z) {
            if (middleOf != face) {
                middleOf = face;
                inverse.transformPosition(x, y, z, middle).mul(16);
            }
            return middle;
        }

        void corners(int face, float[] quad) {
            if (cornersOf == face) return;
            cornersOf = face;
            inverse.transformPosition(quad[0], quad[1], quad[2], a).mul(16);
            inverse.transformPosition(quad[3], quad[4], quad[5], b).mul(16);
            inverse.transformPosition(quad[6], quad[7], quad[8], c).mul(16);
            inverse.transformPosition(quad[9], quad[10], quad[11], d).mul(16);
        }
    }

    private static final class Box {
        final Object box;
        final Space space;
        /** Lowest x, y, z, then highest. */
        final float[] ends;
        final boolean[] painted = new boolean[6];
        final String key;
        boolean bloody;
        /** Which sides are painted, as one number. */
        long blood;
        /** Whatever is outside of these, where the model is drawn, is out of reach. */
        float x0 = Float.POSITIVE_INFINITY, y0 = x0, z0 = x0, x1 = Float.NEGATIVE_INFINITY, y1 = x1, z1 = x1;

        Box(Object box, Object skin, List<Space> spaces, float far) throws Throwable {
            this.box = box;
            Matrix4f inverse = (Matrix4f) INVERSE.invokeExact(box);
            Space mine = null;
            for (Space s : spaces) if (s.inverse == inverse || s.inverse.equals(inverse)) mine = s;
            if (mine == null) spaces.add(mine = new Space(inverse));
            space = mine;
            ends = (float[]) DRAWN.invokeExact(box);
            key = (String) KEY.invokeExact(box);
            for (Direction side : SIDES) if (painted[side.ordinal()] = (boolean) PAINTED.invokeExact(skin, 0, key, side)) blood |= 1L << side.ordinal();
            bloody = blood != 0;
            Matrix4f out = inverse.invert(new Matrix4f());
            float more = far + SLACK;
            for (int i = 0; i < 8; i++) {
                Vector3f v = out.transformPosition(new Vector3f((i & 1) == 0 ? ends[0] - more : ends[3] + more, (i & 2) == 0 ? ends[1] - more : ends[4] + more,
                    (i & 4) == 0 ? ends[2] - more : ends[5] + more).div(16));
                x0 = Math.min(x0, v.x); y0 = Math.min(y0, v.y); z0 = Math.min(z0, v.z);
                x1 = Math.max(x1, v.x); y1 = Math.max(y1, v.y); z1 = Math.max(z1, v.z);
            }
        }

        boolean outside(float x, float y, float z) { return x < x0 || x > x1 || y < y0 || y > y1 || z < z0 || z > z1; }

        boolean beyond(Vector3f m, float far) {
            float[] s = ends;
            return m.x < s[0] - far || m.y < s[1] - far || m.z < s[2] - far || m.x > s[3] + far || m.y > s[4] + far || m.z > s[5] + far;
        }

        /** About how far a place is from the nearest side, or the nearest bloody side, squared. */
        float distance(Vector3f m, boolean bloody) {
            float[] s = ends;
            float x = Math.max(0, Math.max(s[0] - m.x, m.x - s[3])), y = Math.max(0, Math.max(s[1] - m.y, m.y - s[4])), z = Math.max(0, Math.max(s[2] - m.z, m.z - s[5]));
            float xx = x * x, yy = y * y, zz = z * z, least = Float.POSITIVE_INFINITY;
            for (int side = 0; side < 6; side++) {
                if (bloody && !painted[side]) continue;
                int axis = AXIS[side];
                float off = (axis == 0 ? m.x : axis == 1 ? m.y : m.z) - s[UP[side] ? axis + 3 : axis];
                least = Math.min(least, off * off + (axis == 0 ? yy + zz : axis == 1 ? xx + zz : xx + yy));
            }
            return least;
        }
    }

    private final Vector3f edge = new Vector3f(), normal = new Vector3f();
    private final float[] middle = new float[3], gap = new float[3], past = new float[3];
    private final List<Object> found = new ArrayList<>(2);
    private Object fitted;
    private Box[] boxes = {};
    private int face;
    private Memory memory;

    /** What was found for each face of something last time. Faces hardly ever change sides, so only one in four is looked at again. */
    private static final class Memory {
        static final int TURNS = 4;
        private static final Map<Object, Map<Object, Memory>> ALL = new WeakHashMap<>();
        String[] keys = {};
        long[] blood = {};
        float reach;
        int turn;
        /** Where each face is on the texture, by which it is recognised, and its boxes in the order they come: -2 unknown, -1 none. */
        float[] u = new float[1024], v = new float[1024];
        byte[] first = new byte[1024], second = new byte[1024];

        static Memory of(Object entity, Object layer) {
            Map<Object, Memory> mine = ALL.computeIfAbsent(entity, e -> new HashMap<>());
            if (mine.size() > 16) mine.clear();
            return mine.computeIfAbsent(layer, l -> new Memory());
        }

        void begin(Box[] boxes, float reach) {
            turn++;
            boolean same = boxes.length == keys.length && reach == this.reach;
            for (int i = 0; same && i < boxes.length; i++) same = keys[i].equals(boxes[i].key) && blood[i] == boxes[i].blood;
            if (same) return;
            keys = new String[boxes.length];
            blood = new long[boxes.length];
            for (int i = 0; i < boxes.length; i++) {
                keys[i] = boxes[i].key;
                blood[i] = boxes[i].blood;
            }
            this.reach = reach;
            Arrays.fill(first, (byte) -2);
        }

        boolean knows(int face, float[] texture) {
            if (face >= first.length) {
                int size = face * 2, from = first.length;
                u = Arrays.copyOf(u, size);
                v = Arrays.copyOf(v, size);
                second = Arrays.copyOf(second, size);
                first = Arrays.copyOf(first, size);
                Arrays.fill(first, from, size, (byte) -2);
            }
            if (first[face] != -2 && u[face] == texture[0] && v[face] == texture[1] && (face + turn) % TURNS != 0) return true;
            u[face] = texture[0];
            v[face] = texture[1];
            return false;
        }
    }

    /** The boxes, out of all, that decide how this face is drawn. */
    public List<?> of(Object body, Object layer, List<?> all, float[] quad, float[] texture, float reach, int arm, int limb) {
        if (FITTING == null) return all;
        float far = reach + .01F;
        try {
            Object fitting = (Object) FITTING.invokeExact(body);
            if (fitting != fitted) {
                boxes = boxes(fitting, all, arm, limb, far);
                fitted = fitting;
                memory = Memory.of((Object) ENTITY.invokeExact(body), layer);
                memory.begin(boxes, reach);
                face = -1;
            }
        } catch (Throwable t) {
            throw new IllegalStateException(t);
        }
        found.clear();
        face++;
        if (!memory.knows(face, texture)) {
            search(quad, reach, far);
            memory.first[face] = memory.second[face] = -1;
            for (int i = 0; i < boxes.length; i++) if (!found.isEmpty() && boxes[i].box == found.getFirst()) memory.first[face] = (byte) i;
            for (int i = 0; i < boxes.length; i++) if (found.size() > 1 && boxes[i].box == found.get(1)) memory.second[face] = (byte) i;
        } else if (memory.first[face] >= 0) {
            found.add(boxes[memory.first[face]].box);
            if (memory.second[face] >= 0) found.add(boxes[memory.second[face]].box);
        }
        return found;
    }

    private void search(float[] quad, float reach, float far) {
        float x = (quad[0] + quad[3] + quad[6] + quad[9]) * .25F, y = (quad[1] + quad[4] + quad[7] + quad[10]) * .25F, z = (quad[2] + quad[5] + quad[8] + quad[11]) * .25F;
        float bestScore = reach * reach, nearScore = bestScore, enough = bestScore + SLACK;
        boolean any = false;
        for (Box box : boxes) if (box.bloody && !box.outside(x, y, z) && box.distance(box.space.middle(face, x, y, z), true) <= enough) {
            any = true;
            break;
        }
        if (!any) return;

        float limit = Math.max(.75F, reach);
        Box best = null, near = null;
        int bestSide = 0, nearSide = 0;
        for (Box box : boxes) {
            if (box.outside(x, y, z)) continue;
            Space space = box.space;
            Vector3f m = space.middle(face, x, y, z);
            if (box.beyond(m, far) || box.distance(m, false) > Math.max(bestScore, nearScore) + SLACK) continue;
            space.corners(face, quad);
            Vector3f a = space.a, b = space.b, c = space.c, d = space.d;
            axis(box.ends, 0, a.x, b.x, c.x, d.x);
            axis(box.ends, 1, a.y, b.y, c.y, d.y);
            axis(box.ends, 2, a.z, b.z, c.z, d.z);
            for (int side = 0; side < 6; side++) {
                float score = score(box.ends, side);
                if ((near == null ? score <= nearScore : score < nearScore) && beside(side) <= limit) {
                    near = box;
                    nearSide = side;
                    nearScore = score;
                }
            }
            int side = facing(space, box.ends);
            if (side < 0) continue;
            float score = score(box.ends, side);
            if (beside(side) > limit || !(best == null ? score <= bestScore : score < bestScore)) continue;
            best = box;
            bestSide = side;
            bestScore = score;
            if (score < 1.0E-6F) break;
        }
        if (near != null && (best == null || nearScore + .25F < bestScore)) {
            best = near;
            bestSide = nearSide;
        }
        if (best == null || !best.painted[bestSide] && !(near != null && nearScore <= .36F && near.painted[nearSide])) return;
        // In their own order, which settles ties.
        for (Box box : boxes) if (box == best || box == near) found.add(box.box);
    }

    private static Box[] boxes(Object fitting, List<?> all, int arm, int limb, float far) throws Throwable {
        Object skin = (Object) SKIN.invokeExact(fitting);
        List<Box> out = new ArrayList<>();
        List<Space> spaces = new ArrayList<>();
        if (skin != null) for (Object box : all) {
            if ((arm < 0 || (int) ARM.invokeExact(box) == arm) && (limb < 0 || (int) LIMB.invokeExact(box) == limb)) out.add(new Box(box, skin, spaces, far));
        }
        return out.toArray(Box[]::new);
    }

    private void axis(float[] ends, int axis, float a, float b, float c, float d) {
        float low = ends[axis], high = ends[axis + 3], m = (a + b + c + d) * .25F;
        middle[axis] = m;
        gap[axis] = Math.max(0, Math.max(low - m, m - high));
        past[axis] = Math.max(0, Math.max(low - Math.min(Math.min(a, b), Math.min(c, d)), Math.max(Math.max(a, b), Math.max(c, d)) - high));
    }

    /** How far the middle of the face is from a side, squared. */
    private float score(float[] ends, int side) {
        int axis = AXIS[side], first = axis == 0 ? 1 : 0, second = axis == 2 ? 1 : 2;
        float off = middle[axis] - ends[UP[side] ? axis + 3 : axis];
        return off * off + gap[first] * gap[first] + gap[second] * gap[second];
    }

    /** How far the face reaches past the edges of a side. */
    private float beside(int side) {
        int axis = AXIS[side];
        return Math.max(past[axis == 0 ? 1 : 0], past[axis == 2 ? 1 : 2]);
    }

    /** The side the face is turned to, or -1 if it has no size. */
    private int facing(Space space, float[] ends) {
        space.c.sub(space.a, edge);
        space.d.sub(space.b, normal).cross(edge);
        float x = Math.abs(normal.x), y = Math.abs(normal.y), z = Math.abs(normal.z);
        if (!(x + y + z > 1.0E-8F)) return -1;
        int axis = x >= y && x >= z ? 0 : y >= z ? 1 : 2;
        float low = ends[axis], high = ends[axis + 3];
        boolean up = high - low < 1.0E-4F ? normal.get(axis) < 0 : middle[axis] >= (low + high) * .5F;
        return SIDE[axis][up ? 1 : 0];
    }
}
