package kr.autofarm.card;

import java.util.*;

/** 스테이지 지도. 지도 전체를 이어 붙여 잰 스테이지 자리를 갖고, 화면에 보이는 이름표로 지도가 얼마나 밀려 있는지 알아낸다. 안드로이드 의존성이 없다. */
final class Stages {
    static final String[] NAMES = {"1-1", "1-2", "1-3A", "1-3B", "1-4A", "1-4B", "1-5", "2-1", "2-2", "2-3A", "2-3B", "2-4A", "2-4B", "2-5", "3-1", "3-2", "3-3A", "3-3B", "3-4A", "3-4B", "3-5",
        "4-1", "4-2", "4-3A", "4-3B", "4-4A", "4-4B", "4-5", "5-1", "5-2", "5-3A", "5-3B", "5-4A", "5-4B", "5-5", "6-1", "6-2", "6-3A", "6-3B", "6-4", "6-5"};
    static final int HOME = 35; // 6-1
    private static final int W = Scene.W, TOP = 72, END = 378; // 지도가 가려지지 않는 높이 (절반 크기 좌표)
    private final int n; private final int[] X, Y, x0, y0, w, h; private final float[][] t; private final char[] gc; private final int[] gw, gh; private final float[][] gt;

    Stages(byte[] b) {
        int p = 4; n = b[p++]; X = new int[n]; Y = new int[n]; x0 = new int[n]; y0 = new int[n]; w = new int[n]; h = new int[n]; t = new float[n][];
        if (n != NAMES.length) throw new IllegalArgumentException("지도 자료");
        for (int i = 0; i < n; i++) {
            int l = b[p++]; if (!NAMES[i].equals(new String(b, p, l, java.nio.charset.StandardCharsets.US_ASCII))) throw new IllegalArgumentException("지도 순서"); p += l;
            X[i] = u(b, p); Y[i] = u(b, p + 2); x0[i] = u(b, p + 4); y0[i] = u(b, p + 6); w[i] = b[p + 8] & 255; h[i] = b[p + 9] & 255; p += 10; t[i] = norm(b, p, w[i] * h[i]); p += w[i] * h[i];
        }
        int k = b[p++]; gc = new char[k]; gw = new int[k]; gh = new int[k]; gt = new float[k][];
        for (int i = 0; i < k; i++) { gc[i] = (char) b[p]; gw[i] = b[p + 1]; gh[i] = b[p + 2]; p += 3; gt[i] = norm(b, p, gw[i] * gh[i]); p += gw[i] * gh[i]; }
    }
    private static int u(byte[] b, int p) { return (b[p] & 255) << 8 | b[p + 1] & 255; }
    private static float[] norm(byte[] b, int p, int k) {
        float[] v = new float[k]; double m = 0, q = 0; for (int i = 0; i < k; i++) { v[i] = b[p + i] & 255; m += v[i]; } m /= Math.max(1, k);
        for (float a : v) q += (a - m) * (a - m); double r = q > 0 ? 1 / Math.sqrt(q) : 0; for (int i = 0; i < k; i++) v[i] = (float) ((v[i] - m) * r); return v;
    }
    private static float ncc(float[] g, int x, int y, float[] v, int w, int h) {
        double s = 0, q = 0, d = 0; for (int b = 0, i = 0; b < h; b++) for (int a = 0, o = (y + b) * W + x; a < w; a++, o++, i++) { float c = g[o]; s += c; q += c * c; d += c * v[i]; }
        double var = q - s * s / (w * h); return var < w * h * 9 ? 0 : (float) (d / Math.sqrt(var));
    }
    int x(int i) { return X[i]; }
    int y(int i) { return Y[i]; }

    /** 화면 맨 위가 지도의 몇 번째 줄인지(720x1280 기준). 모르면 Integer.MIN_VALUE. */
    int where(float[] g) {
        float best = 0, second = 0; int at = 0, cnt = 0, max = y0[0] + 60;
        for (int o = -140; o < max; o++) {
            float s = 0; int k = 0; for (int i = 0; i < n; i++) { int y = y0[i] - o; if (w[i] == 0 || y < TOP || y + h[i] > END) continue; s += Math.max(0, ncc(g, x0[i], y, t[i], w[i], h[i])); k++; }
            if (k < 2) continue; s /= k;
            if (s > best) { if (Math.abs(o - at) > 3) second = best; best = s; at = o; cnt = k; } else if (Math.abs(o - at) > 3 && s > second) second = s;
        }
        return best >= (cnt < 3 ? .8f : .68f) && best - second >= .15f ? at * 2 : Integer.MIN_VALUE;
    }
    /** 출정 창 제목의 스테이지. 확실하지 않으면 -1. */
    int title(float[] g) {
        char a = glyph(g, 110, "123456"), b = glyph(g, 127, "12345"); if (a == 0 || b == 0) return -1;
        String s = a + "-" + b; for (int i = 0; i < n; i++) if (NAMES[i].equals(s)) return i;
        char c = glyph(g, 136, "AB"); if (c == 0) return -1; s += c; for (int i = 0; i < n; i++) if (NAMES[i].equals(s)) return i; return -1;
    }
    private char glyph(float[] g, int x, String set) {
        float best = 0, second = 0; char r = 0;
        for (int i = 0; i < gc.length; i++) { if (set.indexOf(gc[i]) < 0) continue; float m = 0; for (int dy = -2; dy <= 2; dy++) for (int dx = -3; dx <= 3; dx++) m = Math.max(m, ncc(g, x + dx, 36 + dy, gt[i], gw[i], gh[i]));
            if (m > best) { second = best; best = m; r = gc[i]; } else second = Math.max(second, m); }
        return best >= .75f && best - second >= .06f ? r : 0;
    }
}
