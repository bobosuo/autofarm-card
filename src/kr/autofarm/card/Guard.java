package kr.autofarm.card;

/** 게임이 꺼졌거나 굳었는지 보고 다시 켤 때를 정한다. 안드로이드 의존성이 없다. */
final class Guard {
    static final int NONE = 0, OPEN = 1, RESTART = 2, GIVE = 3; // 그대로 둠, 게임 열기, 완전히 닫고 열기, 여러 번 해도 안 됨
    static final long HOME = 60000, OTHER = 1200000, STILL = 240000, NOGAIN = 480000, GAP = 150000, REST = 1800000; static final int TRIES = 3;
    private long awayAt = -1, lastAt = -1, gainAt = -1; private String app = ""; int tries; boolean gave; String why = "";

    void reset() { awayAt = lastAt = gainAt = -1; tries = 0; gave = false; app = ""; }
    /**
     * @param front 앞에 있는 앱 이름, 모르면 빈칸. @param home 홈 화면이거나 게임이 꺼졌다는 안내 창인지
     * @param progress 화면이나 카드 수가 마지막으로 바뀐 때. @param gain 카드를 고르거나 판을 끝낸 마지막 때
     */
    int step(long now, boolean game, String front, boolean home, long progress, long gain) {
        if (gain != gainAt) { gainAt = gain; tries = 0; gave = false; } // 카드를 고르거나 판을 끝냈으면 풀린 것이다
        if (game) awayAt = -1; else if (awayAt < 0 || !front.equals(app)) { awayAt = now; app = front; } // 다른 앱으로 바꿀 때마다 새로 센다
        if (lastAt >= 0 && now - lastAt < (gave ? REST : GAP)) return NONE;
        int r = NONE;
        if (!game) { if (now - awayAt >= (home ? HOME : OTHER)) { r = OPEN; why = home ? "게임이 꺼져 있음" : "다른 앱이 오래 앞에 있음"; } }
        else if (now - Math.max(progress, lastAt) >= STILL) { r = RESTART; why = "4분째 화면이 그대로임"; }
        else if (now - Math.max(gain, lastAt) >= NOGAIN) { r = RESTART; why = "8분째 카드 선택도 판 끝도 없음"; }
        if (r == NONE) return NONE;
        if (tries >= TRIES && !gave) { gave = true; lastAt = now; return GIVE; }
        tries++; lastAt = now; awayAt = -1; return r;
    }
}
