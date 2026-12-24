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
    /** 주효과가 같은 카드까지 포함한다. */
    static boolean near(Info c, List<Info> deck) { for (Info d : deck) if (sim(c, d) > .5f) return true; return false; }
    /** 덱에 있거나 등급만 다른 같은 효과면 리롤하지 않는다. */
    static boolean want(Info c, List<Info> deck) { for (Info d : deck) if (sim(c, d) > .8f) return true; return false; }
}
