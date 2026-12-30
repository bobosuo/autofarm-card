package kr.autofarm.card;

import java.util.*;

/**
 * 판 기록에서 어떤 카드를 고른 판이 시간당 EXP가 많았는지 배운다. 안드로이드 의존성이 없다.
 * 앞뒤 판의 가운뎃값과 비교하므로 레벨, 앱 버전, 화면 공유에 따라 전체가 빨라지거나 느려진 것은 섞이지 않는다.
 * 한 판에 카드를 서른 장쯤 고르므로 카드마다 따로 평균 내지 않고 한꺼번에 푼다(능형 회귀). 자료가 적은 카드는 0에 가깝게 눌린다.
 */
final class Learn {
    static final int N = 227, NEAR = 20, MIN = 150, SEEN = 15, LAST = 2000; static final double PRIOR = .02, SURE = 2; static final float TOP = 8;
    final float[] bonus = new float[N]; // 카드 고를 때 더하는 값. 확실하지 않으면 0
    final double[] effect = new double[N], error = new double[N]; final int[] seen = new int[N];
    int runs, active; double noise; int ctl, app; double ctlMean, appMean, gapErr; boolean worse;

    /** 비교할 수 있는 판만 남긴다. */
    private static List<Tally.Run> usable(List<Tally.Run> all, int stage) {
        List<Tally.Run> l = new ArrayList<>(); for (Tally.Run r : all) if (r.stage == stage && r.wall >= 60 && r.wall < 3600 && r.exp > 0 && !r.cards.isEmpty()) l.add(r);
        return l.size() > LAST ? l.subList(l.size() - LAST, l.size()) : l;
    }
    static Learn from(List<Tally.Run> all) {
        Learn z = new Learn(); if (all.isEmpty()) return z; int stage = all.get(all.size() - 1).stage; if (stage < 0) return z;
        List<Tally.Run> l = usable(all, stage); int n = z.runs = l.size(); if (n < MIN) return z;
        double[] y = new double[n]; for (int i = 0; i < n; i++) { Tally.Run r = l.get(i); int a = Math.max(0, Math.min(i - NEAR, n - 2 * NEAR - 1)), b = Math.min(n, a + 2 * NEAR + 1); double[] w = new double[b - a]; for (int k = a; k < b; k++) w[k - a] = rate(l.get(k)); Arrays.sort(w); y[i] = Math.max(-.4, Math.min(.4, rate(r) / w[w.length / 2] - 1)); }
        z.compare(l, y);
        int[][] x = new int[n][]; for (int i = 0; i < n; i++) { x[i] = ids(l.get(i).cards); for (int c : x[i]) z.seen[c]++; }
        int[] at = new int[N], id = new int[N]; Arrays.fill(at, -1); int m = 0; for (int c = 1; c < N; c++) if (z.seen[c] >= SEEN && n - z.seen[c] >= SEEN) { at[c] = m; id[m++] = c; } if (m == 0) return z;
        // 마지막 칸은 고른 카드 수. 판이 길면 카드도 많으므로 카드 하나하나의 효과와 섞이지 않게 함께 푼다.
        double my = 0, mk = 0, vk = 0; for (int i = 0; i < n; i++) { my += y[i] / n; mk += x[i].length / (double) n; } for (int i = 0; i < n; i++) vk += (x[i].length - mk) * (x[i].length - mk) / n; double sk = Math.sqrt(vk) + 1e-9;
        double[] p = new double[m]; for (int j = 0; j < m; j++) p[j] = z.seen[id[j]] / (double) n;
        double[][] g = new double[m + 1][m + 1]; double[] q = new double[m + 1]; double yy = 0;
        for (int i = 0; i < n; i++) { double v = y[i] - my, k = (x[i].length - mk) / sk; yy += v * v; g[m][m] += k * k; q[m] += k * v;
            for (int a : x[i]) if (at[a] >= 0) { q[at[a]] += v; g[at[a]][m] += k; for (int b : x[i]) if (at[b] >= 0) g[at[a]][at[b]]++; } }
        for (int j = 0; j < m; j++) { g[m][j] = g[j][m]; for (int k = 0; k < m; k++) g[j][k] -= n * p[j] * p[k]; }
        double s2 = yy / n; double[][] inv = null; double[] w = null;
        for (int t = 0; t < 4; t++) { // 잡음 크기는 답을 보고 다시 맞춘다
            double[][] h = new double[m + 1][]; for (int j = 0; j <= m; j++) { h[j] = g[j].clone(); h[j][j] += s2 / (PRIOR * PRIOR) * (j == m ? .02 : 1); } inv = invert(h); if (inv == null) return z;
            w = new double[m + 1]; double e = yy, df = 0; for (int j = 0; j <= m; j++) for (int k = 0; k <= m; k++) { w[j] += inv[j][k] * q[k]; df += inv[j][k] * g[k][j]; }
            for (int j = 0; j <= m; j++) { e -= 2 * w[j] * q[j]; for (int k = 0; k <= m; k++) e += w[j] * g[j][k] * w[k]; } s2 = Math.max(1e-6, e / Math.max(10, n - df)); }
        z.noise = Math.sqrt(s2);
        for (int j = 0; j < m; j++) { int c = id[j]; z.effect[c] = w[j]; z.error[c] = Math.sqrt(s2 * inv[j][j]); if (Math.abs(w[j]) > SURE * z.error[c]) { z.bonus[c] = (float) Math.max(-TOP, Math.min(TOP, w[j] * 250)); z.active++; } }
        return z;
    }
    /** 점수를 쓴 판과 일부러 안 쓴 판을 비교한다. 쓴 쪽이 확실히 나쁘면 worse. */
    private void compare(List<Tally.Run> l, double[] y) {
        double a = 0, b = 0, aa = 0, bb = 0; for (int i = Math.max(0, l.size() - 800); i < l.size(); i++) { int f = l.get(i).learn; if (f == 1) { app++; a += y[i]; aa += y[i] * y[i]; } else if (f == 0) { ctl++; b += y[i]; bb += y[i] * y[i]; } }
        if (app < 30 || ctl < 30) return; appMean = a / app; ctlMean = b / ctl; gapErr = Math.sqrt((aa / app - appMean * appMean) / app + (bb / ctl - ctlMean * ctlMean) / ctl); worse = ctlMean - appMean > 2 * gapErr;
    }
    private static double rate(Tally.Run r) { return r.exp / (double) r.wall; }
    private static int[] ids(String s) { String[] p = s.split(";"); int[] r = new int[p.length]; int n = 0; for (String q : p) try { int v = Integer.parseInt(q.trim()); if (v > 0 && v < N) r[n++] = v; } catch (NumberFormatException ignored) { } return Arrays.stream(r, 0, n).distinct().toArray(); }
    /** 대칭 양정치 행렬의 역행렬(촐레스키). 안 되면 null */
    private static double[][] invert(double[][] a) {
        int n = a.length; double[][] l = new double[n][n];
        for (int i = 0; i < n; i++) for (int j = 0; j <= i; j++) { double s = a[i][j]; for (int k = 0; k < j; k++) s -= l[i][k] * l[j][k]; if (i == j) { if (s <= 0) return null; l[i][i] = Math.sqrt(s); } else l[i][j] = s / l[j][j]; }
        double[][] r = new double[n][n]; for (int i = 0; i < n; i++) { r[i][i] = 1 / l[i][i]; for (int j = 0; j < i; j++) { double s = 0; for (int k = j; k < i; k++) s -= l[i][k] * r[k][j]; r[i][j] = s / l[i][i]; } }
        double[][] v = new double[n][n]; for (int i = 0; i < n; i++) for (int j = 0; j <= i; j++) { double s = 0; for (int k = i; k < n; k++) s += r[k][i] * r[k][j]; v[i][j] = v[j][i] = s; } return v;
    }
    /** 점검용 글. 화면에는 보이지 않는다. */
    String dump() {
        StringBuilder b = new StringBuilder(String.format(Locale.US, "runs %d noise %.4f active %d | control %d %.4f learned %d %.4f err %.4f worse %b\n", runs, noise, active, ctl, ctlMean, app, appMean, gapErr, worse));
        for (int c = 1; c < N; c++) if (seen[c] > 0) b.append(String.format(Locale.US, "%d,%d,%.4f,%.4f,%.1f\n", c, seen[c], effect[c], error[c], bonus[c])); return b.toString();
    }
}
