package kr.autofarm.card;

import java.util.*;

/** 잔향 교환 순서. 앞에 있는 보상부터 정한 횟수만큼 사고, 못 사게 되면 다음 보상으로 넘어간다. 안드로이드 의존성이 없다. */
final class Echo {
    static final String[] NAMES = {"골드", "EXP", "에픽+ 장비상자", "전설 장비상자", "맥주 +1", "스탯포인트", "마력 주입 (장비 티어 +1)"};
    static final int[] COST = {1, 1, 1, 3, 3, 3, 5}, Y = {566, 620, 676, 733, 788, 845, 900}; // 교환 버튼 높이 (720x1280)
    static final int[] LIMITS = {0, 1, 2, 3, 5}; // 0은 살 수 있을 때까지
    static final int EXP = 1;

    /** "3:1,1:0" → {{3, 1}, {1, 0}}. 잘못된 항목은 버린다. */
    static int[][] parse(String s) {
        List<int[]> l = new ArrayList<>(); boolean[] seen = new boolean[NAMES.length];
        for (String e : s.split(",")) { String[] q = e.split(":"); if (q.length != 2) continue; try { int i = Integer.parseInt(q[0]), n = Integer.parseInt(q[1]); if (i < 0 || i >= NAMES.length || n < 0 || seen[i]) continue; seen[i] = true; l.add(new int[]{i, n}); } catch (NumberFormatException x) { } }
        return l.toArray(new int[0][]);
    }
    static String save(int[][] a) { StringBuilder b = new StringBuilder(); for (int[] e : a) b.append(b.length() > 0 ? "," : "").append(e[0]).append(':').append(e[1]); return b.toString(); }
    static String brief(int i) { String s = NAMES[i]; int k = s.indexOf(' '); return k < 0 || i == 3 ? i == 3 ? "전설 상자" : s : i == 2 ? "에픽 상자" : i == 4 ? "맥주" : "마력 주입"; }
    static String text(int[][] a) { if (a.length == 0) return "직접 고르게 멈춤"; StringBuilder b = new StringBuilder(); for (int[] e : a) b.append(b.length() > 0 ? " → " : "").append(brief(e[0])).append(e[1] > 0 ? " " + e[1] + "번" : ""); return b.toString(); }

    private final int[] got = new int[NAMES.length], miss = new int[NAMES.length]; private int wait = -1; private long at, idleAt = -1; private float[] before; private int sent;
    static final int GAP = 100, BURST = 18; // 0.1초 간격이면 몇 번은 새므로 넉넉히 누른다. 잔향이 떨어진 뒤 더 눌러도 아무 일도 없다.
    int times = 1; // 이번에 누를 횟수
    /** 새 교환 창을 만나기 전에 부른다. */
    void reset() { Arrays.fill(got, 0); Arrays.fill(miss, 0); wait = -1; idleAt = -1; before = null; }

    /** 하나 살 때마다 바뀌는 자리: '남은 잔향' 숫자와 '이번 보상' 글자 */
    static float[] mark(Scene s) { float[] a = s.patch(236, 192, 22, 16), b = s.patch(105, 245, 150, 14), r = Arrays.copyOf(a, a.length + b.length); System.arraycopy(b, 0, r, a.length, b.length); return r; }
    /** 다음에 살 보상 번호. -1 기다림, -2 살 것이 없음. */
    int next(Scene s, int[][] want, long now) {
        if (sent > 1 && now - at < sent * GAP + 150) return -1; // 연달아 누르는 중
        float[] left = mark(s);
        if (wait >= 0) { // 숫자가 바뀌어야 산 것으로 센다
            if (Scene.differs(before, left)) { got[wait]++; miss[wait] = 0; wait = -1; }
            else if (now - at < 3500) return -1; else { miss[wait]++; wait = -1; }
        }
        boolean hid = s.color(492, 620)[0] < 35 && s.color(492, 676)[0] < 40; if (now - at < 350) { idleAt = -1; return -1; } // '획득' 안내가 EXP와 에픽 상자 줄을 가린다
        for (int[] e : want) if ((e[1] == 0 || got[e[0]] < e[1]) && miss[e[0]] < 5 && (hid && (e[0] == 1 || e[0] == 2) || s.green(492, Y[e[0]]))) { idleAt = -1; if (hid && (e[0] == 1 || e[0] == 2)) return -1; times = sent = e[1] == 0 && e[0] < 2 ? BURST : 1; wait = e[0]; at = now; before = left; return e[0]; }
        if (hid) { idleAt = -1; return -1; } if (idleAt < 0) idleAt = now; return now - idleAt < 900 ? -1 : -2;
    }
}
