package local.rimtownqol;

/**
 * Pure geometry, relative to the screen's top left corner. The arrangement and its numbers follow GT New Horizons'
 * thaumcraft-research-tweaks (MIT, see LICENSE-thaumcraft-research-tweaks.txt).
 */
public final class TableLayout {
    public record Rect(int x, int y, int w, int h) {
        public boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }

        public Rect move(int dx, int dy) {
            return new Rect(x + dx, y + dy, w, h);
        }
    }

    public static final int WIDTH = 342, TABLE_HEIGHT = 219, HEIGHT = 279;
    public static final int COLUMNS = 4, ROWS = 12, CELL = 16;
    public static final int INVENTORY_X = 83, INVENTORY_Y = 191;
    public static final int TOOLS_X = 91, NOTES_X = 235, SLOT_Y = 10;

    public final Rect left, right, note, copy, hint;
    public final int leftCount, rightCount, maxScroll;

    public TableLayout(int x, int y, int leftCount, int rightCount) {
        this.leftCount = leftCount;
        this.rightCount = rightCount;
        left = new Rect(x + 12, y + 12, COLUMNS * CELL, ROWS * CELL);
        right = new Rect(x + 266, y + 12, COLUMNS * CELL, ROWS * CELL);
        note = new Rect(x + 96, y + 35, 150, 150);
        copy = new Rect(x + 210, y + 9, 18, 18);
        hint = new Rect(x + 114, y + 9, 18, 18);
        maxScroll = Math.max(0, (Math.max(leftCount, rightCount) + COLUMNS - 1) / COLUMNS - ROWS);
    }

    /** Square of the aspect at this index (left side first), or null while it is scrolled out of view. */
    public Rect aspect(int index, int scroll) {
        if (index < 0 || index >= leftCount + rightCount) return null;
        Rect panel = index < leftCount ? left : right;
        int local = index < leftCount ? index : index - leftCount, row = local / COLUMNS - scroll;
        return row < 0 || row >= ROWS ? null : new Rect(panel.x + local % COLUMNS * CELL, panel.y + row * CELL, CELL, CELL);
    }

    public int aspectAt(double x, double y, int scroll) {
        for (int i = 0; i < leftCount + rightCount; i++) {
            Rect r = aspect(i, scroll);
            if (r != null && r.contains(x, y)) return i;
        }
        return -1;
    }
}
