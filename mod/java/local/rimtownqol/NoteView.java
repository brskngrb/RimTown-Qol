package local.rimtownqol;

/** Zoom and pan of the 150x150 research note inside its viewport. */
public final class NoteView {
    public static final double MIN = 0.5, MAX = 6.0, STEP = 0.25;
    private static final double HALF = 75;

    private TableLayout.Rect area;
    private double zoom = 1, panX, panY;
    private boolean fit;

    public NoteView(double zoom, boolean fit) {
        this.zoom = Math.clamp(zoom, MIN, MAX);
        this.fit = fit;
    }

    public void area(TableLayout.Rect area) {
        this.area = area;
        if (fit) fit(); else clampPan();
    }

    public void fit() {
        fit = true;
        zoom = Math.clamp(Math.min(area.w(), area.h()) / (2 * HALF), MIN, MAX);
        panX = panY = 0;
    }

    /** Steps the zoom while keeping the note point under (x, y) where it is. */
    public void step(int steps, double x, double y) {
        double next = Math.clamp(steps > 0
                ? (Math.floor(zoom / STEP + 1e-6) + steps) * STEP
                : (Math.ceil(zoom / STEP - 1e-6) + steps) * STEP, MIN, MAX);
        double noteX = noteX(x), noteY = noteY(y);
        zoom = next;
        fit = false;
        panX = x - centerX() - noteX * zoom;
        panY = y - centerY() - noteY * zoom;
        clampPan();
    }

    public void pan(double dx, double dy) {
        panX += dx;
        panY += dy;
        clampPan();
    }

    private void clampPan() {
        double limitX = Math.max(0, HALF * zoom - area.w() / 2.0);
        double limitY = Math.max(0, HALF * zoom - area.h() / 2.0);
        panX = Math.clamp(panX, -limitX, limitX);
        panY = Math.clamp(panY, -limitY, limitY);
    }

    private double centerX() { return area.x() + area.w() / 2.0; }
    private double centerY() { return area.y() + area.h() / 2.0; }
    public double originX() { return centerX() + panX; }
    public double originY() { return centerY() + panY; }
    public double noteX(double x) { return (x - originX()) / zoom; }
    public double noteY(double y) { return (y - originY()) / zoom; }
    public double zoom() { return zoom; }
    public boolean fitted() { return fit; }
}
