package local.rimtownqol;

import java.util.Arrays;

/** Deals held items out to recipe slots, one each, filling as many slots as can be filled. */
public final class Shares {
    /** fits[slot][stack] says whether the stack may go there, held[stack] how many it has. True for slots left without. */
    public static boolean[] unfilled(boolean[][] fits, int[] held) {
        int[] from = new int[fits.length], left = held.clone();
        Arrays.fill(from, -1);
        boolean[] without = new boolean[fits.length];
        for (int slot = 0; slot < fits.length; slot++) without[slot] = !fill(slot, fits, left, from, new boolean[held.length]);
        return without;
    }

    /** Takes a free item, or one from a slot that can use another stack. */
    private static boolean fill(int slot, boolean[][] fits, int[] left, int[] from, boolean[] tried) {
        for (int stack = 0; stack < left.length; stack++) {
            if (!fits[slot][stack] || tried[stack]) continue;
            tried[stack] = true;
            if (left[stack] > 0) { left[stack]--; from[slot] = stack; return true; }
            for (int other = 0; other < from.length; other++)
                if (from[other] == stack && fill(other, fits, left, from, tried)) { from[slot] = stack; return true; }
        }
        return false;
    }

    private Shares() {}
}
