import java.util.*;
import local.rimtownqol.Shares;
public class ShareTest {
    static int count(boolean[] b) { int n = 0; for (boolean x : b) if (x) n++; return n; }
    static int best(boolean[][] f, int[] h, int s) { if (s == f.length) return 0; int b = best(f, h, s + 1); for (int k = 0; k < h.length; k++) if (f[s][k] && h[k] > 0) { h[k]--; b = Math.max(b, 1 + best(f, h, s + 1)); h[k]++; } return b; }
    public static void main(String[] a) {
        boolean[][] three = {{true}, {true}, {true}};
        if (!Arrays.equals(Shares.unfilled(three, new int[]{1}), new boolean[]{false, true, true}) || count(Shares.unfilled(three, new int[]{3})) != 0 || count(Shares.unfilled(three, new int[]{0})) != 3) throw new AssertionError("counts");
        // any plank first, oak only second: the oak must go to the second slot
        if (count(Shares.unfilled(new boolean[][]{{true, true}, {true, false}}, new int[]{1, 1})) != 0) throw new AssertionError("reassign");
        Random r = new Random(3); int n = 4;
        for (int i = 0; i < 4000; i++, n++) { int s = r.nextInt(7), k = r.nextInt(4); boolean[][] f = new boolean[s][k]; for (var x : f) for (int j = 0; j < k; j++) x[j] = r.nextInt(3) > 0; int[] h = new int[k]; for (int j = 0; j < k; j++) h[j] = r.nextInt(4);
            int[] keep = h.clone(); if (s - count(Shares.unfilled(f, h)) != best(f, h, 0) || !Arrays.equals(h, keep)) throw new AssertionError(Arrays.deepToString(f) + Arrays.toString(h)); }
        System.out.println(n + " share checks OK");
    }
}
