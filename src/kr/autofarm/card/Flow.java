package kr.autofarm.card;

/** 카드 선택창이 아닌 화면에서 무엇을 누를지 정한다. 골드나 맥주를 쓰는 버튼은 사용자가 고른 경우에만 누른다. */
final class Flow {
    static final int REPEAT = 0, DEEP = 1, TRIAL = 2, ECHO = 3, ALTAR = 4, LIFE = 5, ORBIT = 6, FAST = 7, SELL = 8, TIER = 9, KEEP = 10, GRADE = 11, RIFT = 17, ODD = 18, SEAL = 19, BREW = 20, STAGE = 21, WAKE = 22, LAB = 23, POTION = 24, OVER = 25, EXAM = 26, FATE = 27, PACT = 28, DASH = 29, BLOOD = 30, ASH = 31, MUTATE = 32, BOX = 33, FREE = 34, GOLD = 35, DEAD = 36, SPECIAL = 37, REOPEN = 38, STAR = 39; // GRADE부터 여섯 개가 등급별 판매 여부
    static final int[] DEFAULT = {0, 0, 0, 0, 0, 0, 0, 0, 0, 5, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, Stages.HOME, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    static final String[] NAMES = {"한 판이 끝나면", "일반 10층 이후", "깊은 층의 시련", "잔향 교환", "환원의 제단", "생명 공양 제단", "예언 궤도", "빨리감기", "장비가 가득 차면", "팔 장비 티어", "같은 장비 남길 개수", "Normal", "Magic", "Rare", "Epic", "Legendary", "Unique", "균열 압축 장치", "처음 보는 창", "봉인 해제", "특수 물약 공방", "스테이지", "보스 각성", "물약 실험실", "출정할 때 포션 부족하면", "장비 과부하", "고대의 시험", "운명의 제단", "밀수꾼의 계약", "황금 질주", "피의 계약", "재의 정련소", "축복 변이", "밀수꾼의 보관함", "광고 없이 추가 되돌리기", "골드 주고 되살리기", "되살리지 못하면", "특수 물약", "게임이 꺼지거나 굳으면", "★ 표시 장비"};
    static final String[][] CHOICES = {{"다시 플레이", "멈추기", "3판만 하고 멈추기"}, {"심층 10층까지", "보상 받고 탈출"}, {"강적의 길", "들끓는 길", "균형의 길"}, {"EXP", "골드", "에픽 장비상자", "직접 고르게 멈추기"},
        {"능력 선납", "빈 병의 약속 (물약 소진)", "생명 선납", "황금 환급 (골드 사용)"}, {"공양하지 않음", "최대 체력 10%", "최대 체력 15%", "최대 체력 25%"}, {"거절", "안전 궤도", "보상 궤도", "위험 궤도"}, {"켜기", "끄기"},
        {"멈추기", "팔고 계속"}, {"T1", "T1~T2", "T1~T3", "T1~T4", "T1~T5", "T1~T6", "T1~T7", "T1~T8", "T1~T9", "T1~T10"}, {"0개", "1개", "2개", "3개"}, {"-", "팔기"}, {"-", "팔기"}, {"-", "팔기"}, {"-", "팔기"}, {"-", "팔기"}, {"-", "팔기"}, {"그대로 둔다", "압축 시작 (상자 줄고 균열 보상)"}, {"30초 뒤 회색 버튼 누르기", "누르지 않고 기다리기"}, {"도망친다", "봉인 풀기 (위험)"}, {"봉인 추출 (능력치 +15%)", "즉시 충전", "경량 용기", "회복 촉매"}, Stages.NAMES, {"왼쪽 능력 남기기", "오른쪽 능력 남기기"}, {"큰 병 (상한 +1, 가득 채움)", "연금 (회복량 +20%)", "농축 (포션 소진, 2층 피해 증가)", "빈 병 도박 (포션 소진, 특수 상자)", "거절"}, {"사지 않고 출정", "10개 사기 (1,000골드)", "20개 사기 (2,000골드)", "30개 사기 (3,000골드)", "50개 사기 (5,000골드)"}, {"반지 (반지 피해 +50%, MP 비용 +50%)", "무기 (무기 피해 +50%, 반지 피해 -30%)", "방어구 (받는 피해 -30%, 이동속도 -0.5)", "거절"}, {"거절 (상자 그대로)", "수락 (일반 상자 봉인, 능력치 +50%)"}, {"EXP ×2 (판이 끝날 때까지)", "장비 보존 (죽어도 장비 유지)", "거절"}, {"거절", "더 깊은 약속 (상자 ×2, 중도 탈출 불가)", "즉시 탈출 (골드 들고 판 끝내기)"}, {"거절", "도전 (골드 ×3, 시간 초과면 골드 0)"}, {"거절", "계약 (HP 50%와 층마다 20% 소모, 보상 등급 +1)"}, {"거절", "포션 소각 (HP 포션 -2, 보상 등급 상향)", "골드 소각 (가진 골드 절반, 보상 등급 상향 + 골드 ×2)"}, {"거절", "변이 (축복 1개를 같은 등급으로 교체)", "봉인 (축복 1개 제거, 특수 상자)"}, {"사지 않고 닫기", "HP 포션만 사기 (1개 400골드)"}, {"끄기", "켜기"}, {"끄기", "켜기 (가진 골드의 절반)"}, {"멈추고 알리기", "죽음 받아들이기"}, {"가득 차면 바로 쓰기", "쓰지 않기"}, {"게임 다시 켜기", "알리기만"}, {"팔지 않기", "팔기"}};
    private int full, uses; private long useAt = -100000; // 특수 물약: 가득 찬 채로 본 횟수, 눌러도 그대로인 횟수, 마지막으로 누른 때
    static final int REVIVES = 3; private int pick, freeUsed, goldUsed; // 죽은 창: 이번에 고른 버튼(0 아직, 1 광고 없이, 2 골드, 3 죽음), 이번 판에 쓴 횟수
    /** 제목 높이에 맞춰 버튼 자리를 옮기는 창: 이름, 설정 번호, 사진 속 제목 높이, 선택 버튼 높이, 거절 버튼 높이, 선택지별 버튼 가로 자리(0은 거절) */
    private static final Object[][] EVENTS = {{"fate", FATE, 388, 773, 869, new int[]{482, 238, 0}}, {"pact", PACT, 388, 773, 869, new int[]{0, 482, 238}}, {"dash", DASH, 370, 792, 888, new int[]{0, 360}}, {"blood", BLOOD, 370, 792, 888, new int[]{0, 360}}, {"ash", ASH, 388, 773, 869, new int[]{0, 238, 482}}, {"mutate", MUTATE, 394, 800, 880, new int[]{0, 238, 482}}, {"box", BOX, 334, 819, 923, new int[]{0, 545}}};
    private static final int[] TENS = {0, 1, 2, 3, 5}; private int bought, visits; // 이번 창에서 산 횟수, 이번 출정에서 사러 간 횟수
    int[][] echo = {{Echo.EXP, 0}}; private final Echo ex = new Echo(); // 잔향 교환 순서
    static final class Act { boolean tap, fast, stop, shot, drag; int x, y, y2; String why = ""; int times = 1; }

    private String last = ""; private int seen, taps, gray; private long seenAt, offAt, unsureAt; private String tapped = ""; private int drags, lastOff, lost, wrong, opened = -1; int cur = -1; // cur: 지금 도는 스테이지, 모르면 -1
    private long at = -100000, fastAt = -100000; int runs; private boolean counted;
    int deep; private long deepAt = -100000; // 이번 판에서 깬 심층 층수, 중간부터 봤으면 모름(-1)
    // 장비 판매: 0 안 함, 1 조건 고르기, 2 고른 장비 팔기, 3 판매 확인, 4 팔았음
    private int sell, sellRun = -1, tries, lastTap = -1, unsure, again; private long sellAt, sureAt = -1; // sureAt: 판매 확인을 누른 때, 아직이면 -1
    void reset() { ex.reset(); last = ""; seen = taps = gray = 0; at = fastAt = -100000; runs = deep = 0; deepAt = -100000; counted = false; sell = tries = unsure = 0; sellRun = lastTap = -1; drags = lost = wrong = again = 0; sureAt = -1; opened = cur = -1; pick = freeUsed = goldUsed = 0; full = uses = 0; useAt = -100000; }

    /** 카드 판단으로 넘겨야 하면 null */
    Act step(Scene s, Scene.Hit h, int[] o, long now) {
        String n = h.name; Act a = new Act();
        if (n.equals(last)) seen++; else { seen = 1; seenAt = now; unsure = 0; if (!n.isEmpty()) { if (!n.equals("fight") && !n.equals("fast")) taps = 0; gray = 0; } last = n; }
        if (n.equals("deepn") && seen == 1) { if (deep >= 0 && now - deepAt > 8000) deep++; deepAt = now; } else if (n.equals("deepn")) deepAt = now; else if (n.equals("last")) deep = 10; else if (n.equals("deep1")) deep = 0;
        if (n.isEmpty()) return null; if (!n.equals("map")) drags = 0;
        if (n.equals("fight") || n.equals("win") || n.equals("deepn") || n.equals("clear")) ex.reset();
        if (n.equals("fight") || n.equals("fast") || n.equals("resume")) pick = 0; // 되살아나 전투로 돌아왔다. 창이 닫히는 동안 두 번째 버튼까지 누르지 않도록 여기서만 푼다.
        if (n.equals("win") || n.equals("prep") || n.equals("prep2") || n.equals("again") || n.equals("map") || n.equals("town")) pick = freeUsed = goldUsed = 0;
        if ((n.equals("fight") || n.equals("fast")) && o[SPECIAL] == 0) { // 창이 없을 때만 쓴다. 눌러도 그대로면 천천히 다시 해 본다.
            if (!s.charged()) full = uses = 0; else if (++full >= 2 && now - useAt >= (uses < 3 ? 1500 : 10000)) { useAt = now; uses++; go(a, 568, 995, "특수 물약 사용"); return a; }
        }
        if (n.equals("fast")) return null;
        if (n.equals("fight")) { visits = bought = 0;
            if (o[FAST] == 0 && seen >= 3 && now - seenAt > 600 && now - fastAt > 3500) { fastAt = now; a.fast = true; a.x = 650; a.y = 420; a.why = "빨리감기"; return a; }
            return null;
        }
        if (!n.equals("win") && !n.equals("again")) counted = false;
        if (seen < 2) { a.why = "화면 확인 중"; return a; }
        switch (n) {
            case "again": go(a, 467, 716, "맥주 소모 없이 다시 플레이"); break; // "보유 맥주 소모 없이" 문구가 보일 때만 온다
            case "brew": { int c = o[BREW]; go(a, c == 1 || c == 3 ? 238 : 483, c == 1 || c == 2 ? 659 : 1010, CHOICES[BREW][c]); break; }
            case "pless": // HP와 MP를 따로 사야 할 수 있어 세 번까지 사러 간다
                if (o[POTION] == 0 || visits >= 3) { go(a, 469, 692, visits >= 3 ? "포션을 채우지 못해 그대로 출정" : "포션 없이 출정"); break; }
                go(a, 242, 692, "포션 사러 가기"); if (ready(n, now)) { visits++; bought = 0; } break;
            case "pbuy": {
                int need = TENS[o[POTION]]; if (bought >= need) { go(a, 573, 488, "포션 구매 끝 · 닫기"); break; }
                if (!s.potion()) { // 가득 차면 구매 버튼이 어두워진다. 산 직후에도 잠깐 그렇게 보이므로 조금 기다려 본다.
                    if (unsure(now, 1500)) return say(a, "포션 가격 확인 중"); if (bought == 0) visits = 3; go(a, 573, 488, bought > 0 ? "포션을 더 살 수 없어 닫기" : "포션 값이 다르거나 골드가 부족해 사지 않음"); break; }
                unsure = 0;
                go(a, 505, 678, "포션 10개 구매 " + (bought + 1) + "/" + need); if (ready(n, now)) bought++; break; }
            case "exam": if (o[EXAM] == 0) go(a, 360, 889, "고대의 시험: 거절"); else go(a, 360, 792, "고대의 시험: 수락"); break;
            case "over": { int c = o[OVER]; go(a, c == 0 ? 482 : c == 1 ? 238 : 360, c < 2 ? 625 : c == 2 ? 976 : 1055, "장비 과부하: " + CHOICES[OVER][c]); break; }
            case "lab": { int c = o[LAB]; if (c == 4) go(a, 360, 1055, "물약 실험실: 거절"); else go(a, c < 2 ? 238 : 482, c == 0 || c == 2 ? 625 : 974, "물약 실험실: " + CHOICES[LAB][c]); break; }
            case "flee": if (o[SEAL] == 0) go(a, h.x, h.y, "도망친다"); else go(a, 359, h.y - 96, "봉인 풀기"); break;
            case "rift": if (o[RIFT] == 0) go(a, 360, 889, "그대로 둔다"); else go(a, 360, 795, "압축 시작"); break;
            case "full":
                if (o[SELL] == 0) return stop(a, "장비가 가득 차서 멈춤");
                if (sellRun == runs) return stop(a, o[STAR] == 1 ? "팔았는데도 장비가 가득 참 · 판매 조건을 넓혀 주세요" : "팔 장비가 남지 않음 · ★ 표시 장비나 높은 티어가 가득 찼어요");
                sell = 1; tries = again = 0; lastTap = -1; sureAt = -1; go(a, 469, 731, "장비 팔러 가기"); break;
            case "shop":
                if (sell == 0 || sell == 4) { go(a, 606, 113, "판매처 닫기"); break; }
                if (sell == 1) { go(a, 229, 799, "일괄 판매 열기"); break; }
                // 확인 창이 뜨는 동안에도 판매처가 어둡게 비쳐 판매 버튼이 꺼진 것처럼 보인다. 확인을 누른 뒤에만 팔린 것으로 친다.
                if (sell == 3 && now - (sureAt < 0 ? sellAt : sureAt) < (sureAt < 0 ? 2500 : 900)) return say(a, sureAt < 0 ? "판매 확인 창 기다리는 중" : "판매 결과 확인 중");
                if (sell == 3 && s.color(420, 799)[1] < 115) {
                    if (sureAt >= 0) { sell = 4; sellRun = runs; a.why = "장비 판매 끝"; a.shot = true; return a; }
                    if (++again > 5) return stop(a, "판매 확인 창이 뜨지 않아 멈춤"); sell = 1; tries = 0; lastTap = -1; return say(a, "판매 조건부터 다시");
                }
                if (s.color(420, 799)[1] < 115) { if (unsure(now, 2700)) return say(a, "고른 장비 확인 중"); return stop(a, "조건에 맞는 장비가 없어 멈춤 · 판매 조건을 넓혀 주세요"); }
                go(a, 485, 799, "고른 장비 판매"); if (ready(n, now)) { if (sell == 3 && ++again > 5) return stop(a, "장비가 팔리지 않아 멈춤"); sell = 3; sellAt = now; sureAt = -1; } break;
            case "bulk": if (o[SELL] == 0 || sell == 0 || sell > 2) { go(a, 606, 113, "일괄 판매 닫기"); break; } return pick(s, a, o, now);
            case "sellok":
                if (sell != 3 || now - sellAt > 60000) { go(a, 250, h.y, "판매 취소"); break; }
                if (h.y >= 536 && o[GRADE + 3] + o[GRADE + 4] + o[GRADE + 5] == 0) return stop(a, "팔지 않기로 한 에픽 이상 장비가 섞여 멈춤 · 판매 창을 확인해 주세요"); // 경고 줄이 붙은 창
                go(a, 469, h.y, "판매 확인"); if (ready(n, now)) sureAt = now; break;
            case "town": sell = 0; go(a, 359, 1022, "지도로 돌아가기"); break;
            case "cont": go(a, 359, 683, "하던 모험 이어하기"); break;
            case "camp": go(a, 359, 1234, "모험가로 출발"); break;
            case "wake": go(a, o[WAKE] == 0 ? 256 : 464, 445, "보스 각성: " + CHOICES[WAKE][o[WAKE]]); break;
            case "map": return map(s, a, o[STAGE], now);
            case "prep": case "prep2": {
                int is = s.title(), want = o[STAGE]; boolean boss = n.equals("prep2");
                if (is < 0 && now - seenAt < 2700) return say(a, "스테이지 확인 중");
                if (is >= 0 ? is != want : opened != want) { if (wrong >= 4) return stop(a, "스테이지를 맞추지 못해 멈춤"); go(a, 601, 16, "다른 스테이지라 닫기"); break; }
                if (!s.freeBeer(boss)) return unsure(now, 2700) ? say(a, "맥주 확인 중") : stop(a, "맥주가 무한이 아니라 출정하지 않고 멈춤"); unsure = 0; wrong = 0; cur = want; go(a, 250, 1160, Stages.NAMES[want] + (boss ? " 출정" : " 일반 출정")); break; }
            case "trial": { int c = o[TRIAL]; go(a, c == 0 ? 528 : c == 1 ? 190 : 359, 530, CHOICES[TRIAL][c]); break; }
            case "deep1": if (o[DEEP] == 0) { if (!lit(s, 870, now)) return say(a, "심층 도전 버튼 기다리는 중"); go(a, 228, 870, "심층 도전"); } else go(a, 490, 870, "보상 받고 탈출"); break;
            case "warn": if (!lit(s, 691, now)) return say(a, "심층 진입 버튼 기다리는 중"); go(a, 233, 691, "심층 진입"); break;
            case "deepn": if (!lit(s, 870, now)) return say(a, "다음 층 도전 버튼 기다리는 중"); go(a, 226, 870, "다음 층 도전"); break;
            case "x2": go(a, 360, 828, "기본 보상으로 계속"); break;
            case "last": {
                if (echo.length == 0) return stop(a, "잔향 교환을 직접 골라 주세요");
                int e = ex.next(s, echo, now); if (e == -1) return say(a, "교환 확인 중");
                if (e >= 0) { a.tap = true; a.x = 529; a.y = Echo.Y[e]; a.why = "잔향 → " + Echo.brief(e); a.shot = e >= 4; a.times = ex.times; at = now; return a; }
                go(a, 360, 959, "보상 확정"); break;
            }
            case "clear": go(a, 360, 1178, "모두 챙겨 탈출"); break;
            case "win":
                if (!counted) { counted = true; runs++; a.shot = true; deep = 0; }
                if (o[REPEAT] == 1 || o[REPEAT] == 2 && runs >= 3) { Act z = stop(a, runs + "판 완료 · 멈춤"); z.shot = true; return z; }
                if (cur != o[STAGE]) go(a, h.x > 212 ? 485 : 531, 1194, Stages.NAMES[o[STAGE]] + "로 가려고 로비로"); else go(a, h.x, 1194, "다시 플레이"); break;
            case "life": { int c = o[LIFE]; if (!lit(s, c % 2 == 0 ? 150 : 394, c < 2 ? 660 : 1000, 1, now)) return say(a, CHOICES[LIFE][c] + " 버튼 기다리는 중"); go(a, c % 2 == 0 ? 238 : 482, c < 2 ? 660 : 1018, CHOICES[LIFE][c]); break; }
            case "altar": { int c = o[ALTAR]; if (!lit(s, c == 0 || c == 2 ? 394 : 150, c == 0 || c == 3 ? 660 : 1000, 1, now)) return say(a, CHOICES[ALTAR][c] + " 버튼 기다리는 중"); go(a, c == 0 || c == 2 ? 482 : 238, c == 0 || c == 3 ? 647 : 1000, CHOICES[ALTAR][c]); break; }
            case "orbit": { int c = o[ORBIT]; if (c == 0) go(a, 360, 1044, "거절"); else go(a, c == 1 ? 360 : c == 2 ? 480 : 235, c == 1 ? 948 : 600, CHOICES[ORBIT][c]); break; }
            case "info": go(a, 601, 16, "잘못 열린 캐릭터 정보 닫기"); break; // 창이 닫히는 사이에 한 번 더 누르면 뒤의 캐릭터 칸이 눌려 열린다
            case "final": go(a, 360, 545, "마지막 카드 한 장 고르기"); break; // 다 고른 뒤 한 장이 조금 위로 올라와 크게 뜬다
            case "log": go(a, 682, 105, "펼쳐진 전투 기록 닫기"); break;
            case "resume": go(a, 360, 1235 - h.y, "되살아남 · 재개"); break; // 되돌리기 완료 창. 창은 가운데에 있어 제목과 버튼 높이의 합이 같다
            case "dead": {
                if (pick > 0 && taps >= 5) { pick = 0; unsure = 0; } // 여러 번 눌러도 그대로면 다음 방법으로
                if (pick == 0) {
                    boolean f = o[FREE] == 1 && s.revive(0) != null, g = o[GOLD] == 1 && s.revive(1) != null;
                    if (now - seenAt < 700) return say(a, "죽음 · 버튼 확인 중");
                    if (f && freeUsed == 0) pick = 1; // 먼저 광고 없이
                    else if (o[FREE] == 1 && freeUsed == 0 && unsure(now, 3000)) return say(a, "죽음 · 버튼 확인 중"); // 늦게 켜지는 버튼을 기다려서 골드를 먼저 쓰지 않게 한다
                    else if (g && goldUsed < REVIVES) pick = 2;
                    else if (f && freeUsed < REVIVES) pick = 1;
                    else if (unsure(now, 3000)) return say(a, "죽음 · 버튼 확인 중");
                    else if (o[DEAD] == 1) pick = 3;
                    else { Act z = stop(a, "죽어서 멈춤 · " + (o[FREE] + o[GOLD] == 0 ? "되살리기가 꺼져 있어요" : "더 되살릴 수 없어요")); z.shot = true; return z; }
                    if (pick == 1) freeUsed++; else if (pick == 2) goldUsed++; unsure = 0; taps = 0; a.shot = true;
                }
                int[] b = s.revive(pick - 1);
                if (b == null) { if (unsure(now, 5000)) return say(a, "되살아나는지 확인 중"); if (pick == 3) return stop(a, "죽은 창을 넘기지 못해 멈춤"); pick = 0; unsure = 0; return say(a, "죽음 · 다시 확인"); }
                unsure = 0; go(a, b[0], b[1], pick == 1 ? "광고 없이 추가 되돌리기 " + freeUsed + "번째" : pick == 2 ? "골드 주고 되살리기 " + goldUsed + "번째" : "죽음 받아들이기"); break; }
            case "fate": case "pact": case "dash": case "blood": case "ash": case "mutate": case "box": {
                Object[] e = EVENTS[0]; for (Object[] v : EVENTS) if (v[0].equals(n)) e = v;
                int k = (Integer) e[1], c = o[k], x = ((int[]) e[5])[c], d = (Integer) e[2] - h.y, no = (Integer) e[4] + d, yes = (Integer) e[3] + d; boolean box = n.equals("box"); // 창은 가운데에 있어 제목이 올라간 만큼 버튼이 내려간다
                if (x > 0 && taps < 4 && (!box || bought < 3)) {
                    if (s.bright(x, yes, n.equals("blood"))) { go(a, x, yes, NAMES[k] + ": " + CHOICES[k][c]); if (box && ready(n, now)) bought++; break; }
                    if (!box && now - seenAt < 1500) return say(a, NAMES[k] + " 확인 중"); // 버튼이 꺼져 있으면(불가) 거절한다
                }
                go(a, 360, no, NAMES[k] + (box ? ": 닫기" : ": 거절")); break; }
            case "gain": go(a, h.x, h.y, "획득한 장비 창 닫기"); break;
            case "close": go(a, h.x, h.y, "닫기"); break;
            default: go(a, h.x, h.y, "거절");
        }
        // 누른 뒤 화면이 바뀔 시간을 준다. 여러 번 눌러도 그대로면 천천히 다시 시도한다.
        if (!ready(n, now)) { a.tap = false; a.why += " 확인 중"; return a; }
        at = now; tapped = n; if (n.startsWith("prep") && a.y == 16) wrong++; if (++taps == 5) a.shot = true; return a;
    }
    /** 지도에서 고른 스테이지가 보일 때까지 밀고, 지도가 멈춘 것을 확인한 뒤 연다. */
    private Act map(Scene s, Act a, int want, long now) {
        String name = Stages.NAMES[want]; if (now - at < 1700) return say(a, name + " 찾는 중");
        if (now - offAt < 300) return say(a, name + " 찾는 중"); offAt = now; int off = s.where(); boolean still = off != Integer.MIN_VALUE && Math.abs(off - lastOff) <= 3; lastOff = off;
        if (off == Integer.MIN_VALUE) { // 이름표를 못 알아보면 조금 밀어 본다
            if (++lost < 12) return say(a, "지도 확인 중"); lost = 0; if (++drags > 30) return stop(a, "지도를 알아보지 못해 멈춤");
            a.drag = true; a.x = 250; a.y = drags % 12 < 6 ? 440 : 700; a.y2 = drags % 12 < 6 ? 640 : 500; at = now; return say(a, "지도 확인 중");
        }
        lost = 0; if (!still) return say(a, name + " 찾는 중");
        int x = s.stages.x(want), y = s.stages.y(want) - 45 - off; // 이름표 위의 입구를 누른다
        if (y >= 172 && y <= 742) {
            if (++taps > 6) return stop(a, name + "이(가) 열리지 않아 멈춤 · 아직 못 가는 곳인지 봐 주세요");
            opened = want; at = now; a.shot = taps == 5; go(a, x, y, name + " 열기"); return a;
        }
        if (++drags > 30) return stop(a, "지도에서 " + name + "을(를) 찾지 못해 멈춤");
        int d = y - 455, len = Math.max(40, Math.min(260, Math.abs(d) * 6 / 10)); a.drag = true; a.x = 250; a.y = d > 0 ? 700 : 440; a.y2 = d > 0 ? 700 - len : 440 + len; at = now;
        return say(a, name + " 찾는 중");
    }
    /** 일괄 판매 창의 버튼을 설정과 똑같이 맞춘다. 한 번에 하나씩 누르고, 전부 맞는 것을 확인한 뒤에만 고른다. */
    private Act pick(Scene s, Act a, int[] o, long now) {
        if (now - at < 1000) return say(a, "판매 조건 맞추는 중");
        int bad = -1, x = 0, y = 0; boolean blur = false;
        for (int i = 0; i < 20 && bad < 0; i++) {
            int r = i < 4 ? i : i < 10 ? i - 4 : i - 10; boolean want = i < 3 || i == 3 && o[STAR] == 1 || i >= 4 && i < 10 && o[GRADE + r] == 1 || i >= 10 && r <= o[TIER]; // 네 번째 칸(별 표시 장비)은 사용자가 팔기로 한 때만 판다
            int bx = i < 4 ? 192 : i < 10 ? 372 : 539, by = 302 + (int) Math.round(42.65 * r), p = s.pressed(bx, by, i < 4 ? 63 : i < 10 ? 81 : 52);
            if (p < 0) blur = true; else if (p != (want ? 1 : 0)) { bad = i; x = bx; y = by; }
        }
        if (bad < 0) { int k = s.keep(); if (k < 0) blur = true; else if (k != o[KEEP]) { bad = 20; x = k > o[KEEP] ? 148 : 235; y = 535; } }
        if (blur) return unsure(now, 6500) ? say(a, "판매 조건 확인 중") : stop(a, "판매 조건 창을 읽지 못해 멈춤");
        boolean any = false; for (int i = 0; i < 6; i++) any |= o[GRADE + i] == 1; if (!any) return stop(a, "팔 등급을 고르지 않아 멈춤");
        unsure = 0; at = now;
        if (bad >= 0) {
            tries = bad == lastTap ? tries + 1 : 1; lastTap = bad; if (tries > (bad == 20 ? 30 : 4)) return stop(a, "판매 조건을 맞추지 못해 멈춤");
            a.tap = true; a.x = x; a.y = y; a.why = "판매 조건 맞추는 중"; return a;
        }
        a.tap = a.shot = true; a.x = 359; a.y = 811; a.why = "조건에 맞는 장비 고르기"; sell = 2; return a;
    }
    /** 다시 눌러도 되는 때인지. 새로 뜬 창은 금방 누르고, 같은 창을 또 누를 때는 화면이 바뀔 시간을 준다. */
    private boolean ready(String n, long now) { return now - at >= (taps >= 5 ? 10000 : n.equals(tapped) ? 1700 : 500); }
    private boolean unsure(long now, long ms) { if (unsure++ == 0) unsureAt = now; return now - unsureAt < ms; }
    /** 심층의 보라색 버튼이 켜져 있는지. 창이 뜨거나 사라지는 동안에는 어둡다. 그때 누르면 헛누름이 되거나 뒤에 있는 전투 기록이 눌려 펼쳐진다. 4초 넘게 어두우면 그냥 눌러 본다. */
    private boolean lit(Scene s, int y, long now) { return lit(s, 130, y, 2, now); }
    private boolean lit(Scene s, int x, int y, int rgb, long now) { if (s.color(x, y)[rgb] >= (rgb == 2 ? 138 : 132)) { unsure = 0; return true; } return !unsure(now, 4000); }
    private static void go(Act a, int x, int y, String why) { a.tap = true; a.x = x; a.y = y; a.why = why; }
    private static Act say(Act a, String w) { a.why = w; return a; }
    private static Act stop(Act a, String w) { a.stop = true; a.why = w; return a; }
}
