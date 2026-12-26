package local.rimtownqol.polymorph;

/** Where the button and the tray's places are, on a station's plane: u to the viewer's right, v up, both in pixels of a block. */
public record Layout(float buttonU, float buttonV, float edgeU, float middleV, int side, int count) {
    public static final float BUTTON = 3.0F, PITCH = 3.0F, TILE = 2.8F, MARGIN = 0.4F;
    public static final int ROWS = 4;

    public int columns() { return (count + ROWS - 1) / ROWS; }
    public int rows() { return Math.min(count, ROWS); }

    /** The middle of a place. They run down from the top, column by column, away from the block. */
    public float[] tile(int i) {
        return new float[]{edgeU + side * (MARGIN + (i / ROWS + 0.5F) * PITCH), middleV + ((rows() - 1) / 2.0F - i % ROWS) * PITCH};
    }

    /** The whole board: from u, from v, to u, to v. */
    public float[] board() {
        float far = edgeU + side * (columns() * PITCH + 2 * MARGIN), half = rows() * PITCH / 2 + MARGIN;
        return new float[]{Math.min(edgeU, far), middleV - half, Math.max(edgeU, far), middleV + half};
    }

    /** Is a point inside a four-cornered shape, whichever way its corners run? */
    public static boolean inside(double x, double y, float[]... c) {
        boolean less = false, more = false;
        for (int i = 0; i < c.length; i++) {
            float[] a = c[i], b = c[(i + 1) % c.length];
            double side = (b[0] - a[0]) * (y - a[1]) - (b[1] - a[1]) * (x - a[0]);
            less |= side < 0; more |= side > 0;
        }
        return !(less && more);
    }
}
