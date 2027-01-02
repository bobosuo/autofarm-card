package kr.autofarm.card;

import java.util.*;

/** 판독 결과를 받아 무엇을 누를지 정한다. 층이나 화면 문구에 의존하지 않고, 안드로이드 의존성도 없다. */
public final class Brain {
    public interface Scorer { float of(int id, boolean plus); default boolean want(int id) { return true; } default boolean near(int id) { return true; } default int ban(int[] ids) { return 0; } }
    public static final class Act {
        public static final int NONE = 0, TAP = 1, STUCK = 2, REROLL = 3, BAN = 4;
        public int type = NONE, id, x, y; public String why = ""; public boolean fresh; // fresh: 새 선택창을 처음 확정함
    }
    static final long COOL = 1000, UNREAD_WAIT = 2500, BLIND_WAIT = 6000, LOST = 3500;

    private int[] prev = new int[0]; private int[] run = new int[0], lit = new int[0]; private int turn;
    private final Set<Integer> done = new HashSet<>(), known = new HashSet<>(), counted = new HashSet<>();
    private long since = -1, stepAt = -1, lastSeen = -1, tapAt = -1, exhausted = -1, backoff = -1;
    private int tapId, tapN, strikes; private boolean icons, announced;
    public int picks; // 확인된 선택 수
    public int freeLimit, goldLimit, goldUsed; // 선택창마다 무료 리롤 수, 한 판 골드 리롤 수
    public static final int BANS = 3, KEYBANS = 1; // 게임의 한 판 밴 횟수
    public boolean banOn; public int banUsed, keyBanUsed; private long banAt = -1; private int banId, banMiss; private boolean banKey;
    private int alone; private long aloneAt = -1, aloneSince, missAt = -1; private long[] litAt = new long[0];
    private int freeUsed, freeMiss, goldHere; private final Set<Integer> before = new HashSet<>();

    public void reset() { prev = new int[0]; run = lit = new int[0]; closed(); picks = goldUsed = banUsed = keyBanUsed = 0; backoff = -1; }
    private void session() {
        done.clear(); known.clear(); counted.clear(); since = stepAt = lastSeen = tapAt = exhausted = banAt = -1; tapId = tapN = strikes = banId = banMiss = 0; icons = announced = false;
    }
    private void closed() { session(); freeUsed = freeMiss = goldHere = 0; before.clear(); }
    private void confirm(int id) { freeUsed = freeMiss = goldHere = 0; before.clear(); done.add(id); if (counted.add(id)) picks++; }

    public Act step(Reader.Result r, long now, Scorer sc, boolean blind) {
        Act a = new Act(); Reader.Slot[] s = r.slots; int n = s.length;
        if (prev.length != n) { prev = new int[n]; run = new int[n]; lit = new int[n]; litAt = new long[n]; }
        List<Reader.Slot> ok = new ArrayList<>(); int unread = 0, framed = 0, colored = 0; boolean anyIcon = false;
        for (int i = 0; i < n; i++) {
            boolean f = s[i].fair() || s[i].strong();
            run[i] = f && prev[i] == s[i].id ? run[i] + 1 : f ? 1 : 0; prev[i] = f ? s[i].id : 0;
            // 이 창에서 이미 확인한 이름이면 한 번만 다시 보여도 인정한다.
            if (f && known.contains(s[i].id) || run[i] >= (s[i].strong() ? 2 : 3)) ok.add(s[i]);
            else unread++;
            if (s[i].grade < 0) lit[i] = 0; else { if (lit[i] == 0) litAt[i] = now; if (lit[i] < 2 || now - litAt[i] >= 650) lit[i]++; }
            if (s[i].grade >= 0 && s[i].icon) framed++; if (s[i].grade >= 0) colored++;
            if (s[i].icon && s[i].grade >= 0) anyIcon = true;
        }
        if (lastSeen >= 0 && now - lastSeen > LOST) {
            // 창이 닫혔다. 마지막으로 누른 카드는 받은 것으로 본다.
            if (tapId != 0) confirm(tapId);
            closed();
        }
        // 카드가 한 장뿐이면(키스톤 강화 따위) 이름을 몰라도 고를 것이 그것뿐이다.
        boolean only = r.lone && n == 3 && tapId == 0 && banId == 0; for (Reader.Slot q : ok) only &= q == s[1];
        if (only) {
            if (alone++ == 0) aloneSince = now; if (alone < 4 || now - aloneSince < 1200 || now < aloneAt) { a.why = "카드 한 장 확인 중"; return a; }
            if (aloneAt < 0) picks++; aloneAt = now + 2500; a.type = Act.TAP; a.id = s[1].fair() ? s[1].id : 0; a.x = 360; a.y = s[1].y + (int) (12 * r.unit); a.why = "카드가 한 장뿐"; a.fresh = true; return a;
        }
        alone = 0; if (aloneAt >= 0 && now > aloneAt + 3000) aloneAt = -1;
        if (ok.isEmpty()) {
            if (framed >= 2 || n == 3 && colored == 3) { // 밴을 다 쓰면 밴 표시가 없다
                if (since < 0) since = now; lastSeen = now; a.why = "카드 이름 확인 중";
                if (now - since > BLIND_WAIT && now >= backoff) {
                    Reader.Slot b = null; for (Reader.Slot q : s) if ((q.icon || framed < 2) && (b == null || q.grade > b.grade)) b = q;
                    backoff = now + 5000; a.fresh = !announced; announced = true;
                    if (blind && b != null) { a.type = Act.TAP; a.id = 0; a.x = b.x; a.y = b.y + (int) (12 * r.unit); a.why = "이름 미확인 · 높은 등급 선택"; }
                    else { a.type = Act.STUCK; a.why = "카드 이름을 읽지 못함"; }
                }
            }
            return a;
        }
        // 이전 창과 카드가 전부 바뀌었으면 새 선택창이다. 일부가 남아 있으면 같은 창의 추가 선택이다.
        boolean overlap = known.isEmpty(); for (Reader.Slot q : ok) if (known.contains(q.id)) overlap = true;
        if (!overlap && ok.size() >= 2) { if (tapId != 0) confirm(tapId); session(); }
        if (since < 0) since = now;
        lastSeen = now; if (anyIcon) icons = true;
        boolean added = false; for (Reader.Slot q : ok) added |= known.add(q.id);
        if (added && exhausted >= 0) { exhausted = -1; strikes = 0; }

        // 누른 카드의 밴 표시가 꺼졌거나 카드가 치워졌고 나머지는 고를 수 있으면, 더 기다리지 않고 다음 카드로 간다.
        boolean gone = false; if (tapId != 0 && anyIcon) { Reader.Slot t = null; for (Reader.Slot q : ok) if (q.id == tapId) t = q; if (t != null) missAt = -1; else if (missAt < 0) missAt = now;
            gone = t != null ? !t.icon && now - tapAt >= 450 : now - tapAt >= 900 && now - missAt >= 450; } else missAt = -1;
        if (!gone && tapAt >= 0 && now - tapAt < (tapId == 0 ? 1600 : COOL)) { a.why = "선택 확인 중"; return a; }
        if (tapId != 0) {
            Reader.Slot t = null; for (Reader.Slot q : ok) if (q.id == tapId) t = q;
            boolean stay = t != null && (t.icon || !icons && tapN < 2);
            if (stay && tapN < 3) return tap(a, t, r.unit, now, "다시 누름");
            if (!gone && t == null && now - tapAt < 2200) { a.why = "선택 확인 중"; return a; }
            if (stay) done.add(tapId); else confirm(tapId);
            tapId = 0; tapN = 0; stepAt = now;
        }
        if (banId != 0) { // 밴을 눌렀다. 그 카드가 표시까지 그대로 남아 있으면 먹지 않은 것이다.
            Reader.Slot t = null; for (Reader.Slot q : ok) if (q.id == banId) t = q;
            if (t == null && unread > 0 && now - tapAt < 5000) { a.why = "밴 확인 중"; return a; }
            if (t != null && t.icon) {
                if (++banMiss < 2) return ban(a, t, now);
                if (banKey) keyBanUsed = KEYBANS; else banUsed = BANS; // 두 번 눌러도 안 되면 이 판에서는 더 쓰지 않는다.
            } else if (t != null && anyIcon) confirm(banId); // 밴이 아니라 선택이 됐다.
            banId = 0; stepAt = now; banAt = now;
        }
        if (now < backoff) { a.why = "잠시 대기"; return a; }
        // 밴 직후에는 밴 표시가 잠깐 사라진다. 밴이 남았으면 다시 나올 때까지 기다린다.
        if (banAt >= 0 && !anyIcon && now - banAt < 3000 && (banKey ? keyBanUsed < KEYBANS : banUsed < BANS)) { a.why = "밴 표시 기다림"; return a; }

        List<Reader.Slot> can = new ArrayList<>();
        // 밴 표시가 있는 카드가 있으면 그 카드들만 고를 수 있다.
        for (Reader.Slot q : ok) if (!done.contains(q.id) && (!anyIcon || q.icon)) can.add(q);
        // 마지막 카드에는 밴 표시가 없다. 이때는 테두리 색이 켜진 카드만 고를 수 있고, 이미 고른 카드는 흐리다.
        if (!anyIcon) {
            boolean any = false; for (int v : lit) any |= v >= 3;
            if (any) {
                for (Iterator<Reader.Slot> it = can.iterator(); it.hasNext(); ) if (it.next().grade < 0) it.remove();
                if (can.isEmpty() && blind && now - Math.max(since, stepAt) > UNREAD_WAIT) for (int i = 0; i < n; i++) if (lit[i] >= 3 && !ok.contains(s[i])) {
                    backoff = now + 3000; a.type = Act.TAP; a.id = 0; a.x = s[i].x; a.y = level(ok) + (int) (12 * r.unit); a.why = "하나 남은 카드 선택 · 이름 미확인"; return a;
                }
            }
        }
        if (can.isEmpty()) {
            if (exhausted < 0) exhausted = now;
            if (blind && framed > 0 && now - exhausted > UNREAD_WAIT) {
                for (Reader.Slot q : s) if (q.icon && q.grade >= 0 && !ok.contains(q)) {
                    exhausted = now; a.type = Act.TAP; a.id = 0; a.x = q.x; a.y = q.y + (int) (12 * r.unit); a.why = "남은 카드 선택 · 이름 미확인"; return a;
                }
            }
            if (now - exhausted > 1500 && hidden(a, s, ok, anyIcon, blind, r.unit, now)) return a;
            a.why = "다음 화면 대기";
            if (now - exhausted > 5000) {
                done.clear(); exhausted = -1;
                if (++strikes >= 3) { strikes = 0; backoff = now + 5000; a.why = "같은 화면이 계속됨";
                    if (!blind) { a.type = Act.STUCK; return a; }
                    // 멈춰 있지 않고, 색이 켜진 카드부터 차례로 눌러 본다.
                    int i = -1; for (int k = 0; k < n; k++) if (lit[k] >= 3) i = k; if (i < 0 || turn % 2 == 1) i = turn / 2 % n; turn++;
                    a.type = Act.TAP; a.id = 0; a.x = s[i].x; a.y = level(ok) + (int) (12 * r.unit); }
            }
            return a;
        }
        if (colored == 0 && !anyIcon && now - Math.max(since, stepAt) < 8000) { // 등급 테두리도 없고 이름도 흐리면 승리 화면 같은 다른 그림일 수 있다
            boolean sure = false; for (Reader.Slot q : can) sure |= q.strong(); if (!sure) { a.why = "카드인지 확인 중"; return a; }
        }
        long ref = Math.max(since, stepAt); if (ref != refAt) { refAt = ref; looks = 0; } looks++;
        if (unread > 0 && unsure(now, 1)) { a.why = "나머지 카드 확인 중"; return a; }
        if (colored == 0 && hidden(a, s, ok, anyIcon, blind, r.unit, now)) return a;
        Reader.Slot b = null; float bv = 0; boolean plus = n == 2;
        for (Reader.Slot q : can) {
            float v = sc.of(q.id, plus);
            if (b == null || v > bv || v == bv && q.grade > b.grade) { b = q; bv = v; }
        }
        // 방금까지 보이던 더 좋은 카드가 잠깐 안 읽히면 조금 더 기다린다.
        if (unsure(now, 2)) for (int id : known) {
            boolean seen = done.contains(id); for (Reader.Slot q : ok) seen |= q.id == id;
            if (!seen && sc.of(id, plus) > bv) { a.why = "더 좋은 카드 재확인 중"; return a; }
        }
        // 첫 선택 전에만 리롤할 수 있고, 하면 되돌릴 수 없다. 덱 카드나 같은 효과가 이미 나왔으면 리롤하지 않는다.
        // 무료: 원하는 카드가 없으면 항상. 키스톤 0g과 골드: 주효과가 같은 카드조차 없을 때만. 골드는 한 판 횟수도 제한한다.
        // 무료 리롤을 다 쓴 다음 밴하고, 밴이 없을 때만 골드를 쓴다. 밴은 한 창에서 여러 번 할 수 있고, 밴 직후 잠깐은 밴 표시가 사라진다.
        // 이미 고른 카드는 흐려서 등급 색이 없다. 밴을 다 쓰면 밴 표시가 사라지므로 표시가 아니라 색으로 확인한다.
        if (n == 3 && ok.size() == 3 && colored == 3 && done.isEmpty() && r.roll > 0) {
            boolean want = false, near = false; for (Reader.Slot q : ok) { want |= sc.want(q.id); near |= sc.near(q.id); }
            boolean same = before.size() == 3; for (Reader.Slot q : ok) same &= before.contains(q.id);
            if (same && ++freeMiss >= 2) want = true; // 눌러도 그대로면 더 시도하지 않는다.
            boolean key = b.grade == 4, go = !want && (r.roll == 1 ? !key && freeUsed < freeLimit
                : r.roll == 2 ? !key && !near && goldUsed < goldLimit && goldHere < 2 : key && !near && freeLimit > 0 && freeUsed < 2);
            int x = r.roll == 2 && go ? banPick(can, unread, sc) : 0; if (x != 0) return ban(a, slot(can, x), now);
            if (go) {
                before.clear(); for (Reader.Slot q : ok) before.add(q.id);
                if (!same) { if (r.roll == 2) { goldUsed++; goldHere++; } else freeUsed++; }
                a.type = Act.REROLL; a.x = r.freeX; a.y = r.freeY; a.why = r.roll == 2 ? "골드 리롤 " + goldUsed + "/" + goldLimit : r.roll == 3 ? "키스톤 0g 리롤" : "무료 리롤 " + freeUsed; a.fresh = true;
                session(); tapAt = now; since = now; lastSeen = now; return a;
            }
        }
        int x = banPick(can, unread, sc); if (x != 0) return ban(a, slot(can, x), now);
        a.fresh = !announced; announced = true;
        return tap(a, b, r.unit, now, "점수 " + Math.round(bv * 10) / 10f);
    }
    /** 고를 수 있는 카드가 모두 덱과 멀 때만 밴할 카드를 정한다. 없으면 0. */
    private int banPick(List<Reader.Slot> can, int unread, Scorer sc) {
        if (!banOn || unread > 0 || can.isEmpty()) return 0; boolean key = can.get(0).grade == 4; if (key ? keyBanUsed >= KEYBANS : banUsed >= BANS) return 0;
        int[] ids = new int[can.size()]; for (int i = 0; i < ids.length; i++) { Reader.Slot q = can.get(i); if (!q.icon || q.grade < 0 || (q.grade == 4) != key || sc.near(q.id)) return 0; ids[i] = q.id; }
        return sc.ban(ids);
    }
    private static Reader.Slot slot(List<Reader.Slot> l, int id) { for (Reader.Slot q : l) if (q.id == id) return q; return null; }
    private Act ban(Act a, Reader.Slot q, long now) {
        if (banId == 0) { banKey = q.grade == 4; if (banKey) keyBanUsed++; else banUsed++; }
        a.type = Act.BAN; a.id = banId = q.id; a.x = q.ix; a.y = q.iy; a.fresh = banMiss == 0; a.why = banKey ? "키스톤 밴 " + keyBanUsed + "/" + KEYBANS : "밴 " + banUsed + "/" + BANS;
        known.remove(q.id); tapId = tapN = 0; tapAt = now; exhausted = -1; icons = announced = false; return a;
    }
    private long rawAt = -9999;
    /** 밴 표시가 없는데 한 장만 이름이 안 읽히면, 그 카드만 위로 떠서 고르기를 기다리는 것이다. 이미 고른 나머지는 눌러도 반응이 없다. */
    private boolean hidden(Act a, Reader.Slot[] s, List<Reader.Slot> ok, boolean anyIcon, boolean blind, double u, long now) {
        if (anyIcon || !blind || s.length != 3 || ok.size() != 2 || now - rawAt < 4000) return false; Reader.Slot q = null; for (Reader.Slot t : s) if (!ok.contains(t)) q = t;
        rawAt = stepAt = now; a.type = Act.TAP; a.id = 0; a.x = q.x; a.y = level(ok) + (int) (12 * u); a.why = "떠 있는 카드 선택 · 이름 미확인"; return true;
    }
    private long refAt = -2; private int looks;
    /** 안 읽힌 카드를 더 기다릴지. 시간이 다 됐거나, 화면을 여덟 번 넘게 봤는데도 그대로면 그만 기다린다. */
    private boolean unsure(long now, int k) { long e = now - refAt; return e < k * UNREAD_WAIT && !(looks >= 9 * k && e >= 1300 * k); }
    private static int level(List<Reader.Slot> ok) { int y = 0; for (Reader.Slot q : ok) y += q.y; return y / ok.size(); }
    private Act tap(Act a, Reader.Slot q, double u, long now, String why) {
        // 제목 바로 아래 설명 부분을 누른다. 왼쪽 위 밴 표시와 오른쪽 아래 물음표를 피하는 위치다.
        a.type = Act.TAP; a.id = q.id; a.x = q.x; a.y = q.y + (int) (12 * u); a.why = why;
        if (tapId == q.id) tapN++; else { tapId = q.id; tapN = 1; }
        tapAt = now; return a;
    }
}
