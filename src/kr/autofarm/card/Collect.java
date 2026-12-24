package kr.autofarm.card;

import java.util.*;

/** 메뉴처럼 멈춘 화면 중 처음 보는 것만 골라낸다. 계속 움직이는 전투는 가끔만 남긴다. */
final class Collect {
    static final int GW = 27, GH = 48;
    private final ArrayDeque<float[]> seen = new ArrayDeque<>(); private float[] prev; private int still; private long moving = Long.MIN_VALUE / 2;
    int count;

    boolean want(int[] px, int w, int h, long now) {
        float[] t = thumb(px, w, h); still = prev != null && diff(prev, t) < 1.2f ? still + 1 : 0; prev = t;
        if (still == 0) { if (now - moving < 25000) return false; moving = now; count++; return true; }
        for (float[] s : seen) if (diff(s, t) < 5f) return false;
        if (seen.size() >= 60) seen.removeFirst(); seen.addLast(t); count++; return true;
    }
    static float[] thumb(int[] px, int w, int h) {
        float[] t = new float[GW * GH]; int k = 0;
        for (int y = 0; y < GH; y++) for (int x = 0; x < GW; x++) {
            int s = 0, n = 0;
            for (int b = 0; b < 4; b++) for (int a = 0; a < 4; a++) { int c = px[(int) ((y + (b + .5) / 4) * h / GH) * w + (int) ((x + (a + .5) / 4) * w / GW)]; s += (c >> 16 & 255) + (c >> 8 & 255) + (c & 255); n += 3; }
            t[k++] = s / (float) n;
        }
        return t;
    }
    static float diff(float[] a, float[] b) { float s = 0; for (int i = 0; i < a.length; i++) s += Math.abs(a[i] - b[i]); return s / a.length; }
}
