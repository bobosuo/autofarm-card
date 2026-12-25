package kr.autofarm.card;

import java.util.*;

/** 덱에 넣은 카드와 얼마나 비슷한지로 점수를 매긴다. 안드로이드 의존성이 없다. */
final class Deck {
    static final class Info { int id, grade, fam; String name, role, tag, section, effect; String[] sub; }
    static final class Hit { float score; int from; String why; }

    /** 1 = 같은 카드, .85 = 등급만 다른 같은 효과, .6 = 같은 주효과, .45 = 보조 효과가 겹침, .3 = 같은 분야, .15 = 같은 역할 */
    static float sim(Info a, Info b) {
        if (a.id == b.id) return 1; if (a.fam == b.fam) return .85f; if (a.tag.equals(b.tag) && !a.tag.equals("-")) return .6f;
        for (String s : a.sub) if (s.equals(b.tag)) return .45f; for (String s : b.sub) if (s.equals(a.tag)) return .45f;
        return a.section.equals(b.section) ? .3f : a.role.equals(b.role) ? .15f : 0;
    }
    static Hit score(Info c, List<Info> deck) {
        Hit h = new Hit(); float best = 0; int n = deck.size();
        for (int i = 0; i < n; i++) {
            Info d = deck.get(i); float s = sim(c, d), v = s * (100 - (n < 2 ? 0 : 40f * i / (n - 1))); // 1순위 100점부터 마지막 60점까지
            if (v > best) { best = v; h.from = d.id; h.why = s == 1 ? "덱 " + (i + 1) + "순위" : (s > .8f ? "같은 효과: " : s > .5f ? "비슷한 효과: " : s > .4f ? "효과 일부 겹침: " : s > .2f ? "같은 분야: " : "같은 역할: ") + d.name; }
        }
        if (h.why == null) h.why = "등급만 비교";
        h.score = best + (c.grade < 4 ? 5 * c.grade : 0); return h;
    }
    /**
     * 덱과 맞는 카드가 하나도 없을 때 무엇을 밴하면 좋은지 고른다. 밴한 자리에는 한 등급 높은 카드가 나온다(전설과 키스톤은 같은 등급).
     * 그 등급 카드가 고르게 나온다고 보고, 밴한 뒤 가장 좋은 카드의 평균 점수가 제일 높아지는 카드를 고른다. 나아지지 않으면 0.
     */
    static int ban(List<Info> can, List<Info> deck, Info[] all) {
        int id = 0; float top = 0, now = -1; for (Info c : can) now = Math.max(now, score(c, deck).score);
        for (Info c : can) {
            float rest = 0, sum = 0; int n = 0, g = c.grade == 4 ? 4 : Math.min(3, c.grade + 1); for (Info o : can) if (o != c) rest = Math.max(rest, score(o, deck).score);
            next: for (Info k : all) { if (k == null || k.grade != g || k.fam == c.fam) continue; for (Info o : can) if (o.id == k.id) continue next; sum += Math.max(rest, score(k, deck).score); n++; }
            if (n > 0 && sum / n - now > top) { top = sum / n - now; id = c.id; }
        }
        return id;
    }
    /** 주효과가 같은 카드까지 포함한다. */
    static boolean near(Info c, List<Info> deck) { for (Info d : deck) if (sim(c, d) > .5f) return true; return false; }
    /** 덱에 있거나 등급만 다른 같은 효과면 리롤하지 않는다. */
    static boolean want(Info c, List<Info> deck) { for (Info d : deck) if (sim(c, d) > .8f) return true; return false; }
}
