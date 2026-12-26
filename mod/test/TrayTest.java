import local.rimtownqol.polymorph.Layout;
public class TrayTest {
    static int n; static void ok(boolean b, String s) { n++; if (!b) throw new AssertionError(s); }
    public static void main(String[] a) {
        for (int side : new int[]{1, -1}) for (int c = 2; c <= 40; c++) {
            var l = new Layout(0, 0, 2 * side, 8, side, c); float[] b = l.board(); float h = Layout.TILE / 2;
            for (int i = 0; i < c; i++) { float[] t = l.tile(i);
                ok(t[0] - h >= b[0] && t[0] + h <= b[2] && t[1] - h >= b[1] && t[1] + h <= b[3], "in board " + c + "/" + i);
                for (int j = 0; j < i; j++) { float[] o = l.tile(j); ok(Math.abs(t[0] - o[0]) >= Layout.TILE || Math.abs(t[1] - o[1]) >= Layout.TILE, "apart"); } }
            ok(side > 0 ? b[0] == 2 : b[2] == -2, "starts at the edge");
        }
        float[][] q = {{0, 0}, {4, 1}, {5, 5}, {0, 4}}, r = {q[3], q[2], q[1], q[0]};
        ok(Layout.inside(2, 2, q) && Layout.inside(2, 2, r), "inside"); ok(!Layout.inside(4.5, 0.5, q) && !Layout.inside(-1, 2, r), "outside");
        System.out.println(n + " checks OK");
    }
}
