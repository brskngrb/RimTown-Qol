package local.rimtownqol.hemo;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix4f;

/**
 * Hemodynamics paints blood on vanilla's six limb boxes and projects nearby faces onto them. This moves those
 * boxes onto YSM's bones, splitting arms, legs and torso in two so bent elbows and knees keep their blood.
 */
public final class YsmFit {
    static final List<String> LIMB_BONES = List.of("Head", "UpBody", "UpperBody", "LeftArm", "LeftForeArm", "RightArm", "RightForeArm",
            "LeftLeg", "LeftLowerLeg", "RightLeg", "RightLowerLeg");
    // Order of HemodynamicsClientAPI.Limb.
    private static final int HEAD = 0, BODY = 1, RIGHT_ARM = 2, LEFT_ARM = 3, RIGHT_LEG = 4, LEFT_LEG = 5;

    private static Method boxes, key, cuboid, drawn, arm, limb;
    private static Constructor<?> box;

    private YsmFit() {}

    private static void init(Class<?> fitting) throws Exception {
        if (box != null) return;
        Class<?> type = Class.forName(fitting.getName() + "$Box", true, fitting.getClassLoader());
        boxes = open(fitting, "boxes");
        key = open(type, "key");
        cuboid = open(type, "cuboid");
        drawn = type.getDeclaredMethod("drawn");
        drawn.setAccessible(true);
        arm = open(type, "arm");
        limb = open(type, "limb");
        Constructor<?> c = type.getDeclaredConstructor(Matrix4f.class, String.class, ModelPart.Cube.class, float[].class, int.class, int.class);
        c.setAccessible(true);
        box = c;
    }

    private static Method open(Class<?> type, String name) throws Exception {
        Method m = type.getDeclaredMethod(name);
        m.setAccessible(true);
        return m;
    }

    @SuppressWarnings("unchecked")
    public static void refit(Object fitting, HemoYsm.Drawing drawing, Matrix4f frame) {
        try {
            init(fitting.getClass());
            List<Object> list = (List<Object>) boxes.invoke(fitting);
            if (list.isEmpty()) return;
            List<List<Matrix4f>> limbs = limbs(YsmBridge.rig(drawing.owner, drawing.arm), frame, drawing.arm);
            List<Object> moved = new ArrayList<>();
            for (Object b : list) {
                int which = (int) limb.invoke(b);
                if (which < 0) continue; // cape, ears
                for (Matrix4f inverse : limbs.get(which)) {
                    moved.add(box.newInstance(inverse, key.invoke(b), cuboid.invoke(b), drawn.invoke(b), arm.invoke(b), which));
                }
            }
            // An empty list would mean "vanilla skin layout" to Hemodynamics, so keep the vanilla boxes in that case.
            if (!moved.isEmpty()) {
                list.clear();
                list.addAll(moved);
            }
        } catch (Throwable t) {
            HemoYsm.fail("could not follow the YSM skeleton", t);
        }
    }

    /** For each limb, matrices from the drawn space back into that vanilla part's own space. */
    static List<List<Matrix4f>> limbs(Map<String, Object[]> rig, Matrix4f frame, HumanoidArm only) throws Throwable {
        List<List<Matrix4f>> out = new ArrayList<>();
        for (int i = 0; i < 6; i++) out.add(new ArrayList<>());
        float[] left = pivot(rig, "LeftArm"), hip = pivot(rig, "LeftLeg"), neck = pivot(rig, "Head");
        // Which way YSM's x axis runs relative to the player's left.
        float side = left != null && left[0] > 0 ? 1 : -1;

        if (only == null) {
            if (neck != null) add(out.get(HEAD), rig, "Head", frame, neck[0], neck[1], neck[2], side * 7f / 8f, 7f / 8f, 7f / 8f);
            if (neck != null && hip != null) {
                float wide = left == null ? 0.7f : Math.clamp((Math.abs(left[0] - neck[0]) - 0.4f) / 4f, 0.5f, 1f);
                float tall = Math.max(4f, neck[1] - hip[1]) / 12f;
                for (String bone : new String[] {"UpperBody", "UpBody"}) {
                    add(out.get(BODY), rig, bone, frame, neck[0], neck[1], neck[2], side * wide, tall, 1f);
                }
            }
            leg(out.get(LEFT_LEG), rig, "Left", frame, side);
            leg(out.get(RIGHT_LEG), rig, "Right", frame, side);
        }
        if (only != HumanoidArm.RIGHT) arm(out.get(LEFT_ARM), rig, "Left", 1f, frame, side);
        if (only != HumanoidArm.LEFT) arm(out.get(RIGHT_ARM), rig, "Right", -1f, frame, side);
        return out;
    }

    private static void arm(List<Matrix4f> out, Map<String, Object[]> rig, String name, float centre, Matrix4f frame, float side) throws Throwable {
        float[] shoulder = pivot(rig, name + "Arm"), elbow = pivot(rig, name + "ForeArm");
        if (shoulder == null) return;
        // Vanilla arms run from y -2 to 10 around x = centre; YSM's elbow sits at the middle, y 4.
        float tall = elbow == null ? 1f : Math.max(3f, shoulder[1] + 1.2f - elbow[1]) / 6f;
        float middle = elbow == null ? shoulder[1] - 4f : elbow[1], x = elbow == null ? shoulder[0] : elbow[0];
        float wide = 0.8f;
        for (String bone : new String[] {name + "Arm", name + "ForeArm"}) {
            add(out, rig, bone, frame, x - side * wide * centre, middle + 4f * tall, shoulder[2], side * wide, tall, 0.85f);
        }
    }

    private static void leg(List<Matrix4f> out, Map<String, Object[]> rig, String name, Matrix4f frame, float side) throws Throwable {
        float[] hip = pivot(rig, name + "Leg"), knee = pivot(rig, name + "LowerLeg");
        if (hip == null) return;
        float top = hip[1] + 0.5f, x = knee == null ? hip[0] : knee[0];
        for (String bone : new String[] {name + "Leg", name + "LowerLeg"}) {
            add(out, rig, bone, frame, x, top, hip[2], side * 0.87f, Math.max(4f, top) / 12f, 1f);
        }
    }

    /** Vanilla part space has y down, so y is flipped; (x, y, z) is where its origin sits in YSM's rest pose, in pixels. */
    private static void add(List<Matrix4f> out, Map<String, Object[]> rig, String bone, Matrix4f frame,
                            float x, float y, float z, float sx, float sy, float sz) throws Throwable {
        Object[] chain = rig.get(bone);
        if (chain == null) return;
        Matrix4f m = new Matrix4f(frame);
        YsmBridge.apply(m, chain);
        m.translate(x / 16f, y / 16f, z / 16f).scale(sx, -sy, sz);
        // Models hide limbs by scaling them to nothing.
        if (Math.abs(m.determinant3x3()) < 1e-6f) return;
        out.add(m.invert());
    }

    private static float[] pivot(Map<String, Object[]> rig, String bone) throws Throwable {
        Object[] chain = rig.get(bone);
        if (chain == null) return null;
        Object b = chain[chain.length - 1];
        return new float[] {YsmBridge.get(b, 9), YsmBridge.get(b, 10), YsmBridge.get(b, 11)};
    }
}
