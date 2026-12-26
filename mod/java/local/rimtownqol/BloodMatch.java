package local.rimtownqol;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.ref.WeakReference;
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
 * What was then drawn on the face is written down, and drawn again from there the next few times.
 */
public final class BloodMatch {
    private static final String BODY = "breenihilation.hemodynamics.client.body.";
    private static final MethodHandle FITTING, SKIN, PAINTED, KEY, INVERSE, DRAWN, ARM, LIMB, ENTITY, LIGHT, BOXES;
    private static final Direction[] SIDES = Direction.values();
    /** By side, in the order of {@link Direction}. */
    private static final int[] AXIS = {1, 1, 2, 2, 0, 0};
    private static final boolean[] UP = {false, true, false, true, false, true};
    private static final int[][] SIDE = {{4, 5}, {0, 1}, {2, 3}};

    static {
        MethodHandle[] h = new MethodHandle[11];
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
            h[10] = open(fitting, "boxes", List.class);
            h[9] = open(fitting, "glossLight", int.class);
            h[0] = open(Class.forName(BODY + "BloodBodyDraw"), "fitting", Object.class);
        } catch (Throwable other) {
            LoggerFactory.getLogger("RimTownQoL").warn("Hemodynamics has changed, blood on bodies is drawn its own way", other);
        }
        FITTING = h[0]; SKIN = h[1]; PAINTED = h[2]; KEY = h[3]; INVERSE = h[4]; DRAWN = h[5]; ARM = h[6]; LIMB = h[7]; ENTITY = h[8]; LIGHT = h[9]; BOXES = h[10];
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
        /** The look they were last worked out for. */
        int middleOf, cornersOf;

        Space(Matrix4f inverse) { this.inverse = inverse; }

        Vector3f middle(int look, float x, float y, float z) {
            if (middleOf != look) {
                middleOf = look;
                inverse.transformPosition(x, y, z, middle).mul(16);
            }
            return middle;
        }

        void corners(int look, float[] quad) {
            if (cornersOf == look) return;
            cornersOf = look;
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

    /** The boxes of one fitting that a layer can lie on. A model has many layers, and most of them ask for the same ones. */
    private static final class Boxes {
        private static WeakReference<Object> latest = new WeakReference<>(null);
        private static final List<Boxes> OF_LATEST = new ArrayList<>();
        final Box[] all, bloody;
        private final int arm, limb;
        private final float far;

        private Boxes(Object fitting, List<?> from, int arm, int limb, float far) throws Throwable {
            this.arm = arm;
            this.limb = limb;
            this.far = far;
            Object skin = (Object) SKIN.invokeExact(fitting);
            List<Box> out = new ArrayList<>();
            List<Space> spaces = new ArrayList<>();
            if (skin != null) for (Object box : from) {
                if ((arm < 0 || (int) ARM.invokeExact(box) == arm) && (limb < 0 || (int) LIMB.invokeExact(box) == limb)) out.add(new Box(box, skin, spaces, far));
            }
            all = out.toArray(Box[]::new);
            bloody = out.stream().filter(box -> box.blood != 0).toArray(Box[]::new);
        }

        static Boxes of(Object fitting, List<?> from, int arm, int limb, float far) throws Throwable {
            if (latest.get() != fitting) {
                OF_LATEST.clear();
                latest = new WeakReference<>(fitting);
            }
            for (Boxes known : OF_LATEST) if (known.arm == arm && known.limb == limb && known.far == far) return known;
            Boxes made = new Boxes(fitting, from, arm, limb, far);
            OF_LATEST.add(made);
            return made;
        }

    }

    /** Counts the faces looked at, over all layers, as they share their boxes. Never 0, which stands for none in {@link Space}. */
    private static int looks;

    private final Vector3f edge = new Vector3f(), normal = new Vector3f();
    private final float[] middle = new float[3], gap = new float[3], past = new float[3];
    private final List<Object> found = new ArrayList<>(2);
    private Object fitted;
    private Boxes boxes;
    private int face;
    private Memory memory;

    /** What was drawn on each face of something last time. Blood hardly ever moves on it, so only one face in 64 is looked at again each time. */
    private static final class Memory {
        static final int TURNS = 64;
        private static final Map<Object, Map<Object, Memory>> ALL = new WeakHashMap<>();
        String[] keys = {};
        long[] blood = {};
        float reach;
        int turn;
        /** Where the blood is painted, and which parts of the texture can be seen. If either is another one, everything lies elsewhere. */
        WeakReference<Object> skin = new WeakReference<>(null), texels = skin;
        /** Where two corners of each face are on the texture, by which it is recognised. */
        float[] at = new float[4096];
        boolean[] known = new boolean[1024];
        /** By face: the pieces it was cut into, and where each corner of each is on the blood, for one pass after the other. Null if it is clean. */
        float[][] pieces = new float[1024][], places = new float[1024][];

        static Memory of(Object entity, Object layer) {
            Map<Object, Memory> mine = ALL.computeIfAbsent(entity, e -> new HashMap<>());
            if (mine.size() > 16) mine.clear();
            return mine.computeIfAbsent(layer, l -> new Memory());
        }

        void begin(Box[] boxes, float reach, Object skin, Object texels) {
            turn++;
            boolean same = boxes.length == keys.length && reach == this.reach && this.skin.get() == skin && this.texels.get() == texels;
            for (int i = 0; same && i < boxes.length; i++) same = keys[i].equals(boxes[i].key) && blood[i] == boxes[i].blood;
            if (same) return;
            keys = new String[boxes.length];
            blood = new long[boxes.length];
            for (int i = 0; i < boxes.length; i++) {
                keys[i] = boxes[i].key;
                blood[i] = boxes[i].blood;
            }
            this.reach = reach;
            this.skin = new WeakReference<>(skin);
            this.texels = new WeakReference<>(texels);
            Arrays.fill(known, false);
        }

        boolean knows(int face, float[] texture) {
            if (face >= known.length) {
                int size = face * 2;
                at = Arrays.copyOf(at, size * 4);
                known = Arrays.copyOf(known, size);
                pieces = Arrays.copyOf(pieces, size);
                places = Arrays.copyOf(places, size);
            }
            int i = face * 4;
            if (known[face] && at[i] == texture[0] && at[i + 1] == texture[1] && at[i + 2] == texture[4] && at[i + 3] == texture[5] && (face + turn) % TURNS != 0) return true;
            at[i] = texture[0];
            at[i + 1] = texture[1];
            at[i + 2] = texture[4];
            at[i + 3] = texture[5];
            known[face] = false;
            return false;
        }
    }

    private int light, written;
    private boolean writing;
    private float[] cut, notes = new float[64];

    public static int asked, missed;

    /** The boxes of what is being drawn, none if it is clean. */
    public List<?> boxes(Object body) {
        if (FITTING == null) return List.of();
        try {
            Object fitting = (Object) FITTING.invokeExact(body);
            return fitting == null || (Object) SKIN.invokeExact(fitting) == null ? List.of() : (List<?>) BOXES.invokeExact(fitting);
        } catch (Throwable t) {
            throw new IllegalStateException(t);
        }
    }

    /** Moves on to the next face. True if it is known what to draw on it: see {@link #pieces}. Otherwise what is drawn next is to be noted. */
    public boolean next(Object body, Object layer, List<?> all, float[] texture, float reach, int arm, int limb, Object texels) {
        writing = false;
        if (FITTING == null) return false;
        try {
            Object fitting = (Object) FITTING.invokeExact(body);
            if (fitting == null) return false;
            if (fitting != fitted) {
                boxes = Boxes.of(fitting, all, arm, limb, reach + .01F);
                fitted = fitting;
                light = (int) LIGHT.invokeExact(fitting);
                memory = Memory.of((Object) ENTITY.invokeExact(body), layer);
                memory.begin(boxes.all, reach, (Object) SKIN.invokeExact(fitting), texels);
                face = -1;
            }
        } catch (Throwable t) {
            throw new IllegalStateException(t);
        }
        asked++;
        if (memory.knows(++face, texture)) return true;
        missed++;
        writing = true;
        written = 0;
        cut = null;
        return false;
    }

    /** What the face is cut into, or null if it is clean. */
    public float[] pieces() { return memory.pieces[face]; }

    public float[] places() { return memory.places[face]; }

    public int light() { return light; }

    public float[] cut(float[] pieces) { return cut = pieces; }

    public void place(float u, float v) {
        if (!writing) return;
        if (written + 2 > notes.length) notes = Arrays.copyOf(notes, notes.length * 2);
        notes[written++] = u;
        notes[written++] = v;
    }

    /** The face is done. */
    public void noted() {
        if (!writing) return;
        writing = false;
        memory.known[face] = true;
        memory.pieces[face] = written == 0 ? null : cut;
        float[] old = memory.places[face];
        if (written == 0) memory.places[face] = null;
        else if (old != null && old.length == written) System.arraycopy(notes, 0, old, 0, written);
        else memory.places[face] = Arrays.copyOf(notes, written);
    }

    /** The boxes, out of all, that decide how this face is drawn. */
    public List<?> deciding(List<?> all, float[] quad, float reach) {
        if (!writing) return all;
        found.clear();
        search(quad, reach, reach + .01F);
        return found;
    }

    private void search(float[] quad, float reach, float far) {
        float x = (quad[0] + quad[3] + quad[6] + quad[9]) * .25F, y = (quad[1] + quad[4] + quad[7] + quad[10]) * .25F, z = (quad[2] + quad[5] + quad[8] + quad[11]) * .25F;
        float bestScore = reach * reach, nearScore = bestScore, enough = bestScore + SLACK;
        int look = ++looks == 0 ? ++looks : looks;
        boolean any = false;
        for (Box box : boxes.bloody) if (!box.outside(x, y, z) && box.distance(box.space.middle(look, x, y, z), true) <= enough) {
            any = true;
            break;
        }
        if (!any) return;

        float limit = Math.max(.75F, reach);
        Box best = null, near = null;
        int bestSide = 0, nearSide = 0;
        for (Box box : boxes.all) {
            if (box.outside(x, y, z)) continue;
            Space space = box.space;
            Vector3f m = space.middle(look, x, y, z);
            if (box.beyond(m, far) || box.distance(m, false) > Math.max(bestScore, nearScore) + SLACK) continue;
            space.corners(look, quad);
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
        for (Box box : boxes.all) if (box == best || box == near) found.add(box.box);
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
