package kr.autofarm.card;

import java.util.*;

/** 화면 밝기 배열에서 축복 카드 제목을 찾는다. 안드로이드 의존성이 없어 PC에서 시험할 수 있다. */
public final class Reader {
    public static final int TW = 68, TH = 10, N = TW * TH, CW = TW / 2, CH = TH / 2, CN = CW * CH;
    static final int DX = 4;
    static final double[] ZOOM = {.945, .965, .985, 1.005, 1.025, 1.045};

    public static final class Slot {
        public int id;            // 1순위 카드 번호
        public float score, gap;  // 일치도, 2순위와의 차이
        public int x, y;          // 제목 중심의 화면 좌표
        public int grade = -1;    // 테두리 색으로 본 등급, 모르면 -1
        public boolean icon;      // 왼쪽 위 밴 표시가 보이는지(아직 고르지 않은 카드)
        public int ix, iy;        // 밴 표시 중심의 화면 좌표
        int zoom;
        public boolean strong() { return score >= .74f && gap >= .08f; }
        public boolean fair() { return score >= .68f && gap >= .035f; }
    }
    public static final class Result {
        public Slot[] slots = new Slot[0];
        public boolean lone;      // 가운데에 카드가 한 장만 떠 있는 화면
        public double unit;       // 게임 화면 1단위의 픽셀 수
        public int roll; public boolean free; public int freeX, freeY; public float freeScore; // "다시뽑기 (무료 …)" 버튼
        public int strong() { int n = 0; for (Slot s : slots) if (s.strong()) n++; return n; }
    }

    private final int[] ids, grades;
    private final float[][] full, coarse;
    private float[] freeT; private int fw, fh;
    private int[] white;
    private boolean body(int W, int rows, double cx, double cy, double u) {
        int a = Math.max(0, (int) (cx - 26 * u)), b = Math.min(W, (int) (cx + 26 * u)), c = Math.max(0, (int) (cy - 3.2 * u)), d = Math.min(rows, (int) (cy + 3.2 * u)), S = W + 1;
        return d > c && (white[d * S + b] - white[c * S + b] - white[d * S + a] + white[c * S + a]) > .03 * (b - a) * (d - c);
    }
    private double lockUnit; private int z0 = 0, z1 = ZOOM.length - 1, weak; // 한 번 맞은 글자 배율 둘레만 본다
    private int lockW, lockH;

    /** gradeOf[카드 번호] = 0 일반, 1 매직, 2 에픽, 3 전설, 4 키스톤 */
    public Reader(byte[] atlas, int[] gradeOf) {
        if (atlas.length < 175 || atlas[0] != 'A' || atlas[1] != 'T' || (atlas.length - 4) % 171 != 0)
            throw new IllegalArgumentException("atlas");
        int n = (atlas.length - 4) / 171;
        ids = new int[n]; grades = new int[n]; full = new float[n][]; coarse = new float[n][];
        for (int i = 0; i < n; i++) {
            int p = 4 + i * 171; ids[i] = atlas[p] & 255; grades[i] = gradeOf[ids[i]];
            float[] a = new float[N];
            for (int j = 0; j < N; j++) a[j] = (atlas[p + 1 + j / 4] >> (2 * (j % 4))) & 3;
            coarse[i] = norm(half(a, 0)); full[i] = norm(a.clone());
        }
    }
    private static float[] half(float[] a, int off) {
        float[] b = new float[CN];
        for (int y = 0; y < CH; y++) for (int x = 0; x < CW; x++) {
            int k = 2 * y * TW + 2 * x; b[y * CW + x] = a[k] + a[k + 1] + a[k + TW] + a[k + TW + 1];
        }
        return b;
    }
    private static float[] norm(float[] a) {
        double s = 0, q = 0; for (float v : a) s += v; s /= a.length;
        for (float v : a) q += (v - s) * (v - s);
        float k = q < 1e-6 ? 0 : (float) (1 / Math.sqrt(q));
        for (int i = 0; i < a.length; i++) a[i] = (float) (a[i] - s) * k;
        return a;
    }

    /** px: ARGB 픽셀 */
    public Result read(int[] px, int W, int H) {
        int top = (int) (.27 * H), bot = (int) (.52 * H), rows = bot - top;
        float[] lum = new float[W * rows];
        for (int i = 0, o = top * W; i < lum.length; i++) {
            int c = px[o + i]; lum[i] = ((c >> 16 & 255) + (c >> 8 & 255) + (c & 255)) / 3f;
        }
        double[] I = new double[(W + 1) * (rows + 1)];
        for (int y = 0; y < rows; y++) {
            double s = 0;
            for (int x = 0; x < W; x++) { s += lum[y * W + x]; I[(y + 1) * (W + 1) + x + 1] = I[y * (W + 1) + x + 1] + s; }
        }
        // 카드 설명은 흰 글자, 이름은 등급 색 글자다. 흰 글자가 있는 줄은 이름 후보에서 뺀다.
        white = new int[(W + 1) * (rows + 1)];
        for (int y = 0; y < rows; y++) for (int x = 0, s = 0; x < W; x++) {
            int c = px[(top + y) * W + x]; if ((c >> 16 & 255) > 215 && (c >> 8 & 255) > 215 && (c & 255) > 215) s++;
            white[(y + 1) * (W + 1) + x + 1] = white[y * (W + 1) + x + 1] + s;
        }
        if (lockW != W || lockH != H) { lockUnit = 0; lockW = W; lockH = H; z0 = 0; z1 = ZOOM.length - 1; }
        if (weak >= 12) { weak = 0; z0 = 0; z1 = ZOOM.length - 1; }
        double[] units = lockUnit > 0 ? new double[]{lockUnit} : units(W, H);
        Result best = null; double bv = -1;
        for (double u : units) {
            Result r = layout(px, H, I, W, rows, top, u, new double[]{-84, 0, 84});
            if (r.strong() < 2) {
                Result t = layout(px, H, I, W, rows, top, u, new double[]{-42, 42});
                if (t.strong() > r.strong()) r = t;
            }
            double v = r.strong(); for (Slot s : r.slots) v += .01 * Math.max(0, s.score);
            if (v > bv) { bv = v; best = r; }
        }
        // 카드마다 크기가 다를 때가 있다(마지막 카드는 크게 나온다). 못 읽은 칸만 모든 배율로 다시 본다.
        if (best.strong() >= 1 && (z0 > 0 || z1 < ZOOM.length - 1)) for (int i = 0; i < best.slots.length; i++) if (!best.slots[i].strong()) {
            int n = best.slots.length; Slot s = slot(px, H, I, W, rows, top, best.unit, W / 2. + (n == 3 ? 84 * (i - 1) : 84 * i - 42) * best.unit, 0, ZOOM.length - 1);
            if (s.score > best.slots[i].score) best.slots[i] = s;
        }
        if (best.strong() >= 2) {
            lockUnit = best.unit; weak = 0; int a = ZOOM.length, b = -1;
            for (Slot s : best.slots) if (s.strong()) { a = Math.min(a, s.zoom); b = Math.max(b, s.zoom); }
            z0 = Math.max(0, a - 1); z1 = Math.min(ZOOM.length - 1, b + 1);
        } else weak++;
        for (Slot s : best.slots) s.icon = icon(px, W, H, s, best.unit);
        if (freeT != null && best.strong() >= 2) free(px, W, H, best);
        best.lone = best.slots.length == 3 && best.slots[0].grade < 0 && best.slots[2].grade < 0 && !best.slots[0].strong() && !best.slots[2].strong() && lone(px, W, H);
        return best;
    }
    static double[] units(int W, int H) {
        // 폭이 좁은 폰은 폭 270단위, 16:9 화면은 335단위. 그 밖의 비율은 높이로 추정한다.
        List<Double> a = new ArrayList<>();
        for (double u : new double[]{Math.min(W / 270., H / 596.), W / 335., W / 270., H / 600.}) {
            boolean dup = false; for (double b : a) if (Math.abs(b / u - 1) < .02) dup = true;
            if (!dup) a.add(u);
        }
        double[] r = new double[a.size()]; for (int i = 0; i < r.length; i++) r[i] = a.get(i); return r;
    }

    private Result layout(int[] px, int H, double[] I, int W, int rows, int top, double u, double[] at) {
        Result r = new Result(); r.unit = u; r.slots = new Slot[at.length];
        java.util.stream.IntStream.range(0, at.length).parallel()
            .forEach(i -> r.slots[i] = slot(px, H, I, W, rows, top, u, W / 2. + at[i] * u, z0, z1));
        return r;
    }
    private static double at(double[] I, int W, int rows, double x, double y) {
        if (x < 0) x = 0; if (x > W) x = W; if (y < 0) y = 0; if (y > rows) y = rows;
        int a = (int) x, b = (int) y, S = W + 1; double p = x - a, q = y - b;
        int a1 = Math.min(a + 1, W), b1 = Math.min(b + 1, rows);
        return (1 - q) * ((1 - p) * I[b * S + a] + p * I[b * S + a1]) + q * ((1 - p) * I[b1 * S + a] + p * I[b1 * S + a1]);
    }
    private Slot slot(int[] px, int H, double[] I, int W, int rows, int top, double u, double cx, int z0, int z1) {
        int n = ids.length; float[] bestOf = new float[n]; int[] bx = new int[n], by = new int[n], bz = new int[n]; Arrays.fill(bestOf, -1);
        Slot out = new Slot(); out.score = -1;
        float[] cb = new float[CN], fb = new float[N];
        for (int zi = z0; zi <= z1; zi++) {
            double q = .84375 * u * ZOOM[zi];
            int gw = TW + 2 * DX, gh = Math.min(120, (int) (rows / q)); if (gh < TH + 4) continue;
            float[] g = new float[gw * gh]; double x0 = cx - gw * q / 2;
            double[] prev = new double[gw + 1], cur = new double[gw + 1];
            for (int x = 0; x <= gw; x++) prev[x] = at(I, W, rows, x0 + x * q, 0);
            for (int y = 0; y < gh; y++) {
                for (int x = 0; x <= gw; x++) cur[x] = at(I, W, rows, x0 + x * q, (y + 1) * q);
                for (int x = 0; x < gw; x++) g[y * gw + x] = (float) (cur[x + 1] - cur[x] - prev[x + 1] + prev[x]);
                double[] t = prev; prev = cur; cur = t;
            }
            // 절반 해상도로 후보를 추리고, 상위 후보만 원래 해상도로 다시 비교한다.
            int K = 10; float[] kv = new float[K]; int[] ki = new int[K], kx = new int[K], ky = new int[K];
            Arrays.fill(kv, -1);
            boolean[] skip = new boolean[gh]; for (int dy = 0; dy + TH <= gh; dy++) skip[dy] = body(W, rows, cx, (dy + TH / 2.) * q, u);
            for (int dy = 0; dy + TH <= gh; dy++) if (!skip[dy]) for (int dx = 0; dx <= 2 * DX; dx += 2) {
                double s = 0, ss = 0;
                for (int y = 0; y < CH; y++) for (int x = 0; x < CW; x++) {
                    int k = (dy + 2 * y) * gw + dx + 2 * x; float v = g[k] + g[k + 1] + g[k + gw] + g[k + gw + 1];
                    cb[y * CW + x] = v; s += v; ss += v * v;
                }
                double var = ss - s * s / CN; if (var < CN * 60 * q * q * q * q) continue;
                float inv = (float) (1 / Math.sqrt(var));
                for (int i = 0; i < n; i++) {
                    float[] t = coarse[i]; float v = 0, v1 = 0, v2 = 0, v3 = 0; int j = 0;
                    for (; j + 3 < CN; j += 4) { v += t[j] * cb[j]; v1 += t[j + 1] * cb[j + 1]; v2 += t[j + 2] * cb[j + 2]; v3 += t[j + 3] * cb[j + 3]; }
                    for (; j < CN; j++) v += t[j] * cb[j]; v += v1 + v2 + v3;
                    v *= inv; if (v <= kv[K - 1]) continue;
                    int same = -1; for (int m = 0; m < K; m++) if (kv[m] > -1 && ki[m] == i) { same = m; break; }
                    int m = same >= 0 ? same : K - 1; if (same >= 0 && v <= kv[same]) continue;
                    while (m > 0 && kv[m - 1] < v) { kv[m] = kv[m - 1]; ki[m] = ki[m - 1]; kx[m] = kx[m - 1]; ky[m] = ky[m - 1]; m--; }
                    kv[m] = v; ki[m] = i; kx[m] = dx; ky[m] = dy;
                }
            }
            for (int m = 0; m < K; m++) {
                if (kv[m] < .3f) continue; float[] t = full[ki[m]];
                for (int dy = Math.max(0, ky[m] - 1); dy <= Math.min(gh - TH, ky[m] + 1); dy++) if (!skip[dy])
                    for (int dx = Math.max(0, kx[m] - 1); dx <= Math.min(2 * DX, kx[m] + 1); dx++) {
                        double s = 0, ss = 0, d = 0;
                        for (int y = 0; y < TH; y++) for (int x = 0, k = (dy + y) * gw + dx; x < TW; x++, k++) {
                            float v = g[k]; s += v; ss += v * v; d += v * t[y * TW + x];
                        }
                        double var = ss - s * s / N; if (var <= 0) continue;
                        float v = (float) (d / Math.sqrt(var));
                        if (v > bestOf[ki[m]]) {
                            bestOf[ki[m]] = v; bz[ki[m]] = zi;
                            bx[ki[m]] = (int) Math.round(x0 + (dx + TW / 2.) * q); by[ki[m]] = (int) Math.round(top + (dy + TH / 2.) * q);
                        }
                    }
            }
        }
        int a = 0; for (int i = 1; i < n; i++) if (bestOf[i] > bestOf[a]) a = i;
        if (bestOf[a] > .6f) {
            out.grade = grade(px, W, H, bx[a], by[a], u, bestOf[a] >= .74f ? grades[a] : -9);
            // 테두리 등급이 분명하면 같은 등급의 이름끼리만 겨룬다.
            if (out.grade >= 0) {
                int b = -1; for (int i = 0; i < n; i++) if (grades[i] == out.grade && (b < 0 || bestOf[i] > bestOf[b])) b = i;
                if (b >= 0 && bestOf[b] > bestOf[a] - .06f) { a = b; for (int i = 0; i < n; i++) if (grades[i] != out.grade) bestOf[i] = -1; }
            }
        }
        out.id = ids[a]; out.score = bestOf[a]; out.x = bx[a]; out.y = by[a]; out.zoom = bz[a];
        float second = 0; for (int i = 0; i < n; i++) if (i != a && bestOf[i] > second) second = bestOf[i];
        out.gap = out.score - second; return out;
    }

    /** "무료" 글자 틀. 없으면 리롤 버튼을 찾지 않는다. */
    public void setFree(byte[] b) { fw = b[0]; fh = b[1]; freeT = new float[fw * fh]; for (int i = 0; i < freeT.length; i++) freeT[i] = b[2 + i] & 255; norm(freeT); }

    /** 골드 가격 "(190g)"와 키스톤 "0g" 글자 틀. 가격은 세 자리까지만 맞는다. */
    public void setRoll(byte[] b) {
        for (int p = 0; p < b.length; ) {
            int w = b[p], h = b[p + 1], kind = b[p + 2]; rollX[kind] = (short) ((b[p + 3] & 255) << 8 | b[p + 4] & 255) / 2.; rollW[kind] = w; rollH[kind] = h; p += 5;
            float[] t = new float[w * h]; for (int i = 0; i < t.length; i++) t[i] = b[p + i] & 255; rollT[kind] = norm(t); p += t.length;
        }
    }
    private final float[][] rollT = new float[4][]; private final double[] rollX = new double[4]; private final int[] rollW = new int[4], rollH = new int[4];

    /** 다시뽑기 버튼을 읽는다. 1 = 무료 횟수, 2 = 세 자리 골드, 3 = 키스톤 0g. 다른 표시는 0으로 두고 누르지 않는다. */
    private void free(int[] px, int W, int H, Result r) {
        r.freeScore = match(px, W, H, r, freeT, fw, fh, -1.5 / .5); if (r.freeScore >= .8f) r.roll = 1;
        for (int k = 2; k < 4 && r.roll == 0; k++) if (rollT[k] != null) { float v = match(px, W, H, r, rollT[k], rollW[k], rollH[k], rollX[k]); if (v >= (k == 2 ? .84f : .8f)) r.roll = k; }
        if (r.roll == 0) return;
        int c = px[Math.min(H - 1, r.freeY) * W + (int) (W / 2 - 42 * r.unit)]; // 버튼 바탕이 초록색인지도 확인한다.
        int R = c >> 16 & 255, G = c >> 8 & 255, B = c & 255; if (!(G > 100 && G > R + 40 && G > B + 25)) r.roll = 0;
        r.free = r.roll == 1;
    }
    private float match(int[] px, int W, int H, Result r, float[] T, int fw, int fh, double off) {
        double u = r.unit, y0 = 0; for (Slot s : r.slots) y0 += s.y; y0 = y0 / r.slots.length + 55 * u; float best = 0;
        for (double z : new double[]{.97, 1, 1.03}) {
            double q = .5 * u * z; int gw = fw + 16, gh = (int) (62 * u / q); double x0 = W / 2. + off * .5 * u - 8 * q;
            float[] g = new float[gw * gh]; int m = Math.max(2, (int) Math.ceil(q));
            for (int y = 0; y < gh; y++) for (int x = 0; x < gw; x++) {
                float v = 0;
                for (int b = 0; b < m; b++) for (int a = 0; a < m; a++) {
                    int X = (int) (x0 + (x + (a + .5) / m) * q), Y = (int) (y0 + (y + (b + .5) / m) * q); if (X < 0 || Y < 0 || X >= W || Y >= H) continue;
                    int c = px[Y * W + X]; v += .299f * (c >> 16 & 255) + .587f * (c >> 8 & 255) + .114f * (c & 255);
                }
                g[y * gw + x] = v / (m * m);
            }
            for (int dy = 0; dy + fh <= gh; dy++) for (int dx = 0; dx <= gw - fw; dx++) {
                double s = 0, ss = 0, d = 0;
                for (int y = 0; y < fh; y++) for (int x = 0, k = (dy + y) * gw + dx; x < fw; x++, k++) { float v = g[k]; s += v; ss += v * v; d += v * T[y * fw + x]; }
                double var = ss - s * s / (fw * fh); if (var < fw * fh * 200) continue; float v = (float) (d / Math.sqrt(var));
                if (v > best) { best = v; r.freeX = W / 2; r.freeY = (int) (y0 + (dy + fh / 2.) * q); }
            }
        }
        return best;
    }

    private static final int[][] TINT = {{126, 130, 141}, {71, 135, 176}, {149, 94, 187}, {251, 183, 55}, {132, 242, 236}};

    /** 좌우 테두리 색이 같은 등급을 가리킬 때만 등급을 돌려준다. 밴으로 커진 카드는 옆 카드와 겹치므로, 한쪽이라도 읽은 카드의 등급(sure)과 뚜렷이 맞으면 인정한다. */
    private static int grade(int[] px, int W, int H, int cx, int cy, double u, int sure) {
        int[] g = {-1, -1}; boolean one = false;
        for (int side = 0; side < 2; side++) {
            double best = 1e9;
            for (double d = 35.5; d <= 42; d += Math.max(.25, 1 / u)) {
                int x = (int) Math.round(cx + (side == 0 ? -d : d) * u); if (x < 0 || x >= W) continue;
                double r = 0, gr = 0, b = 0; int n = 0;
                for (double y = cy + 6 * u; y < cy + 30 * u; y += u) {
                    int k = (int) y; if (k >= H) break; int c = px[k * W + x]; r += c >> 16 & 255; gr += c >> 8 & 255; b += c & 255; n++;
                }
                if (n < 12) continue; r /= n; gr /= n; b /= n;
                for (int t = 0; t < 5; t++) {
                    double m = Math.abs(r - TINT[t][0]) + Math.abs(gr - TINT[t][1]) + Math.abs(b - TINT[t][2]);
                    if (m < best && m < 75) { best = m; g[side] = t; } if (t == sure && m < 40 && d <= 41) one = true;
                }
            }
        }
        return g[0] == g[1] ? g[0] : one ? sure : -1;
    }

    /** 가운데 카드의 네 테두리가 모두 같은 등급 색인지 본다. 이름을 못 읽어도, 배경이 움직여도 알 수 있다. 9:16 화면 기준. */
    static boolean lone(int[] px, int W, int H) { return lone(px, W, H, 0); }
    /** 카드 한 장이 조금 위나 아래에 떠 있으면 누를 높이, 없으면 -1. 오래 막혔을 때만 쓴다. */
    static int loneY(int[] px, int W, int H) { for (int d = 0; d <= 64; d += 8) { if (lone(px, W, H, -d)) return 585 - d; if (d > 0 && d <= 32 && lone(px, W, H, d)) return 585 + d; } return -1; }
    private static boolean lone(int[] px, int W, int H, int up) {
        if (Math.abs(H * 9 - W * 16) >= W / 10) return false;
        for (int t = 1; t < 5; t++) { // 회색(일반)은 버튼과 헷갈려서 뺀다
            int ok = 0;
            for (int side = 0; side < 4; side++) {
                double top = 0; for (int d = -8; d <= 8; d += 2) {
                    int n = 0, m = 0;
                    for (int k = -70; k <= 70; k += 4) {
                        int x = side < 2 ? (side == 0 ? 275 : 447) + d : 361 + k, y = up + (side < 2 ? 560 + k : (side == 2 ? 474 : 646) + d);
                        int c = px[Math.min(H - 1, y * H / 1280) * W + Math.min(W - 1, x * W / 720)]; n++;
                        if (Math.abs((c >> 16 & 255) - TINT[t][0]) + Math.abs((c >> 8 & 255) - TINT[t][1]) + Math.abs((c & 255) - TINT[t][2]) < 75) m++;
                    }
                    top = Math.max(top, m / (double) n);
                }
                if (top >= (side == 3 ? .5 : .75)) ok++; // 아래쪽은 그림 표시가 테두리를 가린다
            }
            if (ok == 4) return true;
        }
        return false;
    }

    private static boolean mark(int c) { int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255; return r < 95 && g > 165 && b > 150 && g >= b - 12 || r > 185 && g > 70 && g < 125 && b < 80; }
    /** 고를 수 있는 카드에는 왼쪽 위에 청록색 또는 주황색 밴 표시가 있다. */
    private static boolean icon(int[] px, int W, int H, Slot s, double u) {
        int n = 0, st = Math.max(1, (int) (u / 2)); long sy = 0;
        for (int y = (int) (s.y - 34 * u); y < s.y + 2 * u; y += st) for (int x = (int) (s.x - 38 * u); x < s.x - 28 * u; x += st) {
            if (x < 0 || y < 0 || x >= W || y >= H) continue;
            if (mark(px[y * W + x])) { n++; sy += y; }
        }
        if (n < 12) return false; double X = s.x - 33.3 * u, Y = sy / (double) n; // 가로 자리는 카드마다 같다
        for (int k = 0; k < 3; k++) { // 카드 위쪽 배경빛이 섞여도 표시가 몰린 높이로 모은다
            double b = 0; int m = 0; for (int y = Math.max(0, (int) (Y - 8 * u)); y < Math.min(H, Y + 8 * u); y += st) for (int x = Math.max(0, (int) (X - 6 * u)); x < Math.min(W, X + 6 * u); x += st) if (mark(px[y * W + x])) { b += y; m++; }
            if (m == 0) break; Y = b / m; }
        s.ix = (int) X; s.iy = Math.abs(H * 9 - W * 16) < W / 10 ? H * 61 / 160 : (int) Y; return true; // 9:16 화면에서는 세로 자리도 늘 같다
    }
}
