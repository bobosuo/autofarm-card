package kr.autofarm.card;

import java.util.*;

/** 승리 화면의 숫자(골드, 경험치, 플레이 시간)를 읽고, 판 기록을 모아 평균을 낸다. 안드로이드 의존성이 없다. */
final class Tally {
    static final int W = 13, H = 20; static final float GAP = .03f; static final double P = 6.33; // 393x700 화면에서 글자 한 칸의 폭
    private static final double[] SH = {-.9, -.6, -.3, 0, .3, .6, .9};
    private final float[][] t = new float[11][]; // 0~9, 마지막은 +
    int gold, exp, sec; // 못 읽으면 -1

    Tally(byte[] b) {
        if (b[0] != W || b[1] != H) throw new IllegalArgumentException("digit");
        for (int d = 0, p = 2; d < 11; d++) { t[d] = new float[W * H]; for (int i = 0; i < W * H; i++) t[d][i] = b[p++] & 255; norm(t[d]); }
    }
    /** 평균을 빼고 크기를 1로 맞춘다. 원래 밝기 차이(표준편차)를 돌려준다. */
    private static float norm(float[] a) {
        double s = 0, q = 0; for (float v : a) s += v; s /= a.length; for (float v : a) q += (v - s) * (v - s);
        float k = (float) (1 / Math.sqrt(q + 1e-6)); for (int i = 0; i < a.length; i++) a[i] = (float) (a[i] - s) * k; return (float) Math.sqrt(q / a.length);
    }
    private static float[] patch(int[] px, int w, int h, double xr, double y0) {
        float[] r = new float[W * H]; double sx = w / 393., sy = h / 700.; // 틀을 만든 크기에 맞춰 조금 뭉갠다
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
            double cx = (xr - P + (x + .5) * P / W) * sx, cy = (y0 - 1 + (y + .5) * 10 / H) * sy; float s = 0;
            for (int b = -1; b <= 1; b++) for (int a = -1; a <= 1; a++) {
                double X = Math.max(0, Math.min(w - 1.01, cx + a * .33 * sx - .5)), Y = Math.max(0, Math.min(h - 1.01, cy + b * .33 * sy - .5)); int i = (int) X, j = (int) Y; float p = (float) (X - i), q = (float) (Y - j); int k = j * w + i;
                s += (1 - q) * ((1 - p) * lum(px[k]) + p * lum(px[k + 1])) + q * ((1 - p) * lum(px[k + w]) + p * lum(px[k + w + 1]));
            }
            r[y * W + x] = s / 9;
        }
        return r;
    }
    private static float lum(int c) { return .299f * (c >> 16 & 255) + .587f * (c >> 8 & 255) + .114f * (c & 255); }
    /** 숫자면 0~9, 빈칸이면 -1, +면 -2, 애매하면 -3 */
    private int cell(int[] px, int w, int h, double xr, double y0) {
        float[] best = new float[11]; float sd = 0;
        for (double dx : SH) for (double dy : SH) { float[] p = patch(px, w, h, xr + dx, y0 + dy); sd = Math.max(sd, norm(p));
            for (int d = 0; d < 11; d++) { float v = 0; for (int i = 0; i < p.length; i++) v += p[i] * t[d][i]; if (v > best[d]) best[d] = v; } }
        int a = 0; for (int d = 1; d < 11; d++) if (best[d] > best[a]) a = d; float b = 0; for (int d = 0; d < 11; d++) if (d != a) b = Math.max(b, best[d]);
        return sd < 14 ? -1 : best[a] < .8f || best[a] - b < GAP ? -3 : a == 10 ? -2 : a;
    }
    /** 오른쪽 끝부터 읽는다. "+"로 시작해야 온전한 숫자다. */
    private int plus(int[] px, int w, int h, double xr, double y0) {
        long v = 0, k = 1; for (int i = 0; i < 9; i++) { int c = cell(px, w, h, xr - i * P, y0); if (c == -2 && i > 0 && cell(px, w, h, xr - (i + 1) * P - 2, y0) < 0) return (int) Math.min(v, 999999999); if (c < 0) return -1; v += c * k; k *= 10; } return -1;
    }
    private int time(int[] px, int w, int h, double xr, double y0) {
        int s = cell(px, w, h, xr, y0), u = cell(px, w, h, xr - P, y0); double x = xr - 2 * P - 4.9; int m = cell(px, w, h, x, y0), n = cell(px, w, h, x - P, y0), q = cell(px, w, h, x - 2 * P, y0);
        if (s < 0 || u < 0 || u > 5 || m < 0 || n < -1 || q != -1) return -1; return s + 10 * u + 60 * (m + (n < 0 ? 0 : 10 * n));
    }
    void read(int[] px, int w, int h) { gold = plus(px, w, h, 319.9, 335); exp = plus(px, w, h, 189.9, 353.3); sec = time(px, w, h, 189.9, 372); }
    boolean all() { return gold >= 0 && exp >= 0; }

    // ---- 판 기록 ----
    static final class Run { long at; int stage = -1, deep = -1, wall = -1, sec = -1, gold = -1, exp = -1, picks, learn = -1; /** 배운 점수를 1 썼음, 0 일부러 안 씀, -1 모름 */ String cards = "";
        String line() { return at + "," + stage + "," + deep + "," + wall + "," + sec + "," + gold + "," + exp + "," + picks + "," + cards + "," + learn; } }
    static List<Run> parse(String s) {
        List<Run> l = new ArrayList<>(); for (String x : s.split("\n")) { String[] p = x.trim().split(",", -1); if (p.length < 9) continue;
            try { Run r = new Run(); r.at = Long.parseLong(p[0]); r.stage = Integer.parseInt(p[1]); r.deep = Integer.parseInt(p[2]); r.wall = Integer.parseInt(p[3]); r.sec = Integer.parseInt(p[4]); r.gold = Integer.parseInt(p[5]); r.exp = Integer.parseInt(p[6]); r.picks = Integer.parseInt(p[7]); r.cards = p[8]; if (p.length > 9) r.learn = Integer.parseInt(p[9]); l.add(r); } catch (NumberFormatException ignored) { } }
        return l;
    }
    static String man(double v) { return v < 0 ? "?" : v < 10000 ? String.valueOf(Math.round(v)) : v < 1e6 ? String.format(Locale.US, "%.1f만", v / 1e4) : v < 1e8 ? Math.round(v / 1e4) + "만" : String.format(Locale.US, "%.1f억", v / 1e8); }
    static String clock(double s) { int v = (int) Math.round(s); return s < 0 ? "?" : v >= 3600 ? v / 3600 + ":" + String.format(Locale.US, "%02d:%02d", v / 60 % 60, v % 60) : v / 60 + ":" + String.format(Locale.US, "%02d", v % 60); }
    private static String name(int s) { return s < 0 || s >= Stages.NAMES.length ? "모름" : Stages.NAMES[s]; }
    /** 한 묶음의 판 수, 평균 시간, 판당 EXP와 골드, 시간당 EXP */
    static final class Sum { int stage, n, tn, en, gn, hn; double t, e, g, ht, he;
        void add(Run r) { n++; if (r.wall > 0) { tn++; t += r.wall; } if (r.exp >= 0) { en++; e += r.exp; } if (r.gold >= 0) { gn++; g += r.gold; } if (r.wall > 0 && r.exp >= 0) { hn++; ht += r.wall; he += r.exp; } }
        double hour() { return hn == 0 ? -1 : he / ht * 3600; } }
    static List<Sum> byStage(List<Run> l) {
        Map<Integer, Sum> m = new TreeMap<>(); for (Run r : l) { Sum s = m.get(r.stage); if (s == null) { m.put(r.stage, s = new Sum()); s.stage = r.stage; } s.add(r); }
        List<Sum> o = new ArrayList<>(m.values()); o.sort((a, b) -> Double.compare(b.hour(), a.hour())); return o;
    }
    static String report(List<Run> l) {
        if (l.isEmpty()) return "아직 기록이 없어요. 한 판을 끝낼 때마다 여기에 쌓여요.";
        StringBuilder b = new StringBuilder("스테이지별 (1시간 EXP가 많은 순서)\n");
        for (Sum s : byStage(l)) b.append(name(s.stage)).append(" · ").append(s.n).append("판 · 평균 ").append(clock(s.tn == 0 ? -1 : s.t / s.tn)).append("\n   한 판 EXP ").append(man(s.en == 0 ? -1 : s.e / s.en)).append(", 골드 ").append(man(s.gn == 0 ? -1 : s.g / s.gn)).append(" · 1시간 EXP ").append(man(s.hour())).append('\n');
        b.append("\n최근 판\n"); java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("MM-dd HH:mm", Locale.US);
        for (int i = l.size() - 1; i >= Math.max(0, l.size() - 10); i--) { Run r = l.get(i); b.append(f.format(new Date(r.at))).append("  ").append(name(r.stage)).append(r.deep > 0 ? " 심층 " + r.deep + "층" : "").append(" · ").append(clock(r.wall)).append(" · EXP ").append(man(r.exp)).append(" · 골드 ").append(man(r.gold)).append('\n'); }
        return b.toString().trim();
    }
    static String today(List<Run> l, long now) {
        Calendar c = Calendar.getInstance(); c.setTimeInMillis(now); c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        Sum s = new Sum(); for (Run r : l) if (r.at >= c.getTimeInMillis()) s.add(r); return s.n == 0 ? l.isEmpty() ? "없음" : "오늘 0판" : "오늘 " + s.n + "판 · EXP " + man(s.e);
    }
}
