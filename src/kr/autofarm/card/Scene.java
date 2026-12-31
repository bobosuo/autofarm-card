package kr.autofarm.card;

import java.util.*;

/** 화면을 360x640 회색으로 줄여 글자 틀로 어떤 창인지 알아낸다. 안드로이드 의존성이 없다. */
final class Scene {
    static final int W = 360, H = 640;
    private static final class T { int x, y, w, h; float[] v; }
    static final class Hit { String name = ""; float score; int x, y; } // x, y: 찾은 글자의 가운데(720x1280 기준)
    private final Map<String, T> ts = new HashMap<>();
    private final float[] g = new float[W * H]; private int[] px; private int pw, ph;

    Scene(byte[] b) {
        int p = 4, n = b[p++];
        for (int i = 0; i < n; i++) {
            int l = b[p++]; String s = new String(b, p, l, java.nio.charset.StandardCharsets.US_ASCII); p += l;
            T t = new T(); t.x = (b[p] & 255) << 8 | b[p + 1] & 255; t.y = (b[p + 2] & 255) << 8 | b[p + 3] & 255; t.w = b[p + 4] & 255; t.h = b[p + 5] & 255; p += 6;
            t.v = new float[t.w * t.h]; double m = 0, q = 0;
            for (int k = 0; k < t.v.length; k++) { t.v[k] = b[p++] & 255; m += t.v[k]; } m /= t.v.length;
            for (float v : t.v) q += (v - m) * (v - m); double r = 1 / Math.sqrt(q); for (int k = 0; k < t.v.length; k++) t.v[k] = (float) ((t.v[k] - m) * r);
            ts.put(s, t);
        }
    }
    /** 16:9 세로 화면만 다룬다. */
    static boolean fits(int w, int h) { return w >= 540 && Math.abs(w * 16 - h * 9) < h / 8; }

    void set(int[] px, int w, int h) {
        this.px = px; pw = w; ph = h; int m = w >= 720 ? Math.max(2, w / W) : 2;
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
            float s = 0;
            for (int b = 0; b < m; b++) for (int a = 0; a < m; a++) {
                int c = px[(int) ((y + (b + .5) / m) * h / H) * w + (int) ((x + (a + .5) / m) * w / W)];
                s += .299f * (c >> 16 & 255) + .587f * (c >> 8 & 255) + .114f * (c & 255);
            }
            g[y * W + x] = s / (m * m);
        }
    }
    Hit find(String n, int dx, int up, int down) {
        T t = ts.get(n); Hit r = new Hit(); int k = t.w * t.h;
        for (int y = Math.max(0, t.y - up); y <= Math.min(H - t.h, t.y + down); y++) for (int x = Math.max(0, t.x - dx); x <= Math.min(W - t.w, t.x + dx); x++) {
            double s = 0, q = 0, d = 0;
            for (int b = 0, i = 0; b < t.h; b++) for (int a = 0, o = (y + b) * W + x; a < t.w; a++, o++, i++) { float v = g[o]; s += v; q += v * v; d += v * t.v[i]; }
            double var = q - s * s / k; if (var < k * 9) continue; float v = (float) (d / Math.sqrt(var));
            if (v > r.score) { r.score = v; r.x = 2 * x + t.w; r.y = 2 * y + t.h; }
        }
        if (r.score >= .8f) r.name = n; return r;
    }
    private boolean near(String n) { return !find(n, 4, 4, 4).name.isEmpty(); }
    /** 절반 크기 그림의 한 조각. 숫자가 바뀌었는지 볼 때 쓴다. */
    float[] patch(int x, int y, int w, int h) { float[] r = new float[w * h]; for (int b = 0; b < h; b++) System.arraycopy(g, (y + b) * W + x, r, b * w, w); return r; }
    static boolean differs(float[] a, float[] b) { float n = 0; for (int i = 0; i < a.length; i++) { float d = Math.abs(a[i] - b[i]); if (d > 12) n += d; } return n >= 90; }
    /** 720x1280 기준 점 둘레의 평균색 */
    int[] color(int x, int y) {
        int r = 0, a = 0, b = 0, n = 0;
        for (int j = -4; j <= 4; j += 2) for (int i = -8; i <= 8; i += 2) { int c = px[Math.min(ph - 1, (y + j) * ph / 1280) * pw + Math.min(pw - 1, (x + i) * pw / 720)]; r += c >> 16 & 255; a += c >> 8 & 255; b += c & 255; n++; }
        return new int[]{r / n, a / n, b / n};
    }
    boolean green(int x, int y) { int[] c = color(x, y); return c[1] > 105 && c[1] > c[0] + 40 && c[1] > c[2] + 15; }
    private boolean gray(int x, int y) { int[] c = color(x, y); return Math.abs(c[0] - c[1]) < 22 && Math.abs(c[1] - c[2]) < 32 && c[1] > 55 && c[1] < 135; }

    /** 오른쪽 아래 속도 버튼이 밝은 주황색인 비율. 창이 떠서 어두워지면 0이 된다. */
    private double orange() {
        int n = 0, k = 0;
        for (int y = 736; y < 770; y += 2) for (int x = 642; x < 692; x += 2) { int c = px[y * ph / 1280 * pw + x * pw / 720], r = c >> 16 & 255, a = c >> 8 & 255, b = c & 255; n++; if (r > 200 && r > b + 90 && a > 90) k++; }
        return k / (double) n;
    }

    /** 가장 아래쪽의 넓은 회색 버튼(닫기, 거절, 그대로 둔다 따위) 가운데. 없으면 null. 카드 창의 작은 회색 버튼은 폭으로 걸러진다. */
    int[] grayButton() {
        for (int y = 1240; y > 200; y -= 6) {
            int run = 0, end = 0; for (int x = 90; x <= 634; x += 4) { if (x < 630 && slate(x, y)) { run++; end = x; continue; }
                if (run * 4 >= 170) { int mid = end - (run - 1) * 2, top = y; while (top > y - 90 && slate(end - 8, top - 4)) top -= 4; if (y - top >= 14 && Math.abs(mid - 360) < 150) return new int[]{mid, Math.max(top, y - 24)}; }
                run = 0; }
        }
        return null;
    }
    /** 창을 닫는 빨간 X 버튼 가운데. 뒤에 깔려 어두워진 것은 빼고, 여러 개면 가장 밝은 것. 없으면 null. */
    int[] xButton() {
        // 화면 높이를 꽉 채우는 창은 X가 위로 반쯤 잘려 있어 글자 틀로는 못 찾는다. 빨간 바탕과 X의 흰 다리만 본다.
        { int[] l = color(584, 31), r = color(616, 31), a = color(591, 20), b = color(611, 20), o = color(556, 31); if (l[0] > 130 && l[1] < 75 && l[2] < 75 && r[0] > 130 && r[1] < 75 && r[2] < 75 && o[0] < 110 && a[1] > l[1] + 35 && b[1] > r[1] + 25) return new int[]{601, 16}; }
        T t = ts.get("xb"); int k = t.w * t.h; int[] best = null; float top = 0;
        for (int y = 0; y <= H * 7 / 10; y++) for (int x = W / 2; x <= W - t.w; x++) {
            if (g[(y + t.h / 2) * W + x + t.w / 2] < 150) continue; // X의 가운데는 하얗다
            double s = 0, q = 0, d = 0; for (int b = 0, i = 0; b < t.h; b++) for (int a = 0, o = (y + b) * W + x; a < t.w; a++, o++, i++) { float v = g[o]; s += v; q += v * v; d += v * t.v[i]; }
            double var = q - s * s / k; if (var < k * 400) continue; float v = (float) (d / Math.sqrt(var)); if (v < .86f) continue;
            int cx = 2 * x + t.w, cy = 2 * y + t.h; int[] r = color(cx + 18, cy + 6); if (r[0] < 130 || r[1] > 75 || r[2] > 75) continue;
            if (v + r[0] / 255f > top) { top = v + r[0] / 255f; best = new int[]{cx, cy}; }
        }
        return best;
    }
    private boolean slate(int x, int y) { int c = px[y * ph / 1280 * pw + x * pw / 720], r = c >> 16 & 255, a = c >> 8 & 255, b = c & 255; return Math.abs(r - 83) < 15 && Math.abs(a - 92) < 15 && Math.abs(b - 107) < 17; }

    /** 일괄 판매 창의 버튼이 눌려 켜져 있으면 1, 꺼져 있으면 0, 모르면 -1. 켜지면 오른쪽, 꺼지면 왼쪽 테두리가 밝다. */
    int pressed(int x, int y, int w) {
        float l = edge((x - w) / 2, y / 2), r = edge((x + w) / 2, y / 2);
        return l < 62 && r > 72 && r - l > 25 ? 1 : l > 68 && r < 62 && l - r > 20 ? 0 : -1;
    }
    private float edge(int x, int y) {
        float m = 0; for (int a = x - 2; a <= x + 2; a++) { float s = 0; for (int b = y - 6; b <= y + 6; b++) s += g[b * W + a]; m = Math.max(m, s / 13); } return m;
    }
    /** "같은 장비 남길 개수" 숫자. 0~3이 아니거나 흐리면 -1, 창은 맞는데 다른 숫자면 9 */
    int keep() {
        float a = 0, b = 0; int k = -1; for (int i = 0; i < 4; i++) { float v = find("k" + i, 2, 2, 2).score; if (v > a) { b = a; a = v; k = i; } else b = Math.max(b, v); }
        return a >= .88f && a - b >= .05f ? k : a < .8f ? 9 : -1;
    }

    Hit read() {
        Hit h = new Hit();
        // 속도 버튼이 밝으면 떠 있는 창이 없는 전투 화면이다. 가장 흔한 화면이라 먼저 본다.
        if (near("wake")) { h.name = "wake"; return h; } // 보스 각성 창은 속도 버튼이 밝은 채로 뜬다
        if (orange() > .15 && near("x4")) { h.name = near("fast") ? "fast" : "fight"; return h; }
        // 위에 겹쳐 뜨는 창부터 본다.
        { Hit q = find("gain", 4, 110, 60); if (!q.name.isEmpty()) { h.name = "gain"; h.x = 573; h.y = Math.max(20, q.y - 94); return h; } } // 상자에서 나온 장비 창. 설명 길이에 따라 높이가 달라진다
        for (String n : new String[]{"info", "final", "pless", "pbuy", "rift", "exam", "over", "lab", "brew", "full", "sellok", "bulk", "shop", "town", "again", "cont", "warn", "x2", "last", "deep1", "deepn", "life", "altar", "orbit", "trial", "win", "clear", "prep", "prep2", "map", "camp"}) {
            if (n.equals("sellok")) { Hit w = find(n, 4, 6, 20); if (!w.name.isEmpty()) { h = w; break; } continue; } // 에픽 이상이 들어 있으면 경고 줄이 늘어 버튼이 내려간다
            if (!n.equals("win")) { if (near(n)) { h.name = n; break; } continue; }
            Hit w = find("win", 34, 5, 5); if (!w.name.isEmpty()) { h = w; break; } // 버튼이 셋이면 왼쪽에, 둘이면 조금 오른쪽에 있다
        }
        if (h.name.equals("warn") && color(233, 660)[2] < 90 || h.name.equals("prep") && !green(320, 1170) || h.name.equals("prep2") && !green(250, 1165) || h.name.equals("clear") && !green(200, 1190) || h.name.equals("camp") && !green(180, 1234) || h.name.equals("cont") && !green(230, 683)
            || h.name.equals("pless") && (!green(180, 692) || color(400, 692)[0] < 115)
            || h.name.equals("exam") && !green(200, 792) || h.name.equals("over") && (!green(170, 625) || !green(415, 625) || !green(290, 976))
            || h.name.equals("lab") && (!green(170, 625) || !green(415, 974)) || h.name.equals("brew") && (!green(170, 659) || !green(415, 1010)) || h.name.equals("rift") && !green(200, 795) || h.name.equals("full") && !green(400, 731) || h.name.equals("sellok") && (!green(400, h.y) || !near("shop"))
            || h.name.equals("bulk") && !green(150, 799) || h.name.equals("shop") && color(150, 799)[1] < 74
            || h.name.equals("win") && color(h.x, 1178)[0] < 115 || h.name.equals("again") && color(400, 716)[0] < 125) h.name = "";
        if (h.name.isEmpty()) { Hit s = find("dead", 3, 30, 30); if (s.name.isEmpty()) { s = find("resume", 3, 20, 20); if (!s.name.isEmpty() && !green(250, 1235 - s.y)) s.name = ""; } if (!s.name.isEmpty()) h = s; } // 죽었을 때 뜨는 CONTINUE? 창과 그 뒤의 되돌리기 완료 창
        // 제목으로만 알아보는 창. 안에 든 장비 설명 길이에 따라 높이가 달라져서 위아래로 넓게 찾고, 가장 닮은 것을 고른다.
        if (h.name.isEmpty() && wide()) { Hit b = null; for (String n : EVENT) { Hit s = find(n, 2, n.equals("box") ? 56 : 24, n.equals("box") ? 36 : 24); if (!s.name.isEmpty() && (b == null || s.score > b.score)) b = s; } if (b != null) h = b; }
        if (h.name.isEmpty()) for (String n : new String[]{"close", "no", "flee"}) {
            Hit s = find(n, 5, 200, 120); if (!s.name.isEmpty() && gray(s.x - 90, s.y) && gray(s.x + 90, s.y)) { h = s; break; }
        }
        if (h.name.isEmpty() && log()) h.name = "log";
        return h;
    }
    /** 화면 위쪽을 덮는 전투 기록 창인지: 제목이 없어서 오른쪽 위의 빨간 X 자리로 알아본다. */
    private boolean log() { for (int[] q : new int[][]{{700, 111}, {682, 125}}) { int[] c = color(q[0], q[1]); if (c[0] < 130 || c[1] > 75 || c[2] > 75) return false; } int[] b = xButton(); return b != null && Math.abs(b[0] - 682) < 5 && Math.abs(b[1] - 105) < 5; }
    /** 아래쪽에 창 너비만 한 회색 버튼이 있는지. 없으면 제목을 찾지 않아 카드 화면이 느려지지 않는다. */
    private boolean wide() { for (int y = 862; y <= 974; y += 6) if (gray(160, y) && gray(230, y) && gray(490, y) && gray(560, y)) return true; return false; }
    /** 특수 물약이 가득 찼는지: 칸 둘레가 두꺼운 주황색으로 바뀌어 깜박인다. 숫자는 읽지 않아 상한이 24가 아니어도 된다. */
    boolean charged() {
        int n = 0; for (int x : new int[]{505, 629}) for (int y : new int[]{970, 995, 1020}) { int k = 0; for (int i = -2; i <= 2; i++) { int c = px[y * ph / 1280 * pw + (x + i) * pw / 720], r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255; if (r > 150 && r > g + 50 && r > b + 60) k++; } if (k >= 3) n++; }
        return n >= 5;
    }
    /** 죽은 창의 버튼 가운데. 0 광고 없이 추가 되돌리기, 1 골드 되돌리기, 2 죽음 받아들이기. 글자와 켜진 색이 모두 맞을 때만 돌려주고, 아니면 null. 광고 버튼(긴급 탈출)은 찾지 않는다. */
    int[] revive(int k) {
        Hit s = k == 0 ? find("rvfree", 20, 40, 40) : k == 1 ? find("rvgold", 50, 40, 40) : find("die", 6, 50, 50); if (s.name.isEmpty()) return null;
        int[] c = color(s.x, s.y - (k == 0 ? 17 : 19)); boolean on = k == 0 ? c[0] > 180 && c[1] < 105 && c[2] < 75 : k == 1 ? green(s.x, s.y - 19) : c[0] > 115 && c[1] < 70 && c[2] < 70;
        return on ? new int[]{s.x, s.y} : null;
    }
    static final String[] EVENT = {"fate", "pact", "dash", "blood", "ash", "mutate", "box"};
    /** 버튼이 켜져 있는지: 글자 왼쪽이 초록(피의 계약은 빨강) */
    boolean bright(int x, int y, boolean red) { int[] c = color(x - 38, y); return red ? c[0] > 120 && c[1] < 80 && c[2] < 80 : green(x - 38, y); }
    /** 포션 10개 버튼이 켜져 있고 값이 1,000골드 그대로인지 */
    boolean potion() { return near("p10") && green(452, 690); }
    boolean freeBeer(boolean boss) { return near(boss ? "beer2" : "beer"); }
    Stages stages; // 지도 자료
    int where() { return stages.where(g); }
    int title() { return stages.title(g); }
}
