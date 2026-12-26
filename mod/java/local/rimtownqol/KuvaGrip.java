package local.rimtownqol;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.util.Mth;

/** How firmly the free hand holds a Kuva Lich weapon in first person; its classes are not public, so it is asked by reflection. */
public final class KuvaGrip {
    /** Sixteenths of a block right, up and back, then degrees of pitch, yaw, roll and twist, then the free hand along the grip. */
    private static final float[] RAISE = {.6F, 4.6F, -4, 0, 0, 0, 0, 0};
    private static Field move, phase, span;
    private static Constructor<?> pose;
    private static Method values;
    private static Method twoHanded;
    private static boolean broken;

    /** 0 to 1: rises while a two-handed weapon is drawn and stays, except while the Pennant is thrown. */
    public static float of(Object track, float age, float length) {
        if (broken) return 0;
        try {
            find(track);
            Object weapon = move.get(track);
            if (weapon == null || !(boolean) twoHanded.invoke(weapon)) return 0;
            return switch (((Enum<?>) phase.get(track)).name()) {
                case "RELEASE" -> ((Enum<?>) weapon).name().equals("PENNANT") ? 0 : 1;
                case "DRAW" -> { float t = Mth.clamp(age / Math.max(1, length * .7F), 0, 1); yield t * t * (3 - 2 * t); }
                default -> 1;
            };
        } catch (ReflectiveOperationException | RuntimeException x) { off(x); return 0; }
    }

    /** Whether this holds a two-handed sword that is not striking. */
    public static boolean restingSword(Object track) {
        if (broken) return false;
        try {
            find(track);
            Object weapon = move.get(track);
            if (weapon == null || span.getFloat(weapon) >= 0) return false;
            var now = ((Enum<?>) phase.get(track)).name();
            return now.equals("IDLE") || now.equals("DRAW");
        } catch (ReflectiveOperationException | RuntimeException x) { off(x); return false; }
    }

    /** Kuva Lich's pose of the weapon, moved up by this much of the way. */
    public static Object raise(Object at, float part) {
        if (broken) return at;
        try {
            if (pose == null) {
                values = at.getClass().getDeclaredMethod("values"); values.setAccessible(true);
                var c = at.getClass().getDeclaredConstructors()[0]; c.setAccessible(true);
                pose = c;
            }
            float[] v = (float[]) values.invoke(at);
            Object[] moved = new Object[v.length];
            for (int i = 0; i < v.length; i++) moved[i] = v[i] + RAISE[i] * part;
            return pose.newInstance(moved);
        } catch (ReflectiveOperationException | RuntimeException x) { off(x); return at; }
    }

    private static void find(Object track) throws ReflectiveOperationException {
        if (move != null) return;
        Class<?> type = track.getClass();
        phase = type.getDeclaredField("phase"); phase.setAccessible(true);
        var m = type.getDeclaredField("move"); m.setAccessible(true);
        twoHanded = m.getType().getDeclaredMethod("twoHanded"); twoHanded.setAccessible(true);
        span = m.getType().getDeclaredField("span"); span.setAccessible(true);
        move = m;
    }

    private static void off(Exception x) {
        broken = true;
        LogUtils.getLogger().warn("Kuva Lich has changed; two-handed grip is off", x);
    }

    private KuvaGrip() {}
}
