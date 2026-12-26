package local.rimtownqol;

import org.joml.Vector3f;

/** How far a face reaches past a box along each axis. */
public final class Overhang {
    public static void measure(float[] sides, Vector3f[] face, float[] out) {
        Vector3f a = face[0], b = face[1], c = face[2], d = face[3];
        out[0] = past(sides[0], sides[3], a.x, b.x, c.x, d.x);
        out[1] = past(sides[1], sides[4], a.y, b.y, c.y, d.y);
        out[2] = past(sides[2], sides[5], a.z, b.z, c.z, d.z);
    }

    private static float past(float low, float high, float a, float b, float c, float d) {
        float least = Math.min(Math.min(a, b), Math.min(c, d)), most = Math.max(Math.max(a, b), Math.max(c, d));
        return Math.max(0, Math.max(low - least, most - high));
    }

    /** The further of the two axes that lie in a side facing along this one. */
    public static float beside(float[] out, int axis) {
        return switch (axis) {
            case 0 -> Math.max(out[1], out[2]);
            case 1 -> Math.max(out[0], out[2]);
            default -> Math.max(out[0], out[1]);
        };
    }

    private Overhang() {}
}
